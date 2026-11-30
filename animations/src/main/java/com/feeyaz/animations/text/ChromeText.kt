package com.feeyaz.animations.text

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Brushed-metal letters with a bright sheen passing across them.
 *
 * Adapted from **Chromia** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/chrome-text-effect/)
 * library. The CSS background is 260% of the text width, positioned from 130% to -130% over the
 * first 60% of a 2.8s cycle and then held. Here that band is a [Brush.linearGradient] with the
 * same stops, handed to [TextStyle.brush] so the glyphs are painted without a mask.
 *
 * @param text Word or short phrase.
 * @param modifier Applied to the text.
 * @param style Base text style.
 * @param baseColor Mid-tone of the metal.
 * @param highlightColor Colour of the passing sheen.
 * @param durationMillis Duration of one sweep and hold cycle.
 */
@Composable
fun ChromeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 2.sp,
    ),
    baseColor: Color = Color(0xFFC9CEDA),
    highlightColor: Color = Color.White,
    durationMillis: Int = 2800,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val cycleMillis = scaledDurationMillis(durationMillis, speed)
    val sweepMillis = (cycleMillis * 0.6f).toInt().coerceIn(1, cycleMillis)

    val progress = if (reducedMotion) {
        0.42f
    } else {
        val transition = rememberInfiniteTransition(label = "chromeText")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    this.durationMillis = cycleMillis
                    0f at 0 using FastOutSlowInEasing
                    1f at sweepMillis using FastOutSlowInEasing
                    1f at cycleMillis
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "chromeSweep",
        )
        animated
    }

    var widthPx by remember { mutableIntStateOf(1) }
    val band = widthPx * 2.6f
    val startX = widthPx * 1.3f - band * progress
    val dim = baseColor.copy(alpha = 0.4f)

    val brush = Brush.linearGradient(
        0f to dim,
        0.38f to dim,
        0.47f to baseColor,
        0.5f to highlightColor,
        0.53f to baseColor,
        0.62f to dim,
        1f to dim,
        start = Offset(startX, 0f),
        end = Offset(startX + band, 0f),
    )

    Box(modifier.onSizeChanged { widthPx = it.width.coerceAtLeast(1) }) {
        BasicText(
            text = text,
            style = style.copy(brush = brush),
        )
    }
}
