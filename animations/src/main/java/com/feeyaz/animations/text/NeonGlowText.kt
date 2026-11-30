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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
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

/**
 * A neon sign: a bright tube with a coloured halo and an unstable flicker.
 *
 * Adapted from **Neon-Haus** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/neon-text-effect/) library.
 * The four CSS `text-shadow` layers (4px core, 11px, 24px and 48px halo) become four [Shadow]
 * draws, and the 3.2-second opacity keyframes become a single linear cycle read in the draw and
 * layer phases, so the flicker never recomposes the text.
 *
 * @param text Word or short phrase to light up.
 * @param modifier Applied to the text surface.
 * @param style Base text style. Monospace with wide tracking matches the original.
 * @param color Colour of the tube itself.
 * @param glowColor Colour of the halo layers.
 * @param glowRadius Radius of the outermost halo. Inner layers scale down from it.
 * @param flicker When false the sign stays fully lit. Reduced motion always disables the flicker.
 * @param durationMillis Duration of one flicker cycle.
 */
@Composable
fun NeonGlowText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 32.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 3.sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    glowColor: Color = Color(0xFFFF4FD8),
    glowRadius: Dp = 48.dp,
    flicker: Boolean = true,
    durationMillis: Int = 3200,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val steady = reducedMotion || !flicker

    val cycle: State<Float> = if (steady) {
        remember { mutableFloatStateOf(0.1f) }
    } else {
        val transition = rememberInfiniteTransition(label = "neonGlow")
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
            label = "neonGlowCycle",
        )
    }

    EffectTextSurface(
        text = text,
        style = style,
        modifier = modifier.graphicsLayer {
            alpha = if (steady) 1f else neonOpacity(cycle.value)
        },
    ) { layout ->
        val glow = if (steady) 1f else neonGlow(cycle.value)
        val radius = glowRadius.toPx()

        if (glow > 0.5f) {
            drawText(
                textLayoutResult = layout,
                color = color,
                shadow = Shadow(blurRadius = radius, color = glowColor.copy(alpha = 0.85f * glow)),
            )
            drawText(
                textLayoutResult = layout,
                color = color,
                shadow = Shadow(blurRadius = radius * 0.5f, color = glowColor.copy(alpha = 0.7f * glow)),
            )
        }
        if (glow > 0.01f) {
            drawText(
                textLayoutResult = layout,
                color = color,
                shadow = Shadow(blurRadius = radius * 0.23f, color = glowColor.copy(alpha = 0.8f * glow)),
            )
        }
        drawText(
            textLayoutResult = layout,
            color = color,
            shadow = Shadow(blurRadius = radius * 0.08f, color = color.copy(alpha = 0.9f)),
        )
    }
}

/**
 * Opacity envelope of the 3.2s cycle: two short dropouts, a third at 62%, a dim half-second
 * recovery, then a slow ramp back to full brightness.
 */
private fun neonOpacity(progress: Float): Float = when {
    progress <= 0.18f -> 1f
    progress <= 0.19f -> mixFloat(1f, 0.35f, (progress - 0.18f) / 0.01f)
    progress <= 0.21f -> mixFloat(0.35f, 1f, (progress - 0.19f) / 0.02f)
    progress <= 0.22f -> mixFloat(1f, 0.35f, (progress - 0.21f) / 0.01f)
    progress <= 0.24f -> mixFloat(0.35f, 1f, (progress - 0.22f) / 0.02f)
    progress <= 0.62f -> mixFloat(1f, 0.35f, (progress - 0.24f) / 0.38f)
    progress <= 0.63f -> mixFloat(0.35f, 0.6f, (progress - 0.62f) / 0.01f)
    progress <= 0.645f -> 0.6f
    else -> mixFloat(0.6f, 1f, (progress - 0.645f) / 0.355f)
}

/** Halo strength: full at peak brightness, absent in the dropouts, core-only during recovery. */
private fun neonGlow(progress: Float): Float =
    ((neonOpacity(progress) - 0.35f) / 0.65f).coerceIn(0f, 1f)

private fun mixFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)
