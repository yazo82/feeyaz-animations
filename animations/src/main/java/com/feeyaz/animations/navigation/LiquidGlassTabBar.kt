package com.feeyaz.animations.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min

private val LensInsetHorizontal = 4.dp
private val LensInsetVertical = 4.dp

/** One tab in a [LiquidGlassTabBar]. */
data class LiquidGlassTab(
    val value: String,
    val label: String,
    val icon: (@Composable (Color) -> Unit)? = null,
    val enabled: Boolean = true,
)

/** Size presets for [LiquidGlassTabBar]: bar height, icon size and label size. */
enum class LiquidGlassTabBarSize(
    internal val height: Dp,
    internal val iconOnlyHeight: Dp,
    internal val iconSize: Dp,
    internal val labelSize: TextUnit,
) {
    Sm(height = 48.dp, iconOnlyHeight = 40.dp, iconSize = 18.dp, labelSize = 9.5.sp),
    Md(height = 58.dp, iconOnlyHeight = 48.dp, iconSize = 22.dp, labelSize = 11.sp),
    Lg(height = 68.dp, iconOnlyHeight = 56.dp, iconSize = 25.dp, labelSize = 12.sp),
}

/** Glass colour scheme of [LiquidGlassTabBar]. */
enum class LiquidGlassTone { Dark, Light }

/**
 * A floating bottom tab bar whose selected tab is marked by a sliding lens of liquid glass.
 *
 * Tap a tab and the lens travels to it on a spring that does not overshoot. While it moves, or
 * while it is held under a finger, the lens swells and enlarges the icon beneath it, capped by
 * [swell] and [magnify]. Drag the lens to scrub along the bar; it lands on the nearest enabled
 * tab when released. With a hardware keyboard, the arrow keys, Home and End move the selection.
 * Reduced motion snaps the lens and turns off the swell.
 *
 * The bar and lens are painted in one Canvas pass. The web original samples and bends the page
 * behind the bar with an SVG displacement filter; a Compose component cannot sample arbitrary
 * sibling content, so the refraction is approximated with bright rim gradients, side caustics on
 * the lens and a darker glass foot, scaled by [refraction]. The lens stays clearer than the bar
 * while [frost] frosts the track.
 *
 * Independent native Compose re-implementation of the documented behaviour of the
 * [Liquid Glass Tab Bar](https://ui.wensity.com/components/liquid-glass-tab-bar) by Wensity UI; no
 * source code is copied.
 *
 * @param tabs Tabs, left to right. Three to five read best.
 * @param value Value of the selected tab. Pair it with [onValueChange].
 * @param onValueChange Called with a tab's value when a tap, a drag or a key selects it.
 * @param modifier Applied to the bar container.
 * @param size Preset for bar height, icon size and label size.
 * @param tone Dark glass with light icons, or light glass with dark icons.
 * @param accent Colour of the icon and label under the lens.
 * @param showLabels Show the text under each icon. Off leaves a shorter icon-only bar that keeps
 * the labels for screen readers.
 * @param drag Let the lens be pressed and dragged along the bar.
 * @param magnify How much the moving lens enlarges the icon under it, from 0 to 1.
 * @param refraction How strongly the rims of the bar and lens catch light, from 0 to 1.
 * @param frost Frost on the bar, from 0 (clear) to 1. The lens always stays clear.
 * @param swell How much the lens grows while it travels or is held, from 0 to 1.
 * @param label Accessible name of the tab list.
 */
