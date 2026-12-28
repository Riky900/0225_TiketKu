package com.tiketku.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiketku.app.data.model.User
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuInset
import com.tiketku.app.util.DateUtils
import com.tiketku.app.util.rupiah
import com.tiketku.app.viewmodel.JadwalViewModel
import com.tiketku.app.viewmodel.PesananViewModel

/** Beranda: form pencarian jadwal (asal, tujuan, tanggal, jenis, rentang harga). */
@Composable
fun HomeScreen(user: User, onSearch: (String, String, String, String, String, String) -> Unit, onProfile: () -> Unit) {
    val c = LocalNeu.current
    var jenis by rememberSaveable { mutableStateOf("Semua") }
    var asal by rememberSaveable { mutableStateOf("") }
    var tujuan by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf("") }
    var min by rememberSaveable { mutableStateOf("") }
    var max by rememberSaveable { mutableStateOf("") }
    var errTujuan by remember { mutableStateOf<String?>(null) }
    var errMax by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Selamat datang,", color = c.muted, fontSize = 12.5.sp)
                Text(user.nama.substringBefore(" "), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            NeuIconButton(Icons.Rounded.Person, onProfile, "Profil")
        }
        NeuCard(Modifier.fillMaxWidth()) {
            Text("Mau ke mana hari ini?", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            NeuChips(listOf("Semua", "Bus", "Kereta"), jenis, { jenis = it })
            PopularCityChips(onCitySelect = { if (asal.isEmpty()) asal = it else tujuan = it })
            Spacer(Modifier.height(4.dp))
            NeuField(asal, { asal = it }, "Asal", Modifier.fillMaxWidth(), placeholder = "mis. Yogyakarta")
            NeuField(tujuan, { tujuan = it; errTujuan = null }, "Tujuan", Modifier.fillMaxWidth(), errTujuan, placeholder = "mis. Jakarta")
            DateField(tanggal, { tanggal = it }, "Tanggal berangkat", Modifier.fillMaxWidth(), clearable = true)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeuField(min, { min = it.filter(Char::isDigit) }, "Harga min (Rp)", Modifier.weight(1f), keyboard = KeyboardType.Number)
                NeuField(max, { max = it.filter(Char::isDigit); errMax = null }, "Harga maks (Rp)", Modifier.weight(1f), errMax, KeyboardType.Number)
            }
            NeuButton("Cari jadwal", {
                errTujuan = if (asal.isNotBlank() && asal.trim().equals(tujuan.trim(), true)) "Asal dan tujuan tidak boleh sama" else null
                errMax = if ((min.toIntOrNull() ?: 0) > (max.toIntOrNull() ?: Int.MAX_VALUE)) "Harga maks lebih kecil dari min" else null
                if (errTujuan == null && errMax == null) onSearch(asal.trim(), tujuan.trim(), tanggal, jenis, min, max)
            }, Modifier.fillMaxWidth(), primary = true)
        }
        Spacer(Modifier.height(16.dp))
        Text("Kosongkan kolom untuk melihat semua jadwal yang tersedia.", color = c.muted, fontSize = 12.sp)
    }
}

