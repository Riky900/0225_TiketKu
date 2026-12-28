package com.tiketku.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiketku.app.data.model.Jadwal
import com.tiketku.app.data.model.Rute
import com.tiketku.app.data.model.User
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuInset
import com.tiketku.app.util.durasiText
import com.tiketku.app.util.rupiah
import com.tiketku.app.viewmodel.JadwalViewModel
import com.tiketku.app.viewmodel.RuteViewModel
import com.tiketku.app.viewmodel.UserViewModel
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ConfirmationNumber
import com.tiketku.app.util.ReportExporter
import kotlinx.coroutines.delay

@Composable
private fun RowActions(onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NeuIconButton(Icons.Rounded.Edit, onEdit, "Ubah", size = 36)
        NeuIconButton(Icons.Rounded.Delete, onDelete, "Hapus", tint = LocalNeu.current.error, size = 36)
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val c = LocalNeu.current
    NeuCard(modifier) {
        IconBox(icon, 38, color)
        Spacer(Modifier.height(12.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, color = c.muted, fontSize = 12.sp)
    }
}

/** Dashboard admin: ringkasan data. */
@Composable
fun AdminDashboardScreen(user: User, onProfile: () -> Unit) {
    val vm: UserViewModel = viewModel()
    val ui by vm.stats.collectAsState()
    val c = LocalNeu.current
    val context = LocalContext.current
    val toast = LocalToast.current
    LaunchedEffect(Unit) { vm.loadStats() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Panel admin", color = c.muted, fontSize = 12.5.sp)
                Text("Dashboard", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            NeuIconButton(Icons.Rounded.Person, onProfile, "Profil")
        }
        StateView(ui.loading, ui.error, ui.data == null, { vm.loadStats() }) {
            ui.data?.let { s ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard("Rute", "${s.rute}", c.accent, Modifier.weight(1f), Icons.Rounded.AltRoute)
                    StatCard("Jadwal", "${s.jadwal}", c.ok, Modifier.weight(1f), Icons.Rounded.CalendarMonth)
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard("Pengguna", "${s.users}", c.warn, Modifier.weight(1f), Icons.Rounded.Group)
                    StatCard("Pesanan", "${s.pesanan}", c.accent, Modifier.weight(1f), Icons.Rounded.ConfirmationNumber)
                }
                Spacer(Modifier.height(18.dp))
                NeuCard(Modifier.fillMaxWidth()) {
                    Text("Pendapatan (simulasi)", color = c.muted, fontSize = 12.sp)
                    Text(rupiah(s.pendapatan), color = c.accent, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(14.dp))
                NeuButton("Ekspor ringkasan laporan", {
                    ReportExporter.exportReport(context, s)
                        .onSuccess { toast("Laporan diekspor: $it") }
                        .onFailure { toast("Gagal mengekspor laporan") }
                }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Text("Halo, ${user.nama}. Gunakan menu di bawah untuk mengelola rute, jadwal, pengguna, dan pesanan.", color = c.muted, fontSize = 12.5.sp)
            }
        }
    }
}

// ------------------------------------------------------------------ Rute

@Composable
fun RuteAdminScreen(onDetail: (Int) -> Unit = {}) {
    val vm: RuteViewModel = viewModel()
    val ui by vm.list.collectAsState()
    val form by vm.form.collectAsState()
    val c = LocalNeu.current
    var q by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("Semua") }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Rute?>(null) }
    var deleting by remember { mutableStateOf<Rute?>(null) }
    LaunchedEffect(q, jenis) { delay(300); vm.load(q, jenis) }
    CollectMessages(vm.message)

    ListPage(header = {
        ScreenHeader("Kelola rute", actions = { NeuIconButton(Icons.Rounded.Add, { vm.resetForm(); editing = null; showForm = true }, "Tambah rute", tint = c.accent) })
        SearchBox(q, { q = it }, "Operator, asal, atau tujuan")
        NeuChips(listOf("Semua", "Bus", "Kereta"), jenis, { jenis = it })
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { vm.load() }, "Rute tidak ditemukan", "Ubah kata kunci atau tambah rute baru.")
        items(ui.items, key = { it.id }) { r ->
            NeuCard(Modifier.fillMaxWidth(), onClick = { onDetail(r.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(vehicleIcon(r.jenis))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(r.operator, fontWeight = FontWeight.Bold)
                        Text("${r.asal} → ${r.tujuan} · ${durasiText(r.durasiMenit)}", color = c.muted, fontSize = 12.sp)
                    }
                    RowActions({ vm.resetForm(); editing = r; showForm = true }, { deleting = r })
                }
            }
        }
    }
    if (showForm) {
        val r = editing
        var jn by remember(r) { mutableStateOf(r?.jenis ?: "Bus") }
        var op by remember(r) { mutableStateOf(r?.operator.orEmpty()) }
        var asal by remember(r) { mutableStateOf(r?.asal.orEmpty()) }
        var tujuan by remember(r) { mutableStateOf(r?.tujuan.orEmpty()) }
        var dur by remember(r) { mutableStateOf(r?.durasiMenit?.toString().orEmpty()) }
        FormDialog(if (r == null) "Tambah rute" else "Ubah rute", form.loading, form.error, { showForm = false }, { vm.save(r?.id, jn, op, asal, tujuan, dur) { showForm = false } }) {
            NeuDropdown("Jenis transportasi", listOf("Bus", "Kereta"), jn, { it }, { jn = it })
            NeuField(op, { op = it }, "Operator", Modifier.fillMaxWidth(), form.fieldErrors["operator"])
            NeuField(asal, { asal = it }, "Asal", Modifier.fillMaxWidth(), form.fieldErrors["asal"])
            NeuField(tujuan, { tujuan = it }, "Tujuan", Modifier.fillMaxWidth(), form.fieldErrors["tujuan"])
            NeuField(dur, { dur = it.filter(Char::isDigit) }, "Durasi (menit)", Modifier.fillMaxWidth(), form.fieldErrors["durasi_menit"], KeyboardType.Number)
        }
    }
    deleting?.let { r -> ConfirmDialog("Hapus rute?", "Rute ${r.asal} → ${r.tujuan} (${r.operator}) akan dihapus.", "Hapus", { vm.delete(r.id) }, { deleting = null }) }
}

