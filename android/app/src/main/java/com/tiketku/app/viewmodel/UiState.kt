package com.tiketku.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow

/** State daftar: loading / error / data (REQ-NAV-3). */
data class ListUi<T>(val loading: Boolean = true, val error: String? = null, val items: List<T> = emptyList())

/** State satu objek (detail). */
data class DetailUi<T>(val loading: Boolean = true, val error: String? = null, val data: T? = null)

/** State form: loading tombol simpan, error umum, dan error per field. */
data class FormUi(val loading: Boolean = false, val error: String? = null, val fieldErrors: Map<String, String> = emptyMap())

abstract class BaseViewModel : ViewModel() {
    /** Pesan sekali tampil (Snackbar). */
    val message = MutableSharedFlow<String>(extraBufferCapacity = 8)
    protected fun toast(text: String) { message.tryEmit(text) }
}

fun Throwable.fieldErrors(): Map<String, String> = (this as? com.tiketku.app.data.remote.ApiException)?.fieldErrors.orEmpty()
fun Throwable.text(): String = message ?: "Terjadi kesalahan"
