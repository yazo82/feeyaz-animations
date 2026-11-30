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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dots arranged on a wheel that turns as one, fading around the rim like a ferris wheel.
 *
 * Adapted from the "Ferris-4" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * The original has four fixed dots; this version generalises to any count with an even
 * angular spread and a trailing alpha ramp.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall diameter of the wheel.
 * @param dotCount Number of dots, clamped to 2..10.
 * @param dotSize Diameter of each dot.
 * @param color Dot colour; alpha ramps down around the rim.
 * @param durationMillis Duration of one full revolution.
 */
@Composable
fun FerrisDotsLoader(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    dotCount: Int = 4,
    dotSize: Dp = 12.dp,
    color: Color = AnimationDefaults.Accent,
    durationMillis: Int = 2200,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = dotCount.coerceIn(2, 10)

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "ferrisDots")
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
            label = "ferrisProgress",
        )
        animated
    }

    Canvas(modifier.size(size)) {
        val dotRadius = dotSize.toPx() / 2f
        val orbit = this.size.minDimension / 2f - dotRadius

        rotate(degrees = progress * 360f, pivot = center) {
            for (index in 0 until count) {
                val angle = (-90.0 + index * 360.0 / count) * PI / 180.0
                val alpha = 1f - index * (0.8f / count)
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = dotRadius,
                    center = Offset(
                        x = center.x + cos(angle).toFloat() * orbit,
                        y = center.y + sin(angle).toFloat() * orbit,
                    ),
                )
            }
        }
    }
}
