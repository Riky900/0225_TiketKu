package com.tiketku.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.tiketku.app.Graph
import com.tiketku.app.data.model.Rute
import com.tiketku.app.data.model.RuteReq
import com.tiketku.app.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Kelola Rute (CRUDS, Admin). */
class RuteViewModel : BaseViewModel() {
    private val repo = Graph.rute
    val list = MutableStateFlow(ListUi<Rute>())
    val detail = MutableStateFlow(DetailUi<Rute>())
    val form = MutableStateFlow(FormUi())
    private var q = ""
    private var jenis = "Semua"

    fun load(q: String = this.q, jenis: String = this.jenis) {
        this.q = q; this.jenis = jenis
        viewModelScope.launch {
            list.value = list.value.copy(loading = true, error = null)
            repo.list(q, jenis)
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

    fun resetForm() { form.value = FormUi() }

    fun save(id: Int?, jenis: String, operator: String, asal: String, tujuan: String, durasi: String, onDone: () -> Unit) {
        val errors = Validators.collect(
            "operator" to Validators.required(operator, "Operator"), "asal" to Validators.required(asal, "Asal"),
            "tujuan" to (Validators.required(tujuan, "Tujuan")
                ?: if (asal.trim().equals(tujuan.trim(), true)) "Asal dan tujuan tidak boleh sama" else null),
            "durasi_menit" to Validators.positiveInt(durasi, "Durasi"),
        )
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        val req = RuteReq(jenis, operator.trim(), asal.trim(), tujuan.trim(), durasi.trim().toInt())
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            (if (id == null) repo.add(req) else repo.update(id, req))
                .onSuccess { form.value = FormUi(); toast("Rute disimpan"); onDone(); load() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).onSuccess { toast("Rute dihapus"); load() }.onFailure { toast(it.text()) }
        }
    }
}