@Composable
fun LiquidGlassTabBar(
    tabs: List<LiquidGlassTab>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: LiquidGlassTabBarSize = LiquidGlassTabBarSize.Md,
    tone: LiquidGlassTone = LiquidGlassTone.Dark,
    accent: Color = Color(0xFF0A84FF),
    showLabels: Boolean = true,
    drag: Boolean = true,
    magnify: Float = 0.5f,
    refraction: Float = 0.7f,
    frost: Float = 0.2f,
    swell: Float = 0.5f,
    label: String = "Tabs",
) {
    if (tabs.isEmpty()) return
    val selectedIndex = tabs.indexOfFirst { it.value == value }.let { if (it >= 0) it else 0 }
    val dark = tone == LiquidGlassTone.Dark
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val magnifyAmount = magnify.coerceIn(0f, 1f)
    val refractionAmount = refraction.coerceIn(0f, 1f)
    val frostAmount = frost.coerceIn(0f, 1f)
    val swellAmount = swell.coerceIn(0f, 1f)
    val barHeight = if (showLabels) size.height else size.iconOnlyHeight
    val barShape = RoundedCornerShape(percent = 50)

    val currentTabs by rememberUpdatedState(tabs)
    val currentIndex by rememberUpdatedState(selectedIndex)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    val unselectedColor = if (dark) {
        Color.White.copy(alpha = 0.80f)
    } else {
        Color(0xFF17191C).copy(alpha = 0.76f)
    }

    val lensSpring: AnimationSpec<Float> = remember(reducedMotion) {
        if (reducedMotion) {
            tween(1)
        } else {
            spring<Float>(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow)
        }
    }

    val keyHandler: (KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            val step = when (event.key) {
                Key.DirectionLeft -> if (layoutDirection == LayoutDirection.Rtl) 1 else -1
                Key.DirectionRight -> if (layoutDirection == LayoutDirection.Rtl) -1 else 1
                else -> 0
            }
            val target = when {
                step != 0 -> nextEnabledIndex(tabs, selectedIndex, step)
                event.key == Key.MoveHome -> tabs.indexOfFirst { it.enabled }
                event.key == Key.MoveEnd -> tabs.indexOfLast { it.enabled }
                else -> -2
            }
            if (target == -2) {
                false
            } else {
                if (target >= 0 && target != selectedIndex) {
                    currentOnValueChange(tabs[target].value)
                }
                true
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .height(barHeight)
            .shadow(
                elevation = if (dark) 18.dp else 14.dp,
                shape = barShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = if (dark) 0.55f else 0.25f),
                spotColor = Color.Black.copy(alpha = if (dark) 0.55f else 0.25f),
            )
            .onPreviewKeyEvent(keyHandler)
            .selectableGroup()
            .semantics { if (label.isNotEmpty()) contentDescription = label },
    ) {
        val cellWidthPx = with(density) { (maxWidth / tabs.size).toPx() }
        val targetCenterPx = cellWidthPx * (selectedIndex + 0.5f)
        val lensCenter = remember(cellWidthPx) { Animatable(targetCenterPx) }
        var dragging by remember { mutableStateOf(false) }
        var dragCenterPx by remember { mutableFloatStateOf(targetCenterPx) }
        var dragNearest by remember { mutableIntStateOf(selectedIndex) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(targetCenterPx, cellWidthPx, reducedMotion) {
            if (reducedMotion) {
                lensCenter.snapTo(targetCenterPx)
            } else {
                lensCenter.animateTo(targetCenterPx, lensSpring)
            }
        }

        val dragModifier = if (!drag) {
            Modifier
        } else {
            Modifier.pointerInput(cellWidthPx) {
                val insetPx = LensInsetHorizontal.toPx()
                var grabOffset = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val list = currentTabs
                        val active = if (dragging) dragCenterPx else lensCenter.value
                        val half = cellWidthPx / 2f - insetPx
                        if (abs(offset.x - active) <= half) {
                            dragCenterPx = active
                            grabOffset = offset.x - active
                            dragNearest = nearestEnabledIndex(list, cellWidthPx, active, currentIndex)
                            dragging = true
                        }
                    },
                    onHorizontalDrag = { change, _ ->
                        if (dragging) {
                            change.consume()
                            val minCenter = cellWidthPx * 0.5f
                            val maxCenter = cellWidthPx * (currentTabs.size - 0.5f)
                            dragCenterPx = (change.position.x - grabOffset)
                                .coerceIn(minCenter, maxCenter)
                            dragNearest = nearestEnabledIndex(
                                currentTabs,
                                cellWidthPx,
                                dragCenterPx,
                                currentIndex,
                            )
                        }
                    },
                    onDragEnd = {
                        if (dragging) {
                            val list = currentTabs
                            val startPx = dragCenterPx
                            val targetIndex = nearestEnabledIndex(list, cellWidthPx, startPx, currentIndex)
                            val targetPx = cellWidthPx * (targetIndex + 0.5f)
                            val previousIndex = currentIndex
                            scope.launch {
                                lensCenter.snapTo(startPx)
                                dragging = false
                                if (targetIndex != previousIndex) {
                                    currentOnValueChange(list[targetIndex].value)
                                }
                                lensCenter.animateTo(targetPx, lensSpring)
                            }
                        }
                    },
                    onDragCancel = {
                        if (dragging) {
                            val startPx = dragCenterPx
                            val targetPx = cellWidthPx * (currentIndex + 0.5f)
                            scope.launch {
                                lensCenter.snapTo(startPx)
                                dragging = false
                                lensCenter.animateTo(targetPx, lensSpring)
                            }
                        }
                    },
                )
            }
        }

        val lensX = if (dragging) dragCenterPx else lensCenter.value
        val nearestIndex = nearestEnabledIndex(tabs, cellWidthPx, lensX, selectedIndex)
        val nearestCenterPx = cellWidthPx * (nearestIndex + 0.5f)
        val travel = abs(lensX - nearestCenterPx) / cellWidthPx
        val rawActivity = if (dragging) 1f else (travel * 2f).coerceIn(0f, 1f)
        val activity by animateFloatAsState(
            targetValue = if (reducedMotion) 0f else rawActivity,
            animationSpec = if (reducedMotion) {
                tween(1)
            } else {
                spring<Float>(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow)
            },
            label = "liquidGlassActivity",
        )
        val displayIndex = if (dragging) dragNearest else selectedIndex

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(dragModifier),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val widthPx = this.size.width
                val heightPx = this.size.height
                drawGlassTrack(
                    widthPx = widthPx,
                    heightPx = heightPx,
                    dark = dark,
                    frost = frostAmount,
                    refraction = refractionAmount,
                )
                val insetX = LensInsetHorizontal.toPx()
                val insetY = LensInsetVertical.toPx()
                val currentLensX = (if (dragging) dragCenterPx else lensCenter.value)
                val baseWidth = cellWidthPx - 2f * insetX
                val baseHeight = heightPx - 2f * insetY
                val grow = activity.coerceIn(0f, 1f)
                val lensWidth = min(
                    widthPx - 2.dp.toPx(),
                    baseWidth * (1f + 0.16f * swellAmount * grow),
                )
                val lensHeight = min(
                    heightPx - 2.dp.toPx(),
                    baseHeight * (1f + 0.20f * swellAmount * grow),
                )
                val margin = 1.dp.toPx()
                val lensCx = currentLensX.coerceIn(
                    lensWidth / 2f + margin,
                    widthPx - lensWidth / 2f - margin,
                )
                drawGlassLens(
                    center = Offset(lensCx, heightPx / 2f),
                    width = lensWidth,
                    height = lensHeight,
                    radius = lensHeight / 2f,
                    dark = dark,
                    refraction = refractionAmount,
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    key(tab.value) {
                        val highlighted = index == displayIndex
                        val targetColor = when {
                            !tab.enabled -> unselectedColor.copy(alpha = unselectedColor.alpha * 0.38f)
                            highlighted -> accent
                            else -> unselectedColor
                        }
                        val itemColor by animateColorAsState(
                            targetValue = targetColor,
                            animationSpec = tween(scaledDurationMillis(170, speed)),
                            label = "liquidGlassTabColor$index",
                        )
                        val tabCenterPx = cellWidthPx * (index + 0.5f)
                        val proximity = (1f - abs(lensX - tabCenterPx) / cellWidthPx)
                            .coerceIn(0f, 1f)
                        val iconScale = 1f + 0.5f * magnifyAmount * activity * proximity * proximity
                        val labelVisible = showLabels || tab.icon == null

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = index == selectedIndex,
                                    enabled = tab.enabled,
                                    role = Role.Tab,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { currentOnValueChange(tab.value) },
                                )
                                .semantics {
                                    if (!showLabels) contentDescription = tab.label
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                tab.icon?.let { icon ->
                                    Box(
                                        modifier = Modifier
                                            .size(size.iconSize)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        icon(itemColor)
                                    }
                                }
                                if (labelVisible) {
                                    if (tab.icon != null) {
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    BasicText(
                                        text = tab.label,
                                        style = TextStyle(
                                            color = itemColor,
                                            fontSize = size.labelSize,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = FontFamily.SansSerif,
                                            letterSpacing = 0.1.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun nextEnabledIndex(
    tabs: List<LiquidGlassTab>,
    from: Int,
    step: Int,
): Int {
    var index = from + step
    while (index in tabs.indices) {
        if (tabs[index].enabled) return index
        index += step
    }
    return from
}

/** Index of the enabled tab whose centre is nearest to [x], or [fallback] when none is enabled. */
private fun nearestEnabledIndex(
    tabs: List<LiquidGlassTab>,
    cellWidthPx: Float,
    x: Float,
    fallback: Int,
): Int {
    var best = -1
    var bestDistance = Float.MAX_VALUE
    for (index in tabs.indices) {
        if (!tabs[index].enabled) continue
        val distance = abs(x - cellWidthPx * (index + 0.5f))
        if (distance < bestDistance) {
            bestDistance = distance
            best = index
        }
    }
    return if (best >= 0) best else fallback
}

/**
 * Paints the pill track: translucent tinted body, frost veil, a gloss cap and rim light. The rim
 * glow and side bands stand in for the refraction of the original's backdrop filter.
 */
private fun DrawScope.drawGlassTrack(
    widthPx: Float,
    heightPx: Float,
    dark: Boolean,
    frost: Float,
    refraction: Float,
) {
    val radius = heightPx / 2f
    val corner = CornerRadius(radius, radius)
    val trackSize = Size(widthPx, heightPx)
    val topBase = if (dark) Color(0xFF2C2C31) else Color(0xFFFFFFFF)
    val bottomBase = if (dark) Color(0xFF0D0D10) else Color(0xFFE3E6EB)
    val topAlpha = if (dark) lerp(0.46f, 0.82f, frost) else lerp(0.42f, 0.86f, frost)
    val bottomAlpha = if (dark) lerp(0.60f, 0.90f, frost) else lerp(0.36f, 0.80f, frost)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                topBase.copy(alpha = topAlpha),
                bottomBase.copy(alpha = bottomAlpha),
            ),
            startY = 0f,
            endY = heightPx,
        ),
        size = trackSize,
        cornerRadius = corner,
    )

    val trackPath = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, trackSize), corner))
    }
    clipPath(trackPath) {
        val veil = if (dark) lerp(0.02f, 0.12f, frost) else lerp(0.10f, 0.38f, frost)
        drawRect(Color.White.copy(alpha = veil), size = trackSize)
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (dark) 0.20f else 0.52f),
                0.44f to Color.Transparent,
                startY = 0f,
                endY = heightPx,
            ),
            size = trackSize,
        )
        if (refraction > 0.01f) {
            val band = widthPx * 0.07f
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.White.copy(alpha = 0.22f * refraction),
                    1f to Color.Transparent,
                    startX = 0f,
                    endX = band,
                ),
                topLeft = Offset.Zero,
                size = Size(band, heightPx),
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    1f to Color.White.copy(alpha = 0.16f * refraction),
                    startX = widthPx - band,
                    endX = widthPx,
                ),
                topLeft = Offset(widthPx - band, 0f),
                size = Size(band, heightPx),
            )
            val foot = heightPx * 0.45f
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to Color.Black.copy(
                        alpha = (if (dark) 0.30f else 0.12f) * refraction,
                    ),
                    startY = heightPx - foot,
                    endY = heightPx,
                ),
                topLeft = Offset(0f, heightPx - foot),
                size = Size(widthPx, foot),
            )
        }
    }

    val rimWidth = 1.1.dp.toPx()
    val rimInset = rimWidth / 2f
    val rimTop = if (dark) lerp(0.22f, 0.62f, refraction) else lerp(0.50f, 0.92f, refraction)
    val rimBottom = if (dark) lerp(0.08f, 0.26f, refraction) else lerp(0.20f, 0.42f, refraction)
    val rimRadius = (radius - rimInset).coerceAtLeast(0f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = rimTop),
            0.5f to Color.White.copy(alpha = (rimTop + rimBottom) * 0.45f),
            1f to Color.White.copy(alpha = rimBottom),
            startY = 0f,
            endY = heightPx,
        ),
        topLeft = Offset(rimInset, rimInset),
        size = Size(widthPx - rimWidth, heightPx - rimWidth),
        cornerRadius = CornerRadius(rimRadius, rimRadius),
        style = Stroke(rimWidth),
    )
}