/** Detail rute (REQ-RUTE-2). */
@Composable
fun RuteDetailScreen(id: Int, onBack: () -> Unit) {
    val vm: RuteViewModel = viewModel()
    val ui by vm.detail.collectAsState()
    val c = LocalNeu.current
    LaunchedEffect(id) { vm.loadOne(id) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader("Detail rute", onBack)
        StateView(ui.loading, ui.error, ui.data == null, { vm.loadOne(id) }) {
            ui.data?.let { r ->
                NeuCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBox(vehicleIcon(r.jenis))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.operator, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(r.jenis, fontSize = 12.sp, color = c.muted)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    RouteTrack(r.jenis, r.asal, r.tujuan, "-", "-")
                    Spacer(Modifier.height(14.dp))
                    InfoRow("Durasi perjalanan", durasiText(r.durasiMenit))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Jadwal

@Composable
fun JadwalAdminScreen() {
    val vm: JadwalViewModel = viewModel()
    val ui by vm.list.collectAsState()
    val form by vm.form.collectAsState()
    val ruteOptions by vm.ruteOptions.collectAsState()
    val c = LocalNeu.current
    var q by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("Semua") }
    var minHarga by rememberSaveable { mutableStateOf("") }
    var maxHarga by rememberSaveable { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Jadwal?>(null) }
    var deleting by remember { mutableStateOf<Jadwal?>(null) }
    LaunchedEffect(Unit) { vm.loadRute() }
    LaunchedEffect(q, tanggal, jenis, minHarga, maxHarga) { delay(300); vm.loadAdmin(q, tanggal, jenis, minHarga, maxHarga) }
    CollectMessages(vm.message)

    ListPage(header = {
        ScreenHeader("Kelola jadwal", actions = { NeuIconButton(Icons.Rounded.Add, { vm.resetForm(); editing = null; showForm = true }, "Tambah jadwal", tint = c.accent) })
        SearchBox(q, { q = it }, "Kota atau operator")
        NeuChips(listOf("Semua", "Bus", "Kereta"), jenis, { jenis = it })
        DateField(tanggal, { tanggal = it }, "Tanggal", Modifier.fillMaxWidth(), clearable = true)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NeuField(minHarga, { minHarga = it.filter(Char::isDigit) }, "Harga min (Rp)", Modifier.weight(1f), keyboard = KeyboardType.Number)
            NeuField(maxHarga, { maxHarga = it.filter(Char::isDigit) }, "Harga maks (Rp)", Modifier.weight(1f), keyboard = KeyboardType.Number)
        }
        Spacer(Modifier.height(14.dp))
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { vm.loadAdmin(q, tanggal, jenis, minHarga, maxHarga) }, "Belum ada jadwal", "Tambahkan jadwal baru untuk sebuah rute.")
        items(ui.items, key = { it.id }) { j ->
            NeuCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(vehicleIcon(j.jenis))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(j.operator, fontWeight = FontWeight.Bold)
                        Text("${j.asal} → ${j.tujuan}", color = c.muted, fontSize = 12.sp)
                    }
                    RowActions({ vm.resetForm(); editing = j; showForm = true }, { deleting = j })
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("${j.tanggal} · ${j.jamBerangkat}–${j.jamTiba} · ${j.kelas}", color = c.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (j.habis) "Habis" else "${j.sisaKursi}/${j.kapasitas}", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        color = if (j.habis) c.error else c.ok, modifier = Modifier.neuInset(10.dp, 2.dp).padding(horizontal = 11.dp, vertical = 5.dp),
                    )
                }
                Text(rupiah(j.harga), color = c.accent, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
    if (showForm) {
        val j = editing
        var rute by remember(j, ruteOptions) { mutableStateOf(ruteOptions.firstOrNull { it.id == j?.ruteId }) }
        var tgl by remember(j) { mutableStateOf(j?.tanggal.orEmpty()) }
        var jb by remember(j) { mutableStateOf(j?.jamBerangkat.orEmpty()) }
        var jt by remember(j) { mutableStateOf(j?.jamTiba.orEmpty()) }
        var kelas by remember(j) { mutableStateOf(j?.kelas.orEmpty()) }
        var harga by remember(j) { mutableStateOf(j?.harga?.toString().orEmpty()) }
        var kap by remember(j) { mutableStateOf(j?.kapasitas?.toString().orEmpty()) }
        FormDialog(if (j == null) "Tambah jadwal" else "Ubah jadwal", form.loading, form.error, { showForm = false },
            { vm.save(j?.id, rute?.id, tgl, jb, jt, kelas, harga, kap) { showForm = false } }) {
            NeuDropdown("Rute", ruteOptions, rute, { "${it.operator}: ${it.asal} → ${it.tujuan}" }, { rute = it }, form.fieldErrors["rute_id"])
            DateField(tgl, { tgl = it }, "Tanggal", Modifier.fillMaxWidth(), form.fieldErrors["tanggal"])
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeuField(jb, { jb = it }, "Berangkat", Modifier.weight(1f), form.fieldErrors["jam_berangkat"], placeholder = "08:00")
                NeuField(jt, { jt = it }, "Tiba", Modifier.weight(1f), form.fieldErrors["jam_tiba"], placeholder = "16:00")
            }
            NeuField(kelas, { kelas = it }, "Kelas", Modifier.fillMaxWidth(), form.fieldErrors["kelas"], placeholder = "Eksekutif")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeuField(harga, { harga = it.filter(Char::isDigit) }, "Harga (Rp)", Modifier.weight(1f), form.fieldErrors["harga"], KeyboardType.Number)
                NeuField(kap, { kap = it.filter(Char::isDigit) }, "Kapasitas", Modifier.weight(1f), form.fieldErrors["kapasitas"], KeyboardType.Number)
            }
        }
    }
    deleting?.let { j -> ConfirmDialog("Hapus jadwal?", "Jadwal ${j.asal} → ${j.tujuan} (${j.tanggal} ${j.jamBerangkat}) akan dihapus.", "Hapus", { vm.delete(j.id) }, { deleting = null }) }
}

// -------------------------------------------------------------- Pengguna

@Composable
fun UserAdminScreen(currentUserId: Int) {
    val vm: UserViewModel = viewModel()
    val ui by vm.list.collectAsState()
    val form by vm.form.collectAsState()
    val c = LocalNeu.current
    val toast = LocalToast.current
    var q by rememberSaveable { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<User?>(null) }
    var deleting by remember { mutableStateOf<User?>(null) }
    LaunchedEffect(q) { delay(300); vm.load(q) }
    CollectMessages(vm.message)

    ListPage(header = {
        ScreenHeader("Kelola pengguna", actions = { NeuIconButton(Icons.Rounded.Add, { vm.resetForm(); editing = null; showForm = true }, "Tambah pengguna", tint = c.accent) })
        SearchBox(q, { q = it }, "Nama atau email")
        Spacer(Modifier.height(14.dp))
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { vm.load() }, "Pengguna tidak ditemukan", "Ubah kata kunci pencarian.")
        items(ui.items, key = { it.id }) { u ->
            NeuCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Person)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.nama, fontWeight = FontWeight.Bold)
                        Text(u.email, color = c.muted, fontSize = 12.sp)
                    }
                    Text(u.role, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (u.isAdmin) c.accent else c.muted,
                        modifier = Modifier.neuInset(10.dp, 2.dp).padding(horizontal = 10.dp, vertical = 5.dp))
                    Spacer(Modifier.width(8.dp))
                    RowActions({ vm.resetForm(); editing = u; showForm = true }, {
                        if (u.id == currentUserId) toast("Admin tidak dapat menghapus akunnya sendiri") else deleting = u
                    })
                }
            }
        }
    }
    if (showForm) {
        val u = editing
        var nama by remember(u) { mutableStateOf(u?.nama.orEmpty()) }
        var email by remember(u) { mutableStateOf(u?.email.orEmpty()) }
        var hp by remember(u) { mutableStateOf(u?.noHp.orEmpty()) }
        var role by remember(u) { mutableStateOf(u?.role ?: "user") }
        var pw by remember(u) { mutableStateOf("") }
        FormDialog(if (u == null) "Tambah pengguna" else "Ubah pengguna", form.loading, form.error, { showForm = false },
            { vm.save(u?.id, nama, email, hp, role, pw) { showForm = false } }) {
            NeuField(nama, { nama = it }, "Nama", Modifier.fillMaxWidth(), form.fieldErrors["nama"])
            NeuField(email, { email = it }, "Email", Modifier.fillMaxWidth(), form.fieldErrors["email"], KeyboardType.Email)
            NeuField(hp, { hp = it }, "Nomor HP", Modifier.fillMaxWidth(), form.fieldErrors["no_hp"], KeyboardType.Phone)
            NeuDropdown("Peran", listOf("user", "admin"), role, { it }, { role = it }, form.fieldErrors["role"])
            NeuField(pw, { pw = it }, if (u == null) "Password" else "Password baru (kosongkan jika tidak diubah)", Modifier.fillMaxWidth(), form.fieldErrors["password"], password = true)
        }
    }
    deleting?.let { u -> ConfirmDialog("Hapus pengguna?", "Akun ${u.nama} (${u.email}) akan dihapus.", "Hapus", { vm.delete(u.id) }, { deleting = null }) }
}