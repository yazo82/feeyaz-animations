package com.feeyaz.animations.cards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import kotlinx.coroutines.delay

/**
 * Footprint of a tile on the grid.
 *
 * [columns] is a span on a four-column layout; on narrow screens the span is clamped to the two
 * columns that fit, so the same tile list stays readable on a phone.
 */
enum class BentoTileSize(val columns: Int, val rows: Int) {
    Sm(1, 1),
    Md(2, 1),
    Wide(4, 1),
    Tall(1, 2),
    Lg(2, 2),
}

/** Optional accent for a tile. [None] keeps the neutral surface colour. */
enum class BentoAccent(val color: Color?) {
    None(null),
    Chili(Color(0xFFE4572E)),
    Graphite(Color(0xFF4A505C)),
    Sky(Color(0xFF4DA6FF)),
    Amber(Color(0xFFF0A92A)),
    Violet(AnimationDefaults.Accent),
}

/**
 * One tile of a [BentoBoxGrid].
 *
 * @param id Stable identity; the grid follows this when tiles are reordered.
 * @param size Grid footprint.
 * @param accent Optional tint for the tile background, border and accent dot.
 * @param title Primary label.
 * @param description Secondary label.
 */
data class BentoTile(
    val id: String,
    val size: BentoTileSize = BentoTileSize.Md,
    val accent: BentoAccent = BentoAccent.None,
    val title: String = "",
    val description: String = "",
)

/**
 * A responsive bento grid whose tiles glide into place when one is promoted to the front.
 *
 * Tiles are packed into a four-column grid (two columns below [compactBreakpoint]) with a
 * first-fit placement scan, so differently sized tiles interlock without holes. Tapping a tile
 * moves it to the first slot and the others spring around it; each keeps its own footprint. Tiles
 * fade and pop in with a short stagger on first composition.
 *
 * Independent native Compose re-implementation of the documented behaviour of the
 * [Bento Grid Layout](https://ui.wensity.com/components/bento-box-grid) by Wensity UI; no source
 * code is copied.
 *
 * @param tiles Tiles in display order. Internal order is kept across recompositions, new ids are
 *   appended, and moved tiles stay at the front.
 * @param modifier Applied to the grid container.
 * @param expandable Allows tapping a tile to move it to the first slot.
 * @param gap Gap between tiles.
 * @param rowHeight Height of a single grid row; a two-row tile is twice this plus [gap].
 * @param compactBreakpoint Width below which the grid uses two columns instead of four.
 * @param cornerRadius Tile corner radius.
 * @param containerColor Tile background for tiles without an accent.
 * @param titleColor Title colour.
 * @param descriptionColor Description colour.
 * @param onTileClick Called with the tapped tile.
 * @param tileContent Replaces the default title and description content.
 */
