package com.feeyaz.animations.misc

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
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
import kotlin.random.Random

/**
 * A text field that kicks up dust as you type.
 *
 * Focusing it snaps it slightly larger and flicks three wedges off the top-right corner. Every
 * keystroke throws a small puff of dust from the caret position, and occasionally a chip; the box
 * gives a little with each key.
 *
 * @param value Current text.
 * @param onValueChange Called with the new text on every edit.
 * @param modifier Applied to the field and its effect canvas.
 * @param placeholder Hint shown while the field is empty.
 * @param enabled Disables the field and dims it when false.
 * @param singleLine Keeps the field to one line.
 * @param textColor Text colour.
 * @param placeholderColor Hint colour.
 * @param containerColor Field fill.
 * @param borderColor Border colour.
 * @param shadowColor Hard offset shadow behind the field.
 * @param cornerRadius Corner radius of the field.
 * @param borderWidth Border thickness.
 * @param contentPadding Inner padding around the text.
 * @param textStyle Typography of the entered text.
 * @param fxColors Colours used by the drawn dust.
 */
@Composable
fun SakugaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Type something",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    textColor: Color = Color(0xFF1D1A4A),
    placeholderColor: Color = Color(0xFF8580B0),
    containerColor: Color = Color.White,
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    cornerRadius: Dp = 15.dp,
    borderWidth: Dp = 3.2.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
    textStyle: TextStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val squash = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(cornerRadius)

    fun dust(caretX: Float) {
        if (reduced) return
        val y = stageSize.height / 2f
        fx.puff(
            Offset(caretX.coerceIn(fx.px(16f), stageSize.width - fx.px(16f)), y + fx.px(10f)),
            size = fx.px(Random.nextFloat() * 2f + 4f),
            lobes = 2,
            vy = -fx.px(22f),
            vx = fx.px(Random.nextFloat() * 20f - 10f),
            life = 0.4f,
        )
        if (Random.nextFloat() < 0.35f) {
            fx.shards(Offset(caretX, y + fx.px(6f)), count = 2, speed = fx.px(110f), size = fx.px(3f), life = 0.5f)
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = squash.value
                scaleY = squash.value
                alpha = if (enabled) 1f else 0.5f
            }
            .onSizeChanged { stageSize = it }
            .drawBehind {
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(6.dp.toPx(), 7.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                )
            },
    ) {
        BasicTextField(
            value = value,
            onValueChange = { next ->
                onValueChange(next)
                if (!reduced) {
                    scope.launch { squash.snapTo(0.985f) }
                    scope.launch { squash.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 700f)) }
                    val x = layout?.let { l -> fx.px(18f) + l.getLineRight(0) } ?: fx.px(60f)
                    dust(x)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    if (state.isFocused && !reduced) {
                        val w = stageSize.width.toFloat()
                        fx.ticks(Offset(w - fx.px(6f), -fx.px(4f)), count = 3, radius = fx.px(5f), length = fx.px(17f), direction = -1.05f, fan = 0.36f, life = 0.5f)
                    }
                },
            enabled = enabled,
            singleLine = singleLine,
            textStyle = textStyle.copy(color = textColor),
            cursorBrush = SolidColor(textColor),
            interactionSource = interaction,
            onTextLayout = { layout = it },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .background(containerColor, shape)
                        .border(borderWidth, borderColor, shape)
                        .padding(contentPadding),
                ) {
                    if (value.isEmpty()) {
                        androidx.compose.foundation.text.BasicText(
                            text = placeholder,
                            style = textStyle.copy(color = placeholderColor, fontWeight = FontWeight.Normal),
                        )
                    }
                    inner()
                }
            },
        )
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
