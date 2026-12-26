package com.tiketku.app.data.model

// Nama field camelCase otomatis dipetakan ke snake_case JSON (lihat ApiClient).

data class User(val id: Int, val nama: String, val email: String, val noHp: String, val role: String) {
    val isAdmin get() = role == "admin"
}

data class Rute(
    val id: Int, val jenis: String, val operator: String,
    val asal: String, val tujuan: String, val durasiMenit: Int,
)

data class Jadwal(
    val id: Int, val ruteId: Int, val tanggal: String, val jamBerangkat: String, val jamTiba: String,
    val kelas: String, val harga: Int, val kapasitas: Int, val sisaKursi: Int,
    val jenis: String, val operator: String, val asal: String, val tujuan: String, val durasiMenit: Int,
) {
    val habis get() = sisaKursi <= 0
}

data class Pesanan(
    val id: Int, val userId: Int, val userNama: String?, val jadwalId: Int, val kodeBooking: String,
    val jumlahPenumpang: Int, val dataPenumpang: List<String>, val totalHarga: Int, val status: String,
    val createdAt: String, val tanggal: String, val jamBerangkat: String, val jamTiba: String, val kelas: String,
    val jenis: String, val operator: String, val asal: String, val tujuan: String,
) {
    companion object {
        const val MENUNGGU = "Menunggu Pembayaran"
        const val DIBAYAR = "Dibayar"
        const val DIBATALKAN = "Dibatalkan"
    }
}

data class Stats(val rute: Int, val jadwal: Int, val users: Int, val pesanan: Int, val pendapatan: Long)

// ---------- Request ----------
data class LoginReq(val email: String, val password: String)
data class RegisterReq(val nama: String, val email: String, val noHp: String, val password: String)
data class RefreshReq(val refreshToken: String)
data class RuteReq(val jenis: String, val operator: String, val asal: String, val tujuan: String, val durasiMenit: Int)
data class JadwalReq(
    val ruteId: Int, val tanggal: String, val jamBerangkat: String, val jamTiba: String,
    val kelas: String, val harga: Int, val kapasitas: Int,
)
data class PesananReq(val jadwalId: Int, val penumpang: List<String>)
data class PenumpangReq(val penumpang: List<String>)
data class ProfileReq(val nama: String, val email: String, val noHp: String)
data class UserReq(
    val nama: String, val email: String, val noHp: String, val role: String, val password: String?,
)

// ---------- Response ----------
data class TokenRes(val accessToken: String, val refreshToken: String, val user: User)
data class MessageRes(val message: String)
data class ErrorRes(val message: String?, val errors: Map<String, String>?)
