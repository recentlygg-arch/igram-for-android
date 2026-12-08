package com.igram.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/** iOS не показывает ripple — вместо него подсветка серым при нажатии. */
@Composable
fun Modifier.iosPress(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val c = LocalIos.current
    return this
        .background(if (pressed) c.pressed else Color.Transparent)
        .clickable(interactionSource = src, indication = null, onClick = onClick)
}

@Composable
fun HairLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(LocalIos.current.sep))
}

/** Навигационная панель: слева / по центру / справа, высота 44dp. */
@Composable
fun NavBar(
    title: @Composable () -> Unit,
    left: @Composable () -> Unit = {},
    right: @Composable () -> Unit = {},
) {
    val c = LocalIos.current
    Column(Modifier.fillMaxWidth().background(c.bar)) {
        Box(Modifier.statusBarsPadding().fillMaxWidth().height(44.dp).padding(horizontal = 16.dp)) {
            Box(Modifier.align(Alignment.CenterStart)) { left() }
            Box(Modifier.align(Alignment.Center)) { title() }
            Box(Modifier.align(Alignment.CenterEnd)) { right() }
        }
        HairLine()
    }
}

private val gradients = listOf(
    listOf(Color(0xFFFF885E), Color(0xFFFF516A)),
    listOf(Color(0xFFFFCD6A), Color(0xFFFFA85C)),
    listOf(Color(0xFF82B1FF), Color(0xFF665FFF)),
    listOf(Color(0xFFA0DE7E), Color(0xFF54CB68)),
    listOf(Color(0xFF53EDD6), Color(0xFF28C9B7)),
    listOf(Color(0xFF72D5FD), Color(0xFF2A9EF1)),
    listOf(Color(0xFFE0A2F3), Color(0xFFD669ED)),
)

private fun initials(t: String): String {
    val parts = t.trim().split(" ").filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(1).uppercase()
        else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
    }
}

@Composable
fun Avatar(title: String, id: Long, path: String?, size: Dp) {
    val bmp by produceState<ImageBitmap?>(null, path) {
        value = path?.let { p -> withContext(Dispatchers.IO) { BitmapFactory.decodeFile(p)?.asImageBitmap() } }
    }
    val b = bmp
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.verticalGradient(gradients[(abs(id) % gradients.size).toInt()])),
        contentAlignment = Alignment.Center,
    ) {
        if (b != null) Image(b, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text(initials(title), color = Color.White, fontSize = (size.value * 0.38f).sp, fontWeight = FontWeight.Medium)
    }
}

private val zone = ZoneId.systemDefault()

fun formatListTime(epoch: Int): String {
    if (epoch == 0) return ""
    val dt = Instant.ofEpochSecond(epoch.toLong()).atZone(zone)
    val today = LocalDate.now(zone)
    val d = dt.toLocalDate()
    return when {
        d == today -> dt.format(DateTimeFormatter.ofPattern("HH:mm"))
        d.isAfter(today.minusDays(7)) -> d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        else -> dt.format(DateTimeFormatter.ofPattern("dd.MM.yy"))
    }
}

fun formatClock(epoch: Int): String =
    Instant.ofEpochSecond(epoch.toLong()).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))

fun dayOf(epoch: Int): LocalDate = Instant.ofEpochSecond(epoch.toLong()).atZone(zone).toLocalDate()

fun formatDay(d: LocalDate): String {
    val today = LocalDate.now(zone)
    return when {
        d == today -> "Today"
        d == today.minusDays(1) -> "Yesterday"
        d.year == today.year -> d.format(DateTimeFormatter.ofPattern("MMMM d"))
        else -> d.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))
    }
}
