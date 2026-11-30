package com.feeyaz.animations.loaders

import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Expanding rings that fade out as they grow, like sonar echoes.
 *
 * Adapted from the "Echo-Pulse" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * Every ring samples the same expansion phase with a fractional offset, so rings chase each
 * other outward without any per-ring animation state.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall diameter.
 * @param ringCount Number of concurrent rings, clamped to 1..5.
 * @param color Ring colour.
 * @param strokeWidth Ring stroke width.
 * @param durationMillis Time for one ring to travel from the centre to the edge.
 */
@Composable
fun EchoPulseLoader(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    ringCount: Int = 2,
    color: Color = AnimationDefaults.Accent,
    strokeWidth: Dp = 2.dp,
    durationMillis: Int = 1800,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = ringCount.coerceIn(1, 5)

    val progress = if (reducedMotion) {
        0.35f
    } else {
        val transition = rememberInfiniteTransition(label = "echoPulse")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(durationMillis, speed),
                    easing = LinearOutSlowInEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "echoProgress",
        )
        animated
    }

    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val maxRadius = this.size.minDimension / 2f - stroke / 2f

        for (index in 0 until count) {
            val phase = (progress + index.toFloat() / count) % 1f
            val radius = maxRadius * (0.15f + 0.85f * phase)
            val alpha = (1f - phase).coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                style = Stroke(width = stroke),
            )
        }
    }
}