@Composable
fun BentoBoxGrid(
    tiles: List<BentoTile>,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    gap: Dp = 14.dp,
    rowHeight: Dp = 96.dp,
    compactBreakpoint: Dp = 520.dp,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = AnimationDefaults.Surface,
    titleColor: Color = AnimationDefaults.ContentPrimary,
    descriptionColor: Color = AnimationDefaults.ContentSecondary,
    onTileClick: ((BentoTile) -> Unit)? = null,
    tileContent: (@Composable (BentoTile) -> Unit)? = null,
) {
    if (tiles.isEmpty()) {
        Box(modifier) {}
        return
    }

    val tilesById = tiles.associateBy { it.id }
    var order by remember { mutableStateOf(tiles.map { it.id }) }
    LaunchedEffect(tiles) {
        val incoming = tiles.map { it.id }
        order = if (order.toSet() == incoming.toSet()) {
            // Same tiles: keep the user's promote-to-front order, drop gone ids, append new ones.
            order.filter { it in incoming } + incoming.filter { it !in order }
        } else {
            incoming
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= compactBreakpoint) 4 else 2
        val placement = remember(order, columns, tiles) {
            computeBentoPlacement(
                sizes = order.map { tilesById[it]?.size ?: BentoTileSize.Sm },
                columns = columns,
            )
        }
        val gridHeight =
            if (placement.rows == 0) 0.dp else rowHeight * placement.rows + gap * (placement.rows - 1)
        val cellWidth = ((maxWidth - gap * (columns - 1)) / columns).coerceAtLeast(0.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(gridHeight),
        ) {
            order.forEachIndexed { index, id ->
                val tile = tilesById[id] ?: return@forEachIndexed
                val slot = placement.slots.getOrNull(index) ?: return@forEachIndexed
                val width = cellWidth * slot.columnSpan + gap * (slot.columnSpan - 1)
                val height = rowHeight * slot.rowSpan + gap * (slot.rowSpan - 1)
                key(id) {
                    BentoTileSurface(
                        tile = tile,
                        x = cellWidth * slot.column + gap * slot.column,
                        y = rowHeight * slot.row + gap * slot.row,
                        width = width,
                        height = height,
                        focused = index == 0,
                        enterIndex = index,
                        cornerRadius = cornerRadius,
                        containerColor = containerColor,
                        titleColor = titleColor,
                        descriptionColor = descriptionColor,
                        tileContent = tileContent,
                        onClick = {
                            if (expandable) {
                                order = listOf(id) + order.filterNot { it == id }
                            }
                            onTileClick?.invoke(tile)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoTileSurface(
    tile: BentoTile,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    focused: Boolean,
    enterIndex: Int,
    cornerRadius: Dp,
    containerColor: Color,
    titleColor: Color,
    descriptionColor: Color,
    tileContent: (@Composable (BentoTile) -> Unit)?,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    val reducedMotion = LocalReducedMotion.current
    val playback = LocalAnimationSpeed.current
    val targetX = with(density) { x.roundToPx() }
    val targetY = with(density) { y.roundToPx() }
    val offset by animateIntOffsetAsState(
        targetValue = IntOffset(targetX, targetY),
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "bentoOffset",
    )

    val enter = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reducedMotion) {
            enter.snapTo(1f)
        } else {
            delay(enterIndex * (70L / playback.coerceIn(0.25f, 4f)).toLong())
            enter.animateTo(1f, AnimationDefaults.BouncySpring)
        }
    }

    val accent = tile.accent.color ?: AnimationDefaults.Accent
    val shape = RoundedCornerShape(cornerRadius)
    val tintStrength = if (focused) 0.26f else 0.13f
    val borderColor = when {
        focused -> accent.copy(alpha = 0.85f)
        tile.accent.color == null -> AnimationDefaults.Border
        else -> accent.copy(alpha = 0.32f)
    }

    Box(
        modifier = Modifier
            .offset { offset }
            .size(width = width, height = height)
            .zIndex(if (focused) 1f else 0f)
            .graphicsLayer {
                alpha = enter.value
                val scale = 0.94f + 0.06f * enter.value
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (focused) 16.dp else 5.dp,
                shape = shape,
                clip = false,
                ambientColor = accent,
                spotColor = accent,
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(lerp(containerColor, accent, tintStrength), containerColor),
                ),
            )
            .border(if (focused) 1.6.dp else 1.dp, borderColor, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
    ) {
        if (tileContent != null) {
            Box(Modifier.fillMaxSize()) { tileContent(tile) }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Column {
                    BasicText(
                        text = tile.title,
                        style = TextStyle(
                            color = titleColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (tile.description.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        BasicText(
                            text = tile.description,
                            style = TextStyle(
                                color = descriptionColor,
                                fontSize = 12.5.sp,
                                fontFamily = FontFamily.SansSerif,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private data class BentoSlot(
    val row: Int,
    val column: Int,
    val columnSpan: Int,
    val rowSpan: Int,
)

private class BentoPlacement(val slots: List<BentoSlot>, val rows: Int)

/**
 * Packs tiles into [columns] columns in order, row by row: each tile takes the first free block
 * that fits its footprint, and the grid grows downwards as needed.
 */
private fun computeBentoPlacement(
    sizes: List<BentoTileSize>,
    columns: Int,
): BentoPlacement {
    val occupied = ArrayList<BooleanArray>()
    fun ensureRows(lastRow: Int) {
        while (occupied.size <= lastRow) occupied.add(BooleanArray(columns))
    }

    val slots = ArrayList<BentoSlot>(sizes.size)
    for (size in sizes) {
        val columnSpan = size.columns.coerceIn(1, columns)
        val rowSpan = size.rows.coerceAtLeast(1)
        var row = 0
        var column = -1
        while (column < 0) {
            ensureRows(row + rowSpan - 1)
            for (candidate in 0..columns - columnSpan) {
                var free = true
                scan@ for (dr in 0 until rowSpan) {
                    for (dc in 0 until columnSpan) {
                        if (occupied[row + dr][candidate + dc]) {
                            free = false
                            break@scan
                        }
                    }
                }
                if (free) {
                    column = candidate
                    break
                }
            }
            if (column < 0) row++
        }
        for (dr in 0 until rowSpan) {
            for (dc in 0 until columnSpan) {
                occupied[row + dr][column + dc] = true
            }
        }
        slots.add(BentoSlot(row = row, column = column, columnSpan = columnSpan, rowSpan = rowSpan))
    }
    return BentoPlacement(slots = slots, rows = occupied.size)
}
