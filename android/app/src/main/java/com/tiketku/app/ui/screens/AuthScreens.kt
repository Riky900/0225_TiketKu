package com.tiketku.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiketku.app.data.model.User
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(user: User?, onDone: (User?) -> Unit) {
    val c = LocalNeu.current
    LaunchedEffect(Unit) { delay(1000); onDone(user) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Brand()
        Spacer(Modifier.height(22.dp))
        Text("TiketKu", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Tiket bus & kereta dalam satu aplikasi", color = c.muted, fontSize = 13.sp)
    }
}

@Composable
fun LoginScreen(auth: AuthViewModel, onLoggedIn: (User) -> Unit, onRegister: () -> Unit) {
    val c = LocalNeu.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val form by auth.form.collectAsState()
    val user by auth.user.collectAsState()
    LaunchedEffect(Unit) { auth.clearForm() }
    LaunchedEffect(user) { user?.let(onLoggedIn) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(16.dp))
        Brand()
        Spacer(Modifier.height(20.dp))
        Text("TiketKu", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Pesan tiket bus dan kereta dalam satu aplikasi", color = c.muted, fontSize = 12.5.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        NeuField(email, { email = it }, "Email", Modifier.fillMaxWidth(), form.fieldErrors["email"], KeyboardType.Email, placeholder = "nama@mail.com")
        NeuField(password, { password = it }, "Password", Modifier.fillMaxWidth(), form.fieldErrors["password"], password = true, placeholder = "Minimal 8 karakter")
        form.error?.let { Text(it, color = c.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp)) }
        NeuButton("Masuk", { auth.login(email, password) }, Modifier.fillMaxWidth(), primary = true, loading = form.loading)
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Belum punya akun?", color = c.muted, fontSize = 13.sp)
            TextButton(onRegister) { Text("Daftar", fontWeight = FontWeight.Bold, color = c.accent) }
        }
    }
}

@Composable
fun RegisterScreen(auth: AuthViewModel, onBack: () -> Unit, onRegistered: () -> Unit) {
    val c = LocalNeu.current
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var hp by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val form by auth.form.collectAsState()
    LaunchedEffect(Unit) { auth.clearForm() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 18.dp)) {
        ScreenHeader("Buat akun", onBack)
        NeuField(nama, { nama = it }, "Nama lengkap", Modifier.fillMaxWidth(), form.fieldErrors["nama"], placeholder = "Nama sesuai KTP")
        NeuField(email, { email = it }, "Email", Modifier.fillMaxWidth(), form.fieldErrors["email"], KeyboardType.Email, placeholder = "nama@mail.com")
        NeuField(hp, { hp = it }, "Nomor HP", Modifier.fillMaxWidth(), form.fieldErrors["no_hp"], KeyboardType.Phone, placeholder = "08xx-xxxx-xxxx")
        NeuField(password, { password = it }, "Password", Modifier.fillMaxWidth(), form.fieldErrors["password"], password = true, placeholder = "Minimal 8 karakter")
        form.error?.let { Text(it, color = c.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp)) }
        NeuButton("Daftar", { auth.register(nama, email, hp, password, onRegistered) }, Modifier.fillMaxWidth(), primary = true, loading = form.loading)
    }
}
