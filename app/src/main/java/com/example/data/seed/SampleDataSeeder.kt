package com.example.data.seed

import com.example.data.dao.ExpenseDao
import com.example.data.dao.ProductDao
import com.example.data.dao.SaleDao
import com.example.data.model.ExpenseEntity
import com.example.data.model.ProductEntity
import com.example.data.model.SaleItemEntity
import com.example.data.model.SaleTransactionEntity
import java.util.Calendar

object SampleDataSeeder {

    suspend fun seedIfNeeded(
        productDao: ProductDao,
        saleDao: SaleDao,
        expenseDao: ExpenseDao
    ) {
        val count = productDao.countProducts()
        if (count > 0) return

        // 1. Initial Products
        val products = listOf(
            ProductEntity(
                name = "Kopi Susu Gula Aren",
                category = "Minuman",
                barcode = "8991001",
                costPrice = 7000.0,
                sellPrice = 18000.0,
                stock = 42,
                minStockAlert = 10,
                unit = "Cup"
            ),
            ProductEntity(
                name = "Es Teh Manis Jumbo",
                category = "Minuman",
                barcode = "8991002",
                costPrice = 1500.0,
                sellPrice = 5000.0,
                stock = 75,
                minStockAlert = 15,
                unit = "Cup"
            ),
            ProductEntity(
                name = "Matcha Latte Ice",
                category = "Minuman",
                barcode = "8991003",
                costPrice = 9000.0,
                sellPrice = 22000.0,
                stock = 28,
                minStockAlert = 8,
                unit = "Cup"
            ),
            ProductEntity(
                name = "Indomie Goreng Spesial + Telur",
                category = "Makanan",
                barcode = "8992001",
                costPrice = 6500.0,
                sellPrice = 15000.0,
                stock = 45,
                minStockAlert = 10,
                unit = "Porsi"
            ),
            ProductEntity(
                name = "Roti Bakar Cokelat Keju",
                category = "Makanan",
                barcode = "8992002",
                costPrice = 8000.0,
                sellPrice = 18000.0,
                stock = 20,
                minStockAlert = 5,
                unit = "Porsi"
            ),
            ProductEntity(
                name = "Kentang Goreng Crispy",
                category = "Snack",
                barcode = "8993001",
                costPrice = 5000.0,
                sellPrice = 12000.0,
                stock = 30,
                minStockAlert = 8,
                unit = "Porsi"
            ),
            ProductEntity(
                name = "Keripik Singkong Balado",
                category = "Snack",
                barcode = "8993002",
                costPrice = 4000.0,
                sellPrice = 8500.0,
                stock = 3, // Low stock!
                minStockAlert = 10,
                unit = "Bungkus"
            ),
            ProductEntity(
                name = "Air Mineral 600ml",
                category = "Minuman",
                barcode = "8991004",
                costPrice = 2000.0,
                sellPrice = 4000.0,
                stock = 4, // Low stock!
                minStockAlert = 12,
                unit = "Botol"
            ),
            ProductEntity(
                name = "Beras Premium 5 Kg",
                category = "Sembako",
                barcode = "8994001",
                costPrice = 68000.0,
                sellPrice = 76000.0,
                stock = 16,
                minStockAlert = 5,
                unit = "Karung"
            ),
            ProductEntity(
                name = "Minyak Goreng 2 Liter",
                category = "Sembako",
                barcode = "8994002",
                costPrice = 31000.0,
                sellPrice = 36000.0,
                stock = 24,
                minStockAlert = 6,
                unit = "Pouch"
            ),
            ProductEntity(
                name = "Gula Pasir 1 Kg",
                category = "Sembako",
                barcode = "8994003",
                costPrice = 14500.0,
                sellPrice = 17500.0,
                stock = 18,
                minStockAlert = 5,
                unit = "Bungkus"
            ),
            ProductEntity(
                name = "Telur Ayam 1 Kg",
                category = "Sembako",
                barcode = "8994004",
                costPrice = 26000.0,
                sellPrice = 30000.0,
                stock = 14,
                minStockAlert = 4,
                unit = "Kg"
            )
        )

        productDao.insertProducts(products)

        // Fetch inserted products to get generated IDs
        val inserted = mutableListOf<ProductEntity>()
        for (p in products) {
            val fetched = productDao.getProductByBarcode(p.barcode)
            if (fetched != null) inserted.add(fetched)
        }

        if (inserted.isEmpty()) return

        // 2. Generate Realistic Past Transactions for Current Month and Previous Month
        val calendar = Calendar.getInstance()
        val nowMillis = calendar.timeInMillis

        val pKopi = inserted.find { it.barcode == "8991001" } ?: inserted[0]
        val pTeh = inserted.find { it.barcode == "8991002" } ?: inserted[1]
        val pMatcha = inserted.find { it.barcode == "8991003" } ?: inserted[2]
        val pIndomie = inserted.find { it.barcode == "8992001" } ?: inserted[3]
        val pRoti = inserted.find { it.barcode == "8992002" } ?: inserted[4]
        val pKentang = inserted.find { it.barcode == "8993001" } ?: inserted[5]
        val pBeras = inserted.find { it.barcode == "8994001" } ?: inserted[8]
        val pMinyak = inserted.find { it.barcode == "8994002" } ?: inserted[9]

        val sampleTransactionsData = listOf(
            // Current month transactions (various days)
            Triple(
                nowMillis - 1000 * 60 * 45, // 45 mins ago
                listOf(pKopi to 3, pIndomie to 2, pKentang to 1),
                "Tunai"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 3, // 3 hours ago
                listOf(pTeh to 4, pRoti to 2),
                "QRIS"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 8, // 8 hours ago
                listOf(pBeras to 1, pMinyak to 2, pKopi to 1),
                "Transfer"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 26, // 1 day ago
                listOf(pKopi to 5, pMatcha to 2, pIndomie to 3),
                "Tunai"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 50, // 2 days ago
                listOf(pTeh to 6, pKentang to 3, pRoti to 2),
                "QRIS"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 75, // 3 days ago
                listOf(pBeras to 2, pMinyak to 3),
                "Debit"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 120, // 5 days ago
                listOf(pKopi to 8, pMatcha to 4, pIndomie to 4),
                "QRIS"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 170, // 7 days ago
                listOf(pTeh to 10, pKentang to 4, pKopi to 4),
                "Tunai"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 240, // 10 days ago
                listOf(pKopi to 6, pIndomie to 5, pRoti to 3),
                "QRIS"
            ),
            Triple(
                nowMillis - 1000 * 60 * 60 * 320, // ~13 days ago
                listOf(pBeras to 2, pMinyak to 4, pTeh to 5),
                "Tunai"
            )
        )

        var invoiceSeq = 100
        for ((txTime, itemsList, payMethod) in sampleTransactionsData) {
            invoiceSeq++
            var grossRev = 0.0
            var costTotal = 0.0

            val saleItemsToInsert = mutableListOf<SaleItemEntity>()
            for ((prod, qty) in itemsList) {
                val subRev = prod.sellPrice * qty
                val subCost = prod.costPrice * qty
                val subMargin = subRev - subCost
                grossRev += subRev
                costTotal += subCost

                saleItemsToInsert.add(
                    SaleItemEntity(
                        transactionId = 0, // will be updated
                        productId = prod.id,
                        productName = prod.name,
                        productCategory = prod.category,
                        unitCostPrice = prod.costPrice,
                        unitSellPrice = prod.sellPrice,
                        quantity = qty,
                        subtotalRevenue = subRev,
                        subtotalCost = subCost,
                        subtotalMargin = subMargin,
                        timestamp = txTime
                    )
                )
            }

            val marginTotal = grossRev - costTotal
            val txEntity = SaleTransactionEntity(
                invoiceNumber = "TRX-202608-$invoiceSeq",
                timestamp = txTime,
                totalGrossRevenue = grossRev,
                totalCostPrice = costTotal,
                totalMargin = marginTotal,
                discountAmount = 0.0,
                paymentMethod = payMethod,
                amountPaid = if (payMethod == "Tunai") grossRev + 10000.0 else grossRev,
                changeAmount = if (payMethod == "Tunai") 10000.0 else 0.0,
                customerName = "Pelanggan #$invoiceSeq",
                notes = "Transaksi Selesai"
            )

            val txId = saleDao.insertTransaction(txEntity)
            val mappedItems = saleItemsToInsert.map { it.copy(transactionId = txId) }
            saleDao.insertSaleItems(mappedItems)
        }

        // 3. Sample Monthly Expenses for Current Month
        val expenses = listOf(
            ExpenseEntity(
                title = "Listrik PLN Toko & Air PAM",
                category = "Sewa & Utilitas",
                amount = 750000.0,
                timestamp = nowMillis - 1000L * 60 * 60 * 24 * 12,
                notes = "Tagihan listrik operasional bulan ini"
            ),
            ExpenseEntity(
                title = "Gaji Karyawan Kasir & Barista",
                category = "Gaji & Upah",
                amount = 2500000.0,
                timestamp = nowMillis - 1000L * 60 * 60 * 24 * 17,
                notes = "Gaji bulanan 1 staff"
            ),
            ExpenseEntity(
                title = "Sewa Tempat / Kios Toko",
                category = "Sewa & Utilitas",
                amount = 1500000.0,
                timestamp = nowMillis - 1000L * 60 * 60 * 24 * 15,
                notes = "Biaya sewa periode bulanan"
            ),
            ExpenseEntity(
                title = "Plastik Cup, Paper Bag & Sedotan",
                category = "Packaging & Perlengkapan",
                amount = 320000.0,
                timestamp = nowMillis - 1000L * 60 * 60 * 24 * 6,
                notes = "Restock packaging takeaway"
            ),
            ExpenseEntity(
                title = "Transportasi & Operasional Belanja",
                category = "Operasional & Transport",
                amount = 180000.0,
                timestamp = nowMillis - 1000L * 60 * 60 * 24 * 2,
                notes = "Biaya bensin & angkut belanja pasar"
            )
        )
        expenseDao.insertExpenses(expenses)
    }
}
