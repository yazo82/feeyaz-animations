package com.feeyaz.animations.buttons

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * The quieter sibling of [SakugaImpactButton]: a small squash and three wedges.
 *
 * Pressing compresses the button a little. Activating it flicks the scale past rest and throws a
 * short fan of accent wedges off the top-right corner. Nothing else moves, which makes it suitable
 * for the destructive or secondary action beside a large primary button.
 *
 * @param text Label shown inside the button.
 * @param onClick Invoked when the button is activated.
 * @param modifier Applied to the button and its effect canvas.
 * @param enabled Disables interaction and dims the button when false.
 * @param background Resting fill colour.
 * @param contentColor Label colour.
 * @param borderColor Border colour.
 * @param shadowColor Hard offset shadow drawn behind the button.
 * @param cornerRadius Corner radius of the button.
 * @param borderWidth Border thickness.
 * @param contentPadding Inner padding around the label.
 * @param fxColors Colours used by the drawn effect wedges.
 */
@Composable
fun SakugaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    background: Color = Color.White,
    contentColor: Color = Color(0xFF1D1A4A),
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    cornerRadius: Dp = 15.dp,
    borderWidth: Dp = 3.2.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 30.dp, vertical = 14.dp),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val squash = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    val shape = RoundedCornerShape(cornerRadius)

    LaunchedEffect(pressed, enabled) {
        if (pressed && enabled) {
            squash.animateTo(0.72f, spring(dampingRatio = 0.45f, stiffness = 520f))
        } else {
            squash.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 520f))
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { stageSize = it }
            .graphicsLayer {
                scaleX = 1f + (1f - squash.value) * 0.3f
                scaleY = squash.value
            }
            .drawBehind {
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(6.dp.toPx(), 7.dp.toPx()),
                    size = this.size,
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                )
            },
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(background)
                .border(borderWidth, borderColor, shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        onClick()
                        if (reduced) return@clickable
                        scope.launch {
                            squash.snapTo(min(squash.value, 0.8f))
                            val w = stageSize.width.toFloat()
                            fx.ticks(
                                center = Offset(w - fx.px(8f), -fx.px(4f)),
                                count = 3,
                                radius = fx.px(5f),
                                length = fx.px(17f),
                                direction = -1.05f,
                                life = 0.5f,
                                fan = 0.36f,
                            )
                            squash.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 520f))
                        }
                    },
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = text,
                style = TextStyle(
                    color = contentColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.1).sp,
                ),
            )
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
