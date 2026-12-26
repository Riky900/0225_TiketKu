package com.tiketku.app.data.remote

import com.tiketku.app.data.model.ErrorRes
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Kesalahan API dengan pesan siap tampil dan kesalahan per field (REQ-NAV-2). */
class ApiException(message: String, val fieldErrors: Map<String, String> = emptyMap()) : Exception(message)

/** Membungkus pemanggilan API menjadi Result sehingga ViewModel tidak perlu try/catch. */
suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    val err = runCatching {
        ApiClient.gson.fromJson(e.response()?.errorBody()?.string(), ErrorRes::class.java)
    }.getOrNull()
    Result.failure(ApiException(err?.message ?: "Terjadi kesalahan (${e.code()})", err?.errors.orEmpty()))
} catch (e: IOException) {
    Result.failure(ApiException("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
} catch (e: Exception) {
    Result.failure(ApiException(e.message ?: "Terjadi kesalahan"))
}
