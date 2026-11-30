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
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * A ring of dots orbiting a faint track, with trailing alpha and a subtle size pulse.
 *
 * Everything is drawn in a single [Canvas] pass; the loader allocates no per-frame objects.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall diameter.
 * @param dotCount Number of orbiting dots, clamped to a readable range.
 * @param color Dot colour.
 * @param trailColor Halo colour behind each dot.
 * @param durationMillis Duration of one full orbit.
 * @param strokeWidth Width of the guide ring.
 */
@Composable
fun OrbitDotsLoader(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    dotCount: Int = 5,
    color: Color = AnimationDefaults.Accent,
    trailColor: Color = AnimationDefaults.AccentSecondary,
    durationMillis: Int = 1800,
    strokeWidth: Dp = 1.dp,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = dotCount.coerceIn(2, 12)

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "orbitDots")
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
            label = "orbitProgress",
        )
        animated
    }

    Canvas(modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = this.center
        val orbit = radius * 0.62f

        drawCircle(
            color = color.copy(alpha = 0.12f),
            radius = orbit,
            center = center,
            style = Stroke(width = strokeWidth.toPx()),
        )

        for (index in 0 until count) {
            val phase = (progress + index.toFloat() / count) % 1f
            val angle = phase * 2.0 * PI - PI / 2.0
            val dotRadius = radius * (0.08f + 0.08f * sin(phase * PI.toFloat()).toFloat())
            val alpha = 0.25f + 0.75f * (1f - phase)
            val position = Offset(
                x = center.x + cos(angle).toFloat() * orbit,
                y = center.y + sin(angle).toFloat() * orbit,
            )
            drawCircle(
                color = trailColor.copy(alpha = alpha * 0.22f),
                radius = dotRadius * 2f,
                center = position,
            )
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = dotRadius,
                center = position,
            )
        }
    }
}
