package com.feeyaz.animations.misc

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * A placeholder block with a diagonal shimmer sweeping across it.
 *
 * The sweep is drawn with `drawBehind`, so the animation invalidates draw only and never
 * recomposes the caller's layout. Use it for avatars, lines and media placeholders.
 *
 * @param modifier Applied to the block. Provide a size or weight.
 * @param shape Shape used to clip the placeholder.
 * @param baseColor Resting placeholder colour.
 * @param highlightColor Shimmer highlight colour.
 * @param durationMillis Duration of one sweep.
 */
@Composable
fun ShimmerSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    baseColor: Color = AnimationDefaults.SurfaceElevated,
    highlightColor: Color = AnimationDefaults.Border,
    durationMillis: Int = 1500,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val progress = if (reducedMotion) {
        0.45f
    } else {
        val transition = rememberInfiniteTransition(label = "shimmerSkeleton")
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
            label = "shimmerSkeletonProgress",
        )
        animated
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(baseColor)
            .drawBehind {
                val bandWidth = size.width * 0.55f
                val travel = size.width + bandWidth * 2f
                val startX = -bandWidth + travel * progress
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            highlightColor.copy(alpha = 0.7f),
                            Color.Transparent,
                        ),
                        start = Offset(startX, 0f),
                        end = Offset(startX + bandWidth, size.height),
                    ),
                )
            },
    )
}
