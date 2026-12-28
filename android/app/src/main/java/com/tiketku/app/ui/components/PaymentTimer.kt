package com.tiketku.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuInset
import kotlinx.coroutines.delay
import java.util.Locale

/** Komponen hitung mundur (countdown 24 jam) batas waktu pembayaran tiket. */
@Composable
fun PaymentTimer(
    modifier: Modifier = Modifier,
    createdAtMillis: Long = System.currentTimeMillis(),
) {
    val c = LocalNeu.current
    val expiryMillis = createdAtMillis + 24 * 60 * 60 * 1000L
    var remainingMillis by remember { mutableStateOf(maxOf(0L, expiryMillis - System.currentTimeMillis())) }

    LaunchedEffect(key1 = expiryMillis) {
        while (remainingMillis > 0) {
            delay(1000L)
            remainingMillis = maxOf(0L, expiryMillis - System.currentTimeMillis())
        }
    }

    val hours = (remainingMillis / (1000 * 60 * 60)) % 24
    val minutes = (remainingMillis / (1000 * 60)) % 60
    val seconds = (remainingMillis / 1000) % 60
    val timeText = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .neuInset(12.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Timer, contentDescription = null, tint = c.warn, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text("Batas Waktu Pembayaran", fontSize = 12.sp, color = c.muted, modifier = Modifier.weight(1f))
        Text(timeText, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.warn)
    }
}
