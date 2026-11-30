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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.buttons.SpringPressButton
import com.feeyaz.animations.misc.ConfettiBurst
import com.feeyaz.animations.misc.ShimmerSkeleton
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun ShimmerSkeletonDemo() {
    val colors = PlaygroundTheme.colors
    var loaded by remember { mutableStateOf(false) }

    DemoColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (loaded) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(colors.accent, colors.accentSecondary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "F",
                            style = MaterialTheme.typography.titleLarge,
                            color = androidx.compose.ui.graphics.Color.White,
                        )
                    }
                } else {
                    ShimmerSkeleton(Modifier.size(52.dp), shape = CircleShape)
                }
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (loaded) {
                        Text(
                            text = "Feeyaz",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Motion library · v0.1.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    } else {
                        ShimmerSkeleton(
                            Modifier
                                .fillMaxWidth(0.5f)
                                .height(12.dp),
                        )
                        ShimmerSkeleton(
                            Modifier
                                .fillMaxWidth(0.8f)
                                .height(10.dp),
                        )
                    }
                }
            }
            if (loaded) {
                Text(
                    text = "Content resolved. The placeholders above were replaced without a layout jump.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            } else {
                ShimmerSkeleton(
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        }
        DemoChipRow(
            options = listOf("Loading", "Loaded"),
            selectedIndex = if (loaded) 1 else 0,
            onSelect = { loaded = it == 1 },
        )
    }
}

@Composable
fun ConfettiBurstDemo() {
    val colors = PlaygroundTheme.colors
    var burst by remember { mutableIntStateOf(0) }

    DemoColumn {
        Box(
            Modifier
                .fillMaxWidth()
                .height(248.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.card)
                .border(1.dp, colors.border, RoundedCornerShape(24.dp)),
        ) {
            ConfettiBurst(
                trigger = burst,
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (burst == 0) "Ready when you are" else "Celebration #$burst",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(16.dp))
                    SpringPressButton(
                        text = "Celebrate",
                        onClick = { burst++ },
                        accent = colors.accent,
                        accentSecondary = colors.warning,
                    )
                }
            }
        }
        DemoCaption("Tap to launch a deterministic particle burst. Replay resets the stage.")
    }
}
