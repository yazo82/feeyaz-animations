package com.feeyaz.animations.transitions

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * A two-sided card that flips around its Y axis to reveal the back face.
 *
 * The back face is counter-rotated so its content is readable when the card is flipped.
 * Both faces are provided as slots, keeping layout and styling under the caller's control.
 *
 * @param modifier Applied to the card. Provide a size for predictable flipping.
 * @param initiallyFlipped Whether the back face is shown first.
 * @param onFlip Called with the new face state after every flip.
 * @param cornerRadius Corner radius used for clipping.
 * @param flipDurationMillis Duration of the rotation.
 * @param front Content shown on the front face.
 * @param back Content shown on the back face.
 */
@Composable
fun FlipRevealCard(
    modifier: Modifier = Modifier,
    initiallyFlipped: Boolean = false,
    onFlip: (Boolean) -> Unit = {},
    cornerRadius: Dp = 24.dp,
    flipDurationMillis: Int = 620,
    front: @Composable BoxScope.() -> Unit,
    back: @Composable BoxScope.() -> Unit,
) {
    var flipped by rememberSaveable { mutableStateOf(initiallyFlipped) }
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val interactionSource = remember { MutableInteractionSource() }

    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = if (reducedMotion) {
            tween(1)
        } else {
            tween(
                durationMillis = scaledDurationMillis(flipDurationMillis, speed),
                easing = FastOutSlowInEasing,
            )
        },
        label = "flipRevealRotation",
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 20f * density
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = {
                    flipped = !flipped
                    onFlip(flipped)
                },
            )
            .semantics {
                stateDescription = if (flipped) "Back face" else "Front face"
            },
    ) {
        Box(
            Modifier
                .graphicsLayer { alpha = if (rotation <= 90f) 1f else 0f }
                .then(Modifier.fillMaxSize()),
            content = front,
        )
        Box(
            Modifier
                .graphicsLayer {
                    rotationY = 180f
                    alpha = if (rotation > 90f) 1f else 0f
                }
                .then(Modifier.fillMaxSize()),
            content = back,
        )
    }
}
