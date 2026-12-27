package com.tiketku.app.viewmodel

import com.tiketku.app.Graph
import com.tiketku.app.data.local.TicketFile
import kotlinx.coroutines.flow.MutableStateFlow

/** Tiket Tersimpan: CRUDS pada file lokal (REQ-FILE-2..6). */
class TicketFileViewModel : BaseViewModel() {
    private val store = Graph.files
    val list = MutableStateFlow(ListUi<TicketFile>())
    val content = MutableStateFlow(DetailUi<String>())
    private var q = ""

    fun load(q: String = this.q) {
        this.q = q
        store.list(q)
            .onSuccess { list.value = ListUi(loading = false, items = it) }
            .onFailure { list.value = ListUi(loading = false, error = it.text()) }
    }

    fun open(name: String) {
        store.read(name)
            .onSuccess { content.value = DetailUi(loading = false, data = it) }
            .onFailure { content.value = DetailUi(loading = false, error = it.text()) }
    }

    fun rename(old: String, newName: String, onDone: () -> Unit) {
        store.rename(old, newName)
            .onSuccess { toast("Nama file diubah"); onDone(); load() }
            .onFailure { toast(it.text()) }
    }

    fun delete(name: String) {
        store.delete(name).onSuccess { toast("File tiket dihapus"); load() }.onFailure { toast(it.text()) }
    }
}
