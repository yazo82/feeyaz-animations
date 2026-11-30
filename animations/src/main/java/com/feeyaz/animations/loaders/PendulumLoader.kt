package com.feeyaz.animations.loaders

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.cos

/**
 * A weighted rod swinging from a fixed pivot, easing through the ends of its arc.
 *
 * Adapted from the "Pendula" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * The angle follows a cosine of the cycle progress, which reproduces the CSS keyframes
 * (0% and 100% at +swing, 50% at -swing) with the same slow-in, slow-out feel.
 *
 * @param modifier Applied to the canvas.
 * @param height Overall height of the loader, including the bob.
 * @param rodWidth Width of the rod.
 * @param bobRadius Radius of the weight at the end of the rod.
 * @param swingDegrees Maximum deflection from vertical.
 * @param color Bob colour.
 * @param rodColor Rod colour. Defaults to [color] at 30% alpha.
 * @param durationMillis Duration of one full swing cycle.
 */
@Composable
fun PendulumLoader(
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    rodWidth: Dp = 2.dp,
    bobRadius: Dp = 7.dp,
    swingDegrees: Float = 28f,
    color: Color = AnimationDefaults.Accent,
    rodColor: Color? = null,
    durationMillis: Int = 1400,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val rod = rodColor ?: color.copy(alpha = 0.3f)

    val progress = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "pendulum")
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
            label = "pendulumProgress",
        )
        animated
    }

    val swing = swingDegrees.coerceIn(0f, 60f)
    val angle = if (reducedMotion) 0f else swing * cos(progress * 2.0 * PI).toFloat()

    Canvas(modifier.size(height)) {
        val bob = bobRadius.toPx()
        val pivot = Offset(center.x, bob)
        val rodLength = this.size.height - bob * 2f

        rotate(degrees = angle, pivot = pivot) {
            drawLine(
                color = rod,
                start = pivot,
                end = Offset(pivot.x, pivot.y + rodLength),
                strokeWidth = rodWidth.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = color,
                radius = bob,
                center = Offset(pivot.x, pivot.y + rodLength),
            )
        }
    }
}
