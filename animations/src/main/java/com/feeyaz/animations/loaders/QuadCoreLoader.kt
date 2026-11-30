package com.feeyaz.animations.loaders

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/** The cubic-bezier(.6, .05, .4, .95) curve used between each quarter turn. */
private val StepEasing = CubicBezierEasing(0.6f, 0.05f, 0.4f, 0.95f)

/**
 * An outlined square that rotates in four eased quarter turns, pausing fractionally at each step.
 *
 * Adapted from the "Quad-Core" loader in the Colorion CSS Loader Library
 * (https://cssloaders.colorion.co/, MIT) and re-authored natively with Compose Canvas.
 * One keyframed rotation drives the whole cycle: each 90 degree segment uses the same easing
 * curve, which produces the mechanical stepping feel of the original.
 *
 * @param modifier Applied to the canvas.
 * @param size Overall square size.
 * @param color Outline colour.
 * @param strokeWidth Outline width.
 * @param cornerRadius Corner radius of the square.
 * @param durationMillis Duration of a full 360 degree cycle.
 */
@Composable
fun QuadCoreLoader(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    color: Color = AnimationDefaults.Accent,
    strokeWidth: Dp = 3.dp,
    cornerRadius: Dp = 10.dp,
    durationMillis: Int = 2000,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val cycle = scaledDurationMillis(durationMillis, speed)

    val angle = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "quadCore")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    this.durationMillis = cycle
                    0f at 0 using StepEasing
                    90f at cycle / 4 using StepEasing
                    180f at cycle / 2 using StepEasing
                    270f at (cycle * 3) / 4 using StepEasing
                    360f at cycle
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "quadAngle",
        )
        animated
    }

    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val radius = cornerRadius.toPx()
        val edge = this.size.minDimension - stroke

        rotate(degrees = angle, pivot = center) {
            drawRoundRect(
                color = color,
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(edge, edge),
                cornerRadius = CornerRadius(radius),
                style = Stroke(width = stroke),
            )
        }
    }
}
