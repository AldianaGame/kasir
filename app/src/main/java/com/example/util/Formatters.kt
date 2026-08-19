package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val localeId = Locale("id", "ID")

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        formatter.maximumFractionDigits = 0
        val formatted = formatter.format(amount)
        // Ensure "Rp" format
        return formatted.replace("IDR", "Rp").replace("Rp ", "Rp ")
    }

    fun formatPercent(percent: Double): String {
        return String.format(Locale.US, "%.1f%%", percent)
    }

    fun formatNumber(number: Number): String {
        val formatter = NumberFormat.getInstance(localeId)
        return formatter.format(number)
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatDateOnly(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatMonthYear(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatYearMonthKey(calendar: Calendar): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(calendar.time)
    }
}
