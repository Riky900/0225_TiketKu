package com.tiketku.app.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tiketku.app.ui.theme.LocalNeu
import com.tiketku.app.ui.theme.neuInset
import com.tiketku.app.ui.theme.neuRaised
import com.tiketku.app.util.dateToMillis
import com.tiketku.app.util.millisToDate

@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    radius: androidx.compose.ui.unit.Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    var m = modifier.neuRaised(radius).clip(shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun NeuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val c = LocalNeu.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = RoundedCornerShape(16.dp)
    val surface = when {
        primary -> Modifier.neuRaised(16.dp, 4.dp).clip(shape).background(Brush.linearGradient(listOf(c.accent2, c.accent)))
        pressed -> Modifier.neuInset(16.dp, 4.dp)
        else -> Modifier.neuRaised(16.dp, 5.dp).clip(shape)
    }
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.5f)
            .then(surface)
            .clickable(interactionSource = source, indication = null, enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = if (primary) Color.White else c.accent)
        } else {
            Text(text, fontWeight = FontWeight.Bold, color = if (primary) Color.White else if (danger) c.error else c.accent)
        }
    }
}

@Composable
fun NeuIconButton(icon: ImageVector, onClick: () -> Unit, desc: String, modifier: Modifier = Modifier, tint: Color = LocalNeu.current.text, size: Int = 42) {
    Box(
        modifier.size(size.dp).neuRaised(14.dp, 3.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, desc, tint = tint, modifier = Modifier.size((size * 0.48f).dp)) }
}

@Composable
fun NeuField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    placeholder: String = "",
) {
    val c = LocalNeu.current
    var show by remember { mutableStateOf(false) }
    Column(modifier.padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.muted, modifier = Modifier.padding(start = 4.dp))
        Row(Modifier.fillMaxWidth().neuInset(16.dp).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = c.text, fontSize = 14.sp),
                cursorBrush = SolidColor(c.accent),
                visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard),
                decorationBox = { inner ->
                    Box { if (value.isEmpty()) Text(placeholder, color = c.muted.copy(alpha = 0.7f), fontSize = 14.sp); inner() }
                },
                modifier = Modifier.weight(1f),
            )
            if (password) {
                Icon(
                    if (show) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Tampilkan password", tint = c.muted,
                    modifier = Modifier.size(20.dp).clickable { show = !show },
                )
            }
        }
        if (error != null) Text(error, color = c.error, fontSize = 11.5.sp, modifier = Modifier.padding(start = 6.dp))
    }
}

/** Kolom tanggal dengan DatePicker Material 3; nilai berformat yyyy-MM-dd. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, error: String? = null, clearable: Boolean = false) {
    val c = LocalNeu.current
    var open by remember { mutableStateOf(false) }
    Column(modifier.padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.muted, modifier = Modifier.padding(start = 4.dp))
        Row(
            Modifier.fillMaxWidth().neuInset(16.dp).clickable { open = true }.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(value.ifEmpty { "Pilih tanggal" }, color = if (value.isEmpty()) c.muted else c.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
            if (clearable && value.isNotEmpty()) {
                Icon(Icons.Rounded.Close, "Hapus tanggal", tint = c.muted, modifier = Modifier.size(20.dp).clickable { onChange("") })
                Spacer(Modifier.width(10.dp))
            }
            Icon(Icons.Rounded.CalendarMonth, null, tint = c.accent, modifier = Modifier.size(20.dp))
        }
        if (error != null) Text(error, color = c.error, fontSize = 11.5.sp, modifier = Modifier.padding(start = 6.dp))
    }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateToMillis(value))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { onChange(millisToDate(it)) }; open = false }) { Text("Pilih") } },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Batal") } },
        ) { DatePicker(state) }
    }
}

@Composable
fun SearchBox(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val c = LocalNeu.current
    Row(modifier.fillMaxWidth().neuInset(16.dp).padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Search, null, tint = c.muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = TextStyle(color = c.text, fontSize = 14.sp), cursorBrush = SolidColor(c.accent),
            decorationBox = { inner -> Box { if (value.isEmpty()) Text(placeholder, color = c.muted.copy(alpha = 0.7f), fontSize = 14.sp); inner() } },
            modifier = Modifier.weight(1f),
        )
        if (value.isNotEmpty()) Icon(Icons.Rounded.Close, "Hapus", tint = c.muted, modifier = Modifier.size(18.dp).clickable { onChange("") })
    }
}

@Composable
fun NeuChips(options: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalNeu.current
    Row(modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { o ->
            val on = o == selected
            Text(
                o, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else c.muted,
                modifier = (if (on) Modifier.clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(c.accent2, c.accent))) else Modifier.neuRaised(14.dp, 3.dp))
                    .clickable { onSelect(o) }.padding(horizontal = 16.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val c = LocalNeu.current
    val color = when (status) { "Dibayar" -> c.ok; "Dibatalkan" -> c.error; else -> c.warn }
    Text(status, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.neuInset(10.dp, 2.dp).padding(horizontal = 11.dp, vertical = 5.dp))
}

/** Dropdown sederhana untuk memilih satu opsi. */
@Composable
fun <T> NeuDropdown(label: String, options: List<T>, selected: T?, text: (T) -> String, onSelect: (T) -> Unit, error: String? = null) {
    val c = LocalNeu.current
    var open by remember { mutableStateOf(false) }
    Column(Modifier.padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.muted, modifier = Modifier.padding(start = 4.dp))
        Box {
            Row(Modifier.fillMaxWidth().neuInset(16.dp).clickable { open = true }.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(selected?.let(text) ?: "Pilih…", color = if (selected == null) c.muted else c.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("▾", color = c.accent)
            }
            DropdownMenu(open, { open = false }) {
                options.forEach { o -> DropdownMenuItem(text = { Text(text(o)) }, onClick = { onSelect(o); open = false }) }
            }
        }
        if (error != null) Text(error, color = c.error, fontSize = 11.5.sp, modifier = Modifier.padding(start = 6.dp))
    }
}
