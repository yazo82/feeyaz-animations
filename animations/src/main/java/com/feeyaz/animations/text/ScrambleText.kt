package com.feeyaz.animations.text

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.delay

/**
 * Scrambled glyphs decode into the word, hold, then scramble again.
 *
 * Adapted from **Cipher** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/text-scramble-effect/)
 * library. The CSS swaps a pseudo-element's `content` through a handful of strings in a 4s loop.
 * This version computes the same sequence from the cycle position: characters resolve left to
 * right over the first 40% of the loop, hold until 82%, then re-encrypt.
 *
 * A monospace style is the default so the word keeps a stable width while glyphs change.
 *
 * @param text Word or short phrase to decode.
 * @param modifier Applied to the text.
 * @param style Base text style. Monospace is recommended.
 * @param color Colour of the decoded characters.
 * @param scrambleColor Colour while characters are still scrambled.
 * @param durationMillis Duration of one decode and re-encrypt cycle.
 */
@Composable
fun ScrambleText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 2.sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    scrambleColor: Color = AnimationDefaults.AccentSecondary,
    durationMillis: Int = 4000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var progress by remember(text) { mutableFloatStateOf(0.5f) }

    LaunchedEffect(text, reducedMotion, speed) {
        if (reducedMotion) {
            progress = 0.5f
            return@LaunchedEffect
        }
        val total = scaledDurationMillis(durationMillis, speed).coerceAtLeast(800)
        var elapsed = 0L
        while (true) {
            progress = (elapsed % total).toFloat() / total
            delay(60)
            elapsed += 60
        }
    }

    val tick = (progress * 40f).toInt()
    val length = text.length.coerceAtLeast(1)
    val display = buildString {
        text.forEachIndexed { index, character ->
            val decodeAt = 0.08f + 0.32f * (index + 1) / length
            val encryptAt = 0.82f + 0.12f * (index + 1) / length
            val scrambled = progress < decodeAt || progress > encryptAt
            append(
                if (scrambled) {
                    ScrambleGlyphs[(index * 7 + tick * 13) % ScrambleGlyphs.length]
                } else {
                    character
                },
            )
        }
    }
    val scrambling = progress < 0.4f || progress > 0.82f

    BasicText(
        text = display,
        modifier = modifier,
        style = style.copy(color = if (scrambling) scrambleColor else color),
    )
}

private const val ScrambleGlyphs = "▓▒░#%&@$*+=-<>/\\|0123456789ABCDEF"
