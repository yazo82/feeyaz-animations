package com.feeyaz.playground.ui.demos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import com.feeyaz.animations.navigation.GlassTabs
import com.feeyaz.animations.navigation.SegmentedTabs
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun GlassTabsDemo() {
    var selected by remember { mutableIntStateOf(1) }
    val items = listOf("Work", "Studio", "Journal", "Contact")

    DemoColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFD6D8D6))
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassTabs(
                items = items,
                selectedIndex = selected,
                onSelected = { selected = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        DemoCaption("Tap a tab or drag the lens. The glass squeezes in flight, then lands and wobbles.")
    }
}

@Composable
fun SegmentedTabsDemo() {
    val colors = PlaygroundTheme.colors
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf("Overview", "Motion", "Code")
    val copy = listOf(
        "A segmented control that keeps the indicator and content in sync.",
        "The pill glides with a spring while label colours crossfade.",
        "Each segment exposes a Tab role, so screen readers announce selection.",
    )

    Column(Modifier.fillMaxWidth()) {
        SegmentedTabs(
            items = items,
            selectedIndex = selected,
            onSelected = { selected = it },
            modifier = Modifier.fillMaxWidth(),
            accent = colors.accent,
        )
        Spacer(Modifier.height(16.dp))
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically { it / 8 }) togetherWith fadeOut(tween(140))
            },
            label = "segmentedContent",
        ) { index ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                    .padding(18.dp),
            ) {
                Text(
                    text = copy[index],
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