/**
 * Paints the clear lens: a bright body, side caustics and gloss clipped to the pill, a thick rim
 * and a faint hairline that lifts it off the frosted bar.
 */
private fun DrawScope.drawGlassLens(
    center: Offset,
    width: Float,
    height: Float,
    radius: Float,
    dark: Boolean,
    refraction: Float,
) {
    val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
    val lensSize = Size(width, height)
    val corner = CornerRadius(radius, radius)

    drawRoundRect(
        color = Color.Black.copy(alpha = if (dark) 0.28f else 0.16f),
        topLeft = Offset(topLeft.x + 0.5.dp.toPx(), topLeft.y + 1.5.dp.toPx()),
        size = lensSize,
        cornerRadius = corner,
    )

    val bodyTop = if (dark) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.88f)
    val bodyMid = if (dark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.64f)
    val bodyBottom = if (dark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.74f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(bodyTop, bodyMid, bodyBottom),
            startY = topLeft.y,
            endY = topLeft.y + height,
        ),
        topLeft = topLeft,
        size = lensSize,
        cornerRadius = corner,
    )

    val lensPath = Path().apply {
        addRoundRect(RoundRect(Rect(topLeft, lensSize), corner))
    }
    clipPath(lensPath) {
        val bend = 0.35f + 0.65f * refraction
        val sideWidth = width * 0.20f
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = (if (dark) 0.38f else 0.62f) * bend),
                    Color.Transparent,
                ),
                startX = topLeft.x,
                endX = topLeft.x + sideWidth,
            ),
            topLeft = Offset(topLeft.x, topLeft.y + height * 0.06f),
            size = Size(sideWidth, height * 0.88f),
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = (if (dark) 0.26f else 0.50f) * bend),
                    Color.Transparent,
                ),
                startX = topLeft.x + width - sideWidth,
                endX = topLeft.x + width,
            ),
            topLeft = Offset(topLeft.x + width - sideWidth, topLeft.y + height * 0.06f),
            size = Size(sideWidth, height * 0.88f),
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.30f),
                    Color.Transparent,
                ),
                startX = topLeft.x + width * 0.12f,
                endX = topLeft.x + width * 0.88f,
            ),
            topLeft = Offset(topLeft.x + width * 0.12f, topLeft.y + height * 0.02f),
            size = Size(width * 0.76f, height * 0.36f),
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.16f),
                    Color.Transparent,
                ),
                startX = topLeft.x + width * 0.2f,
                endX = topLeft.x + width * 0.8f,
            ),
            topLeft = Offset(topLeft.x + width * 0.2f, topLeft.y + height * 0.72f),
            size = Size(width * 0.6f, height * 0.24f),
        )
    }

    val rimWidth = 1.3.dp.toPx()
    val rimInset = rimWidth / 2f
    val rimRadius = (radius - rimInset).coerceAtLeast(0f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.98f),
            0.5f to Color.White.copy(alpha = 0.72f),
            1f to Color.White.copy(alpha = 0.52f),
            startY = topLeft.y,
            endY = topLeft.y + height,
        ),
        topLeft = Offset(topLeft.x + rimInset, topLeft.y + rimInset),
        size = Size(width - rimWidth, height - rimWidth),
        cornerRadius = CornerRadius(rimRadius, rimRadius),
        style = Stroke(rimWidth),
    )
    drawRoundRect(
        color = if (dark) Color.Black.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.08f),
        topLeft = topLeft,
        size = lensSize,
        cornerRadius = corner,
        style = Stroke(0.7.dp.toPx()),
    )
}
