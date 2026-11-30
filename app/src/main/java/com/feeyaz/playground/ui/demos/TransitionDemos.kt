package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.transitions.FlipRevealCard
import com.feeyaz.playground.ui.components.MetaPill
import com.feeyaz.playground.ui.components.SparkGlyph
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun FlipRevealCardDemo() {
    val colors = PlaygroundTheme.colors
    var flips by remember { mutableIntStateOf(0) }
    val shape = RoundedCornerShape(24.dp)

    DemoColumn {
        FlipRevealCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            cornerRadius = 24.dp,
            onFlip = { flips++ },
            front = {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(Brush.linearGradient(listOf(colors.accent, colors.accentSecondary)))
                        .padding(20.dp),
                ) {
                    SparkGlyph(
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopEnd),
                        size = 22.dp,
                    )
                    Column(Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = "FRONT",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tap to flip",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                    }
                }
            },
            back = {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(colors.card)
                        .border(1.dp, colors.border, shape)
                        .padding(20.dp),
                ) {
                    MetaPill("BACK", colors.accentSecondary, background = colors.accentSecondary.copy(alpha = 0.12f))
                    Column(Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = "Same card, new face.",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "The back is counter-rotated so its content stays readable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
            },
        )
        Text(
            text = if (flips == 0) "Tap the card to flip it." else "$flips flips and counting.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}
