package com.example.util

import java.util.Calendar

object DateUtils {
    data class MonthRange(
        val yearMonthKey: String, // "2026-08"
        val displayName: String,  // "Agustus 2026"
        val startMillis: Long,
        val endMillis: Long,
        val year: Int,
        val month: Int // 0-indexed (0 = Jan)
    )

    fun getMonthRange(year: Int, month: Int): MonthRange {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startMillis = cal.timeInMillis

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endMillis = cal.timeInMillis

        val yearMonthKey = String.format("%04d-%02d", year, month + 1)
        val displayName = Formatters.formatMonthYear(startMillis)

        return MonthRange(
            yearMonthKey = yearMonthKey,
            displayName = displayName,
            startMillis = startMillis,
            endMillis = endMillis,
            year = year,
            month = month
        )
    }

    fun getCurrentMonthRange(): MonthRange {
        val now = Calendar.getInstance()
        return getMonthRange(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
    }

    fun getRecentMonths(count: Int = 6): List<MonthRange> {
        val list = mutableListOf<MonthRange>()
        val cal = Calendar.getInstance()
        for (i in 0 until count) {
            val yr = cal.get(Calendar.YEAR)
            val mo = cal.get(Calendar.MONTH)
            list.add(getMonthRange(yr, mo))
            cal.add(Calendar.MONTH, -1)
        }
        return list
    }
}
