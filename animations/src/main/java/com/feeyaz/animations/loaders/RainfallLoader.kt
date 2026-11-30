package com.feeyaz.animations.loaders

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Short vertical streaks that fall through a clipped column, fading in and out.
 *
 * Adapted from the "Rainfall" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * Drops share one linear progress value offset by index, and opacity ramps up over the
 * first 15% of the fall and down over the last 15%, exactly as in the original keyframes.
 *
 * @param modifier Applied to the canvas.
 * @param width Width of the rain column.
 * @param height Height of the rain column.
 * @param dropCount Number of concurrent drops, clamped to 1..8.
 * @param dropWidth Width of each streak.
 * @param dropLength Length of each streak.
 * @param color Streak colour.
 * @param durationMillis Time for one drop to cross the column.
 */
@Composable
fun RainfallLoader(
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
    height: Dp = 64.dp,
    dropCount: Int = 3,
    dropWidth: Dp = 3.dp,
    dropLength: Dp = 16.dp,
    color: Color = AnimationDefaults.AccentSecondary,
    durationMillis: Int = 1100,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = dropCount.coerceIn(1, 8)

    val progress = if (reducedMotion) {
        0.4f
    } else {
        val transition = rememberInfiniteTransition(label = "rainfall")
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
            label = "rainProgress",
        )
        animated
    }

    Canvas(modifier.clipToBounds().width(width).height(height)) {
        val streakWidth = dropWidth.toPx()
        val streakLength = dropLength.toPx()
        val column = this.size.width / count
        val travel = this.size.height + streakLength

        for (index in 0 until count) {
            val phase = (progress + index.toFloat() / count) % 1f
            val alpha = when {
                phase < 0.15f -> phase / 0.15f
                phase > 0.85f -> (1f - phase) / 0.15f
                else -> 1f
            }
            val x = column * (index + 0.5f)
            val y = -streakLength + travel * phase
            drawRoundRect(
                color = color.copy(alpha = alpha.coerceIn(0f, 1f)),
                topLeft = Offset(x - streakWidth / 2f, y),
                size = Size(streakWidth, streakLength),
                cornerRadius = CornerRadius(streakWidth / 2f),
            )
        }
    }
}
