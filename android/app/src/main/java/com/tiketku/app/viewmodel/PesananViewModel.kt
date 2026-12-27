package com.tiketku.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.tiketku.app.Graph
import com.tiketku.app.data.model.Pesanan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Pemesanan tiket, riwayat, dan monitoring pesanan (CRUDS). */
class PesananViewModel : BaseViewModel() {
    private val repo = Graph.pesanan
    val list = MutableStateFlow(ListUi<Pesanan>())
    val detail = MutableStateFlow(DetailUi<Pesanan>())
    val form = MutableStateFlow(FormUi())
    val busy = MutableStateFlow(false)

    fun load(q: String, status: String, tanggal: String) {
        viewModelScope.launch {
            list.value = list.value.copy(loading = true, error = null)
            repo.list(q, status, tanggal)
                .onSuccess { list.value = ListUi(loading = false, items = it) }
                .onFailure { list.value = ListUi(loading = false, error = it.text()) }
        }
    }

    fun loadOne(id: Int) {
        viewModelScope.launch {
            detail.value = DetailUi(loading = true)
            repo.get(id)
                .onSuccess { detail.value = DetailUi(loading = false, data = it) }
                .onFailure { detail.value = DetailUi(loading = false, error = it.text()) }
        }
    }

    /** Create: validasi nama penumpang lalu buat pesanan. */
    fun create(jadwalId: Int, names: List<String>, onDone: (Int) -> Unit) {
        val errors = names.mapIndexedNotNull { i, n -> if (n.isBlank()) "penumpang_$i" to "Nama penumpang wajib diisi" else null }.toMap()
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.create(jadwalId, names.map { it.trim() })
                .onSuccess { form.value = FormUi(); toast("Pesanan dibuat. Silakan lakukan pembayaran."); onDone(it.id) }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    private fun action(call: suspend () -> Result<Pesanan>, success: String) {
        viewModelScope.launch {
            busy.value = true
            call().onSuccess { detail.value = DetailUi(loading = false, data = it); toast(success) }
                .onFailure { toast(it.text()) }
            busy.value = false
        }
    }

    fun bayar(id: Int) = action({ repo.bayar(id) }, "Pembayaran berhasil")
    fun batalkan(id: Int) = action({ repo.batalkan(id) }, "Pesanan dibatalkan")

    fun updatePenumpang(id: Int, names: List<String>, onDone: () -> Unit) {
        val errors = names.mapIndexedNotNull { i, n -> if (n.isBlank()) "penumpang_$i" to "Nama penumpang wajib diisi" else null }.toMap()
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.updatePenumpang(id, names.map { it.trim() })
                .onSuccess { detail.value = DetailUi(loading = false, data = it); form.value = FormUi(); toast("Data penumpang diperbarui"); onDone() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    /** REQ-FILE-1: ekspor tiket pesanan berstatus Dibayar ke file lokal. */
    fun exportTicket(p: Pesanan) {
        Graph.files.export(p)
            .onSuccess { toast("Tiket tersimpan: $it") }
            .onFailure { toast(it.text()) }
    }

    fun resetForm() { form.value = FormUi() }
}
