package com.feeyaz.animations.gestures

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Five stars that pop in one after another.
 *
 * Every star that lights bounces in with a puff of dust. The last one lit gets a fan of wedges and
 * a hollow ポン; five stars also gets a burst and crystal chips behind it. Tapping the lit star again
 * clears the score.
 *
 * @param value Score from 0 to [starCount].
 * @param onValueChange Called with the new score.
 * @param modifier Applied to the row and its effect canvas.
 * @param enabled Disables interaction and dims the row when false.
 * @param starCount Number of stars.
 * @param starColor Fill of a lit star.
 * @param emptyColor Fill of an unlit star.
 * @param borderColor Outline and empty fill colour.
 * @param fxColors Colours used by the drawn wedges, burst and lettering.
 */
@Composable
fun SakugaRating(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    starCount: Int = 5,
    starColor: Color = Color(0xFF8F8DF7),
    emptyColor: Color = Color.White,
    borderColor: Color = Color(0xFF1D1A4A),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val scales = remember(starCount) { List(starCount) { Animatable(1f) } }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    var previous by remember { mutableStateOf(value) }

    LaunchedEffect(value) {
        val was = previous
        previous = value
        scales.forEachIndexed { index, scale ->
            if (index < value && index >= was) {
                delay(scaledDurationMillis(60 * (index - was), speed).toLong())
                scale.snapTo(0.35f)
                scale.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 560f))
            }
        }
    }

    Box(modifier.onSizeChanged { stageSize = it }) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier,
        ) {
            repeat(starCount) { index ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = {
                                val next = if (value == index + 1) 0 else index + 1
                                onValueChange(next)
                                if (reduced || next == 0) return@clickable
                                val center = Offset(
                                    fx.px(22f) + index * fx.px(44f),
                                    stageSize.height / 2f,
                                )
                                fx.puff(Offset(center.x, center.y + fx.px(14f)), size = fx.px(5f), lobes = 2, life = 0.4f)
                                if (index + 1 == next) {
                                    fx.ticks(
                                        center,
                                        count = 9,
                                        radius = fx.px(20f),
                                        length = if (next == starCount) fx.px(26f) else fx.px(17f),
                                        direction = -1.5707964f,
                                        life = 0.55f,
                                        fan = 0.698f,
                                    )
                                    if (next == starCount) {
                                        fx.burst(center, radius = fx.px(46f), life = 0.4f)
                                        fx.shards(center, count = 6, size = fx.px(5f), arc = 6.2831855f)
                                    }
                                    fx.sfx(
                                        "ポン",
                                        Offset(center.x + fx.px(20f), center.y - fx.px(56f)),
                                        sizePx = if (next == starCount) fx.px(40f) else fx.px(31f),
                                        rotation = 0.08f,
                                        life = 0.85f,
                                    )
                                    scope.launch {
                                        delay(scaledDurationMillis(300, speed).toLong())
                                        fx.kira(Offset(center.x - fx.px(22f), center.y - fx.px(30f)), radius = fx.px(8f))
                                    }
                                }
                            },
                        ),
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                ) {
                    Canvas(
                        Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = scales[index].value
                                scaleY = scales[index].value
                                rotationZ = (1f - scales[index].value) * -34f
                            },
                    ) {
                        val path = starPath(size)
                        drawPath(path, if (index < value) starColor else emptyColor)
                        drawPath(path, borderColor, style = Stroke(2.3.dp.toPx()))
                    }
                }
            }
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}

private fun starPath(size: Size): Path {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.minDimension / 2f - size.minDimension * 0.06f
    val inner = outer * 0.45f
    val path = Path()
    repeat(10) { i ->
        val radius = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + i * PI / 5
        val x = cx + cos(angle).toFloat() * radius
        val y = cy + sin(angle).toFloat() * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
