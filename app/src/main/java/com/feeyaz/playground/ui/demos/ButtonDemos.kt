package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.buttons.LiquidMetalButton
import com.feeyaz.animations.buttons.LiquidMetalButtonSize
import com.feeyaz.animations.buttons.LiquidMetalShape
import com.feeyaz.animations.buttons.LiquidMetalThemeMode
import com.feeyaz.animations.buttons.SpringPressButton
import com.feeyaz.playground.ui.components.SparkGlyph
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun LiquidMetalButtonDemo() {
    var sizeIndex by remember { mutableIntStateOf(1) }
    var taps by remember { mutableIntStateOf(0) }
    val sizes = listOf(
        LiquidMetalButtonSize.Sm,
        LiquidMetalButtonSize.Md,
        LiquidMetalButtonSize.Lg,
    )
    val size = sizes[sizeIndex]

    DemoColumn {
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiquidMetalButton(
                text = if (taps == 0) "Get started" else "Pressed $taps×",
                onClick = { taps++ },
                size = size,
                themeMode = LiquidMetalThemeMode.Dark,
            )
            LiquidMetalButton(
                text = "",
                contentDescription = "Ask AI",
                onClick = { taps++ },
                size = size,
                shape = LiquidMetalShape.Circle,
                themeMode = LiquidMetalThemeMode.Dark,
                leadingContent = {
                    SparkGlyph(color = Color(0xFFF2F3F7), size = 20.dp)
                },
            )
        }
        Text(
            text = if (taps == 0) "Tap to surge the chrome." else "$taps presses and counting.",
            style = MaterialTheme.typography.bodySmall,
            color = PlaygroundTheme.colors.textSecondary,
        )
        DemoChipRow(
            options = listOf("Small", "Medium", "Large"),
            selectedIndex = sizeIndex,
            onSelect = { sizeIndex = it },
        )
        DemoCaption("The ring is drawn: chrome bands plus a travelling sheen and rainbow edge.")
    }
}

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
