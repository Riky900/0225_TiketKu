package com.tiketku.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiketku.app.data.local.TicketFile
import com.tiketku.app.data.model.Pesanan
import com.tiketku.app.ui.components.*
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.util.ClipboardUtils
import com.tiketku.app.util.rupiah
import com.tiketku.app.viewmodel.PesananViewModel
import com.tiketku.app.viewmodel.TicketFileViewModel
import kotlinx.coroutines.delay

@Composable
private fun DashedDivider() {
    val c = LocalNeu.current
    Canvas(Modifier.fillMaxWidth().height(2.dp).padding(vertical = 0.dp)) {
        drawLine(c.dark, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
    }
}

@Composable
private fun PesananCard(p: Pesanan, showUser: Boolean, onClick: () -> Unit) {
    val c = LocalNeu.current
    NeuCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(vehicleIcon(p.jenis))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(p.kodeBooking, fontWeight = FontWeight.Bold)
                Text(p.operator, fontSize = 12.sp, color = c.muted)
            }
            StatusBadge(p.status)
        }
        Spacer(Modifier.height(14.dp))
        RouteTrack(p.jenis, p.asal, p.tujuan, p.jamBerangkat, p.jamTiba)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(buildString {
                append(p.tanggal).append(" · ").append(p.jumlahPenumpang).append(" penumpang")
                if (showUser) append(" · ").append(p.userNama.orEmpty())
            }, fontSize = 12.sp, color = c.muted, modifier = Modifier.weight(1f))
            Text(rupiah(p.totalHarga), fontWeight = FontWeight.ExtraBold, color = c.accent)
        }
    }
}

/** Riwayat pesanan user / Semua pesanan admin, dengan pencarian, filter status & tanggal. */
@Composable
fun HistoryScreen(isAdmin: Boolean, onOpen: (Int) -> Unit) {
    val vm: PesananViewModel = viewModel()
    val ui by vm.list.collectAsState()
    var q by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("Semua") }
    var tanggal by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(q, status, tanggal) { delay(300); vm.load(q, status, tanggal) }

    ListPage(header = {
        ScreenHeader(if (isAdmin) "Semua pesanan" else "Riwayat")
        SearchBox(q, { q = it }, "Kode booking atau kota")
        Spacer(Modifier.height(10.dp))
        DateField(tanggal, { tanggal = it }, "Tanggal keberangkatan", Modifier.fillMaxWidth(), clearable = true)
        NeuChips(listOf("Semua", Pesanan.MENUNGGU, Pesanan.DIBAYAR, Pesanan.DIBATALKAN), status, { status = it })
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { vm.load(q, status, tanggal) }, "Belum ada pesanan", "Pesanan yang dibuat akan muncul di sini.")
        items(ui.items, key = { it.id }) { PesananCard(it, isAdmin) { onOpen(it.id) } }
    }
}

/** Detail pesanan berbentuk tiket: logo kendaraan, garis rute, bayar / ubah / batalkan / ekspor. */
@Composable
fun OrderScreen(id: Int, isAdmin: Boolean, onBack: () -> Unit) {
    val vm: PesananViewModel = viewModel()
    val ui by vm.detail.collectAsState()
    val form by vm.form.collectAsState()
    val busy by vm.busy.collectAsState()
    val c = LocalNeu.current
    val context = LocalContext.current
    val toast = LocalToast.current
    var confirmCancel by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    LaunchedEffect(id) { vm.loadOne(id) }
    CollectMessages(vm.message)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader("Detail pesanan", onBack)
        StateView(ui.loading, ui.error, ui.data == null, { vm.loadOne(id) }) {
            ui.data?.let { p ->
                NeuCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBox(vehicleIcon(p.jenis), 52)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(p.operator, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${p.jenis} · ${p.kelas}", color = c.muted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Kode booking", color = c.muted, fontSize = 11.5.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.kodeBooking, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                Spacer(Modifier.width(8.dp))
                                NeuIconButton(Icons.Rounded.ContentCopy, {
                                    ClipboardUtils.copyToClipboard(context, "Kode Booking", p.kodeBooking)
                                    toast("Kode booking disalin")
                                }, "Salin Kode", size = 32)
                            }
                        }
                        StatusBadge(p.status)
                    }
                    Spacer(Modifier.height(14.dp)); DashedDivider(); Spacer(Modifier.height(14.dp))
                    RouteTrack(p.jenis, p.asal, p.tujuan, p.jamBerangkat, p.jamTiba)
                    Text(p.tanggal, color = c.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                    Spacer(Modifier.height(14.dp)); DashedDivider(); Spacer(Modifier.height(14.dp))
                    Text("Penumpang", color = c.muted, fontSize = 11.5.sp)
                    p.dataPenumpang.forEach { Text(it, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp)) }
                    if (isAdmin) Text("Dipesan oleh ${p.userNama.orEmpty()}", color = c.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Total", color = c.muted, modifier = Modifier.weight(1f))
                        Text(rupiah(p.totalHarga), color = c.accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.height(22.dp))
                if (!isAdmin) when (p.status) {
                    Pesanan.MENUNGGU -> {
                        PaymentTimer(Modifier.padding(bottom = 16.dp))
                        NeuButton("Bayar (simulasi)", { vm.bayar(p.id) }, Modifier.fillMaxWidth(), primary = true, loading = busy)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NeuButton("Ubah penumpang", { vm.resetForm(); editing = true }, Modifier.weight(1f))
                            NeuButton("Batalkan", { confirmCancel = true }, Modifier.weight(1f), danger = true)
                        }
                    }
                    Pesanan.DIBAYAR -> NeuButton("Ekspor tiket", { vm.exportTicket(p) }, Modifier.fillMaxWidth(), primary = true)
                }
                if (confirmCancel) ConfirmDialog("Batalkan pesanan?", "Pesanan ${p.kodeBooking} akan dibatalkan dan kursi dikembalikan.", "Ya, batalkan", { vm.batalkan(p.id) }, { confirmCancel = false })
                if (editing) EditPenumpangDialog(p, form.loading, form.error, form.fieldErrors, { editing = false }) { vm.updatePenumpang(p.id, it) { editing = false } }
            }
        }
    }
}

