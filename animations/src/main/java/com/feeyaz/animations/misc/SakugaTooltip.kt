package com.feeyaz.animations.misc

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.delay

/**
 * A help button whose hint springs out like a speech bubble.
 *
 * Tapping the button springs the bubble open with a small rotation, puffs smoke either side of it,
 * throws a ring off the button and lands a hollow カチッ. Tapping again closes it.
 *
 * @param hint Text shown in the bubble.
 * @param modifier Applied to the tooltip and its effect canvas.
 * @param enabled Disables interaction and dims the button when false.
 * @param buttonText Content of the round button, usually a question mark or an icon glyph.
 * @param containerColor Bubble and button fill.
 * @param contentColor Bubble and button text colour.
 * @param borderColor Outline colour.
 * @param shadowColor Hard offset shadow under the bubble and button.
 * @param fxColors Colours used by the drawn puffs, ring and lettering.
 */
@Composable
fun SakugaTooltip(
    hint: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonText: String = "?",
    containerColor: Color = Color.White,
    contentColor: Color = Color(0xFF1D1A4A),
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val open = remember { Animatable(0f) }
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    var shown by remember { mutableStateOf(false) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var bubbleSize by remember { mutableStateOf(IntSize.Zero) }
    val bubbleShape = RoundedCornerShape(13.dp)

    LaunchedEffect(shown) {
        open.animateTo(if (shown) 1f else 0f, spring(dampingRatio = 0.55f, stiffness = 460f))
        if (!shown || reduced) return@LaunchedEffect
        delay(scaledDurationMillis(120, speed).toLong())
        val w = stageSize.width.toFloat()
        val h = stageSize.height.toFloat()
        val bubbleW = bubbleSize.width.toFloat()
        val bubbleH = bubbleSize.height.toFloat()
        val cy = h - fx.px(42f) - fx.px(16f) - bubbleH / 2f
        fx.puff(Offset(w / 2f - bubbleW / 2f - fx.px(8f), cy - fx.px(12f)), size = fx.px(8f), lobes = 4, vx = -fx.px(14f), vy = -fx.px(10f), life = 0.8f)
        fx.puff(Offset(w / 2f + bubbleW / 2f + fx.px(10f), cy + fx.px(12f)), size = fx.px(8f), lobes = 4, vx = fx.px(14f), vy = -fx.px(6f), life = 0.8f)
        fx.ticks(Offset(w / 2f + bubbleW / 2f - fx.px(2f), cy - bubbleH / 2f - fx.px(6f)), count = 3, radius = fx.px(5f), length = fx.px(16f), direction = -1f, life = 0.5f, fan = 0.36f)
        fx.ring(Offset(w / 2f, h - fx.px(21f)), rx = fx.px(22f), ry = fx.px(5f), width = fx.px(3f), life = 0.5f)
        fx.sfx("カチッ", Offset(w / 2f + fx.px(6f), cy - fx.px(46f)), sizePx = fx.px(30f), rotation = -0.08f, life = 1.6f)
    }

    Box(modifier = modifier.onSizeChanged { stageSize = it }) {
    Column(
        modifier = Modifier.align(Alignment.BottomCenter),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val s = open.value.coerceIn(0f, 1.1f)
                    scaleX = s
                    scaleY = s
                    rotationZ = (1f - s) * -10f
                    alpha = open.value.coerceIn(0f, 1f)
                }
                .onSizeChanged { bubbleSize = it }
                .drawBehind {
                    drawRoundRect(
                        color = shadowColor,
                        topLeft = Offset(6.dp.toPx(), 7.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                    )
                }
                .clip(bubbleShape)
                .background(containerColor)
                .border(3.2.dp, borderColor, bubbleShape)
                .widthIn(min = 120.dp, max = 220.dp)
                .padding(horizontal = 14.dp, vertical = 11.dp)
                .alpha(if (open.value > 0.01f) 1f else 0f),
        ) {
            BasicText(
                text = hint,
                style = TextStyle(
                    color = contentColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                ),
            )
        }
        Canvas(Modifier.size(18.dp, 13.dp).alpha(if (open.value > 0.05f) 1f else 0f)) {
            val s = open.value
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            graphicsLayerTransform(s) { drawPath(path, containerColor) }
            val outline = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
            }
            graphicsLayerTransform(s) {
                drawPath(outline, borderColor, style = Stroke(3.2.dp.toPx(), join = StrokeJoin.Round))
            }
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .drawBehind {
                    drawCircle(shadowColor, radius = size.minDimension / 2f - 1.dp.toPx(), center = Offset(size.width / 2f + 4.dp.toPx(), size.height / 2f + 5.dp.toPx()))
                }
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(containerColor)
                .border(3.2.dp, borderColor, androidx.compose.foundation.shape.CircleShape)
                .alpha(if (enabled) 1f else 0.5f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = { shown = !shown },
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = buttonText,
                style = TextStyle(color = contentColor, fontSize = 20.sp, fontWeight = FontWeight.Black),
            )
        }
    }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.graphicsLayerTransform(
    scale: Float,
    block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
    val s = scale.coerceIn(0f, 1.1f)
    scale(s, s, pivot = center) { block() }
}
