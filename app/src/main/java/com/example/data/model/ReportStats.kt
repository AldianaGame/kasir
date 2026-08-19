package com.example.data.model

data class ProductSaleStat(
    val productId: Long,
    val productName: String,
    val category: String,
    val totalQtySold: Int,
    val totalRevenue: Double,
    val totalCost: Double,
    val totalMargin: Double,
    val currentStock: Int,
    val costPrice: Double,
    val sellPrice: Double
) {
    val marginPercentage: Double
        get() = if (totalRevenue > 0) (totalMargin / totalRevenue) * 100.0 else 0.0
}

data class CategoryPerformance(
    val category: String,
    val totalQtySold: Int,
    val totalRevenue: Double,
    val totalMargin: Double,
    val percentageOfTotalRevenue: Double
)

data class MonthlyFinanceSummary(
    val yearMonth: String,       // e.g. "2026-08"
    val monthDisplay: String,    // e.g. "Agustus 2026"
    val startTimestamp: Long,
    val endTimestamp: Long,
    val omset: Double,           // Total Pendapatan Kotor
    val hpp: Double,             // Total Modal Barang Terjual
    val grossMargin: Double,     // Margin Kotor (Omset - HPP)
    val grossMarginPercentage: Double,
    val totalExpenses: Double,   // Total Pengeluaran Operasional
    val netProfit: Double,       // Laba Bersih (Gross Margin - Total Expenses)
    val netMarginPercentage: Double,
    val totalTransactionsCount: Int,
    val totalItemsSold: Int,
    val averageTicketSize: Double // Rata-rata belanja per struk
)

data class InventoryValuation(
    val totalProductsCount: Int,
    val totalStockQuantity: Int,
    val totalCostValuation: Double,    // Total Modal Tertanam
    val totalPotentialRevenue: Double, // Potensi Omset
    val totalPotentialMargin: Double,  // Potensi Laba Kotor
    val lowStockCount: Int,
    val outOfStockCount: Int
)
