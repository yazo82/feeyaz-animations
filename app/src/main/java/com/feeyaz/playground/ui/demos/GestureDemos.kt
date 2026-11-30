package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.gestures.SwipeDirection
import com.feeyaz.animations.gestures.SwipeSnapCard
import com.feeyaz.playground.ui.components.MetaPill
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun SwipeSnapCardDemo() {
    val colors = PlaygroundTheme.colors
    var lastSwipe by remember { mutableStateOf<SwipeDirection?>(null) }

    DemoColumn {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp),
            contentAlignment = Alignment.Center,
        ) {
            SwipeSnapCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                onSwiped = { lastSwipe = it },
                acceptColor = colors.success,
                dismissColor = colors.danger,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Review request",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                        )
                        Spacer(Modifier.weight(1f))
                        MetaPill(
                            text = "SWIPE",
                            color = colors.accent,
                            background = colors.accent.copy(alpha = 0.14f),
                        )
                    }
                    Text(
                        text = "Drag horizontally. Past the threshold the card leaves the screen, " +
                            "reports a direction and resets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }
        Text(
            text = when (lastSwipe) {
                null -> "Drag left or right to dismiss."
                SwipeDirection.Left -> "Dismissed left. The card has reset."
                SwipeDirection.Right -> "Accepted right. The card has reset."
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}
