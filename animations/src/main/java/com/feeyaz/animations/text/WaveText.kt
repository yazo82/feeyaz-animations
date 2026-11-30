package com.feeyaz.animations.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.cos

/**
 * Letters ride a rolling sine wave, each one offset from the previous.
 *
 * Adapted from **Tidal-Type** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/wave-text-animation/)
 * library. The original runs one 1.3s `ease-in-out` keyframe per letter with a negative
 * `animation-delay` of 0.14s per index. That is a cosine sampled with a per-letter phase offset,
 * which is what this implementation evaluates in the layer phase.
 *
 * Letters are laid out individually, so the effect wraps naturally at any width. Spaces are
 * non-breaking so they keep their advance.
 *
 * @param text Copy to wave.
 * @param modifier Applied to the letter flow.
 * @param style Base text style for every letter.
 * @param color Colour of the letters.
 * @param amplitude Peak vertical travel above and below the baseline.
 * @param durationMillis Duration of one wave cycle.
 * @param letterDelayMillis Phase offset added per letter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaveText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 2.sp,
    ),
    color: Color = AnimationDefaults.AccentSecondary,
    amplitude: Dp = 7.dp,
    durationMillis: Int = 1300,
    letterDelayMillis: Int = 140,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val phase: State<Float> = if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val transition = rememberInfiniteTransition(label = "waveText")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(durationMillis, speed),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "waveTextPhase",
        )
    }

    val letters = remember(text) { text.toList() }
    val letterPhase = letterDelayMillis.toFloat() / durationMillis.coerceAtLeast(1)

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        letters.forEachIndexed { index, letter ->
            val offset = index * letterPhase
            BasicText(
                text = if (letter == ' ') "\u00A0" else letter.toString(),
                modifier = Modifier.graphicsLayer {
                    if (!reducedMotion) {
                        val angle = (phase.value + offset) * 2f * PI.toFloat()
                        translationY = amplitude.toPx() * cos(angle)
                    }
                },
                style = style.copy(color = color),
            )
        }
    }
}
