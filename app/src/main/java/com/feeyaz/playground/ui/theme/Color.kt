package com.feeyaz.playground.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF0B0D12)
val InkSecondary = Color(0xFF121620)
val CardBackground = Color(0xFF191F2B)
val ElevatedSurface = Color(0xFF202838)
val AccentPrimary = Color(0xFF8B7CFF)
val AccentSecondary = Color(0xFF46D6C8)
val TextPrimary = Color(0xFFF4F5FA)
val TextSecondary = Color(0xFF9299AA)
val BorderSubtle = Color(0xFF2A3242)
val BorderSoft = Color(0xFF232B39)
val SuccessGreen = Color(0xFF6EE7B7)
val WarningAmber = Color(0xFFF7B267)
val DangerRose = Color(0xFFF0738C)
val InfoBlue = Color(0xFF5AA9FF)

/** Design tokens exposed through [PlaygroundTheme.colors]. */
@Immutable
data class PlaygroundColors(
    val background: Color,
    val backgroundElevated: Color,
    val card: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val accentSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val borderSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
)

val DarkPlaygroundColors = PlaygroundColors(
    background = Ink,
    backgroundElevated = InkSecondary,
    card = CardBackground,
    surfaceElevated = ElevatedSurface,
    accent = AccentPrimary,
    accentSecondary = AccentSecondary,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    border = BorderSubtle,
    borderSoft = BorderSoft,
    success = SuccessGreen,
    warning = WarningAmber,
    danger = DangerRose,
    info = InfoBlue,
)

val LocalPlaygroundColors = staticCompositionLocalOf { DarkPlaygroundColors }

/** Token accessor mirroring `MaterialTheme`: `PlaygroundTheme.colors.accent`. */
object PlaygroundTheme {
    val colors: PlaygroundColors
        @androidx.compose.runtime.Composable
        @androidx.compose.runtime.ReadOnlyComposable
        get() = LocalPlaygroundColors.current
}
