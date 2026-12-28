package com.tiketku.app.util

import android.content.Context
import com.tiketku.app.data.model.Stats
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    /** Ekspor ringkasan statistik pendapatan admin ke file laporan di penyimpanan internal. */
    fun exportReport(context: Context, stats: Stats): Result<String> = runCatching {
        val dir = File(context.filesDir, "laporan").apply { mkdirs() }
        val fileName = "laporan_statistik_${System.currentTimeMillis()}.txt"
        val file = File(dir, fileName)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        file.writeText(
            buildString {
                appendLine("LAPORAN STATISTIK DAN PENDAPATAN TIKETKU")
                appendLine("==========================================")
                appendLine("Total Rute       : ${stats.rute}")
                appendLine("Total Jadwal     : ${stats.jadwal}")
                appendLine("Total Pengguna   : ${stats.users}")
                appendLine("Total Pesanan    : ${stats.pesanan}")
                appendLine("Total Pendapatan : ${rupiah(stats.pendapatan)}")
                appendLine("Dicetak Pada     : ${DateUtils.formatFullIndo(today)}")
            }
        )
        file.name
    }
}
