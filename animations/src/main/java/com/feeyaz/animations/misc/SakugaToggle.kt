package com.feeyaz.animations.misc

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.min

/**
 * A switch whose flip is a drawn animation rather than a plain slide.
 *
 * The knob smears across with a torn tail, slams into the end and throws up a splash crown and
 * crystal chips; the track floods, sloshes and settles with a glint. Turning it off plays the
 * same drawing in reverse.
 *
 * @param checked Current on/off state.
 * @param onCheckedChange Invoked with the new state when the switch is flipped.
 * @param modifier Applied to the switch and its effect canvas.
 * @param enabled Disables interaction and dims the switch when false.
 * @param trackOn Fill colour of the flooded track.
 * @param trackOff Fill colour of the empty track.
 * @param knobColor Knob colour.
 * @param borderColor Outline colour of the track and knob.
 * @param shadowColor Hard offset shadow under the track.
 * @param fxColors Colours used by the drawn splash and chips.
 */
@Composable
fun SakugaToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trackOn: Color = Color(0xFF8F8DF7),
    trackOff: Color = Color(0xFFC9CBE0),
    knobColor: Color = Color.White,
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val fraction = remember { Animatable(if (checked) 1f else 0f) }
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (fraction.value == target) return@LaunchedEffect
        fraction.animateTo(target, spring(dampingRatio = 0.5f, stiffness = 300f))
        if (reduced) return@LaunchedEffect
        delay(scaledDurationMillis(40, speed).toLong())
        val w = stageSize.width.toFloat()
        val h = stageSize.height.toFloat()
        val edgeX = if (checked) w - fx.px(27f) else fx.px(27f)
        fx.splash(Offset(edgeX, h - fx.px(12f)), width = fx.px(46f), height = fx.px(30f), life = 0.7f)
        fx.shards(Offset(edgeX, h / 2f), count = 5, speed = fx.px(150f), size = fx.px(5f), life = 0.8f, direction = -1.5707964f, arc = 2.6f)
        fx.kira(Offset(edgeX, fx.px(16f)), radius = fx.px(9f), life = 0.6f)
        fx.puff(Offset(edgeX - (if (checked) 1 else -1) * fx.px(26f), h / 2f), size = fx.px(7f), lobes = 3, vx = if (checked) -fx.px(30f) else fx.px(30f), life = 0.6f)
    }

    Box(
        modifier = modifier
            .size(108.dp, 54.dp)
            .onSizeChanged { stageSize = it }
            .semantics {
                role = Role.Switch
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = { onCheckedChange(!checked) },
            ),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val r = h / 2f
            val border = 3.2.dp.toPx()
            val shadow = 5.dp.toPx()
            val shape = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(0f, 0f, w, h, CornerRadius(r, r)),
                )
            }

            // hard shadow and empty track
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(shadow * 0.7f, shadow),
                size = Size(w, h),
                cornerRadius = CornerRadius(r, r),
            )
            drawRoundRect(
                color = if (checked) trackOn else trackOff,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(r, r),
            )

            // the flood: grows across the track while the knob travels, overshooting on the way
            val travel = (fraction.value).coerceIn(0f, 1f)
            val moving = abs(fraction.value - (if (checked) 1f else 0f))
            val overshoot = 1f + min(0.12f, moving * 0.25f)
            if (checked || travel > 0.001f) {
                clipPath(shape) {
                    val floodWidth = if (checked && travel > 0.99f) w else w * travel + r
                    drawRect(
                        color = trackOn,
                        topLeft = Offset(0f, -h * (overshoot - 1f) * 0.5f),
                        size = Size(floodWidth, h * overshoot),
                    )
                }
            }

            drawRoundRect(
                color = borderColor,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(border),
            )

            // knob: stretches along the direction of travel and leaves a torn tail behind it
            val padding = border + 4.dp.toPx()
            val knobRadius = (h - padding * 2f) / 2f
            val x = padding + knobRadius + (w - padding * 2f - knobRadius * 2f) * travel
            val stretch = 1f + min(0.5f, moving * 0.9f)
            val knobW = knobRadius * 2f * stretch
            val knobLeft = if (fraction.value >= (if (checked) 1f else 0f)) x - knobW else x - knobRadius * 2f + (knobRadius * 2f - knobW)
            val knobTop = h / 2f - knobRadius
            val direction = if (fraction.value >= 0.5f) 1f else -1f
            for (i in 1..2) {
                val tailW = knobRadius * 2f * (0.55f - i * 0.14f)
                val tailX = if (direction > 0) knobLeft - tailW * 1.1f * i else knobLeft + knobW + tailW * 1.1f * (i - 1)
                if (moving > 0.02f) {
                    drawRoundRect(
                        color = if (checked) trackOn else trackOff,
                        topLeft = Offset(tailX, h / 2f - knobRadius * 0.55f),
                        size = Size(tailW, knobRadius * 1.1f),
                        cornerRadius = CornerRadius(tailW / 2f, tailW / 2f),
                    )
                }
            }
            drawRoundRect(
                color = knobColor,
                topLeft = Offset(knobLeft, knobTop),
                size = Size(knobW, knobRadius * 2f),
                cornerRadius = CornerRadius(knobRadius, knobRadius),
            )
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(knobLeft, knobTop),
                size = Size(knobW, knobRadius * 2f),
                cornerRadius = CornerRadius(knobRadius, knobRadius),
                style = Stroke(border),
            )
            withTransform({
                translate(knobLeft + knobW * 0.55f, knobTop + knobRadius * 0.55f)
                rotate(-0.5f)
            }) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset.Zero,
                    size = Size(knobW * 0.22f, knobRadius * 0.22f),
                    cornerRadius = CornerRadius(knobRadius * 0.11f, knobRadius * 0.11f),
                )
            }
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
