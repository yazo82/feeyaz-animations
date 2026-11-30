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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.util.lerp as lerpFloat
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

/**
 * Block letters with a six-step extrusion that rock on their axis.
 *
 * Adapted from **Deep-Type** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/3d-text-effect/) library.
 * The six sharp `text-shadow` layers become six offset glyph draws, each mixed progressively
 * toward black, followed by a blurred ground shadow. The whole word rocks between -3.5 and 3.5
 * degrees over three seconds, as in the original.
 *
 * @param text Word or short phrase.
 * @param modifier Applied to the text surface.
 * @param style Base text style. Larger sizes suit the effect better.
 * @param color Face colour of the letters.
 * @param depthColor Colour the extrusion darkens toward.
 * @param depth Depth of the extrusion from face to last layer.
 * @param rockDegrees Peak rotation in each direction.
 * @param durationMillis Duration of one rock cycle.
 */
@Composable
fun ExtrudedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 40.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 2.sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    depthColor: Color = AnimationDefaults.Accent,
    depth: Dp = 6.dp,
    rockDegrees: Float = 3.5f,
    durationMillis: Int = 3000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val cycle: State<Float> = if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val transition = rememberInfiniteTransition(label = "extrudedText")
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
            label = "extrudedRock",
        )
    }

    EffectTextSurface(
        text = text,
        style = style,
        modifier = modifier.graphicsLayer {
            if (!reducedMotion) {
                val wave = cos(cycle.value * 2f * PI.toFloat())
                rotationZ = -rockDegrees * wave
                translationY = lerpFloat(2f, -4f, (1f - wave) / 2f).dp.toPx()
            }
        },
    ) { layout ->
        val step = depth.toPx() / 6f
        for (layer in 6 downTo 1) {
            val mix = 0.3f + 0.1f * (6 - layer)
            drawText(
                textLayoutResult = layout,
                color = lerp(Color.Black, depthColor, mix),
                topLeft = Offset(step * layer, step * layer),
            )
        }
        drawText(
            textLayoutResult = layout,
            color = color,
            shadow = Shadow(
                offset = Offset(step * 7f, step * 7f),
                blurRadius = step * 12f,
                color = Color.Black.copy(alpha = 0.5f),
            ),
        )
    }
}
