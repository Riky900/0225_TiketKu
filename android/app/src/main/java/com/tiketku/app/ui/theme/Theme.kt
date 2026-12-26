package com.tiketku.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Palet glassmorphism: latar gradien berwarna dengan "bola cahaya", dan permukaan kaca
 * semi-transparan dengan garis tepi putih tipis.
 *
 * Nama kelas/properti lama dipertahankan agar seluruh komponen tetap bisa dipakai:
 *  - bg    : permukaan hampir buram (dialog, sheet)
 *  - light : kilau kaca bagian atas
 *  - dark  : garis putus-putus / pemisah
 */
@Immutable
data class NeuColors(
    val bg: Color, val light: Color, val dark: Color,
    val text: Color, val muted: Color,
    val accent: Color, val accent2: Color, val field: Color,
    val ok: Color, val warn: Color, val error: Color,
    val glass: Color, val glassBorder: Color, val shadow: Color,
    val bgFrom: Color, val bgMid: Color, val bgTo: Color,
    val blob1: Color, val blob2: Color, val blob3: Color,
)

val LightNeu = NeuColors(
    bg = Color(0xF2EEF1FF), light = Color(0x99FFFFFF), dark = Color(0x806B76B8),
    text = Color(0xFF1E2347), muted = Color(0xFF5A6390),
    accent = Color(0xFF4F46E5), accent2 = Color(0xFF8B7CFF), field = Color(0xA6FFFFFF),
    ok = Color(0xFF0B8F63), warn = Color(0xFFC76A05), error = Color(0xFFD62839),
    glass = Color(0x75FFFFFF), glassBorder = Color(0xBFFFFFFF), shadow = Color(0x55464FA0),
    bgFrom = Color(0xFFC4D0FF), bgMid = Color(0xFFF8C8E8), bgTo = Color(0xFFA2ECF5),
    blob1 = Color(0x998B5CF6), blob2 = Color(0x8022D3EE), blob3 = Color(0x80F472B6),
)

val DarkNeu = NeuColors(
    bg = Color(0xF0262B52), light = Color(0x33FFFFFF), dark = Color(0x80A6AEDB),
    text = Color(0xFFEEF0FF), muted = Color(0xFFA6AEDB),
    accent = Color(0xFF9AA8FF), accent2 = Color(0xFFB9ACFF), field = Color(0x4D000000),
    ok = Color(0xFF4ADE9F), warn = Color(0xFFFBBF5A), error = Color(0xFFFF8A94),
    glass = Color(0x1AFFFFFF), glassBorder = Color(0x38FFFFFF), shadow = Color(0x80000000),
    bgFrom = Color(0xFF0E1133), bgMid = Color(0xFF23175C), bgTo = Color(0xFF082C4C),
    blob1 = Color(0x996D3DF0), blob2 = Color(0x800891B2), blob3 = Color(0x66C026D3),
)

val LocalNeu = staticCompositionLocalOf { LightNeu }

@Composable
fun TiketKuTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = if (dark) DarkNeu else LightNeu
    val scheme = if (dark) {
        darkColorScheme(primary = c.accent, background = c.bg, surface = c.bg, onSurface = c.text, onBackground = c.text, error = c.error)
    } else {
        lightColorScheme(primary = c.accent, background = c.bg, surface = c.bg, onSurface = c.text, onBackground = c.text, error = c.error)
    }
    CompositionLocalProvider(LocalNeu provides c) {
        MaterialTheme(colorScheme = scheme) {
            // Latar: gradien diagonal + tiga bola cahaya (radial gradient, tanpa blur sehingga ringan di semua versi Android)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(c.bgFrom, c.bgMid, c.bgTo)))
                    .drawBehind {
                        fun blob(color: Color, cx: Float, cy: Float, r: Float) {
                            val center = Offset(cx, cy)
                            drawCircle(Brush.radialGradient(listOf(color, Color.Transparent), center = center, radius = r), radius = r, center = center)
                        }
                        blob(c.blob1, size.width * 0.10f, size.height * 0.05f, size.width * 0.80f)
                        blob(c.blob2, size.width * 0.95f, size.height * 0.78f, size.width * 0.75f)
                        blob(c.blob3, size.width * 0.05f, size.height * 0.50f, size.width * 0.60f)
                    },
            ) {
                Surface(Modifier.fillMaxSize(), color = Color.Transparent, contentColor = c.text, content = content)
            }
        }
    }
}

/** Kartu kaca: isi semi-transparan, kilau dari kiri-atas, garis tepi putih tipis, bayangan lembut. */
fun Modifier.glass(radius: Dp = 22.dp): Modifier = composed {
    val c = LocalNeu.current
    val shape = RoundedCornerShape(radius)
    this
        .shadow(12.dp, shape, ambientColor = c.shadow, spotColor = c.shadow)
        .clip(shape)
        .background(Brush.linearGradient(listOf(c.light, c.glass)))
        .border(1.dp, Brush.linearGradient(listOf(c.glassBorder, c.glassBorder.copy(alpha = c.glassBorder.alpha * 0.3f))), shape)
}

/** Kolom isian: lebih pekat dari kartu + garis tepi, supaya jelas terpisah dari latar. */
fun Modifier.glassField(radius: Dp = 16.dp): Modifier = composed {
    val c = LocalNeu.current
    val shape = RoundedCornerShape(radius)
    this
        .clip(shape)
        .background(c.field)
        .border(1.dp, c.glassBorder, shape)
}

// Nama lama dipertahankan agar seluruh pemanggil tidak perlu diubah.
fun Modifier.neuRaised(radius: Dp = 20.dp, depth: Dp = 6.dp): Modifier = glass(radius)
fun Modifier.neuInset(radius: Dp = 16.dp, depth: Dp = 5.dp): Modifier = glassField(radius)
