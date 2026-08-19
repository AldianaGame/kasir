package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sale_items",
    indices = [
        Index(value = ["transactionId"]),
        Index(value = ["productId"])
    ]
)
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transactionId: Long,
    val productId: Long,
    val productName: String,
    val productCategory: String,
    val unitCostPrice: Double,
    val unitSellPrice: Double,
    val quantity: Int,
    val subtotalRevenue: Double, // unitSellPrice * quantity
    val subtotalCost: Double,    // unitCostPrice * quantity
    val subtotalMargin: Double,  // subtotalRevenue - subtotalCost
    val timestamp: Long = System.currentTimeMillis()
)
