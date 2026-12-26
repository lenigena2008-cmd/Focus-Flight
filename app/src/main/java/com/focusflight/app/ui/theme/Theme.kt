package com.focusflight.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF111318)
val CardDark = Color(0xFF1A1D24)
val CardBorder = Color(0xFF2B303B)
val AccentBlue = Color(0xFF6B9EFF)
val AccentBlueDark = Color(0xFF2C4A82)
val TextPrimary = Color(0xFFF3F5F8)
val TextSecondary = Color(0xFF9AA3B2)
val MoonGold = Color(0xFFF5C451)

private val FocusColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Color(0xFF0E1420),
    background = BgDark,
    surface = CardDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    secondary = AccentBlueDark,
    outline = CardBorder
)

@Composable
fun FocusFlightTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FocusColorScheme,
        content = content
    )
}
