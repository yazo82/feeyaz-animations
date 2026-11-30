package com.feeyaz.animations.feedback

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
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

/**
 * A notification that streaks in like a comic panel and lands in its own dust.
 *
 * The card smears in from the left with speed lines, lands in a cloud of dust with ズザッ in dotted
 * lettering, wobbles, then leaves by shrinking.
 *
 * @param message Text shown in the toast.
 * @param visible Whether the toast is on screen. The host keeps its layout space while hidden.
 * @param onDismiss Called when the toast should hide, either after [durationMillis] or on tap of the
 *   close button. Hide it by setting [visible] to false.
 * @param modifier Applied to the toast and its effect canvas.
 * @param durationMillis How long the toast stays before asking to be dismissed.
 * @param containerColor Card fill.
 * @param contentColor Message colour.
 * @param borderColor Border colour and icon outline.
 * @param iconColor Icon disc colour.
 * @param fxColors Colours used by the drawn dust, slashes and lettering.
 */
@Composable
fun SakugaToast(
    message: String,
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Int = 2600,
    containerColor: Color = Color.White,
    contentColor: Color = Color(0xFF1D1A4A),
    borderColor: Color = Color(0xFF1D1A4A),
    iconColor: Color = Color(0xFF8F8DF7),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val offset = remember { Animatable(0f) }
    val scale = remember { Animatable(0f) }
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(visible) {
        if (visible) {
            scale.snapTo(1f)
            offset.snapTo(-fx.px(260f))
            offset.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.42f, stiffness = 280f),
                initialVelocity = if (reduced) 0f else fx.px(900f),
            )
            if (!reduced) {
                val w = stageSize.width.toFloat()
                val h = stageSize.height.toFloat()
                val center = Offset(w / 2f, h / 2f)
                fx.lines(Offset(-fx.px(4f), center.y), count = 9, direction = Math.PI.toFloat(), length = fx.px(70f), spread = fx.px(18f), life = 0.4f)
                listOf(-0.5f, -0.36f, -0.2f).forEach { u ->
                    fx.puff(Offset(w / 2f + w * u, h / 2f + h / 2f + fx.px(4f)), size = fx.px(10f), lobes = 4, vx = -fx.px(20f), vy = -fx.px(8f), life = 0.85f)
                }
                fx.sfx("ズザッ", Offset(w / 2f - fx.px(24f), -fx.px(2f)), sizePx = fx.px(38f), rotation = -0.1f, dotted = true, life = 1.1f)
                fx.wob(Offset(w + fx.px(6f), center.y), direction = 1)
            }
            delay(scaledDurationMillis(durationMillis, speed).toLong())
            onDismiss()
        } else if (scale.value > 0.01f) {
            offset.snapTo(0f)
            scale.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 500f))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .onSizeChanged { stageSize = it },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(236.dp)
                .graphicsLayer {
                    translationX = offset.value
                    val stretch = 1f + kotlin.math.min(0.4f, kotlin.math.abs(offset.velocity) * 0.0004f)
                    scaleX = stretch * scale.value
                    scaleY = scale.value / kotlin.math.sqrt(stretch)
                }
                .alpha(scale.value)
                .clip(shape)
                .background(containerColor)
                .border(3.2.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Canvas(Modifier.size(28.dp)) {
                drawCircle(iconColor)
                drawCircle(borderColor, style = Stroke(2.4.dp.toPx()))
                val path = Path().apply {
                    moveTo(size.width * 0.25f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.72f)
                    lineTo(size.width * 0.76f, size.height * 0.3f)
                }
                drawPath(path, Color.White, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            BasicText(
                text = message,
                modifier = Modifier.weight(1f),
                style = TextStyle(color = contentColor, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
            BasicText(
                text = "✕",
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onDismiss() },
                    )
                    .padding(4.dp),
                style = TextStyle(color = contentColor, fontSize = 15.sp, fontWeight = FontWeight.Black),
            )
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}

private val shape = RoundedCornerShape(15.dp)
