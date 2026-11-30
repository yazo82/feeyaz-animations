package com.feeyaz.animations.backgrounds

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * A generative, slowly drifting aurora made from layered radial gradients.
 *
 * The pointer position shifts the light centres for a parallax feel. The component draws a
 * vignette and accepts arbitrary content, so it works as a hero surface or a full-screen backdrop.
 *
 * @param modifier Applied to the container.
 * @param colors Palette used for the light blobs.
 * @param durationMillis Duration of one drift cycle.
 * @param parallaxEnabled Whether dragging inside the surface shifts the light.
 * @param content Content drawn above the aurora.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(
        AnimationDefaults.Accent,
        AnimationDefaults.AccentSecondary,
        Color(0xFF3B6BFF),
        Color(0xFFF0738C),
    ),
    durationMillis: Int = 14000,
    parallaxEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var parallax by remember { mutableStateOf(Offset.Zero) }

    val progress = if (reducedMotion) {
        0.3f
    } else {
        val transition = rememberInfiniteTransition(label = "aurora")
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
            label = "auroraProgress",
        )
        animated
    }

    Box(
        modifier = modifier.pointerInput(parallaxEnabled, reducedMotion) {
            if (!parallaxEnabled || reducedMotion) return@pointerInput
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                var pressed = true
                while (pressed) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull()
                    if (change != null) {
                        parallax = Offset(
                            x = (change.position.x / size.width - 0.5f).coerceIn(-0.5f, 0.5f),
                            y = (change.position.y / size.height - 0.5f).coerceIn(-0.5f, 0.5f),
                        )
                    }
                    pressed = event.changes.any { it.pressed }
                }
            }
        },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height
            val shiftX = parallax.x * width * 0.16f
            val shiftY = parallax.y * height * 0.16f
            val phase = (progress * 2.0 * PI)
            val palette = colors.ifEmpty { listOf(AnimationDefaults.Accent) }

            fun blob(color: Color, x: Float, y: Float, radius: Float, alpha: Float) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = alpha),
                            color.copy(alpha = alpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = Offset(x + shiftX, y + shiftY),
                        radius = radius,
                    ),
                    size = this.size,
                )
            }

            val span = min(width, height)
            blob(
                color = palette[0 % palette.size],
                x = width * (0.32f + 0.16f * cos(phase).toFloat()),
                y = height * (0.34f + 0.14f * sin(phase * 0.8).toFloat()),
                radius = span * 0.75f,
                alpha = 0.55f,
            )
            blob(
                color = palette[1 % palette.size],
                x = width * (0.68f + 0.14f * sin(phase * 1.1).toFloat()),
                y = height * (0.44f + 0.16f * cos(phase * 0.7).toFloat()),
                radius = span * 0.62f,
                alpha = 0.45f,
            )
            blob(
                color = palette[2 % palette.size],
                x = width * (0.5f + 0.22f * cos(phase * 0.6 + 1.4).toFloat()),
                y = height * (0.72f + 0.10f * sin(phase * 1.3).toFloat()),
                radius = span * 0.55f,
                alpha = 0.4f,
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFF0B0D12).copy(alpha = 0.72f)),
                    center = center,
                    radius = max(width, height) * 0.72f,
                ),
                size = size,
            )
        }
        content()
    }
}