@Composable
fun ResultsScreen(
    asal: String, tujuan: String, tanggal: String, jenis: String, min: String, max: String,
    onBack: () -> Unit, onDetail: (Int) -> Unit,
) {
    val vm: JadwalViewModel = viewModel()
    val ui by vm.list.collectAsState()
    val c = LocalNeu.current
    var sortOption by rememberSaveable { mutableStateOf("Default") }
    val reload = { vm.search(asal, tujuan, tanggal, jenis.ifEmpty { "Semua" }, min, max) }
    LaunchedEffect(Unit) { reload() }

    ListPage(header = {
        ScreenHeader(if (asal.isBlank() && tujuan.isBlank()) "Hasil pencarian" else "${asal.ifBlank { "…" }} → ${tujuan.ifBlank { "…" }}", onBack)
        Text(listOf(tanggal.ifBlank { "Semua tanggal" }, jenis.ifBlank { "Semua" }).joinToString(" · "), color = c.muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        NeuChips(listOf("Default", "Termurah", "Termahal", "Tercepat"), sortOption, { sortOption = it; vm.sortList(it) })
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { reload() }, "Jadwal tidak ditemukan", "Coba ubah tanggal atau jenis transportasi.")
        items(ui.items, key = { it.id }) { JadwalCard(it) { onDetail(it.id) } }
    }
}

@Composable
fun DetailJadwalScreen(id: Int, onBack: () -> Unit, onBook: (Int) -> Unit) {
    val vm: JadwalViewModel = viewModel()
    val ui by vm.detail.collectAsState()
    val c = LocalNeu.current
    LaunchedEffect(id) { vm.loadOne(id) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader("Detail jadwal", onBack)
        StateView(ui.loading, ui.error, ui.data == null, { vm.loadOne(id) }) {
            ui.data?.let { j ->
                JadwalCard(j)
                Spacer(Modifier.height(18.dp))
                NeuCard(Modifier.fillMaxWidth()) {
                    InfoRow("Operator", j.operator)
                    InfoRow("Kelas", j.kelas)
                    InfoRow("Tanggal", DateUtils.formatFullIndo(j.tanggal))
                    InfoRow("Harga / orang", rupiah(j.harga))
                    InfoRow("Sisa kursi", if (j.habis) "Habis" else "${j.sisaKursi} dari ${j.kapasitas}")
                }
                Spacer(Modifier.height(20.dp))
                NeuButton(if (j.habis) "Kursi habis" else "Pesan sekarang", { onBook(j.id) }, Modifier.fillMaxWidth(), primary = true, enabled = !j.habis)
                if (j.habis) Text("Jadwal ini tidak dapat dipesan.", color = c.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    val c = LocalNeu.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = c.muted, fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

/** Form pemesanan: jumlah & nama penumpang, total harga otomatis. */
@Composable
fun BookingScreen(id: Int, defaultName: String, onBack: () -> Unit, onOrdered: (Int) -> Unit) {
    val jvm: JadwalViewModel = viewModel()
    val pvm: PesananViewModel = viewModel()
    val detail by jvm.detail.collectAsState()
    val form by pvm.form.collectAsState()
    val c = LocalNeu.current
    val names = remember { mutableStateListOf(defaultName) }
    LaunchedEffect(id) { jvm.loadOne(id); pvm.resetForm() }
    CollectMessages(pvm.message)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader("Form pemesanan", onBack)
        StateView(detail.loading, detail.error, detail.data == null, { jvm.loadOne(id) }) {
            detail.data?.let { j ->
                val maxPax = minOf(j.sisaKursi, 10)
                JadwalCard(j)
                Spacer(Modifier.height(18.dp))
                NeuCard(Modifier.fillMaxWidth()) {
                    Text("Data penumpang", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Jumlah penumpang", Modifier.weight(1f))
                        NeuIconButton(Icons.Rounded.Remove, { if (names.size > 1) names.removeAt(names.lastIndex) }, "Kurangi", size = 36)
                        Text("${names.size}", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.ExtraBold)
                        NeuIconButton(Icons.Rounded.Add, { if (names.size < maxPax) names.add("") }, "Tambah", size = 36)
                    }
                    names.forEachIndexed { i, n ->
                        NeuField(n, { names[i] = it }, "Penumpang ${i + 1}", Modifier.fillMaxWidth(), form.fieldErrors["penumpang_$i"], placeholder = "Nama lengkap")
                    }
                    Row(Modifier.fillMaxWidth().neuInset(16.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Total harga", color = c.muted, modifier = Modifier.weight(1f))
                        Text(rupiah(j.harga * names.size), color = c.accent, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    form.error?.let { Text(it, color = c.error, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp)) }
                    Spacer(Modifier.height(16.dp))
                    NeuButton("Pesan tiket", { pvm.create(j.id, names.toList(), onOrdered) }, Modifier.fillMaxWidth(), primary = true, loading = form.loading, enabled = !j.habis)
                }
            }
        }
    }
}