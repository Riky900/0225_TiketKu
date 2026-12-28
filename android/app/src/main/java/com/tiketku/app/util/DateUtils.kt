package com.tiketku.app.util

import java.text.SimpleDateFormat
import java.util.Locale

object DateUtils {
    private val inFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val outFormatIndo = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID"))
    private val shortFormatIndo = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))

    /** Format tanggal yyyy-MM-dd menjadi 'Senin, 15 Januari 2025' */
    fun formatFullIndo(dateStr: String): String {
        return runCatching {
            val date = inFormat.parse(dateStr) ?: return dateStr
            outFormatIndo.format(date)
        }.getOrDefault(dateStr)
    }

    /** Format tanggal yyyy-MM-dd menjadi '15 Jan 2025' */
    fun formatShortIndo(dateStr: String): String {
        return runCatching {
            val date = inFormat.parse(dateStr) ?: return dateStr
            shortFormatIndo.format(date)
        }.getOrDefault(dateStr)
    }
}
