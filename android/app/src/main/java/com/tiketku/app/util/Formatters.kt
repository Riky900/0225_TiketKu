package com.tiketku.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun rupiah(n: Number): String = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(n)

fun durasiText(menit: Int): String = "${menit / 60} jam" + if (menit % 60 > 0) " ${menit % 60} mnt" else ""

private fun dateFmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

fun millisToDate(millis: Long): String = dateFmt().format(Date(millis))
fun dateToMillis(date: String): Long? = runCatching { dateFmt().parse(date)?.time }.getOrNull()
