package com.tiketku.app.data.local

import android.content.Context
import com.tiketku.app.data.model.Pesanan
import com.tiketku.app.util.rupiah
import java.io.File

data class TicketFile(val name: String, val kode: String, val modified: Long, val size: Long)

/**
 * File storage tiket lokal (REQ-FILE-1..6): file .txt di penyimpanan internal aplikasi,
 * sehingga tetap bisa dibuka tanpa internet.
 */
class TicketFileStore(context: Context, private val tokens: TokenStore) {
    private val base = File(context.filesDir, "tiket")

    /** Satu folder per akun: tiket milik satu pengguna tidak terlihat oleh pengguna lain. */
    private val dir: File get() = File(base, (tokens.user?.id ?: 0).toString()).apply { mkdirs() }

    private fun safe(name: String): File {
        val f = File(dir, name)
        require(f.canonicalPath.startsWith(dir.canonicalPath)) { "Nama file tidak valid" }
        return f
    }

    /** Create */
    fun export(p: Pesanan): Result<String> = runCatching {
        val name = "tiket_${p.kodeBooking}.txt"
        safe(name).writeText(
            buildString {
                appendLine("TIKETKU E-TICKET")
                appendLine("====================")
                appendLine("Kode Booking : ${p.kodeBooking}")
                appendLine("Penumpang    : ${p.dataPenumpang.joinToString(", ")}")
                appendLine("Operator     : ${p.operator} (${p.jenis}, ${p.kelas})")
                appendLine("Rute         : ${p.asal} - ${p.tujuan}")
                appendLine("Tanggal      : ${p.tanggal}")
                appendLine("Jam          : ${p.jamBerangkat} - ${p.jamTiba}")
                appendLine("Total Harga  : ${rupiah(p.totalHarga)}")
            }
        )
        name
    }.mapError("Gagal menyimpan tiket")

    /** Read (daftar) + Search */
    fun list(query: String = ""): Result<List<TicketFile>> = runCatching {
        dir.listFiles { f -> f.isFile && f.extension == "txt" }.orEmpty()
            .filter { query.isBlank() || it.name.contains(query, true) }
            .sortedByDescending { it.lastModified() }
            .map { TicketFile(it.name, it.nameWithoutExtension.removePrefix("tiket_"), it.lastModified(), it.length()) }
    }.mapError("Gagal membaca daftar tiket")

    /** Read (isi) */
    fun read(name: String): Result<String> = runCatching { safe(name).readText() }.mapError("Gagal membuka file tiket")

    /** Update (ubah nama) */
    fun rename(old: String, newName: String): Result<Unit> = runCatching {
        val target = newName.trim().let { if (it.endsWith(".txt")) it else "$it.txt" }
        require(target.removeSuffix(".txt").isNotBlank()) { "Nama file tidak boleh kosong" }
        if (target != old) {
            require(!safe(target).exists()) { "Nama file sudah dipakai" }
            check(safe(old).renameTo(safe(target))) { "Gagal mengubah nama" }
        }
    }.mapError("Gagal mengubah nama file")

    /** Delete */
    fun delete(name: String): Result<Unit> = runCatching { check(safe(name).delete()) { "File tidak dapat dihapus" } }
        .mapError("Gagal menghapus file")

    private fun <T> Result<T>.mapError(default: String): Result<T> =
        recoverCatching { throw IllegalStateException(it.message?.takeIf { m -> m.length < 60 } ?: default) }
}