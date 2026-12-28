package com.tiketku.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tiketku.app.ui.theme.LocalNeu

/** Efek loading shimmer (skeleton) untuk placeholder memuat data. */
@Composable
fun SkeletonItem(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    radius: Dp = 10.dp,
) {
    val c = LocalNeu.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_float",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            c.muted.copy(alpha = 0.15f),
            c.muted.copy(alpha = 0.35f),
            c.muted.copy(alpha = 0.15f),
        ),
        start = Offset(translateAnim - 200f, 0f),
        end = Offset(translateAnim, 0f),
    )

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(brush),
    )
}

/** Placeholder skeleton loading untuk JadwalCard. */
@Composable
fun JadwalCardSkeleton(modifier: Modifier = Modifier) {
    NeuCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonItem(Modifier.size(42.dp), radius = 14.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                SkeletonItem(Modifier.fillMaxWidth(0.5f), height = 16.dp)
                Spacer(Modifier.height(6.dp))
                SkeletonItem(Modifier.fillMaxWidth(0.3f), height = 12.dp)
            }
        }
        Spacer(Modifier.height(16.dp))
        SkeletonItem(Modifier.fillMaxWidth(), height = 40.dp, radius = 12.dp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SkeletonItem(Modifier.width(80.dp), height = 14.dp)
            SkeletonItem(Modifier.width(100.dp), height = 18.dp)
        }
    }
}
