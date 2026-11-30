package com.feeyaz.animations.feedback

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * A radio group where the picked dot springs in and pops off a fan of wedges.
 *
 * Selecting an option throws accent wedges and speed lines from the dot, drifts two puffs away and
 * lands a hollow ポン. The previously selected dot shrinks back on the same spring.
 *
 * @param options Labels for each choice.
 * @param selectedIndex Index of the selected option, or -1 for none.
 * @param onSelect Called with the new index.
 * @param modifier Applied to the option column and its effect canvas.
 * @param enabled Disables interaction and dims the group when false.
 * @param dotFill Fill of the selected dot.
 * @param borderColor Ring colour of every dot.
 * @param labelColor Label colour.
 * @param fxColors Colours used by the drawn wedges, puffs and lettering.
 */
@Composable
fun SakugaRadioGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dotFill: Color = Color(0xFF8F8DF7),
    borderColor: Color = Color(0xFF1D1A4A),
    labelColor: Color = Color(0xFF1D1A4A),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val dots = remember(options.size) {
        options.mapIndexed { index, _ -> Animatable(if (index == selectedIndex) 1f else 0f) }
    }
    val scope = rememberCoroutineScope()
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current
    var stageSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(selectedIndex, options.size) {
        dots.forEachIndexed { index, dot ->
            dot.animateTo(if (index == selectedIndex) 1f else 0f, spring(dampingRatio = 0.45f, stiffness = 520f))
        }
    }

    Box(modifier.onSizeChanged { stageSize = it }) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            options.forEachIndexed { index, label ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = {
                                if (index == selectedIndex) return@clickable
                                onSelect(index)
                                if (reduced) return@clickable
                                val center = Offset(
                                    fx.px(16f),
                                    index * fx.px(44f) + fx.px(16f),
                                )
                                fx.ticks(center, count = 4, radius = fx.px(20f), length = fx.px(15f), direction = -2.3f, life = 0.5f, fan = 0.36f)
                                fx.lines(Offset(center.x - fx.px(26f), center.y + fx.px(18f)), count = 3, direction = 2.6f, length = fx.px(26f), spread = fx.px(6f))
                                fx.puff(Offset(center.x + fx.px(26f), center.y - fx.px(22f)), size = fx.px(8f), lobes = 3, vx = fx.px(16f), vy = -fx.px(14f), life = 0.7f)
                                fx.sfx("ポン", Offset(center.x + fx.px(70f), center.y - fx.px(76f)), sizePx = fx.px(30f), rotation = 0.06f, life = 0.8f)
                                scope.launch {
                                    delay(scaledDurationMillis(120, speed).toLong())
                                    fx.puff(Offset(center.x + fx.px(78f), center.y + fx.px(2f)), size = fx.px(7f), lobes = 3, vx = fx.px(10f), vy = -fx.px(10f), life = 0.6f)
                                }
                            },
                        )
                        .padding(vertical = 2.dp),
                ) {
                    Canvas(Modifier.size(32.dp)) {
                        val ring = 3.2.dp.toPx()
                        drawCircle(Color.White, radius = size.minDimension / 2f)
                        drawCircle(borderColor, radius = size.minDimension / 2f, style = Stroke(ring))
                        val scale = dots[index].value.coerceIn(0f, 1.2f)
                        if (scale > 0.01f) {
                            drawCircle(dotFill, radius = size.minDimension * 0.3f * scale)
                        }
                    }
                    BasicText(
                        text = label,
                        style = TextStyle(color = labelColor, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
