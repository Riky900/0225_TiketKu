package com.tiketku.app.data.repository

import com.tiketku.app.data.local.TokenStore
import com.tiketku.app.data.model.*
import com.tiketku.app.data.remote.ApiService
import com.tiketku.app.data.remote.safeCall

private fun String.orNull() = trim().ifBlank { null }

class AuthRepository(private val api: ApiService, private val tokens: TokenStore) {
    suspend fun login(email: String, password: String) = safeCall {
        api.login(LoginReq(email, password)).also { tokens.save(it.accessToken, it.refreshToken, it.user) }
    }

    suspend fun register(req: RegisterReq) = safeCall { api.register(req) }

    /** REQ-AUTH-7: hapus token lokal dan cabut Refresh Token di server. */
    suspend fun logout() {
        tokens.refresh?.let { safeCall { api.logout(RefreshReq(it)) } }
        tokens.clear()
    }

    suspend fun updateProfile(req: ProfileReq) = safeCall { api.updateMe(req).also { tokens.saveUser(it) } }
    suspend fun changePassword(oldPw: String, newPw: String) = safeCall { api.changePassword(mapOf("old_password" to oldPw, "new_password" to newPw)) }
}

class RuteRepository(private val api: ApiService) {
    suspend fun list(q: String, jenis: String) = safeCall { api.getRute(q.orNull(), jenis.takeIf { it != "Semua" }) }
    suspend fun get(id: Int) = safeCall { api.getRuteById(id) }
    suspend fun add(req: RuteReq) = safeCall { api.addRute(req) }
    suspend fun update(id: Int, req: RuteReq) = safeCall { api.updateRute(id, req) }
    suspend fun delete(id: Int) = safeCall { api.deleteRute(id) }
}

class JadwalRepository(private val api: ApiService) {
    suspend fun search(
        q: String = "", asal: String = "", tujuan: String = "", tanggal: String = "",
        jenis: String = "Semua", minHarga: Int? = null, maxHarga: Int? = null,
    ) = safeCall {
        api.getJadwal(q.orNull(), asal.orNull(), tujuan.orNull(), tanggal.orNull(), jenis.takeIf { it != "Semua" }, minHarga, maxHarga)
    }

    suspend fun get(id: Int) = safeCall { api.getJadwalById(id) }
    suspend fun add(req: JadwalReq) = safeCall { api.addJadwal(req) }
    suspend fun update(id: Int, req: JadwalReq) = safeCall { api.updateJadwal(id, req) }
    suspend fun delete(id: Int) = safeCall { api.deleteJadwal(id) }
}

class PesananRepository(private val api: ApiService) {
    suspend fun list(q: String, status: String, tanggal: String) =
        safeCall { api.getPesanan(q.orNull(), status.takeIf { it != "Semua" }, tanggal.orNull()) }

    suspend fun get(id: Int) = safeCall { api.getPesananById(id) }
    suspend fun create(jadwalId: Int, names: List<String>) = safeCall { api.addPesanan(PesananReq(jadwalId, names)) }
    suspend fun updatePenumpang(id: Int, names: List<String>) = safeCall { api.updatePenumpang(id, PenumpangReq(names)) }
    suspend fun bayar(id: Int) = safeCall { api.bayar(id) }
    suspend fun batalkan(id: Int) = safeCall { api.batalkan(id) }
}

class UserRepository(private val api: ApiService) {
    suspend fun list(q: String) = safeCall { api.getUsers(q.orNull()) }
    suspend fun add(req: UserReq) = safeCall { api.addUser(req) }
    suspend fun update(id: Int, req: UserReq) = safeCall { api.updateUser(id, req) }
    suspend fun delete(id: Int) = safeCall { api.deleteUser(id) }
    suspend fun stats() = safeCall { api.stats() }
}
