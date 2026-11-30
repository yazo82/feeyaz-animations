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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Concentric arcs spinning at different speeds and in alternating directions.
 *
 * Adapted from the "Tri-Arc" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * Each ring keeps its own linear rotation, and inner rings run faster and dimmer, so the
 * three arcs never settle into a repeating pattern.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall diameter.
 * @param ringCount Number of nested arcs, clamped to 1..4.
 * @param color Arc colour; alpha decreases toward the centre.
 * @param strokeWidth Arc stroke width.
 * @param arcDegrees Length of each arc in degrees, clamped to 10..300.
 * @param durationMillis Duration of the outermost ring's full revolution.
 */
@Composable
fun TriArcLoader(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    ringCount: Int = 3,
    color: Color = AnimationDefaults.Accent,
    strokeWidth: Dp = 3.dp,
    arcDegrees: Float = 90f,
    durationMillis: Int = 1200,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = ringCount.coerceIn(1, 4)

    val angles: List<Float> = if (reducedMotion) {
        List(count) { 0f }
    } else {
        val transition = rememberInfiniteTransition(label = "triArc")
        List(count) { index ->
            val direction = if (index % 2 == 0) 1f else -1f
            val ringMillis = (durationMillis * (1f - 0.25f * index)).toInt()
            val animated by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f * direction,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = scaledDurationMillis(ringMillis, speed),
                        easing = LinearEasing,
                    ),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "triArcAngle$index",
            )
            animated
        }
    }

    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val maxRadius = this.size.minDimension / 2f - stroke / 2f
        val step = maxRadius * 0.28f
        val sweep = arcDegrees.coerceIn(10f, 300f)

        angles.forEachIndexed { index, angle ->
            val radius = maxRadius - step * index
            if (radius <= stroke) return@forEachIndexed
            val alpha = (1f - index * 0.33f).coerceAtLeast(0.2f)
            rotate(degrees = angle, pivot = center) {
                drawArc(
                    color = color.copy(alpha = alpha),
                    startAngle = -sweep / 2f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }
}
