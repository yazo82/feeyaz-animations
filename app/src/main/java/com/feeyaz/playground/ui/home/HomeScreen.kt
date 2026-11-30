package com.feeyaz.playground.ui.home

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.backgrounds.AuroraBackground
import com.feeyaz.animations.core.model.AnimationCategory
import com.feeyaz.playground.registry.AnimationComponent
import com.feeyaz.playground.registry.ComponentRegistry
import com.feeyaz.playground.ui.components.CategoryPill
import com.feeyaz.playground.ui.components.ComponentCard
import com.feeyaz.playground.ui.components.EmptyState
import com.feeyaz.playground.ui.components.FeaturedCard
import com.feeyaz.playground.ui.components.MetaPill
import com.feeyaz.playground.ui.components.RecentCard
import com.feeyaz.playground.ui.components.ScreenPadding
import com.feeyaz.playground.ui.components.SearchField
import com.feeyaz.playground.ui.components.SectionHeader
import com.feeyaz.playground.ui.components.SparkGlyph
import com.feeyaz.playground.ui.components.StatPill
import com.feeyaz.playground.ui.theme.PlaygroundTheme

@Composable
fun HomeScreen(
    onOpenComponent: (AnimationComponent) -> Unit,
    onOpenCategory: (AnimationCategory) -> Unit,
) {
    val colors = PlaygroundTheme.colors
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) { ComponentRegistry.search(query) }
    val categories = AnimationCategory.entries
    val counts = remember { ComponentRegistry.countsByCategory() }
    val featured = remember { ComponentRegistry.featured }
    val recent = remember { ComponentRegistry.recentlyAdded() }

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
            BrandBar()
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroPanel(
                componentCount = ComponentRegistry.all.size,
                categoryCount = categories.size,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SearchField(value = query, onValueChange = { query = it })
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                SectionHeader(
                    title = "Browse by category",
                    subtitle = "Ten collections, one motion language",
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { category ->
                        CategoryPill(
                            category = category,
                            count = counts[category] ?: 0,
                            onClick = { onOpenCategory(category) },
                        )
                    }
                }
            }
        }

        if (query.isBlank()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    title = "Featured",
                    subtitle = "Hand-picked motion studies",
                    trailing = "${featured.size}",
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(featured, key = { it.id }) { component ->
                        FeaturedCard(component = component, onClick = { onOpenComponent(component) })
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    title = "Recently added",
                    subtitle = "Newest in the library",
                    trailing = "${recent.size}",
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recent, key = { it.id }) { component ->
                        RecentCard(component = component, onClick = { onOpenComponent(component) })
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    title = "All components",
                    subtitle = "Every animation, ready to explore",
                    trailing = "${results.size}",
                )
            }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    title = if (results.isEmpty()) "No matches" else "${results.size} results",
                    subtitle = "Searching for “$query”",
                )
            }
        }

        if (results.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(
                    title = "Nothing matches “$query”",
                    message = "Try “spring”, “loader”, “gesture” or a category name.",
                    actionLabel = "Clear search",
                    onAction = { query = "" },
                )
            }
        } else {
            items(results, key = { it.id }) { component ->
                ComponentCard(
                    component = component,
                    onClick = { onOpenComponent(component) },
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Footer()
        }
    }
}

@Composable
private fun BrandBar() {
    val colors = PlaygroundTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(colors.accent, colors.accentSecondary))),
            contentAlignment = Alignment.Center,
        ) {
            SparkGlyph(color = Color.White, size = 19.dp)
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(
                text = "FEEYAZ",
                style = MaterialTheme.typography.labelSmall,
                color = colors.accentSecondary,
            )
            Text(
                text = "Component library",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
        }
        Spacer(Modifier.weight(1f))
        MetaPill(
            text = "v0.1.0",
            color = colors.textSecondary,
            background = colors.card,
        )
    }
}

@Composable
private fun HeroPanel(componentCount: Int, categoryCount: Int) {
    val colors = PlaygroundTheme.colors
    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 292.dp)
            .clip(shape)
            .border(1.dp, colors.border, shape),
    ) {
        AuroraBackground(
            modifier = Modifier.fillMaxSize(),
            colors = listOf(
                colors.accent,
                colors.accentSecondary,
                Color(0xFF3B6BFF),
            ),
            durationMillis = 16000,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.background.copy(alpha = 0.10f),
                            colors.card.copy(alpha = 0.86f),
                        ),
                    ),
                ),
        )
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NATIVE · COMPOSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accentSecondary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "2026 edition",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Animation Playground",
                style = MaterialTheme.typography.displayLarge.copy(
                    brush = Brush.linearGradient(
                        listOf(colors.textPrimary, colors.accent),
                    ),
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "A living library of spring-driven Compose components. Test every " +
                    "interaction here, then drop the same AAR into another Android app.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(value = componentCount.toString(), label = "components")
                StatPill(value = categoryCount.toString(), label = "categories")
                StatPill(value = "100%", label = "native")
            }
        }
    }
}

@Composable
private fun Footer() {
    val colors = PlaygroundTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.border),
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Feeyaz Animation Playground",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Playground depends on com.feeyaz.animations · v0.1.0",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}
