package com.tiketku.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tiketku.app.data.model.Jadwal
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuInset
import com.tiketku.app.ui.theme.neuRaised
import com.tiketku.app.util.DateUtils
import com.tiketku.app.util.durasiText
import com.tiketku.app.util.rupiah
import kotlinx.coroutines.flow.Flow

/** Pemberi pesan (Snackbar) yang bisa dipakai semua layar. */
val LocalToast = staticCompositionLocalOf<(String) -> Unit> { {} }

@Composable
fun CollectMessages(flow: Flow<String>) {
    val toast = LocalToast.current
    LaunchedEffect(flow) { flow.collect { toast(it) } }
}

fun vehicleIcon(jenis: String): ImageVector = if (jenis == "Bus") Icons.Rounded.DirectionsBus else Icons.Rounded.Train

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (onBack != null) NeuIconButton(Icons.AutoMirrored.Rounded.ArrowBack, onBack, "Kembali")
        Text(title, fontSize = if (onBack != null) 18.sp else 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), maxLines = 1)
        actions()
    }
}

/** Logo aplikasi: kotak biru + lingkaran terang berisi ikon tiket (jelas terpisah dari latar). */
@Composable
fun Brand(size: Int = 116) {
    val c = LocalNeu.current
    Box(
        Modifier.size(size.dp).neuRaised((size / 3).dp, 8.dp).clip(RoundedCornerShape((size / 3).dp))
            .background(Brush.linearGradient(listOf(c.accent2, c.accent))),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size((size * 0.76f).dp).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.ConfirmationNumber, null, tint = Color(0xFF4F46E5), modifier = Modifier.size((size * 0.46f).dp))
        }
    }
}

/**
 * Garis rute: titik keberangkatan -> garis (solid = sudah dilalui, putus-putus = sisa)
 * dengan logo kendaraan di tengah -> penanda tujuan, plus jam dan kota di bawahnya.
 */
@Composable
fun RouteTrack(jenis: String, asal: String, tujuan: String, berangkat: String, tiba: String) {
    val c = LocalNeu.current
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val cy = size.height / 2
                val pad = 10.dp.toPx()
                val rad = 7.dp.toPx()
                val from = Offset(pad + rad, cy)
                val to = Offset(size.width - pad - rad, cy)
                drawLine(c.dark, from, to, strokeWidth = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)))
                drawLine(c.accent, from, Offset(size.width / 2, cy), strokeWidth = 3.dp.toPx())
                drawCircle(c.bg, rad, Offset(pad, cy))
                drawCircle(c.accent, rad, Offset(pad, cy), style = Stroke(3.dp.toPx()))
                drawCircle(c.accent, rad, Offset(size.width - pad, cy))
            }
            Box(Modifier.size(width = 52.dp, height = 38.dp).neuRaised(12.dp, 3.dp), contentAlignment = Alignment.Center) {
                Icon(vehicleIcon(jenis), jenis, tint = c.accent, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(berangkat, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("$asal\nBerangkat", fontSize = 11.5.sp, color = c.muted)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(tiba, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("$tujuan\nTiba", fontSize = 11.5.sp, color = c.muted, textAlign = TextAlign.End)
            }
        }
    }
}

