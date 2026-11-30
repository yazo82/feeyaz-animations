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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Each letter refracts a different band of the spectrum, and the bands drift.
 *
 * Adapted from **Prisma** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/rainbow-text-animation/)
 * library. CSS applies a `hue-rotate` filter of 42 degrees per letter and animates a further 360
 * degrees over 2.4s, with a 0.1s negative delay per index. Here each letter's hue is computed
 * directly from its index and the cycle position, so no filter layer is needed.
 *
 * @param text Copy to colour.
 * @param modifier Applied to the letter flow.
 * @param style Base text style for every letter.
 * @param baseHue Starting hue in degrees, matching the original's pink.
 * @param hueStep Degrees of hue added per letter.
 * @param saturation Saturation of every letter.
 * @param value Brightness of every letter.
 * @param durationMillis Duration of one full hue rotation.
 * @param letterDelayMillis Phase offset added per letter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RainbowText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 2.sp,
    ),
    baseHue: Float = 340f,
    hueStep: Float = 42f,
    saturation: Float = 0.82f,
    value: Float = 1f,
    durationMillis: Int = 2400,
    letterDelayMillis: Int = 100,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "rainbowText")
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
            label = "rainbowHue",
        )
        animated
    }

    val letters = remember(text) { text.toList() }
    val letterPhase = letterDelayMillis.toFloat() / durationMillis.coerceAtLeast(1)

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        letters.forEachIndexed { index, letter ->
            val hue = (baseHue + index * hueStep + 360f * (progress + index * letterPhase)) % 360f
            BasicText(
                text = if (letter == ' ') "\u00A0" else letter.toString(),
                style = style.copy(
                    color = Color.hsv(if (hue < 0f) hue + 360f else hue, saturation, value),
                ),
            )
        }
    }
}
