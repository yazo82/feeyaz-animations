package com.feeyaz.animations.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.launch
import kotlin.math.abs

private val LensInsetHorizontal = 4.dp
private val LensInsetVertical = 5.dp

private val GlintColors = listOf(
    Color(0xFF63DFFF),
    Color(0xFFFF78D2),
    Color(0xFFFFD66E),
    Color(0xFF8DF0FF),
)

/**
 * A pill tab bar whose selection is a thick lens of liquid glass.
 *
 * The lens glides between the labels on an under-damped spring. Its width and height follow the
 * distance left to its target, so it narrows to a rounder shape in flight and stretches back out
 * as it lands and wobbles. The lens is drawn in one Canvas pass behind the labels: a bright rim,
 * a frosted body with clipped inner shading, and coloured glint streaks that orbit the rim,
 * strongest while the lens moves and just after it lands. The lens can also be dragged; it scrubs
 * the nearest label and settles on release. Each label is exposed to accessibility services as a
 * selectable tab.
 *
 * Adapted from the "Glass Tabs" component by ScrollTide
 * (https://www.scrolltide.co/components#c-glass-tabs, proprietary, paid). Its source is not
 * published, so this is an independent Compose implementation written from the public
 * description and preview video. The web original refracts the track through a real glass lens;
 * here the refraction is approximated with concentric rim gradients, a clipped frosted body and
 * orbiting glints, without WebGL or backdrop sampling.
 *
 * @param items Labels for each tab.
 * @param selectedIndex Currently selected index.
 * @param onSelected Called with the newly selected index.
 * @param modifier Applied to the container.
 * @param trackColor Colour of the pill track behind the lens.
 * @param lensColor Main colour of the glass lens.
 * @param contentColor Colour of unselected labels.
 * @param selectedContentColor Colour of the label under the lens.
 * @param height Height of the control.
 * @param cornerRadius Corner radius of the track. It is clamped to half the height.
 */
