package com.feeyaz.playground.ui.category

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.model.AnimationCategory
import com.feeyaz.playground.registry.AnimationComponent
import com.feeyaz.playground.registry.ComponentRegistry
import com.feeyaz.playground.ui.components.CategoryArt
import com.feeyaz.playground.ui.components.ComponentCard
import com.feeyaz.playground.ui.components.EmptyState
import com.feeyaz.playground.ui.components.MetaPill
import com.feeyaz.playground.ui.components.PlaygroundTopBar
import com.feeyaz.playground.ui.components.ScreenPadding
import com.feeyaz.playground.ui.components.SearchField
import com.feeyaz.playground.ui.components.SectionHeader
import com.feeyaz.playground.ui.components.accentColor
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun CategoryScreen(
    category: AnimationCategory,
    onBack: () -> Unit,
    onOpenComponent: (AnimationComponent) -> Unit,
) {
    val colors = PlaygroundTheme.colors
    val accent = category.accentColor(colors)
    var query by rememberSaveable(category.id) { mutableStateOf("") }
    val components = remember(category) { ComponentRegistry.byCategory(category) }
    val filtered = remember(query, components) { components.filter { it.matches(query) } }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = ScreenPadding(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            PlaygroundTopBar(
                onBack = onBack,
                label = "Library",
                trailing = {
                    MetaPill(
                        text = "${components.size} components",
                        color = accent,
                        background = accent.copy(alpha = 0.13f),
                    )
                },
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    CategoryArt(
                        category = category,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.textPrimary,
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = category.description,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search ${category.displayName.lowercase()}",
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = if (query.isBlank()) "All ${category.displayName.lowercase()}" else "${filtered.size} results",
                subtitle = if (query.isBlank()) "Tap a card to open its interactive preview" else "Searching for “$query”",
                trailing = "${filtered.size}",
            )
        }
        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "Nothing here yet",
                    message = "No component in this category matches “$query”.",
                    actionLabel = "Clear search",
                    onAction = { query = "" },
                )
            }
        } else {
            items(filtered, key = { it.id }) { component ->
                ComponentCard(
                    component = component,
                    onClick = { onOpenComponent(component) },
                )
            }
        }
    }
}
