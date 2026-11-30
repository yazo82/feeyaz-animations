package com.feeyaz.animations.feedback

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * A circular progress ring that resolves into a drawn check mark.
 *
 * The ring sweeps first; the check is extracted from a [Path] with [PathMeasure] so it appears
 * to be drawn by hand rather than faded in. The whole mark pops with a spring on completion.
 *
 * @param checked Whether the completion state is active.
 * @param modifier Applied to the canvas.
 * @param onCheckedChange When non-null, tapping toggles the state and exposes a checkbox role.
 * @param size Diameter of the mark.
 * @param accent Colour of the ring and check.
 * @param trackColor Colour of the inactive ring.
 * @param durationMillis Duration of the full draw sequence.
 * @param contentDescription Accessibility label for the mark.
 */
@Composable
fun SuccessCheck(
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    size: Dp = 76.dp,
    accent: Color = AnimationDefaults.Success,
    trackColor: Color = AnimationDefaults.Border,
    durationMillis: Int = 900,
    contentDescription: String = "Completion status",
) {
    val speed = LocalAnimationSpeed.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }

    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(1)
        } else {
            tween(
                durationMillis = scaledDurationMillis(durationMillis, speed),
                easing = FastOutSlowInEasing,
            )
        },
        label = "successCheckProgress",
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "successCheckScale",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onCheckedChange != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        role = Role.Checkbox,
                        onClick = { onCheckedChange(!checked) },
                    )
                } else {
                    Modifier
                },
            )
            .semantics {
                this.contentDescription = contentDescription
                stateDescription = if (checked) "Complete" else "Incomplete"
            },
    ) {
        val strokeWidth = 3.dp.toPx()
        val radius = (this.size.minDimension - strokeWidth) / 2f
        val ringFraction = (progress / 0.55f).coerceIn(0f, 1f)

        drawCircle(
            color = trackColor.copy(alpha = 0.45f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth),
        )
        drawArc(
            color = accent,
            startAngle = -90f,
            sweepAngle = 360f * ringFraction,
            useCenter = false,
            topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
            size = Size(this.size.width - strokeWidth, this.size.height - strokeWidth),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        if (progress > 0.4f) {
            val checkFraction = ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)
            val checkPath = Path().apply {
                moveTo(this@Canvas.size.width * 0.30f, this@Canvas.size.height * 0.52f)
                lineTo(this@Canvas.size.width * 0.45f, this@Canvas.size.height * 0.67f)
                lineTo(this@Canvas.size.width * 0.72f, this@Canvas.size.height * 0.36f)
            }
            val measure = PathMeasure().apply { setPath(checkPath, false) }
            val visibleCheck = Path()
            measure.getSegment(0f, measure.length * checkFraction, visibleCheck, true)
            drawPath(
                path = visibleCheck,
                color = accent,
                style = Stroke(
                    width = strokeWidth * 1.2f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}
