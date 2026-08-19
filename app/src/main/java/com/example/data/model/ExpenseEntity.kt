package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: String, // "Sewa Toko", "Listrik & Air", "Gaji Karyawan", "Operasional & Transport", "Packaging & Plastik", "Perawatan / Alat", "Lain-lain"
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
