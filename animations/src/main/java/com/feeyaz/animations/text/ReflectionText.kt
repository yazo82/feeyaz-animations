package com.feeyaz.animations.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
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
 * A word floating over its own rippling reflection.
 *
 * Adapted from **Still-Water** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/text-reflection-effect/)
 * library. CSS uses `-webkit-box-reflect` with a mask that fades from transparent to 28% opacity.
 * Here a flipped copy of the text is painted with a vertical gradient brush, which produces the
 * same fade without a platform-specific reflection API. The pair floats up by 6dp over three
 * seconds.
 *
 * @param text Word or short phrase.
 * @param modifier Applied to the stacked text and reflection.
 * @param style Base text style.
 * @param color Colour of the letters and the reflection.
 * @param reflectionAlpha Opacity of the reflection at its darkest edge.
 * @param gap Space between the word and its reflection.
 * @param floatDistance Peak upward travel.
 * @param durationMillis Duration of one float cycle.
 */
@Composable
fun ReflectionText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 34.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 3.sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    reflectionAlpha: Float = 0.28f,
    gap: Dp = 2.dp,
    floatDistance: Dp = 6.dp,
    durationMillis: Int = 3000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val cycle: State<Float> = if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        val transition = rememberInfiniteTransition(label = "reflectionText")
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
            label = "reflectionFloat",
        )
    }

    val reflectionStyle = style.copy(
        brush = Brush.verticalGradient(
            0f to color.copy(alpha = reflectionAlpha),
            1f to Color.Transparent,
        ),
    )

    Column(
        modifier = modifier.graphicsLayer {
            if (!reducedMotion) {
                val lift = (1f - cos(cycle.value * 2f * PI.toFloat())) / 2f
                translationY = -floatDistance.toPx() * lift
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(text = text, style = style.copy(color = color))
        Spacer(Modifier.height(gap))
        BasicText(
            text = text,
            style = reflectionStyle,
            modifier = Modifier.graphicsLayer {
                scaleY = -1f
                transformOrigin = TransformOrigin(0.5f, 0.5f)
            },
        )
    }
}
