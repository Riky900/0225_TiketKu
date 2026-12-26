package com.tiketku.app.util

import android.util.Patterns

/** Validasi form sisi klien (REQ-NAV-2). Mengembalikan peta field -> pesan kesalahan. */
object Validators {
    fun email(v: String) = if (!Patterns.EMAIL_ADDRESS.matcher(v.trim()).matches()) "Format email tidak valid" else null
    fun required(v: String, label: String) = if (v.isBlank()) "$label wajib diisi" else null
    fun password(v: String) = if (v.length < 8) "Password minimal 8 karakter" else null
    fun phone(v: String) = if (v.count { it.isDigit() } < 9) "Nomor HP tidak valid" else null
    fun time(v: String) = if (!Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(v.trim())) "Format jam HH:MM" else null
    fun positiveInt(v: String, label: String) = if ((v.trim().toIntOrNull() ?: 0) <= 0) "$label harus lebih dari 0" else null

    fun collect(vararg pairs: Pair<String, String?>): Map<String, String> =
        pairs.mapNotNull { (k, v) -> v?.let { k to it } }.toMap()
}
