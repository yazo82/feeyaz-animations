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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * A radar dish: a conic sweep fades in behind a bright leading edge inside a static ring.
 *
 * Adapted from the "Radar-X" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * The whole disc is painted with a sweep gradient that is transparent for most of the circle
 * and ramps up to the ink colour at the leading edge; rotating that brush produces the sweep.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall diameter.
 * @param color Sweep and centre-dot colour.
 * @param trackColor Ring outline colour. Defaults to [color] at 35% alpha.
 * @param sweepFraction Share of the circle covered by the visible wedge, clamped to 0.05..0.95.
 * @param strokeWidth Ring outline width.
 * @param showCenterDot Draw the small hub dot.
 * @param durationMillis Duration of one full revolution.
 */
@Composable
fun RadarSweepLoader(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    color: Color = AnimationDefaults.AccentSecondary,
    trackColor: Color? = null,
    sweepFraction: Float = 0.3f,
    strokeWidth: Dp = 1.dp,
    showCenterDot: Boolean = true,
    durationMillis: Int = 1800,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val track = trackColor ?: color.copy(alpha = 0.35f)

    val progress = if (reducedMotion) {
        0.18f
    } else {
        val transition = rememberInfiniteTransition(label = "radarSweep")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(durationMillis, speed),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "radarProgress",
        )
        animated
    }

    Canvas(modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val stroke = strokeWidth.toPx()
        val span = sweepFraction.coerceIn(0.05f, 0.95f)

        rotate(degrees = progress * 360f, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    0f to Color.Transparent,
                    (1f - span) to Color.Transparent,
                    1f to color,
                    center = center,
                ),
                radius = radius,
            )
        }

        drawCircle(
            color = track,
            radius = radius - stroke / 2f,
            style = Stroke(width = stroke),
        )

        if (showCenterDot) {
            drawCircle(color = color, radius = radius * 0.09f)
        }
    }
}
