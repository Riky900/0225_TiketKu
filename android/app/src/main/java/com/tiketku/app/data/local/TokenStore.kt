package com.tiketku.app.data.local

import android.content.Context
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.tiketku.app.data.model.User

/** Penyimpanan token & sesi pada EncryptedSharedPreferences (AES-256). */
class TokenStore(context: Context) {
    private val gson = Gson()
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "tiketku_secure",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    val access: String? get() = prefs.getString(KEY_ACCESS, null)
    val refresh: String? get() = prefs.getString(KEY_REFRESH, null)
    val user: User? get() = prefs.getString(KEY_USER, null)?.let { runCatching { gson.fromJson(it, User::class.java) }.getOrNull() }

    fun save(access: String, refresh: String, user: User?) = prefs.edit {
        putString(KEY_ACCESS, access)
        putString(KEY_REFRESH, refresh)
        if (user != null) putString(KEY_USER, gson.toJson(user))
    }

    fun saveUser(user: User) = prefs.edit { putString(KEY_USER, gson.toJson(user)) }

    fun clear() = prefs.edit { clear() }

    private companion object {
        const val KEY_ACCESS = "access"
        const val KEY_REFRESH = "refresh"
        const val KEY_USER = "user"
    }
}