@Composable
fun GlassTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    trackColor: Color = Color(0xFFD9DBD9),
    lensColor: Color = Color(0xFFF0F1EF),
    contentColor: Color = Color(0xFF8C9093),
    selectedContentColor: Color = Color(0xFF17191B),
    height: Dp = 56.dp,
    cornerRadius: Dp = 100.dp,
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val density = LocalDensity.current
    val shape = RoundedCornerShape(cornerRadius)

    val trackBrush = remember(trackColor) {
        Brush.verticalGradient(
            listOf(
                lerp(trackColor, Color.White, 0.28f),
                trackColor,
                lerp(trackColor, Color.Black, 0.06f),
            ),
        )
    }

    val glintAngle = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "glassTabsGlint")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(5200, speed),
                    easing = LinearEasing,
                ),
            ),
            label = "glassTabsGlintAngle",
        )
        angle
    }

    BoxWithConstraints(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(trackBrush)
            .border(1.dp, Color.White.copy(alpha = 0.72f), shape)
            .selectableGroup(),
    ) {
        val cellWidthPx = with(density) { (maxWidth / items.size).toPx() }
        val trackHeightPx = with(density) { height.toPx() }
        val targetCenterPx = cellWidthPx * (safeIndex + 0.5f)
        val animatedCenter = remember(cellWidthPx) { Animatable(targetCenterPx) }
        val glint = remember { Animatable(0f) }
        val firstPass = remember { mutableStateOf(true) }
        val firstGlint = remember { mutableStateOf(true) }
        var dragging by remember { mutableStateOf(false) }
        var dragCenterPx by remember { mutableFloatStateOf(targetCenterPx) }
        var dragNearest by remember { mutableIntStateOf(safeIndex) }
        val scope = rememberCoroutineScope()
        val currentOnSelected by rememberUpdatedState(onSelected)
        val springSpec: AnimationSpec<Float> = remember(reducedMotion) {
            if (reducedMotion) {
                tween(1)
            } else {
                spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
            }
        }

        LaunchedEffect(safeIndex, cellWidthPx) {
            if (firstPass.value) {
                firstPass.value = false
                return@LaunchedEffect
            }
            if (reducedMotion) {
                animatedCenter.snapTo(targetCenterPx)
            } else {
                animatedCenter.animateTo(targetCenterPx, springSpec)
            }
        }

        LaunchedEffect(safeIndex) {
            if (firstGlint.value) {
                firstGlint.value = false
                return@LaunchedEffect
            }
            if (!reducedMotion) {
                glint.snapTo(1f)
                glint.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = scaledDurationMillis(900, speed),
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }

        val minCenterPx = cellWidthPx * 0.5f
        val maxCenterPx = cellWidthPx * (items.size - 0.5f)
        val dragModifier = if (reducedMotion) {
            Modifier
        } else {
            Modifier.pointerInput(items.size, cellWidthPx, safeIndex) {
                val insetPx = LensInsetHorizontal.toPx()
                var grabOffset = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val current = if (dragging) dragCenterPx else animatedCenter.value
                        val halfWidth = cellWidthPx / 2f - insetPx
                        if (abs(offset.x - current) <= halfWidth) {
                            dragCenterPx = current
                            grabOffset = offset.x - current
                        } else {
                            dragCenterPx = offset.x.coerceIn(minCenterPx, maxCenterPx)
                            grabOffset = 0f
                        }
                        dragNearest = (dragCenterPx / cellWidthPx).toInt().coerceIn(0, items.lastIndex)
                        dragging = true
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragCenterPx = (change.position.x - grabOffset).coerceIn(minCenterPx, maxCenterPx)
                        dragNearest = (dragCenterPx / cellWidthPx).toInt().coerceIn(0, items.lastIndex)
                    },
                    onDragEnd = {
                        val targetIndex = dragNearest
                        val targetPx = cellWidthPx * (targetIndex + 0.5f)
                        scope.launch {
                            animatedCenter.snapTo(dragCenterPx)
                            dragging = false
                            if (targetIndex != safeIndex) {
                                currentOnSelected(targetIndex)
                            } else {
                                animatedCenter.animateTo(targetPx, springSpec)
                            }
                        }
                    },
                    onDragCancel = {
                        val targetPx = cellWidthPx * (safeIndex + 0.5f)
                        scope.launch {
                            animatedCenter.snapTo(dragCenterPx)
                            dragging = false
                            animatedCenter.animateTo(targetPx, springSpec)
                        }
                    },
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(dragModifier),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val lensCenter = if (dragging) dragCenterPx else animatedCenter.value
                val nearestCenter = cellWidthPx * (
                    if (dragging) dragNearest + 0.5f else safeIndex + 0.5f
                )
                val travel = (abs(lensCenter - nearestCenter) / cellWidthPx).coerceIn(0f, 1f)
                val restWidth = cellWidthPx - 2f * LensInsetHorizontal.toPx()
                val restHeight = trackHeightPx - 2f * LensInsetVertical.toPx()
                val lensWidth = restWidth * (1f - 0.42f * travel)
                val lensHeight = restHeight * (1f - 0.04f * travel)
                val radiusPx = cornerRadius.toPx().coerceAtMost(lensHeight / 2f)
                val glintAlpha = (0.24f + 0.55f * maxOf(travel, glint.value)).coerceAtMost(0.85f)
                drawLens(
                    center = Offset(lensCenter, trackHeightPx / 2f),
                    width = lensWidth,
                    height = lensHeight,
                    radius = radiusPx,
                    lensColor = lensColor,
                    glintAngle = glintAngle,
                    glintAlpha = glintAlpha,
                )
            }

            val displayIndex = if (dragging) dragNearest else safeIndex
            Row(Modifier.fillMaxSize()) {
                items.forEachIndexed { index, label ->
                    val selected = index == displayIndex
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) selectedContentColor else contentColor,
                        animationSpec = tween(scaledDurationMillis(180, speed)),
                        label = "glassTabLabel$index",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { currentOnSelected(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = label,
                            style = TextStyle(
                                color = labelColor,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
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

private fun DrawScope.drawLens(
    center: Offset,
    width: Float,
    height: Float,
    radius: Float,
    lensColor: Color,
    glintAngle: Float,
    glintAlpha: Float,
) {
    val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
    val lensSize = Size(width, height)
    val corner = CornerRadius(radius, radius)
    val drop = 2.5.dp.toPx()

    // Soft contact shadow: stacked rounded rects stand in for a blur layer.
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.06f),
        topLeft = Offset(topLeft.x - drop * 0.3f, topLeft.y + drop * 1.5f),
        size = Size(width + drop * 0.6f, height + drop * 0.3f),
        cornerRadius = CornerRadius(radius + drop * 0.3f, radius + drop * 0.3f),
    )
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.10f),
        topLeft = Offset(topLeft.x + drop * 0.2f, topLeft.y + drop),
        size = Size(width - drop * 0.4f, height),
        cornerRadius = corner,
    )

    // Frosted body: bright top, tinted middle, slightly darker foot.
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White,
                lensColor,
                lerp(lensColor, Color(0xFF8D9399), 0.20f),
            ),
            startY = topLeft.y,
            endY = topLeft.y + height,
        ),
        topLeft = topLeft,
        size = lensSize,
        cornerRadius = corner,
    )

    // Inner shading and caustic light, clipped to the lens outline.
    val lensPath = Path().apply {
        addRoundRect(RoundRect(Rect(topLeft, lensSize), corner))
    }
    clipPath(lensPath) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.07f),
                0.18f to Color.Transparent,
                0.70f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.10f),
                startY = topLeft.y,
                endY = topLeft.y + height,
            ),
            topLeft = topLeft,
            size = lensSize,
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.55f),
                    Color.Transparent,
                ),
                startX = topLeft.x + width * 0.15f,
                endX = topLeft.x + width * 0.85f,
            ),
            topLeft = Offset(topLeft.x + width * 0.15f, topLeft.y + height * 0.74f),
            size = Size(width * 0.7f, height * 0.34f),
        )
    }

    // Bright rim and a faint inner edge that gives it thickness.
    val rimWidth = 1.4.dp.toPx()
    val rimInset = rimWidth / 2f
    val rimTopLeft = Offset(topLeft.x + rimInset, topLeft.y + rimInset)
    val rimSize = Size(width - rimWidth, height - rimWidth)
    val rimCorner = CornerRadius(
        (radius - rimInset).coerceAtLeast(0f),
        (radius - rimInset).coerceAtLeast(0f),
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color.White,
            0.5f to Color.White.copy(alpha = 0.82f),
            1f to Color.White.copy(alpha = 0.68f),
            startY = rimTopLeft.y,
            endY = rimTopLeft.y + rimSize.height,
        ),
        topLeft = rimTopLeft,
        size = rimSize,
        cornerRadius = rimCorner,
        style = Stroke(rimWidth),
    )
    val innerInset = rimWidth * 2.2f
    drawRoundRect(
        color = Color(0xFF6F757B).copy(alpha = 0.16f),
        topLeft = Offset(topLeft.x + innerInset, topLeft.y + innerInset),
        size = Size(width - innerInset * 2f, height - innerInset * 2f),
        cornerRadius = CornerRadius(
            (radius - innerInset).coerceAtLeast(0f),
            (radius - innerInset).coerceAtLeast(0f),
        ),
        style = Stroke(0.7.dp.toPx()),
    )

    // Rainbow glints: coloured streaks orbiting the rim path.
    if (glintAlpha > 0.01f) {
        val rimPath = Path().apply {
            addRoundRect(RoundRect(Rect(rimTopLeft, rimSize), rimCorner))
        }
        val measure = PathMeasure()
        measure.setPath(rimPath, false)
        val length = measure.length
        if (length > 0f) {
            val phase = (glintAngle / 360f) * length
            val segmentLength = length * 0.10f
            GlintColors.forEachIndexed { index, color ->
                val start = (phase + length * index / GlintColors.size) % length
                val segment = Path()
                val end = start + segmentLength
                if (end <= length) {
                    measure.getSegment(start, end, segment, true)
                } else {
                    measure.getSegment(start, length, segment, true)
                    measure.getSegment(0f, end - length, segment, true)
                }
                drawPath(
                    path = segment,
                    color = color,
                    alpha = glintAlpha * 0.30f,
                    style = Stroke(width = rimWidth * 3f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = segment,
                    color = color,
                    alpha = glintAlpha,
                    style = Stroke(width = rimWidth, cap = StrokeCap.Round),
                )
            }
        }
    }
}
