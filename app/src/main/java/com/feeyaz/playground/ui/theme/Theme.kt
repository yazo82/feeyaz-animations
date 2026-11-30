package com.feeyaz.playground.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.feeyaz.animations.core.design.LocalReducedMotion

private val PlaygroundColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = ElevatedSurface,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = Color(0xFF04110F),
    background = Ink,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderSoft,
    error = DangerRose,
    onError = Color(0xFF2A0710),
    scrim = Color.Black,
)

/**
 * Dark-first theme for the playground. The design deliberately does not follow the system light
 * theme; it also forwards the platform reduced-motion preference to the animation library.
 */
@Composable
fun FeeyazPlaygroundTheme(
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPlaygroundColors provides DarkPlaygroundColors,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = PlaygroundColorScheme,
            typography = PlaygroundTypography,
            content = content,
        )
    }
}
