package com.feeyaz.animations.feedback

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A button that fills with progress while held and confirms once the hold completes.
 *
 * Releasing early drains the fill, so the gesture is cancellable. Screen readers receive an
 * equivalent single-tap action through semantics.
 *
 * @param modifier Applied to the button.
 * @param text Label shown while idle or holding.
 * @param confirmedText Label shown briefly after confirmation.
 * @param holdDurationMillis Required hold time at 1x speed.
 * @param accent Confirmation colour.
 * @param containerColor Resting background.
 * @param contentColor Label colour.
 * @param cornerRadius Corner radius of the capsule.
 * @param onConfirmed Invoked once per completed hold.
 */
@Composable
fun HoldToConfirmButton(
    modifier: Modifier = Modifier,
    text: String = "Hold to confirm",
    confirmedText: String = "Confirmed",
    holdDurationMillis: Int = 1200,
    accent: Color = AnimationDefaults.AccentSecondary,
    containerColor: Color = AnimationDefaults.SurfaceElevated,
    contentColor: Color = AnimationDefaults.ContentPrimary,
    cornerRadius: Dp = 100.dp,
    onConfirmed: () -> Unit = {},
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val speed = LocalAnimationSpeed.current
    val haptics = LocalHapticFeedback.current
    var confirmed by remember { mutableStateOf(false) }
    var activeJob by remember { mutableStateOf<Job?>(null) }
    val holdMillis = scaledDurationMillis(holdDurationMillis, speed)

    val labelColor by animateColorAsState(
        targetValue = if (confirmed) accent else contentColor,
        label = "holdToConfirmLabel",
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, accent.copy(alpha = 0.38f), shape)
            .drawBehind {
                val fraction = progress.value
                if (fraction > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(
                                accent.copy(alpha = 0.30f),
                                accent.copy(alpha = 0.18f),
                            ),
                        ),
                        size = Size(size.width * fraction, size.height),
                        cornerRadius = CornerRadius(cornerRadius.toPx()),
                    )
                }
            }
            .pointerInput(holdMillis) {
                detectTapGestures(
                    onPress = {
                        activeJob?.cancel()
                        confirmed = false
                        progress.snapTo(0f)
                        var completed = false
                        activeJob = scope.launch {
                            progress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = holdMillis,
                                    easing = LinearEasing,
                                ),
                            )
                            completed = true
                            confirmed = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirmed()
                            delay(900)
                            progress.animateTo(0f, tween(220))
                            confirmed = false
                        }
                        tryAwaitRelease()
                        if (!completed) {
                            activeJob?.cancel()
                            progress.animateTo(0f, tween(180))
                        }
                    },
                )
            }
            .semantics {
                role = Role.Button
                onClick(label = "Confirm") {
                    onConfirmed()
                    true
                }
            }
            .padding(horizontal = 28.dp, vertical = 17.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = if (confirmed) confirmedText else text,
            style = TextStyle(
                color = labelColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.2.sp,
            ),
        )
    }
}
