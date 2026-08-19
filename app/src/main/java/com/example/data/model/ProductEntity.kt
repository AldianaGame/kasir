package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val barcode: String = "",
    val name: String,
    val category: String,
    val costPrice: Double, // Harga Modal / HPP
    val sellPrice: Double, // Harga Jual
    val stock: Int,
    val minStockAlert: Int = 5,
    val unit: String = "Pcs",
    val createdAt: Long = System.currentTimeMillis()
) {
    // Calculated unit margin
    val unitMargin: Double
        get() = sellPrice - costPrice

    // Calculated unit margin percentage: (Margin / SellPrice) * 100
    val marginPercentage: Double
        get() = if (sellPrice > 0) (unitMargin / sellPrice) * 100.0 else 0.0

    // Calculated total stock asset value (Modal)
    val totalStockCostValue: Double
        get() = stock * costPrice

    // Calculated potential revenue
    val totalStockRevenueValue: Double
        get() = stock * sellPrice

    val isLowStock: Boolean
        get() = stock <= minStockAlert
}
