package com.feeyaz.playground.ui.preview

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.navigation.SegmentedTabs
import com.feeyaz.playground.registry.AnimationComponent
import com.feeyaz.playground.registry.ComponentRegistry
import com.feeyaz.playground.ui.components.CategoryPill
import com.feeyaz.playground.ui.components.DotGrid
import com.feeyaz.playground.ui.components.MetaPill
import com.feeyaz.playground.ui.components.PlaygroundTopBar
import com.feeyaz.playground.ui.components.ReplayGlyph
import com.feeyaz.playground.ui.components.ScreenPadding
import com.feeyaz.playground.ui.components.SparkGlyph
import com.feeyaz.playground.ui.components.accentColor
import com.feeyaz.playground.ui.theme.PlaygroundTheme

private val speedOptions = listOf(0.5f, 1f, 1.5f, 2f)
private val speedLabels = listOf("0.5×", "1×", "1.5×", "2×")

@Composable
fun ComponentPreviewScreen(
    component: AnimationComponent,
    onBack: () -> Unit,
    onOpenCategory: () -> Unit,
) {
    val colors = PlaygroundTheme.colors
    val accent = component.category.accentColor(colors)
    var speed by rememberSaveable { mutableStateOf(1f) }
    var replayNonce by remember { mutableIntStateOf(0) }
    val replayRotation by animateFloatAsState(
        targetValue = replayNonce * 360f,
        animationSpec = tween(620, easing = FastOutSlowInEasing),
        label = "replayRotation",
    )
    val speedIndex = speedOptions.indexOfFirst { it == speed }.coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = ScreenPadding(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            PlaygroundTopBar(
                onBack = onBack,
                label = "Component detail",
                trailing = {
                    MetaPill(
                        text = "v${component.version}",
                        color = colors.textSecondary,
                        background = colors.card,
                    )
                },
            )
        }
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryPill(
                        category = component.category,
                        count = ComponentRegistry.byCategory(component.category).size,
                        onClick = onOpenCategory,
                    )
                    Spacer(Modifier.width(10.dp))
                    MetaPill(
                        text = "Added ${component.formattedDate}",
                        color = colors.textSecondary,
                        background = colors.card,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = component.name,
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = component.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                )
            }
        }
        item {
            PreviewStage(
                component = component,
                replayNonce = replayNonce,
                speed = speed,
                accent = accent,
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ReplayButton(
                        rotation = replayRotation,
                        onClick = { replayNonce++ },
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Playback ${speedLabels[speedIndex]}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary,
                    )
                }
                SegmentedTabs(
                    items = speedLabels,
                    selectedIndex = speedIndex,
                    onSelected = { speed = speedOptions[it] },
                    modifier = Modifier.fillMaxWidth(),
                    accent = accent,
                )
            }
        }
        item {
            HowItWorksCard(component = component, accent = accent)
        }
        item {
            MetadataCard(component = component, accent = accent)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenCategory)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "More in ${component.category.displayName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${ComponentRegistry.byCategory(component.category).size} components",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun PreviewStage(
    component: AnimationComponent,
    replayNonce: Int,
    speed: Float,
    accent: Color,
) {
    val colors = PlaygroundTheme.colors
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = component.stageHeight)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(colors.surfaceElevated, colors.card),
                ),
            )
            .border(1.dp, colors.border, shape),
        contentAlignment = Alignment.Center,
    ) {
        DotGrid(
            modifier = Modifier.fillMaxSize(),
            color = colors.border.copy(alpha = 0.45f),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent),
                        radius = 620f,
                    ),
                ),
        )
        CompositionLocalProvider(LocalAnimationSpeed provides speed) {
            key(replayNonce) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    component.preview()
                }
            }
        }
    }
}

@Composable
private fun ReplayButton(rotation: Float, onClick: () -> Unit) {
    val colors = PlaygroundTheme.colors
    val shape = RoundedCornerShape(100.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(colors.surfaceElevated)
            .border(1.dp, colors.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.graphicsLayer { rotationZ = rotation }) {
            ReplayGlyph(color = colors.textPrimary, size = 15.dp)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Replay",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary,
        )
    }
}

@Composable
private fun HowItWorksCard(component: AnimationComponent, accent: Color) {
    val colors = PlaygroundTheme.colors
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.border, shape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                SparkGlyph(color = accent, size = 14.dp)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "How it works",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = component.explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            component.techniques.take(3).forEach { technique ->
                MetaPill(
                    text = technique,
                    color = accent,
                    background = accent.copy(alpha = 0.10f),
                )
            }
        }
    }
}

@Composable
private fun MetadataCard(component: AnimationComponent, accent: Color) {
    val colors = PlaygroundTheme.colors
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Metadata",
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
        )
        MetadataRow("ID", component.id)
        MetadataRow("Category", component.category.displayName)
        MetadataRow("Version", component.version)
        MetadataRow("Date added", component.formattedDate)
        MetadataRow("Keywords", component.keywords.joinToString(", "))
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    val colors = PlaygroundTheme.colors
    Row(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.width(92.dp),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
        )
    }
}
