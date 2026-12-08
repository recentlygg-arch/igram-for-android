package com.igram.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
class IosColors(
    val bg: Color, val grouped: Color, val bar: Color, val sep: Color,
    val label: Color, val secondary: Color, val blue: Color,
    val bubbleIn: Color, val bubbleOut: Color, val chatBg: Color,
    val badgeMuted: Color, val pressed: Color, val field: Color, val red: Color,
)

val IosLight = IosColors(
    bg = Color.White, grouped = Color(0xFFF2F2F7), bar = Color(0xFFF7F7F7), sep = Color(0xFFC8C8CC),
    label = Color.Black, secondary = Color(0xFF8E8E93), blue = Color(0xFF007AFF),
    bubbleIn = Color.White, bubbleOut = Color(0xFF3390EC), chatBg = Color(0xFFDDE5EC),
    badgeMuted = Color(0xFFB6B6BB), pressed = Color(0xFFD9D9D9), field = Color(0xFFE9E9EB), red = Color(0xFFFF3B30),
)

val IosDark = IosColors(
    bg = Color.Black, grouped = Color(0xFF000000), bar = Color(0xFF1C1C1D), sep = Color(0xFF38383A),
    label = Color.White, secondary = Color(0xFF8E8E93), blue = Color(0xFF0A84FF),
    bubbleIn = Color(0xFF2C2C2E), bubbleOut = Color(0xFF2B5BA8), chatBg = Color(0xFF0E1621),
    badgeMuted = Color(0xFF5A5A5E), pressed = Color(0xFF2C2C2E), field = Color(0xFF1C1C1E), red = Color(0xFFFF453A),
)

val LocalIos = staticCompositionLocalOf { IosLight }

@Composable
fun IosTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val c = if (dark) IosDark else IosLight
    CompositionLocalProvider(LocalIos provides c) {
        MaterialTheme(
            colorScheme = if (dark) darkColorScheme(primary = c.blue, background = c.bg, surface = c.bg)
            else lightColorScheme(primary = c.blue, background = c.bg, surface = c.bg),
            content = content,
        )
    }
}
