package com.feeyaz.playground.ui.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.cards.BentoAccent
import com.feeyaz.animations.cards.BentoBoxGrid
import com.feeyaz.animations.cards.BentoTile
import com.feeyaz.animations.cards.BentoTileSize
import com.feeyaz.animations.cards.ExpandableTiltCard
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun BentoBoxGridDemo() {
    val colors = PlaygroundTheme.colors
    var expandableIndex by remember { mutableIntStateOf(0) }
    val tiles = remember {
        listOf(
            BentoTile(
                id = "hero",
                size = BentoTileSize.Lg,
                accent = BentoAccent.Chili,
                title = "Ship faster.",
                description = "Premium components, one dependency.",
            ),
            BentoTile(
                id = "metric",
                size = BentoTileSize.Sm,
                title = "MRR",
                description = "$184k · +12%",
            ),
            BentoTile(
                id = "users",
                size = BentoTileSize.Md,
                accent = BentoAccent.Graphite,
                title = "12,481 active",
                description = "across 47 workspaces",
            ),
            BentoTile(
                id = "wide",
                size = BentoTileSize.Wide,
                accent = BentoAccent.Sky,
                title = "Latency map",
                description = "Singapore · Frankfurt · Iowa",
            ),
            BentoTile(
                id = "tall",
                size = BentoTileSize.Tall,
                accent = BentoAccent.Amber,
                title = "Top route",
                description = "/dashboard",
            ),
        )
    }

    DemoColumn {
        BentoBoxGrid(
            tiles = tiles,
            modifier = Modifier.fillMaxWidth(),
            expandable = expandableIndex == 0,
            containerColor = colors.card,
            titleColor = colors.textPrimary,
            descriptionColor = colors.textSecondary,
        )
        DemoCaption("Tap a tile to promote it; the rest spring around it and keep their size.")
        DemoChipRow(
            options = listOf("Expandable", "Static"),
            selectedIndex = expandableIndex,
            onSelect = { expandableIndex = it },
        )
    }
}

@Composable
fun ExpandableTiltCardDemo() {
    val colors = PlaygroundTheme.colors
    var accentIndex by remember { mutableIntStateOf(0) }
    val accents = listOf(colors.accent, colors.accentSecondary, colors.warning)

    DemoColumn {
        ExpandableTiltCard(
            title = "Tilt & expand",
            subtitle = "Press and drag to tilt · tap to open",
            accent = accents[accentIndex],
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "One surface with three reactions: it tilts toward your finger, lifts off the " +
                        "background and expands to reveal detail. Release springs it flat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat("7°", "max tilt")
                    MiniStat("0.82", "damping")
                    MiniStat("24dp", "radius")
                }
            }
        }
        DemoCaption("Tilt is disabled when system animations are removed.")
        DemoChipRow(
            options = listOf("Violet", "Aqua", "Amber"),
            selectedIndex = accentIndex,
            onSelect = { accentIndex = it },
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    val colors = PlaygroundTheme.colors
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}
