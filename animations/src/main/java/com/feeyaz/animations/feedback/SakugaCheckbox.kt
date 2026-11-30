package com.feeyaz.animations.feedback

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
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
 * A checkbox that ticks itself off like a manga panel.
 *
 * Ticking it pops the box, swings two crescents around it, throws crystal chips and draws the tick
 * on with ズザッ in dotted lettering. Unticking puffs it quietly away.
 *
 * @param checked Current state.
 * @param onCheckedChange Invoked with the new state.
 * @param label Text shown beside the box.
 * @param modifier Applied to the label row and its effect canvas.
 * @param enabled Disables interaction and dims the control when false.
 * @param boxColor Box fill colour.
 * @param tickColor Tick and outline colour.
 * @param borderColor Border of the box.
 * @param shadowColor Hard offset shadow behind the box.
 * @param labelColor Label colour.
 * @param fxColors Colours used by the drawn crescents, chips and lettering.
 */
@Composable
fun SakugaCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    boxColor: Color = Color.White,
    tickColor: Color = Color(0xFF1D1A4A),
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    labelColor: Color = Color(0xFF1D1A4A),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val tick = remember { Animatable(if (checked) 1f else 0f) }
    val pop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(checked) {
        tick.animateTo(if (checked) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 300f))
    }

    Box(modifier.onSizeChanged { stageSize = it }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onClick = {
                        val next = !checked
                        onCheckedChange(next)
                        if (reduced) return@clickable
                        scope.launch {
                            pop.snapTo(0.68f)
                            pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 600f))
                        }
                        val center = Offset(fx.px(19f), stageSize.height / 2f)
                        if (next) {
                            fx.slash(Offset(center.x + fx.px(8f), center.y + fx.px(2f)), length = fx.px(110f), angle = -0.42f, thickness = fx.px(10f), life = 0.5f)
                            fx.slash(Offset(center.x - fx.px(6f), center.y + fx.px(12f)), length = fx.px(80f), angle = 2.72f, thickness = fx.px(6f), life = 0.55f)
                            fx.lines(Offset(center.x - fx.px(34f), center.y + fx.px(26f)), count = 6, direction = 2.75f, length = fx.px(60f), spread = fx.px(14f))
                            fx.shards(center, count = 6, speed = fx.px(190f), size = fx.px(6f), arc = 6.2831855f, gravity = fx.px(260f))
                            fx.sfx("ズザッ", Offset(center.x + fx.px(30f), center.y - fx.px(62f)), sizePx = fx.px(38f), dotted = true, life = 1.1f)
                            scope.launch {
                                delay(scaledDurationMillis(380, speed).toLong())
                                fx.kira(Offset(center.x + fx.px(24f), center.y - fx.px(22f)), radius = fx.px(9f))
                            }
                        } else {
                            fx.puff(center, size = fx.px(7f), lobes = 3, life = 0.4f)
                        }
                    },
                )
                .padding(vertical = 2.dp),
        ) {
            Canvas(
                Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                        rotationZ = (1f - pop.value) * 20f
                    },
            ) {
                val radius = 9.dp.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(5.dp.toPx(), 6.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(radius, radius),
                )
                drawRoundRect(
                    color = boxColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(radius, radius),
                )
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(3.2.dp.toPx()),
                )
                val p = tick.value.coerceIn(0f, 1f)
                if (p > 0.01f) {
                    val path = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.76f)
                        lineTo(size.width * 0.84f, size.height * 0.26f)
                    }
                    clipRect(right = size.width * p) {
                        drawPath(
                            path,
                            tickColor,
                            style = Stroke(4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }
            BasicText(
                text = label,
                style = TextStyle(color = labelColor, fontSize = 15.sp, fontWeight = FontWeight.Medium),
            )
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
