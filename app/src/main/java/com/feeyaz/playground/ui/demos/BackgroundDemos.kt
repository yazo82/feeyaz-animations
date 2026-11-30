package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.backgrounds.AuroraBackground
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun AuroraBackgroundDemo() {
    val colors = PlaygroundTheme.colors
    var paletteIndex by remember { mutableIntStateOf(0) }
    val palettes = listOf(
        listOf(colors.accent, colors.accentSecondary, Color(0xFF3B6BFF)),
        listOf(colors.warning, colors.danger, colors.accent),
        listOf(colors.accentSecondary, colors.info, colors.success),
    )

    DemoColumn {
        Box(
            Modifier
                .fillMaxWidth()
                .height(276.dp)
                .clip(RoundedCornerShape(24.dp)),
        ) {
            AuroraBackground(
                modifier = Modifier.fillMaxSize(),
                colors = palettes[paletteIndex],
                durationMillis = 12000,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Aurora",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Drag inside the panel to shift the light.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }
        }
        DemoChipRow(
            options = listOf("Nebula", "Ember", "Tide"),
            selectedIndex = paletteIndex,
            onSelect = { paletteIndex = it },
        )
    }
}
