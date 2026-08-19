package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sale_transactions")
data class SaleTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val invoiceNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val totalGrossRevenue: Double, // Total Omset
    val totalCostPrice: Double,    // Total HPP / Modal
    val totalMargin: Double,       // Omset - HPP
    val discountAmount: Double = 0.0,
    val paymentMethod: String = "Tunai", // Tunai, QRIS, Transfer, Debit
    val amountPaid: Double = 0.0,
    val changeAmount: Double = 0.0,
    val customerName: String = "",
    val notes: String = ""
) {
    val marginPercentage: Double
        get() = if (totalGrossRevenue > 0) (totalMargin / totalGrossRevenue) * 100.0 else 0.0
}
