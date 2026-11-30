package com.feeyaz.animations.gestures

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Direction reported by [SwipeSnapCard] after a completed swipe. */
enum class SwipeDirection { Left, Right }

/**
 * A horizontally draggable surface that snaps back below a threshold and dismisses above it.
 *
 * The card tilts slightly with the drag and resets itself after dismissal, so the demo can be
 * repeated without external state. Background affordances grow with drag distance.
 *
 * @param modifier Applied to the card area.
 * @param onSwiped Called after the card leaves the screen, before it resets.
 * @param thresholdFraction Fraction of the card width required to dismiss.
 * @param dismissDistanceFraction Multiplier for the off-screen travel distance.
 * @param acceptColor Colour of the right-swipe affordance.
 * @param dismissColor Colour of the left-swipe affordance.
 * @param surfaceColor Card background.
 * @param borderColor Card border.
 * @param cornerRadius Card corner radius.
 * @param content Card content.
 */
@Composable
fun SwipeSnapCard(
    modifier: Modifier = Modifier,
    onSwiped: (SwipeDirection) -> Unit = {},
    thresholdFraction: Float = 0.28f,
    dismissDistanceFraction: Float = 1.25f,
    acceptColor: Color = AnimationDefaults.Success,
    dismissColor: Color = AnimationDefaults.Danger,
    surfaceColor: Color = AnimationDefaults.Surface,
    borderColor: Color = AnimationDefaults.Border,
    cornerRadius: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val speed = LocalAnimationSpeed.current
    val reducedMotion = LocalReducedMotion.current
    val shape = RoundedCornerShape(cornerRadius)

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) {
            maxWidth.toPx()
        }.coerceAtLeast(1f)
        val threshold = widthPx * thresholdFraction
        val dragProgress = (abs(offsetX.value) / threshold).coerceIn(0f, 1f)

        Canvas(Modifier.fillMaxSize()) {
            val swipeRight = offsetX.value > 0f
            val affordanceColor = if (swipeRight) acceptColor else dismissColor
            drawRoundRect(
                color = affordanceColor.copy(alpha = 0.16f * dragProgress),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(cornerRadius.toPx()),
            )
            if (dragProgress > 0.02f) {
                val centerY = size.height / 2f
                val centerX = if (swipeRight) size.width * 0.14f else size.width * 0.86f
                val direction = if (swipeRight) 1f else -1f
                val arrowColor = affordanceColor.copy(alpha = dragProgress)
                val stroke = 2.dp.toPx()
                drawLine(
                    color = arrowColor,
                    start = Offset(centerX - 10.dp.toPx() * direction, centerY),
                    end = Offset(centerX + 10.dp.toPx() * direction, centerY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = arrowColor,
                    start = Offset(centerX + 10.dp.toPx() * direction, centerY),
                    end = Offset(centerX + 2.dp.toPx() * direction, centerY - 8.dp.toPx()),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = arrowColor,
                    start = Offset(centerX + 10.dp.toPx() * direction, centerY),
                    end = Offset(centerX + 2.dp.toPx() * direction, centerY + 8.dp.toPx()),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = offsetX.value
                    rotationZ = if (reducedMotion) 0f else (offsetX.value / widthPx) * 4.5f
                }
                .clip(shape)
                .background(surfaceColor)
                .border(1.dp, borderColor, shape)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offsetX.snapTo(
                                (offsetX.value + delta).coerceIn(
                                    -widthPx * dismissDistanceFraction,
                                    widthPx * dismissDistanceFraction,
                                ),
                            )
                        }
                    },
                    onDragStopped = {
                        val current = offsetX.value
                        if (abs(current) > threshold) {
                            val direction = if (current > 0f) SwipeDirection.Right else SwipeDirection.Left
                            offsetX.animateTo(
                                targetValue = if (current > 0f) {
                                    widthPx * dismissDistanceFraction
                                } else {
                                    -widthPx * dismissDistanceFraction
                                },
                                animationSpec = tween(
                                    durationMillis = scaledDurationMillis(240, speed),
                                    easing = FastOutLinearInEasing,
                                ),
                            )
                            onSwiped(direction)
                            offsetX.snapTo(0f)
                        } else {
                            offsetX.animateTo(0f, AnimationDefaults.SnappySpring)
                        }
                    },
                )
                .padding(20.dp),
        ) {
            content()
        }
    }
}
