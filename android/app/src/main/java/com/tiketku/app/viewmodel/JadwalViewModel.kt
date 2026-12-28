package com.tiketku.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.tiketku.app.Graph
import com.tiketku.app.data.model.Jadwal
import com.tiketku.app.data.model.JadwalReq
import com.tiketku.app.data.model.Rute
import com.tiketku.app.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Pencarian jadwal (User) dan Kelola Jadwal (Admin). */
class JadwalViewModel : BaseViewModel() {
    private val repo = Graph.jadwal
    val list = MutableStateFlow(ListUi<Jadwal>())
    val detail = MutableStateFlow(DetailUi<Jadwal>())
    val ruteOptions = MutableStateFlow<List<Rute>>(emptyList())
    val form = MutableStateFlow(FormUi())

    /** Pencarian user: asal, tujuan, tanggal, jenis, rentang harga (REQ-JDW-5). */
    fun search(asal: String, tujuan: String, tanggal: String, jenis: String, minHarga: String, maxHarga: String) {
        viewModelScope.launch {
            list.value = ListUi(loading = true)
            repo.search(asal = asal, tujuan = tujuan, tanggal = tanggal, jenis = jenis, minHarga = minHarga.toIntOrNull(), maxHarga = maxHarga.toIntOrNull())
                .onSuccess { list.value = ListUi(loading = false, items = it) }
                .onFailure { list.value = ListUi(loading = false, error = it.text()) }
        }
    }

    /** Sortir hasil pencarian berdasarkan opsi: Termurah, Termahal, Tercepat, atau Default. */
    fun sortList(sortOption: String) {
        val items = list.value.items
        if (items.isNotEmpty()) {
            val sorted = when (sortOption) {
                "Termurah" -> items.sortedBy { it.harga }
                "Termahal" -> items.sortedByDescending { it.harga }
                "Tercepat" -> items.sortedBy { it.durasiMenit }
                else -> items
            }
            list.value = list.value.copy(items = sorted)
        }
    }

    /** Pencarian admin dengan filter lengkap. */
    fun loadAdmin(
        q: String = "",
        tanggal: String = "",
        jenis: String = "Semua",
        minHarga: String = "",
        maxHarga: String = "",
    ) {
        viewModelScope.launch {
            list.value = list.value.copy(loading = true, error = null)
            repo.search(
                q = q,
                tanggal = tanggal,
                jenis = jenis,
                minHarga = minHarga.toIntOrNull(),
                maxHarga = maxHarga.toIntOrNull(),
            )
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

    fun loadRute() {
        viewModelScope.launch { Graph.rute.list("", "Semua").onSuccess { ruteOptions.value = it } }
    }

    fun resetForm() { form.value = FormUi() }

    fun save(
        id: Int?, ruteId: Int?, tanggal: String, jamBerangkat: String, jamTiba: String,
        kelas: String, harga: String, kapasitas: String, onDone: () -> Unit,
    ) {
        val errors = Validators.collect(
            "rute_id" to if (ruteId == null) "Rute wajib dipilih" else null,
            "tanggal" to Validators.required(tanggal, "Tanggal"),
            "jam_berangkat" to Validators.time(jamBerangkat),
            "jam_tiba" to (Validators.time(jamTiba) ?: if (jamTiba.trim() <= jamBerangkat.trim()) "Jam tiba harus setelah jam berangkat" else null),
            "kelas" to Validators.required(kelas, "Kelas"),
            "harga" to Validators.positiveInt(harga, "Harga"),
            "kapasitas" to Validators.positiveInt(kapasitas, "Kapasitas"),
        )
        if (errors.isNotEmpty() || ruteId == null) { form.value = FormUi(fieldErrors = errors); return }
        val req = JadwalReq(ruteId, tanggal.trim(), jamBerangkat.trim(), jamTiba.trim(), kelas.trim(), harga.trim().toInt(), kapasitas.trim().toInt())
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            (if (id == null) repo.add(req) else repo.update(id, req))
                .onSuccess { form.value = FormUi(); toast("Jadwal disimpan"); onDone(); loadAdmin() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).onSuccess { toast("Jadwal dihapus"); loadAdmin() }.onFailure { toast(it.text()) }
        }
    }
}
