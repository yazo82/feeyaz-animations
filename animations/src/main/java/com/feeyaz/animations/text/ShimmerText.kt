package com.feeyaz.animations.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Text painted with a highlight band that sweeps across its glyphs.
 *
 * The band is a [Brush] supplied through [TextStyle.brush], so text layout, wrapping and
 * accessibility remain those of a normal Text. The brush offset is animated, not the text itself.
 *
 * @param text Copy to display.
 * @param modifier Applied to the text container.
 * @param style Base text style. Colour comes from the brush.
 * @param baseColor Colour of the resting glyphs.
 * @param highlightColor Colour of the sweeping highlight.
 * @param durationMillis Duration of one sweep.
 */
@Composable
fun ShimmerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif,
    ),
    baseColor: Color = AnimationDefaults.ContentSecondary,
    highlightColor: Color = AnimationDefaults.ContentPrimary,
    durationMillis: Int = 1800,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var widthPx by remember { mutableIntStateOf(1) }

    val progress = if (reducedMotion) {
        0.55f
    } else {
        val transition = rememberInfiniteTransition(label = "shimmerText")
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
            label = "shimmerTextProgress",
        )
        animated
    }

    val band = widthPx * 0.7f
    val travel = widthPx + band * 2f
    val startX = -band + travel * progress
    val brush = Brush.linearGradient(
        colorStops = arrayOf(
            0f to baseColor,
            0.42f to baseColor,
            0.5f to highlightColor,
            0.58f to baseColor,
            1f to baseColor,
        ),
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
