package com.tiketku.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.tiketku.app.Graph
import com.tiketku.app.data.model.Stats
import com.tiketku.app.data.model.User
import com.tiketku.app.data.model.UserReq
import com.tiketku.app.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Kelola Pengguna (CRUDS, Admin) + statistik dashboard. */
class UserViewModel : BaseViewModel() {
    private val repo = Graph.users
    val list = MutableStateFlow(ListUi<User>())
    val form = MutableStateFlow(FormUi())
    val stats = MutableStateFlow(DetailUi<Stats>())
    private var q = ""

    fun load(q: String = this.q) {
        this.q = q
        viewModelScope.launch {
            list.value = list.value.copy(loading = true, error = null)
            repo.list(q)
                .onSuccess { list.value = ListUi(loading = false, items = it) }
                .onFailure { list.value = ListUi(loading = false, error = it.text()) }
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            stats.value = DetailUi(loading = true)
            repo.stats()
                .onSuccess { stats.value = DetailUi(loading = false, data = it) }
                .onFailure { stats.value = DetailUi(loading = false, error = it.text()) }
        }
    }

    fun resetForm() { form.value = FormUi() }

    fun save(id: Int?, nama: String, email: String, noHp: String, role: String, password: String, onDone: () -> Unit) {
        val errors = Validators.collect(
            "nama" to Validators.required(nama, "Nama"), "email" to Validators.email(email), "no_hp" to Validators.phone(noHp),
            "password" to if (id == null || password.isNotEmpty()) Validators.password(password) else null,
        )
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        val req = UserReq(nama.trim(), email.trim().lowercase(), noHp.trim(), role, password.ifEmpty { null })
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            (if (id == null) repo.add(req) else repo.update(id, req))
                .onSuccess { form.value = FormUi(); toast("Pengguna disimpan"); onDone(); load() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.delete(id).onSuccess { toast("Pengguna dihapus"); load() }.onFailure { toast(it.text()) }
        }
    }
}
