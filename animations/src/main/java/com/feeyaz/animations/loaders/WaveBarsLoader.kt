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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.sin

/**
 * A row of rounded bars that breathe like an audio meter.
 *
 * Each bar samples the same phase with a small per-bar offset, producing a travelling wave.
 * Set [playing] to false to freeze a still waveform, which is useful for paused UI.
 *
 * @param modifier Applied to the canvas.
 * @param barCount Number of bars.
 * @param height Height of the tallest possible bar.
 * @param barWidth Width of each bar.
 * @param gap Space between bars.
 * @param color Bottom colour of the bar gradient.
 * @param highlightColor Top colour of the bar gradient.
 * @param playing Whether the wave animates.
 * @param durationMillis Duration of one wave cycle.
 */
@Composable
fun WaveBarsLoader(
    modifier: Modifier = Modifier,
    barCount: Int = 7,
    height: Dp = 56.dp,
    barWidth: Dp = 6.dp,
    gap: Dp = 5.dp,
    color: Color = AnimationDefaults.Accent,
    highlightColor: Color = AnimationDefaults.AccentSecondary,
    playing: Boolean = true,
    durationMillis: Int = 1200,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val count = barCount.coerceIn(2, 24)

    val progress = if (!playing || reducedMotion) {
        0.2f
    } else {
        val transition = rememberInfiniteTransition(label = "waveBars")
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
            label = "waveProgress",
        )
        animated
    }

    val totalWidth = barWidth * count + gap * (count - 1)
    Canvas(modifier.width(totalWidth).height(height)) {
        val barWidthPx = barWidth.toPx()
        val step = this.size.width / count
        val brush = Brush.verticalGradient(listOf(highlightColor, color))
        val phase = progress * 2.0 * PI

        for (index in 0 until count) {
            val wave = (sin(phase + index * 0.7) + 1.0) / 2.0
            val barHeight = this.size.height * (0.22f + 0.78f * wave.toFloat())
            val left = index * step + (step - barWidthPx) / 2f
            drawRoundRect(
                brush = brush,
                topLeft = Offset(left, this.size.height - barHeight),
                size = Size(barWidthPx, barHeight),
                cornerRadius = CornerRadius(barWidthPx / 2f),
            )
        }
    }
}