@Composable
private fun EditPenumpangDialog(p: Pesanan, loading: Boolean, error: String?, errors: Map<String, String>, onDismiss: () -> Unit, onSave: (List<String>) -> Unit) {
    val names = remember { mutableStateListOf(*p.dataPenumpang.toTypedArray()) }
    FormDialog("Ubah data penumpang", loading, error, onDismiss, { onSave(names.toList()) }) {
        names.forEachIndexed { i, n -> NeuField(n, { names[i] = it }, "Penumpang ${i + 1}", Modifier.fillMaxWidth(), errors["penumpang_$i"]) }
    }
}

/** Tiket Tersimpan: daftar file lokal (cari, buka, ubah nama, hapus). */
@Composable
fun FilesScreen(onOpen: (String) -> Unit) {
    val vm: TicketFileViewModel = viewModel()
    val ui by vm.list.collectAsState()
    val c = LocalNeu.current
    var q by rememberSaveable { mutableStateOf("") }
    var renaming by remember { mutableStateOf<TicketFile?>(null) }
    var deleting by remember { mutableStateOf<TicketFile?>(null) }
    LaunchedEffect(q) { vm.load(q) }
    CollectMessages(vm.message)

    ListPage(header = {
        ScreenHeader("Tiket tersimpan")
        Text("Tersimpan di perangkat, bisa dibuka tanpa internet", color = c.muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
        SearchBox(q, { q = it }, "Nama file atau kode booking")
        Spacer(Modifier.height(14.dp))
    }) {
        stateItem(ui.loading, ui.error, ui.items.isEmpty(), { vm.load(q) }, "Belum ada tiket", "Ekspor tiket dari pesanan yang sudah dibayar.")
        items(ui.items, key = { it.name }) { f ->
            NeuCard(Modifier.fillMaxWidth(), onClick = { onOpen(f.name) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.ConfirmationNumber)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(f.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                        Text(f.kode, color = c.muted, fontSize = 12.sp)
                    }
                    NeuIconButton(Icons.Rounded.Edit, { renaming = f }, "Ubah nama", size = 36)
                    Spacer(Modifier.width(8.dp))
                    NeuIconButton(Icons.Rounded.Delete, { deleting = f }, "Hapus", tint = c.error, size = 36)
                }
            }
        }
    }
    renaming?.let { f ->
        var name by remember(f) { mutableStateOf(f.name.removeSuffix(".txt")) }
        FormDialog("Ubah nama file", false, null, { renaming = null }, { vm.rename(f.name, name) { renaming = null } }) {
            NeuField(name, { name = it }, "Nama file", Modifier.fillMaxWidth())
        }
    }
    deleting?.let { f -> ConfirmDialog("Hapus tiket?", "File ${f.name} akan dihapus dari perangkat.", "Hapus", { vm.delete(f.name) }, { deleting = null }) }
}

@Composable
fun FileViewScreen(name: String, onBack: () -> Unit) {
    val vm: TicketFileViewModel = viewModel()
    val ui by vm.content.collectAsState()
    LaunchedEffect(name) { vm.open(name) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader(name, onBack)
        StateView(ui.loading, ui.error, ui.data == null, { vm.open(name) }) {
            NeuCard(Modifier.fillMaxWidth()) {
                Text(ui.data.orEmpty(), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 12.5.sp, lineHeight = 22.sp)
            }
        }
    }
}