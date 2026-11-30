package com.feeyaz.animations.buttons

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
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
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * A button that reacts like an anime impact frame.
 *
 * Press it and it squashes flat while wedges snap above it and the edges wobble. Release and it
 * inverts for one frame, throws a spiked burst, crystals and four smoke clouds behind it, lands
 * ドン! above the centre, then springs tall and drifts smoke rings. [done] lands a drawn check.
 *
 * @param text Label shown inside the button.
 * @param onClick Invoked when the button is activated.
 * @param modifier Applied to the button and its effect canvas.
 * @param enabled Disables interaction and dims the button when false.
 * @param done Draws a confirmation check on the right of the label.
 * @param background Resting fill colour.
 * @param contentColor Label colour at rest.
 * @param borderColor Border colour at rest.
 * @param shadowColor Hard offset shadow drawn behind the button.
 * @param cornerRadius Corner radius of the button.
 * @param borderWidth Border thickness.
 * @param contentPadding Inner padding around the label.
 * @param fxColors Colours used by the drawn impact effects.
 */
@Composable
fun SakugaImpactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    done: Boolean = false,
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
    val pop = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }
    val check = remember { Animatable(0f) }
    val inverted = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val reduced = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    val shape = RoundedCornerShape(cornerRadius)

    LaunchedEffect(pressed, enabled) {
        if (pressed && enabled) {
            squash.animateTo(0.5f, spring(dampingRatio = 0.42f, stiffness = 520f))
        } else {
            squash.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 520f))
        }
    }

    LaunchedEffect(pressed, enabled, stageSize) {
        if (!pressed || !enabled || stageSize.width == 0) return@LaunchedEffect
        val w = stageSize.width.toFloat()
        val h = stageSize.height.toFloat()
        fx.ticks(Offset(w / 2f, -fx.px(6f)), count = 3, radius = fx.px(4f), length = fx.px(14f), direction = -1.5707964f, fan = 0.5f)
        fx.wob(Offset(-fx.px(6f), h / 2f), direction = -1, radius = fx.px(10f), life = 0.3f)
        fx.wob(Offset(w + fx.px(6f), h / 2f), direction = 1, radius = fx.px(10f), life = 0.3f)
        fx.lines(Offset(w / 2f, h + fx.px(10f)), count = 3, direction = 0f, length = fx.px(16f), spread = fx.px(1f), life = 0.25f)
    }

    LaunchedEffect(done) {
        if (done) {
            check.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 420f))
            if (stageSize.width > 0) {
                fx.kira(Offset(stageSize.width - fx.px(22f), stageSize.height / 2f + fx.px(2f)), radius = fx.px(15f), life = 1f)
            }
        } else {
            check.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { stageSize = it }
            .graphicsLayer {
                scaleX = (1f + (1f - squash.value) * 0.24f) * pop.value
                scaleY = squash.value * pop.value
                rotationZ = tilt.value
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
        val surface = if (inverted.value) fxColors.ink else background
        val ink = if (inverted.value) background else contentColor
        Row(
            modifier = Modifier
                .clip(shape)
                .background(surface)
                .border(borderWidth, if (inverted.value) surface else borderColor, shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        onClick()
                        if (reduced) return@clickable
                        scope.launch {
                            inverted.value = true
                            squash.snapTo(min(squash.value, 0.6f))
                            pop.snapTo(1.24f)
                            tilt.snapTo(-5f)
                            val w = stageSize.width.toFloat()
                            val h = stageSize.height.toFloat()
                            val center = Offset(w / 2f, h / 2f)
                            fx.burst(center, radius = fx.px(98f), spikes = 17, life = 0.48f)
                            fx.shards(center, count = 11, speed = fx.px(260f), size = fx.px(9f), life = 0.95f, arc = 6.2831855f, gravity = fx.px(300f))
                            listOf(-1f to -0.5f, 1f to -1f, -1f to 0.9f, 1f to 1f).forEach { (dx, dy) ->
                                fx.puff(
                                    Offset(w / 2f + dx * (w / 2f + fx.px(6f)), h / 2f + dy * fx.px(26f)),
                                    size = fx.px(12f + (dx + 1f) * 2f),
                                    lobes = 5,
                                    vx = dx * fx.px(46f),
                                    vy = dy * fx.px(30f) - fx.px(6f),
                                    life = 0.85f,
                                )
                            }
                            fx.sfx("ドン!", Offset(w / 2f + fx.px(10f), -fx.px(84f)), sizePx = fx.px(58f), rotation = -0.12f, life = 1.05f)
                            fx.ticks(Offset(w / 2f - fx.px(96f), h / 2f - fx.px(70f)), count = 2, radius = fx.px(4f), length = fx.px(22f), direction = -2.4f, life = 0.45f)
                            fx.ticks(Offset(w / 2f + fx.px(110f), h / 2f - fx.px(60f)), count = 2, radius = fx.px(4f), length = fx.px(22f), direction = -0.7f, life = 0.45f)
                            delay(scaledDurationMillis(190, speed).toLong())
                            inverted.value = false
                            squash.snapTo(1.22f)
                            fx.wob(Offset(-fx.px(8f), h / 2f), direction = -1)
                            fx.wob(Offset(w + fx.px(8f), h / 2f), direction = 1)
                            fx.donut(Offset(w / 2f + fx.px(6f), h / 2f - fx.px(44f)), radius = fx.px(30f), vx = fx.px(22f), vy = -fx.px(52f), life = 1.25f)
                            delay(scaledDurationMillis(90, speed).toLong())
                            fx.donut(Offset(w / 2f + fx.px(54f), h / 2f - fx.px(50f)), radius = fx.px(18f), vx = fx.px(34f), vy = -fx.px(40f), life = 1.1f)
                            delay(scaledDurationMillis(170, speed).toLong())
                            fx.donut(Offset(w / 2f + fx.px(86f), h / 2f - fx.px(46f)), radius = fx.px(10f), vx = fx.px(40f), vy = -fx.px(30f), life = 0.95f)
                            fx.shards(Offset(w / 2f - fx.px(30f), h / 2f + fx.px(30f)), count = 2, speed = fx.px(20f), size = fx.px(6f), direction = 1.5707964f, arc = 1f, gravity = fx.px(380f))
                            fx.shards(Offset(w / 2f + fx.px(34f), h / 2f + fx.px(30f)), count = 2, speed = fx.px(20f), size = fx.px(6f), direction = 1.5707964f, arc = 1f, gravity = fx.px(380f))
                        }
                        scope.launch {
                            pop.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 300f))
                            tilt.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 260f))
                        }
                    },
                )
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BasicText(
                text = text,
                style = TextStyle(
                    color = ink,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.1).sp,
                ),
            )
            if (check.value > 0.01f || done) {
                val checkColor = fxColors.accent
                androidx.compose.foundation.Canvas(Modifier.size(24.dp, 18.dp)) {
                    val p = check.value.coerceIn(0f, 1f)
                    if (p <= 0.01f) return@Canvas
                    val path = Path().apply {
                        moveTo(3.dp.toPx() * p, 9.5.dp.toPx())
                        lineTo(9.dp.toPx() * p, 15.5.dp.toPx())
                        lineTo(21.dp.toPx() * p, 2.5.dp.toPx())
                    }
                    scale(p, p, pivot = Offset.Zero) {
                        drawPath(path, checkColor, style = Stroke(4.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
