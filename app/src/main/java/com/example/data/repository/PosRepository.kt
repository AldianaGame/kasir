package com.example.data.repository

import com.example.data.dao.ExpenseDao
import com.example.data.dao.ProductDao
import com.example.data.dao.SaleDao
import com.example.data.model.CategoryPerformance
import com.example.data.model.ExpenseEntity
import com.example.data.model.InventoryValuation
import com.example.data.model.MonthlyFinanceSummary
import com.example.data.model.ProductEntity
import com.example.data.model.ProductSaleStat
import com.example.data.model.SaleItemEntity
import com.example.data.model.SaleTransactionEntity
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PosRepository(
    private val productDao: ProductDao,
    private val saleDao: SaleDao,
    private val expenseDao: ExpenseDao
) {
    // Products
    val allProducts: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val lowStockProducts: Flow<List<ProductEntity>> = productDao.getLowStockProducts()
    val allCategories: Flow<List<String>> = productDao.getAllCategories()

    suspend fun insertProduct(product: ProductEntity): Long = productDao.insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = productDao.deleteProduct(product)
    suspend fun restockProduct(productId: Long, quantity: Int) = productDao.increaseStock(productId, quantity)
    suspend fun getProductByBarcode(barcode: String): ProductEntity? = productDao.getProductByBarcode(barcode)

    // Transactions
    val allTransactions: Flow<List<SaleTransactionEntity>> = saleDao.getAllTransactions()

    fun getTransactionsForRange(startTime: Long, endTime: Long): Flow<List<SaleTransactionEntity>> {
        return saleDao.getTransactionsBetween(startTime, endTime)
    }

    suspend fun getTransactionItems(txId: Long): List<SaleItemEntity> {
        return saleDao.getItemsForTransactionSync(txId)
    }

    // Checkout / Process Sale Transaction atomically
    data class CartItem(
        val product: ProductEntity,
        val quantity: Int
    ) {
        val subtotalRevenue: Double = product.sellPrice * quantity
        val subtotalCost: Double = product.costPrice * quantity
        val subtotalMargin: Double = subtotalRevenue - subtotalCost
    }

    suspend fun processCheckout(
        cartItems: List<CartItem>,
        discount: Double,
        paymentMethod: String,
        amountPaid: Double,
        customerName: String,
        notes: String
    ): SaleTransactionEntity {
        val now = System.currentTimeMillis()
        val invoiceNum = "TRX-${SimpleDateFormat("yyMMdd-HHmmss", Locale.US).format(Date(now))}"

        val totalGross = cartItems.sumOf { it.subtotalRevenue } - discount
        val totalCost = cartItems.sumOf { it.subtotalCost }
        val totalMargin = totalGross - totalCost
        val change = if (paymentMethod == "Tunai" && amountPaid >= totalGross) amountPaid - totalGross else 0.0

        val txEntity = SaleTransactionEntity(
            invoiceNumber = invoiceNum,
            timestamp = now,
            totalGrossRevenue = totalGross,
            totalCostPrice = totalCost,
            totalMargin = totalMargin,
            discountAmount = discount,
            paymentMethod = paymentMethod,
            amountPaid = if (amountPaid > 0) amountPaid else totalGross,
            changeAmount = change,
            customerName = customerName,
            notes = notes
        )

        val txId = saleDao.insertTransaction(txEntity)

        val saleItems = cartItems.map { cart ->
            SaleItemEntity(
                transactionId = txId,
                productId = cart.product.id,
                productName = cart.product.name,
                productCategory = cart.product.category,
                unitCostPrice = cart.product.costPrice,
                unitSellPrice = cart.product.sellPrice,
                quantity = cart.quantity,
                subtotalRevenue = cart.subtotalRevenue,
                subtotalCost = cart.subtotalCost,
                subtotalMargin = cart.subtotalMargin,
                timestamp = now
            )
        }

        saleDao.insertSaleItems(saleItems)

        // Reduce inventory stock
        for (item in cartItems) {
            productDao.reduceStock(item.product.id, item.quantity)
        }

        return txEntity.copy(id = txId)
    }

    // Expenses
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val expenseCategories: Flow<List<String>> = expenseDao.getAllExpenseCategories()

    fun getExpensesForRange(startTime: Long, endTime: Long): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesBetween(startTime, endTime)
    }

    suspend fun insertExpense(expense: ExpenseEntity): Long = expenseDao.insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.updateExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)

    // Monthly Financial Summary
    fun getMonthlyFinanceSummary(monthRange: DateUtils.MonthRange): Flow<MonthlyFinanceSummary> {
        val txFlow = saleDao.getTransactionsBetween(monthRange.startMillis, monthRange.endMillis)
        val expFlow = expenseDao.getExpensesBetween(monthRange.startMillis, monthRange.endMillis)
        val itemsFlow = saleDao.getItemsBetween(monthRange.startMillis, monthRange.endMillis)

        return combine(txFlow, expFlow, itemsFlow) { transactions, expenses, items ->
            val totalOmset = transactions.sumOf { it.totalGrossRevenue }
            val totalHpp = transactions.sumOf { it.totalCostPrice }
            val grossMargin = totalOmset - totalHpp
            val grossMarginPct = if (totalOmset > 0) (grossMargin / totalOmset) * 100.0 else 0.0

            val totalExp = expenses.sumOf { it.amount }
            val netProfit = grossMargin - totalExp
            val netMarginPct = if (totalOmset > 0) (netProfit / totalOmset) * 100.0 else 0.0

            val totalItems = items.sumOf { it.quantity }
            val avgTicket = if (transactions.isNotEmpty()) totalOmset / transactions.size else 0.0

            MonthlyFinanceSummary(
                yearMonth = monthRange.yearMonthKey,
                monthDisplay = monthRange.displayName,
                startTimestamp = monthRange.startMillis,
                endTimestamp = monthRange.endMillis,
                omset = totalOmset,
                hpp = totalHpp,
                grossMargin = grossMargin,
                grossMarginPercentage = grossMarginPct,
                totalExpenses = totalExp,
                netProfit = netProfit,
                netMarginPercentage = netMarginPct,
                totalTransactionsCount = transactions.size,
                totalItemsSold = totalItems,
                averageTicketSize = avgTicket
            )
        }
    }

    // Product Sales Statistics for a given time window
    fun getProductSalesStats(startTime: Long, endTime: Long): Flow<List<ProductSaleStat>> {
        val itemsFlow = saleDao.getItemsBetween(startTime, endTime)
        val productsFlow = productDao.getAllProducts()

        return combine(itemsFlow, productsFlow) { items, products ->
            val productMap = products.associateBy { it.id }
            val groupedByProduct = items.groupBy { it.productId }

            val stats = mutableListOf<ProductSaleStat>()

            // Add products that have sales
            for ((prodId, saleList) in groupedByProduct) {
                val prod = productMap[prodId]
                val name = prod?.name ?: saleList.firstOrNull()?.productName ?: "Produk #$prodId"
                val cat = prod?.category ?: saleList.firstOrNull()?.productCategory ?: "Umum"
                val totalQty = saleList.sumOf { it.quantity }
                val totalRev = saleList.sumOf { it.subtotalRevenue }
                val totalCost = saleList.sumOf { it.subtotalCost }
                val totalMargin = totalRev - totalCost
                val currentStock = prod?.stock ?: 0
                val costPrice = prod?.costPrice ?: saleList.firstOrNull()?.unitCostPrice ?: 0.0
                val sellPrice = prod?.sellPrice ?: saleList.firstOrNull()?.unitSellPrice ?: 0.0

                stats.add(
                    ProductSaleStat(
                        productId = prodId,
                        productName = name,
                        category = cat,
                        totalQtySold = totalQty,
                        totalRevenue = totalRev,
                        totalCost = totalCost,
                        totalMargin = totalMargin,
                        currentStock = currentStock,
                        costPrice = costPrice,
                        sellPrice = sellPrice
                    )
                )
            }

            // Also include products with 0 sales if in catalog so user sees slow moving / unbought items
            for (prod in products) {
                if (!groupedByProduct.containsKey(prod.id)) {
                    stats.add(
                        ProductSaleStat(
                            productId = prod.id,
                            productName = prod.name,
                            category = prod.category,
                            totalQtySold = 0,
                            totalRevenue = 0.0,
                            totalCost = 0.0,
                            totalMargin = 0.0,
                            currentStock = prod.stock,
                            costPrice = prod.costPrice,
                            sellPrice = prod.sellPrice
                        )
                    )
                }
            }

            stats
        }
    }

    // Category Sales Performance
    fun getCategoryPerformance(startTime: Long, endTime: Long): Flow<List<CategoryPerformance>> {
        return saleDao.getItemsBetween(startTime, endTime).map { items ->
            val totalRevAll = items.sumOf { it.subtotalRevenue }
            val grouped = items.groupBy { it.productCategory }

            grouped.map { (cat, list) ->
                val qty = list.sumOf { it.quantity }
                val rev = list.sumOf { it.subtotalRevenue }
                val cost = list.sumOf { it.subtotalCost }
                val margin = rev - cost
                val pct = if (totalRevAll > 0) (rev / totalRevAll) * 100.0 else 0.0
                CategoryPerformance(
                    category = cat,
                    totalQtySold = qty,
                    totalRevenue = rev,
                    totalMargin = margin,
                    percentageOfTotalRevenue = pct
                )
            }.sortedByDescending { it.totalRevenue }
        }
    }

    // Inventory Valuation
    val inventoryValuation: Flow<InventoryValuation> = productDao.getAllProducts().map { products ->
        val count = products.size
        val totalQty = products.sumOf { it.stock }
        val costVal = products.sumOf { it.totalStockCostValue }
        val revVal = products.sumOf { it.totalStockRevenueValue }
        val marginVal = revVal - costVal
        val lowStock = products.count { it.isLowStock && it.stock > 0 }
        val outOfStock = products.count { it.stock <= 0 }

        InventoryValuation(
            totalProductsCount = count,
            totalStockQuantity = totalQty,
            totalCostValuation = costVal,
            totalPotentialRevenue = revVal,
            totalPotentialMargin = marginVal,
            lowStockCount = lowStock,
            outOfStockCount = outOfStock
        )
    }
}
