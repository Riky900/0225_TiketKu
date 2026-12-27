package com.tiketku.app

import android.content.Context
import com.tiketku.app.data.local.TicketFileStore
import com.tiketku.app.data.local.TokenStore
import com.tiketku.app.data.remote.ApiClient
import com.tiketku.app.data.repository.*
import kotlinx.coroutines.flow.MutableSharedFlow

/** Container dependency sederhana (tanpa library DI) yang dipakai oleh ViewModel. */
object Graph {
    lateinit var tokens: TokenStore
        private set
    lateinit var files: TicketFileStore
        private set
    lateinit var auth: AuthRepository
        private set
    lateinit var rute: RuteRepository
        private set
    lateinit var jadwal: JadwalRepository
        private set
    lateinit var pesanan: PesananRepository
        private set
    lateinit var users: UserRepository
        private set

    /** Dipancarkan saat Refresh Token tidak valid -> UI kembali ke Login (REQ-NAV-4). */
    val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun init(context: Context) {
        if (::tokens.isInitialized) return
        val app = context.applicationContext
        tokens = TokenStore(app)
        files = TicketFileStore(app, tokens)
        val api = ApiClient.create(tokens) { sessionExpired.tryEmit(Unit) }
        auth = AuthRepository(api, tokens)
        rute = RuteRepository(api)
        jadwal = JadwalRepository(api)
        pesanan = PesananRepository(api)
        users = UserRepository(api)
    }
}