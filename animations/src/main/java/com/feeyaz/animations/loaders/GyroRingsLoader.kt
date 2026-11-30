package com.feeyaz.animations.loaders

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * Two rings tumbling on perpendicular 3D axes, like a gyroscope gimbal.
 *
 * Adapted from the "Gyro-Scope" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * Each ring is a plain circle on its own graphics layer; rotating one around X and the other
 * around Y with a tightened camera distance produces the perspective ellipse of the original.
 *
 * @param modifier Applied to the container.
 * @param size Overall diameter of the rings at rest.
 * @param color Ring colour; the Y-axis ring is drawn at half alpha.
 * @param strokeWidth Ring stroke width.
 * @param perspective Strength of the 3D projection; larger values flatten it out.
 * @param durationMillis Duration of one full tumble.
 */
@Composable
fun GyroRingsLoader(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    color: Color = AnimationDefaults.Accent,
    strokeWidth: Dp = 2.dp,
    perspective: Float = 12f,
    durationMillis: Int = 1600,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val angle = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "gyroRings")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(durationMillis, speed),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "gyroAngle",
        )
        animated
    }

    val camera = perspective.coerceIn(2f, 40f)

    Box(modifier.size(size)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = angle
                    cameraDistance = camera * density
                },
        ) {
            val stroke = strokeWidth.toPx()
            drawCircle(
                color = color,
                radius = this.size.minDimension / 2f - stroke / 2f,
                style = Stroke(width = stroke),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = angle
                    alpha = 0.5f
                    cameraDistance = camera * density
                },
        ) {
            val stroke = strokeWidth.toPx()
            drawCircle(
                color = color,
                radius = this.size.minDimension / 2f - stroke / 2f,
                style = Stroke(width = stroke),
            )
        }
    }
}
