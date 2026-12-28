package com.tiketku.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuRaised

/** Chips rekomendasi rute/kota populer di beranda. */
@Composable
fun PopularCityChips(
    onCitySelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    cities: List<String> = listOf("Jakarta", "Yogyakarta", "Bandung", "Surabaya", "Semarang", "Solo"),
) {
    val c = LocalNeu.current
    Column(modifier = modifier.padding(vertical = 6.dp)) {
        Text("Kota Populer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.muted, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 2.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            cities.forEach { city ->
                Row(
                    modifier = Modifier
                        .neuRaised(12.dp, 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onCitySelect(city) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Place, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(city, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text)
                }
            }
        }
    }
}
