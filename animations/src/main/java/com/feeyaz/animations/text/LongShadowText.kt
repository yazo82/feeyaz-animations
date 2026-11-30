package com.feeyaz.animations.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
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
import kotlin.math.sin

/**
 * A long cast shadow that circles the letters like a passing sun.
 *
 * Adapted from **Sundial** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/long-shadow-text-effect/)
 * library. The original defines eight keyframe stops for three `text-shadow` layers, which adds up
 * to a shadow direction rotating once every five seconds. This implementation evaluates that angle
 * directly and draws the three layers at 4dp, 8dp and 12dp with falling opacity.
 *
 * @param text Word or short phrase.
 * @param modifier Applied to the text surface.
 * @param style Base text style.
 * @param color Colour of the letters.
 * @param shadowColor Colour of the cast shadow.
 * @param step Distance between the three shadow layers.
 * @param durationMillis Duration of one full rotation.
 */
@Composable
fun LongShadowText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 3.sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    shadowColor: Color = AnimationDefaults.Accent,
    step: Dp = 4.dp,
    durationMillis: Int = 5000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val cycle: State<Float> = if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val transition = rememberInfiniteTransition(label = "longShadowText")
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
            label = "longShadowAngle",
        )
    }

    EffectTextSurface(text = text, style = style, modifier = modifier) { layout ->
        val angle = cycle.value * 2f * PI.toFloat()
        val stepPx = step.toPx()

        for (layer in 3 downTo 1) {
            val distance = stepPx * layer
            val alpha = when (layer) {
                1 -> 1f
                2 -> 0.55f
                else -> 0.25f
            }
            drawText(
                textLayoutResult = layout,
                color = shadowColor.copy(alpha = alpha),
                topLeft = Offset(cos(angle) * distance, sin(angle) * distance),
            )
        }
        drawText(textLayoutResult = layout, color = color)
    }
}
