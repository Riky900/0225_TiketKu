package com.tiketku.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(auth: AuthViewModel, onBack: (() -> Unit)?, onLoggedOut: () -> Unit) {
    val c = LocalNeu.current
    val user by auth.user.collectAsState()
    val form by auth.form.collectAsState()
    val u = user ?: return
    var nama by remember(u) { mutableStateOf(u.nama) }
    var email by remember(u) { mutableStateOf(u.email) }
    var hp by remember(u) { mutableStateOf(u.noHp) }
    var confirmLogout by remember { mutableStateOf(false) }
    var showChangePw by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { auth.clearForm() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader("Profil", onBack)
        NeuCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                IconBox(Icons.Rounded.Person, 72)
                Spacer(Modifier.height(12.dp))
                Text(u.nama, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text(if (u.isAdmin) "Admin" else "Penumpang", color = c.muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        NeuField(nama, { nama = it }, "Nama", Modifier.fillMaxWidth(), form.fieldErrors["nama"])
        NeuField(email, { email = it }, "Email", Modifier.fillMaxWidth(), form.fieldErrors["email"], KeyboardType.Email)
        NeuField(hp, { hp = it }, "Nomor HP", Modifier.fillMaxWidth(), form.fieldErrors["no_hp"], KeyboardType.Phone)
        form.error?.let { Text(it, color = c.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp)) }
        NeuButton("Simpan perubahan", { auth.updateProfile(nama, email, hp) }, Modifier.fillMaxWidth(), primary = true, loading = form.loading)
        Spacer(Modifier.height(12.dp))
        NeuButton("Ubah password", { auth.clearForm(); showChangePw = true }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        NeuButton("Keluar", { confirmLogout = true }, Modifier.fillMaxWidth(), danger = true)
    }
    if (showChangePw) {
        var oldPw by remember { mutableStateOf("") }
        var newPw by remember { mutableStateOf("") }
        FormDialog("Ubah password", form.loading, form.error, { showChangePw = false },
            { auth.changePassword(oldPw, newPw) { showChangePw = false } }) {
            NeuField(oldPw, { oldPw = it }, "Password saat ini", Modifier.fillMaxWidth(), form.fieldErrors["old_password"], password = true)
            NeuField(newPw, { newPw = it }, "Password baru", Modifier.fillMaxWidth(), form.fieldErrors["new_password"], password = true, placeholder = "Minimal 8 karakter")
        }
    }
    if (confirmLogout) ConfirmDialog("Keluar dari akun?", "Anda perlu masuk kembali untuk memesan tiket.", "Keluar", { auth.logout(onLoggedOut) }, { confirmLogout = false })
}
