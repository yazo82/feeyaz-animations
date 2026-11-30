package com.feeyaz.animations.gestures

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A range slider whose thumb leans, stretches and drags a cloud behind it.
 *
 * The thumb teardrops along the drag and lags on a spring while the value bubble tilts with the
 * speed. Drag fast and cumulus rolls up behind the thumb with speed lines and chips; let go while
 * moving and a crescent flies on ahead with シュッ.
 *
 * @param value Current position from 0 to 1.
 * @param onValueChange Called continuously while the value changes.
 * @param modifier Applied to the slider and its effect canvas.
 * @param enabled Disables interaction and dims the slider when false.
 * @param valueText Text shown in the bubble; defaults to the rounded percentage.
 * @param trackColor Empty track fill.
 * @param fillColor Filled part of the track and the bubble shadow.
 * @param thumbColor Thumb fill.
 * @param borderColor Outline of the track, thumb and bubble.
 * @param fxColors Colours used by the drawn clouds, slashes and lettering.
 */
@Composable
fun SakugaSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueText: String? = null,
    trackColor: Color = Color.White,
    fillColor: Color = Color(0xFF8F8DF7),
    thumbColor: Color = Color.White,
    borderColor: Color = Color(0xFF1D1A4A),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val thumb = remember { Animatable(value.coerceIn(0f, 1f)) }
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var velocity by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val sliderWidth = fx.px(230f)

    val label = valueText ?: "${(value * 100).roundToInt()}%"

    fun seek(fraction: Float, fromDrag: Boolean) {
        val f = fraction.coerceIn(0f, 1f)
        onValueChange(f)
        scope.launch {
            thumb.animateTo(f, spring(dampingRatio = 0.92f, stiffness = 420f))
        }
        if (!fromDrag || reduced) return
        // a bank of cumulus rolls up behind a fast thumb
        if (abs(velocity) > fx.px(1.4f) * 20f) {
            val direction = if (velocity > 0f) 1 else -1
            val center = Offset(fx.px(28f) + thumb.value * (sliderWidth - fx.px(56f)), fx.px(56f))
            val big = min(1f, abs(velocity) / (fx.px(2.4f) * 20f))
            if (System.currentTimeMillis() % 90L < 20L) {
                fx.puff(
                    Offset(center.x - direction * fx.px(20f), center.y - fx.px(10f)),
                    size = fx.px(6f) + fx.px(9f) * big,
                    lobes = 4,
                    vx = -direction * fx.px(46f),
                    vy = -fx.px(36f),
                    life = 0.85f,
                )
                fx.lines(Offset(center.x - direction * fx.px(16f), center.y), count = 1, direction = if (direction > 0) Math.PI.toFloat() else 0f, length = fx.px(60f), spread = fx.px(2f), life = 0.24f)
            }
        }
    }

    fun release() {
        dragging = false
        if (reduced) return
        val direction = if (velocity >= 0f) 1f else -1f
        val fast = abs(velocity) > fx.px(1.3f) * 20f
        val center = Offset(fx.px(28f) + thumb.value * (sliderWidth - fx.px(56f)), fx.px(56f))
        if (fast) {
            fx.slash(Offset(center.x + direction * fx.px(34f), center.y), length = fx.px(110f), angle = if (direction > 0) 0f else Math.PI.toFloat(), thickness = fx.px(9f), life = 0.5f, color = fxColors.shade)
            fx.burst(Offset(center.x + direction * fx.px(4f), center.y), radius = fx.px(24f), spikes = 11, life = 0.28f)
            fx.shards(Offset(center.x + direction * fx.px(10f), center.y), count = 4, size = fx.px(4f), direction = if (direction > 0) 0f else Math.PI.toFloat(), arc = 2.4f)
            fx.lines(Offset(center.x - direction * fx.px(16f), center.y), count = 1, direction = if (direction > 0) Math.PI.toFloat() else 0f, length = fx.px(60f), spread = fx.px(2f), life = 0.24f)
            fx.sfx("シュッ", Offset(center.x - direction * fx.px(6f), center.y - fx.px(78f)), sizePx = fx.px(34f), rotation = -0.16f, life = 0.75f)
            scope.launch {
                delay(scaledDurationMillis(520, speed).toLong())
                fx.puff(Offset(center.x - direction * fx.px(60f), center.y - fx.px(34f)), size = fx.px(11f), lobes = 4, vy = -fx.px(10f), life = 0.8f)
                fx.wob(Offset(center.x - direction * fx.px(82f), center.y - fx.px(34f)), direction = -1, radius = fx.px(9f))
            }
        }
        if (thumb.value >= 0.99f || thumb.value <= 0.01f) {
            fx.shards(center, count = 5, direction = if (direction > 0) Math.PI.toFloat() else 0f, arc = 2f)
        }
        velocity = 0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .onSizeChanged { stageSize = it }
            .pointerInput(enabled, sliderWidth) {
                if (!enabled) return@pointerInput
                detectTapGestures { position -> seek(((position.x - fx.px(28f)) / (sliderWidth - fx.px(56f))), false) }
            }
            .pointerInput(enabled, sliderWidth) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { position ->
                        dragging = true
                        seek(((position.x - fx.px(28f)) / (sliderWidth - fx.px(56f))), true)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        velocity = dragAmount.x
                        seek(((change.position.x - fx.px(28f)) / (sliderWidth - fx.px(56f))), true)
                    },
                    onDragEnd = { release() },
                    onDragCancel = { release() },
                )
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val trackTop = 48.dp.toPx()
            val trackHeight = 14.dp.toPx()
            val trackWidth = sliderWidth
            val thumbX = 28.dp.toPx() + thumb.value.coerceIn(0f, 1f) * (trackWidth - 56.dp.toPx())
            val border = 3.2.dp.toPx()
            val trackRadius = trackHeight / 2f

            drawRoundRect(
                color = fxColors.shade,
                topLeft = Offset(6.dp.toPx(), trackTop + 7.dp.toPx()),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackRadius, trackRadius),
            )
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, trackTop),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackRadius, trackRadius),
            )
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(0f, trackTop),
                size = Size((thumbX + 6.dp.toPx()).coerceIn(0f, trackWidth), trackHeight),
                cornerRadius = CornerRadius(trackRadius, trackRadius),
            )
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(0f, trackTop),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackRadius, trackRadius),
                style = Stroke(border),
            )

            // value bubble: leans with the drag speed
            val textStyle = TextStyle(
                color = borderColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            val layout = fx.measurer.measure(label, textStyle, maxLines = 1)
            val bubbleW = (layout.size.width + 18.dp.toPx()).coerceAtLeast(46.dp.toPx())
            val bubbleH = layout.size.height + 8.dp.toPx()
            val bubbleX = (thumbX - bubbleW / 2f).coerceIn(0f, trackWidth - bubbleW)
            val bubbleY = 8.dp.toPx()
            withTransform({
                rotate(degrees = (-velocity * 0.02f).coerceIn(-14f, 14f), pivot = Offset(thumbX, bubbleY + bubbleH))
            }) {
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(bubbleX + 4.dp.toPx(), bubbleY + 5.dp.toPx()),
                    size = Size(bubbleW, bubbleH),
                    cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                )
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(bubbleX, bubbleY),
                    size = Size(bubbleW, bubbleH),
                    cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(bubbleX, bubbleY),
                    size = Size(bubbleW, bubbleH),
                    cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                    style = Stroke(2.6.dp.toPx()),
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(bubbleX + (bubbleW - layout.size.width) / 2f, bubbleY + (bubbleH - layout.size.height) / 2f),
                )
            }

            // thumb: teardrop that stretches along the direction of travel
            val stretch = 1f + min(0.55f, abs(velocity) * 0.06f)
            val thumbH = 28.dp.toPx()
            val thumbW = 28.dp.toPx() * stretch
            val left = if (velocity >= 0f) thumbX - thumbW / 2f else thumbX - 14.dp.toPx() + (28.dp.toPx() - thumbW) / 2f
            drawRoundRect(
                color = fxColors.shade,
                topLeft = Offset(left + 4.dp.toPx(), trackTop + thumbH / 2f - thumbH / 2f + 6.dp.toPx()),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbH / 2f, thumbH / 2f),
            )
            drawRoundRect(
                color = thumbColor,
                topLeft = Offset(left, trackTop + 7.dp.toPx() - thumbH / 2f + trackHeight / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbH / 2f, thumbH / 2f),
            )
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(left, trackTop + 7.dp.toPx() - thumbH / 2f + trackHeight / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbH / 2f, thumbH / 2f),
                style = Stroke(border),
            )
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
