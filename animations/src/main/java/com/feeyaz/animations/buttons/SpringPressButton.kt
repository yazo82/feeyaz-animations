package com.feeyaz.animations.buttons

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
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

/**
 * A gradient action button with spring press feedback.
 *
 * The button compresses and loses elevation while pressed, then overshoots slightly on release.
 * Press handling uses the shared [MutableInteractionSource] so it works with any indication.
 *
 * @param text Label shown inside the button.
 * @param onClick Invoked when the button is tapped.
 * @param modifier Applied to the button container.
 * @param enabled Disables interaction and dims the button when false.
 * @param accent Start colour of the background gradient.
 * @param accentSecondary End colour of the background gradient.
 * @param contentColor Colour of the label and leading content.
 * @param cornerRadius Corner radius of the capsule.
 * @param elevation Resting elevation, reduced while pressed.
 * @param contentPadding Inner padding around the content row.
 * @param leadingContent Optional composable drawn before the label.
 */
@Composable
fun SpringPressButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = AnimationDefaults.Accent,
    accentSecondary: Color = AnimationDefaults.AccentSecondary,
    contentColor: Color = Color.White,
    cornerRadius: Dp = 18.dp,
    elevation: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) 0.94f else 1f,
        animationSpec = if (pressed) {
            tween(scaledDurationMillis(90, speed))
        } else {
            AnimationDefaults.BouncySpring
        },
        label = "springPressScale",
    )
    val lift by animateDpAsState(
        targetValue = if (pressed && enabled && !reducedMotion) 2.dp else elevation,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "springPressLift",
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(lift, shape, clip = false, ambientColor = accent, spotColor = accent)
            .clip(shape)
            .background(Brush.linearGradient(listOf(accent, accentSecondary)))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                    ),
                ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            leadingContent?.invoke()
            BasicText(
                text = text,
                style = TextStyle(
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 0.2.sp,
                ),
            )
        }
    }
}
