package com.feeyaz.animations.misc

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angle: Float,
    val velocity: Float,
    val spin: Float,
    val size: Float,
    val color: Color,
    val shape: Int,
    val delay: Float,
)

/**
 * A one-shot particle burst drawn above arbitrary content.
 *
 * Particles are generated deterministically per trigger, so replays are reproducible and no
 * state survives the burst. Gravity, rotation and fade are evaluated from a single progress value.
 *
 * @param trigger Increment this value to launch a burst.
 * @param modifier Applied to the overlay container.
 * @param particleCount Number of particles in each burst.
 * @param colors Palette sampled by particles.
 * @param durationMillis Duration of the burst.
 * @param content Content drawn beneath the particles.
 */
@Composable
fun ConfettiBurst(
    trigger: Int,
    modifier: Modifier = Modifier,
    particleCount: Int = 48,
    colors: List<Color> = listOf(
        AnimationDefaults.Accent,
        AnimationDefaults.AccentSecondary,
        Color(0xFFF7B267),
        Color(0xFFF0738C),
        Color(0xFF7CE7C0),
    ),
    durationMillis: Int = 1700,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val speed = LocalAnimationSpeed.current
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(0f) }

    val particles = remember(trigger, colors) {
        val random = Random(trigger + 1)
        val palette = colors.ifEmpty { listOf(AnimationDefaults.Accent) }
        List(particleCount.coerceIn(1, 120)) { index ->
            ConfettiParticle(
                angle = (-PI / 2.0 + (random.nextFloat() - 0.5f) * PI * 1.5).toFloat(),
                velocity = 0.5f + random.nextFloat() * 0.85f,
                spin = (random.nextFloat() - 0.5f) * 720f,
                size = 4f + random.nextFloat() * 5f,
                color = palette[index % palette.size],
                shape = index % 3,
                delay = random.nextFloat() * 0.12f,
            )
        }
    }

    LaunchedEffect(trigger, reducedMotion) {
        if (reducedMotion || trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = scaledDurationMillis(durationMillis, speed),
                easing = LinearEasing,
            ),
        )
    }

    Box(modifier) {
        content()
        Canvas(Modifier.matchParentSize()) {
            val time = progress.value
            if (time <= 0f || time >= 1f) return@Canvas
            val origin = Offset(size.width / 2f, size.height * 0.62f)

            particles.forEach { particle ->
                val localTime = ((time - particle.delay) / (1f - particle.delay)).coerceIn(0f, 1f)
                if (localTime <= 0f) return@forEach
                val distance = size.minDimension * 0.95f * particle.velocity * localTime
                val gravity = size.height * 0.5f * localTime * localTime
                val position = Offset(
                    x = origin.x + cos(particle.angle.toDouble()).toFloat() * distance,
                    y = origin.y + sin(particle.angle.toDouble()).toFloat() * distance + gravity,
                )
                val alpha = (1f - localTime).coerceIn(0f, 1f)
                rotate(degrees = particle.spin * localTime, pivot = position) {
                    when (particle.shape) {
                        0 -> drawRect(
                            color = particle.color.copy(alpha = alpha),
                            topLeft = position - Offset(particle.size / 2f, particle.size / 2f),
                            size = Size(particle.size, particle.size * 1.6f),
                        )
                        1 -> drawCircle(
                            color = particle.color.copy(alpha = alpha),
                            radius = particle.size * 0.7f,
                            center = position,
                        )
                        else -> drawLine(
                            color = particle.color.copy(alpha = alpha),
                            start = position - Offset(particle.size, 0f),
                            end = position + Offset(particle.size, 0f),
                            strokeWidth = particle.size * 0.5f,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}
