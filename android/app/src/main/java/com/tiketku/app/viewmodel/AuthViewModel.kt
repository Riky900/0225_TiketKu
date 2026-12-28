package com.tiketku.app.viewmodel

import androidx.lifecycle.viewModelScope
import com.tiketku.app.Graph
import com.tiketku.app.data.model.ProfileReq
import com.tiketku.app.data.model.RegisterReq
import com.tiketku.app.data.model.User
import com.tiketku.app.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : BaseViewModel() {
    private val repo = Graph.auth

    /** Sesi aktif; dipulihkan dari penyimpanan aman saat aplikasi dibuka. */
    val user = MutableStateFlow(Graph.tokens.user.takeIf { Graph.tokens.refresh != null })
    val form = MutableStateFlow(FormUi())

    fun clearForm() { form.value = FormUi() }

    fun login(email: String, password: String) {
        val errors = Validators.collect("email" to Validators.email(email), "password" to Validators.required(password, "Password"))
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.login(email.trim().lowercase(), password)
                .onSuccess { user.value = it.user; form.value = FormUi() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun register(nama: String, email: String, noHp: String, password: String, onSuccess: () -> Unit) {
        val errors = Validators.collect(
            "nama" to Validators.required(nama, "Nama"), "email" to Validators.email(email),
            "no_hp" to Validators.phone(noHp), "password" to Validators.password(password),
        )
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.register(RegisterReq(nama.trim(), email.trim().lowercase(), noHp.trim(), password))
                .onSuccess { form.value = FormUi(); toast("Akun berhasil dibuat. Silakan masuk."); onSuccess() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun updateProfile(nama: String, email: String, noHp: String) {
        val errors = Validators.collect("nama" to Validators.required(nama, "Nama"), "email" to Validators.email(email), "no_hp" to Validators.phone(noHp))
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.updateProfile(ProfileReq(nama.trim(), email.trim().lowercase(), noHp.trim()))
                .onSuccess { user.value = it; form.value = FormUi(); toast("Profil disimpan") }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun changePassword(oldPw: String, newPw: String, onDone: () -> Unit) {
        val errors = Validators.collect(
            "old_password" to Validators.required(oldPw, "Password lama"),
            "new_password" to Validators.password(newPw),
        )
        if (errors.isNotEmpty()) { form.value = FormUi(fieldErrors = errors); return }
        viewModelScope.launch {
            form.value = FormUi(loading = true)
            repo.changePassword(oldPw, newPw)
                .onSuccess { form.value = FormUi(); toast("Password berhasil diubah"); onDone() }
                .onFailure { form.value = FormUi(error = it.text(), fieldErrors = it.fieldErrors()) }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch { repo.logout(); user.value = null; clearForm(); onDone() }
    }

    /** Sesi dicabut server (Refresh Token tidak valid). */
    fun onSessionExpired() { user.value = null; clearForm(); toast("Sesi berakhir, silakan masuk kembali") }
}