/** Kartu jadwal dengan logo kendaraan + garis rute (dipakai pada hasil pencarian & detail). */
@Composable
fun JadwalCard(j: Jadwal, onClick: (() -> Unit)? = null) {
    val c = LocalNeu.current
    NeuCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(vehicleIcon(j.jenis))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(j.operator, fontWeight = FontWeight.Bold)
                Text("${j.kelas} · ${DateUtils.formatShortIndo(j.tanggal)}", fontSize = 12.sp, color = c.muted)
            }
            Text(
                if (j.habis) "Habis" else "${j.sisaKursi} kursi",
                color = if (j.habis) c.error else if (j.sisaKursi < 10) c.warn else c.ok,
                fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.neuInset(10.dp, 2.dp).padding(horizontal = 11.dp, vertical = 5.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        RouteTrack(j.jenis, j.asal, j.tujuan, j.jamBerangkat, j.jamTiba)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(durasiText(j.durasiMenit), fontSize = 12.sp, color = c.muted)
            Text(rupiah(j.harga), color = c.accent, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun IconBox(icon: ImageVector, size: Int = 42, tint: Color = LocalNeu.current.accent) {
    Box(Modifier.size(size.dp).neuRaised(14.dp, 3.dp).clip(RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.5f).dp))
    }
}

/** Status loading / error / kosong yang konsisten di semua layar (REQ-NAV-3). */
@Composable
fun StateView(
    loading: Boolean, error: String?, empty: Boolean, onRetry: () -> Unit,
    emptyTitle: String = "Belum ada data", emptySub: String = "Data akan muncul di sini.",
    content: @Composable () -> Unit,
) {
    val c = LocalNeu.current
    when {
        loading && empty -> Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { CircularProgressIndicator(color = c.accent) }
        error != null && empty -> Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            IconBox(Icons.Rounded.CloudOff, 56, c.error)
            Text(error, textAlign = TextAlign.Center, color = c.muted, fontSize = 13.sp)
            NeuButton("Coba lagi", onRetry)
        }
        empty -> Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            IconBox(Icons.Rounded.ConfirmationNumber, 56, c.muted)
            Spacer(Modifier.height(8.dp))
            Text(emptyTitle, fontWeight = FontWeight.Bold)
            Text(emptySub, color = c.muted, fontSize = 12.5.sp, textAlign = TextAlign.Center)
        }
        else -> content()
    }
}

/** Dialog konfirmasi untuk pembatalan/penghapusan (REQ keselamatan 5.2). */
@Composable
fun ConfirmDialog(title: String, text: String, confirmText: String = "Ya, lanjutkan", onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val c = LocalNeu.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bg,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(text, color = c.muted) },
        confirmButton = { TextButton(onClick = { onDismiss(); onConfirm() }) { Text(confirmText, color = c.error, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}

/** Dialog form umum (tambah/ubah data). */
@Composable
fun FormDialog(title: String, loading: Boolean, error: String?, onDismiss: () -> Unit, onSave: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalNeu.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.padding(20.dp).fillMaxWidth().heightIn(max = 640.dp).clip(RoundedCornerShape(28.dp)).background(c.bg)
                .verticalScroll(rememberScrollState()).padding(22.dp),
        ) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(bottom = 16.dp))
            content()
            if (error != null) Text(error, color = c.error, fontSize = 12.sp, modifier = Modifier.padding(bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NeuButton("Batal", onDismiss, Modifier.weight(1f))
                NeuButton("Simpan", onSave, Modifier.weight(1f), primary = true, loading = loading)
            }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun NeuBottomBar(items: List<NavItem>, current: String?, onSelect: (NavItem) -> Unit) {
    val c = LocalNeu.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).neuRaised(26.dp).padding(8.dp), horizontalArrangement = Arrangement.SpaceAround) {
        items.forEach { item ->
            val on = item.route == current
            Column(
                Modifier.clip(RoundedCornerShape(18.dp))
                    .then(if (on) Modifier.background(Brush.linearGradient(listOf(c.accent2, c.accent))) else Modifier)
                    .clickable { onSelect(item) }.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(item.icon, item.label, tint = if (on) Color.White else c.muted, modifier = Modifier.size(22.dp))
                Text(item.label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else c.muted)
            }
        }
    }
}

/**
 * Halaman daftar: judul, kolom cari, filter, dan kartu berada dalam satu LazyColumn
 * sehingga seluruh halaman ikut bergeser saat di-scroll.
 */
@Composable
fun ListPage(header: @Composable ColumnScope.() -> Unit, body: LazyListScope.() -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 28.dp, top = 18.dp, end = 28.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item { Column(content = header) }
        body()
    }
}

/** Menampilkan loading / error / kosong sebagai satu item di dalam ListPage. */
fun LazyListScope.stateItem(
    loading: Boolean, error: String?, empty: Boolean, onRetry: () -> Unit, emptyTitle: String, emptySub: String,
) {
    if (empty) item { StateView(loading, error, true, onRetry, emptyTitle, emptySub) {} }
}
