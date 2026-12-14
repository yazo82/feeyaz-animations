package com.feeyaz.animations.loaders

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/** The original is drawn at 45 x 90 CSS pixels; every dimension here is relative to that. */
private const val DesignWidth = 45f
private const val DesignBodyBottom = 70f

/**
 * One of the round bites. `x` and `y` are the circle centre in design pixels, `radius` its final
 * radius, and [start] / [end] the part of the cycle in which it grows from nothing to full size.
 */
private class Bite(
    val x: Float,
    val y: Float,
    val radius: Float,
    val start: Float,
    val end: Float,
)

/**
 * The original mask circle keeps 94% of its tile, so a hole is `0.47 * maskSize` wide at full
 * size. Mask positions are tile corners; the centres below add half a tile (17.5) to each.
 */
private val Bites = listOf(
    Bite(7.5f, 7.5f, 16.45f, 0.00f, 0.05f),
    Bite(32.5f, 3.5f, 16.45f, 0.05f, 0.10f),
    Bite(26.5f, 11.5f, 14.1f, 0.10f, 0.15f),
    Bite(5.5f, 26.5f, 14.1f, 0.15f, 0.20f),
    Bite(31.5f, 26.5f, 16.45f, 0.20f, 0.25f),
    Bite(40.5f, 44.5f, 16.45f, 0.25f, 0.30f),
    Bite(9.5f, 52.5f, 16.45f, 0.30f, 0.35f),
    Bite(22.5f, 35f, 66f, 0.35f, 0.40f),
)

/**
 * A popsicle that is eaten bite by bite from its top corner, then the bare stick fades and the
 * loop starts again.
 *
 * Adapted from the "Lovely Cougar" popsicle loader by mihocsaszilard on Uiverse
 * (https://uiverse.io/mihocsaszilard/lovely-cougar-22, MIT), a variation of om_6153's loader
 * (https://uiverse.io/om_6153/sour-pig-20, MIT). The original builds the popsicle from one
 * element with a two-stop `linear-gradient` and eats it with a stack of animated radial masks.
 * Here the body is a rounded path, each bite is a circle subtracted with
 * [PathOperation.Difference], and every radius is derived from a single looping clock.
 *
 * One deliberate change: the original's stick grows to 150x with no clipping, so on the web it
 * floods past its own box. In Compose the wipe stays inside the loader and fades out instead, so
 * the component can sit in any layout without painting over its neighbours.
 *
 * @param modifier Applied to the canvas.
 * @param width Width of the popsicle. The height is twice the width.
 * @param creamColor Left half of the body.
 * @param chocolateColor Right half of the body.
 * @param chocolateEdgeColor Dark shade at the right edge.
 * @param stickColor Wooden stick.
 * @param stickOutlineColor Outline behind the stick.
 * @param durationMillis Duration of one eat-and-restart cycle.
 */
@Composable
fun PopsicleLoader(
    modifier: Modifier = Modifier,
    width: Dp = 45.dp,
    creamColor: Color = Color(0xFFFAF8CF),
    chocolateColor: Color = Color(0xFF592704),
    chocolateEdgeColor: Color = Color(0xFF0A0400),
    stickColor: Color = Color(0xFFE0A267),
    stickOutlineColor: Color = Color(0xFF472000),
    durationMillis: Int = 6000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val cycle = scaledDurationMillis(durationMillis, speed)

    val progress = if (reducedMotion) {
        0.03f
    } else {
        val transition = rememberInfiniteTransition(label = "popsicle")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycle, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "popsicleCycle",
        )
        animated
    }

    Canvas(modifier.size(width, width * 2f)) {
        val scale = size.width / DesignWidth
        drawPopsicle(
            progress = progress,
            scale = scale,
            creamColor = creamColor,
            chocolateColor = chocolateColor,
            chocolateEdgeColor = chocolateEdgeColor,
            stickColor = stickColor,
            stickOutlineColor = stickOutlineColor,
        )
    }
}

private fun DrawScope.drawPopsicle(
    progress: Float,
    scale: Float,
    creamColor: Color,
    chocolateColor: Color,
    chocolateEdgeColor: Color,
    stickColor: Color,
    stickOutlineColor: Color,
) {
    val t = progress.coerceIn(0f, 1f)
    val fadeIn = (t / 0.02f).coerceIn(0f, 1f)
    val fadeOut = (1f - (t - 0.85f) / 0.15f).coerceIn(0f, 1f)
    val alpha = fadeIn * fadeOut

    val bodyPath = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(0f, 0f, DesignWidth * scale, DesignBodyBottom * scale),
                topLeft = CornerRadius(15f * scale),
                topRight = CornerRadius(15f * scale),
                bottomRight = CornerRadius(10f * scale),
                bottomLeft = CornerRadius(10f * scale),
            ),
        )
    }

    val eatenPath = Path().apply {
        addPath(bodyPath)
        Bites.forEach { bite ->
            // The original uses `ease-out` between its keyframes.
            val linear = ((t - bite.start) / (bite.end - bite.start)).coerceIn(0f, 1f)
            val reach = linear * (2f - linear)
            if (reach > 0f) {
                val radius = bite.radius * scale * reach
                val center = Offset(bite.x * scale, bite.y * scale)
                val hole = Path().apply {
                    addOval(Rect(center, radius))
                }
                op(this, hole, PathOperation.Difference)
            }
        }
    }

    drawPath(
        path = eatenPath,
        brush = Brush.horizontalGradient(
            0f to creamColor,
            0.5f to creamColor,
            0.5f to chocolateColor,
            0.8f to chocolateColor,
            // The original has a hard stop at 80%, then the dark edge to 100%.
            0.8f to chocolateEdgeColor,
            1f to chocolateEdgeColor,
            startX = 0f,
            endX = DesignWidth * scale,
        ),
        alpha = alpha,
    )

    val stickProgress = ((t - 0.5f) / 0.25f).coerceIn(0f, 1f)
    val stickScale = 1f + stickProgress * 1.2f
    val stickRotation = stickProgress * 45f
    val stickTint = lerp(stickColor, chocolateEdgeColor, stickProgress)
    val stickAlpha = alpha * (1f - ((t - 0.75f) / 0.1f).coerceIn(0f, 1f))
    val pivot = Offset(22.5f * scale, 67.5f * scale)

    rotate(degrees = stickRotation, pivot = pivot) {
        val stickWidth = 8f * scale * stickScale
        val stickHeight = 45f * scale * stickScale
        val topLeft = Offset(
            pivot.x - stickWidth / 2f,
            pivot.y - stickHeight / 2f,
        )
        drawRoundRect(
            color = stickOutlineColor,
            topLeft = Offset(topLeft.x + scale, topLeft.y + scale),
            size = Size(stickWidth, stickHeight),
            cornerRadius = CornerRadius(stickWidth / 2f),
            alpha = stickAlpha,
        )
        drawRoundRect(
            color = stickTint,
            topLeft = topLeft,
            size = Size(stickWidth, stickHeight),
            cornerRadius = CornerRadius(stickWidth / 2f),
            alpha = stickAlpha,
        )
    }
}
