package com.feeyaz.playground.ui.demos

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.buttons.SpringPressButton
import com.feeyaz.playground.ui.components.SparkGlyph
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun SpringPressButtonDemo() {
    val colors = PlaygroundTheme.colors
    var variant by remember { mutableIntStateOf(0) }
    var taps by remember { mutableIntStateOf(0) }
    val palettes = listOf(
        colors.accent to colors.accentSecondary,
        colors.accentSecondary to Color(0xFF7CE7C0),
        colors.warning to colors.danger,
    )
    val palette = palettes[variant]

    DemoColumn {
        SpringPressButton(
            text = if (taps == 0) "Press me" else "Pressed ${taps}×",
            onClick = { taps++ },
            accent = palette.first,
            accentSecondary = palette.second,
            leadingContent = {
                SparkGlyph(color = Color.White, size = 15.dp)
            },
        )
        Text(
            text = if (taps == 0) "Tap to feel the spring release." else "$taps presses and counting.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
        DemoChipRow(
            options = listOf("Violet", "Aqua", "Sunset"),
            selectedIndex = variant,
            onSelect = { variant = it },
        )
    }
}
