package com.feeyaz.animations.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * A card that tilts toward the finger, lifts off the surface and expands its body on tap.
 *
 * Tilt is driven by two [Animatable] values on the X and Y axes and springs back on release.
 * Expansion is a controlled or self-managed state, animated with [AnimatedVisibility].
 *
 * @param title Primary label.
 * @param subtitle Secondary label or hint.
 * @param modifier Applied to the card container.
 * @param accent Accent used for the status dot and shadow tint.
 * @param containerColor Card background.
 * @param titleColor Title colour.
 * @param subtitleColor Subtitle colour.
 * @param borderColor Border colour.
 * @param cornerRadius Card corner radius.
 * @param initiallyExpanded Initial expansion state when the card manages its own state.
 * @param onExpandedChange Called whenever the expansion state changes.
 * @param body Content revealed while expanded.
 */
@Composable
fun ExpandableTiltCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    accent: Color = AnimationDefaults.Accent,
    containerColor: Color = AnimationDefaults.Surface,
    titleColor: Color = AnimationDefaults.ContentPrimary,
    subtitleColor: Color = AnimationDefaults.ContentSecondary,
    borderColor: Color = AnimationDefaults.Border,
    cornerRadius: Dp = 24.dp,
    initiallyExpanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit = {},
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "tiltCardChevron",
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .graphicsLayer {
                rotationX = tiltX.value
                rotationY = tiltY.value
                cameraDistance = 16f * density
                scaleX = 1f + lift.value * 0.02f
                scaleY = 1f + lift.value * 0.02f
                transformOrigin = TransformOrigin.Center
            }
            .shadow(
                elevation = if (expanded) 20.dp else 8.dp,
                shape = shape,
                clip = false,
                ambientColor = accent,
                spotColor = accent,
            )
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
            .pointerInput(reducedMotion) {
                detectTapGestures(
                    onPress = { offset ->
                        if (!reducedMotion) {
                            val width = size.width.toFloat().coerceAtLeast(1f)
                            val height = size.height.toFloat().coerceAtLeast(1f)
                            val normalX = ((offset.x / width) - 0.5f) * 2f
                            val normalY = ((offset.y / height) - 0.5f) * 2f
                            tiltY.snapTo(normalX * 7f)
                            tiltX.snapTo(-normalY * 7f)
                            lift.snapTo(1f)
                            tryAwaitRelease()
                            coroutineScope {
                                launch { tiltX.animateTo(0f, AnimationDefaults.GentleSpring) }
                                launch { tiltY.animateTo(0f, AnimationDefaults.GentleSpring) }
                                launch { lift.animateTo(0f, AnimationDefaults.GentleSpring) }
                            }
                        } else {
                            tryAwaitRelease()
                        }
                    },
                    onTap = {
                        expanded = !expanded
                        onExpandedChange?.invoke(expanded)
                    },
                )
            }
            .padding(20.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 5.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    BasicText(
                        text = title,
                        style = TextStyle(
                            color = titleColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                        ),
                    )
                    Spacer(Modifier.size(3.dp))
                    BasicText(
                        text = subtitle,
                        style = TextStyle(
                            color = subtitleColor,
                            fontSize = 12.5.sp,
                            fontFamily = FontFamily.SansSerif,
                        ),
                    )
                }
                ExpandChevron(rotation = chevronRotation, color = subtitleColor)
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                    expandFrom = Alignment.Top,
                ) + fadeIn(tween(scaledDurationMillis(220, speed))),
                exit = shrinkVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                    shrinkTowards = Alignment.Top,
                ) + fadeOut(tween(scaledDurationMillis(140, speed))),
            ) {
                Column(Modifier.padding(top = 16.dp), content = body)
            }
        }
    }
}

@Composable
private fun ExpandChevron(rotation: Float, color: Color) {
    Canvas(
        Modifier
            .size(20.dp)
            .graphicsLayer { rotationZ = rotation },
    ) {
        val path = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.38f)
            lineTo(size.width * 0.5f, size.height * 0.64f)
            lineTo(size.width * 0.76f, size.height * 0.38f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = color.copy(alpha = 0.12f),
            radius = size.minDimension * 0.48f,
            center = Offset(size.width / 2f, size.height / 2f),
        )
    }
}
