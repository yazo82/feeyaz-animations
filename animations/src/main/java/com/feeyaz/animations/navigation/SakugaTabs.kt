package com.feeyaz.animations.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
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
import kotlin.math.abs

/**
 * A tab strip where the raised tab itself slides to the one you pick.
 *
 * The indicator stretches as it travels, lands below the tab with a small lift, and throws wedges
 * above it, a puff at the side it came from and speed lines behind it.
 *
 * @param tabs Labels for each tab.
 * @param selectedIndex Index of the active tab.
 * @param onSelect Called with the new index.
 * @param modifier Applied to the strip and its effect canvas.
 * @param enabled Disables interaction and dims the strip when false.
 * @param containerColor Fill of the strip and the indicator.
 * @param contentColor Label colour of unselected tabs.
 * @param selectedContentColor Label colour of the selected tab.
 * @param borderColor Outline colour.
 * @param shadowColor Hard offset shadow under the strip.
 * @param fxColors Colours used by the drawn wedges, puffs and speed lines.
 */
@Composable
fun SakugaTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color.White,
    contentColor: Color = Color(0xFF1D1A4A),
    selectedContentColor: Color = Color(0xFF1D1A4A),
    borderColor: Color = Color(0xFF1D1A4A),
    shadowColor: Color = Color(0xFFB8B3FF),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val bounds = remember { mutableStateMapOf<Int, Rect>() }
    val offsetX = remember { Animatable(0f) }
    val width = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }
    var previous by remember { mutableStateOf(selectedIndex) }
    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    val fx = rememberSakugaFx(fxColors)
    val speed = LocalAnimationSpeed.current
    val reduced = LocalReducedMotion.current

    LaunchedEffect(selectedIndex, bounds.size) {
        val target = bounds[selectedIndex] ?: return@LaunchedEffect
        if (bounds.size < tabs.size) return@LaunchedEffect
        val dir = if (selectedIndex >= previous) 1 else -1
        previous = selectedIndex
        if (width.value == 0f) {
            offsetX.snapTo(target.left)
            width.snapTo(target.width)
            return@LaunchedEffect
        }
        lift.snapTo(-5f)
        offsetX.animateTo(target.left, spring(dampingRatio = 0.85f, stiffness = 320f))
        width.animateTo(target.width, spring(dampingRatio = 0.85f, stiffness = 320f))
        lift.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 420f))
        if (reduced) return@LaunchedEffect
        delay(scaledDurationMillis(30, speed).toLong())
        val h = stageSize.height.toFloat()
        fx.ticks(Offset(target.center.x, -fx.px(12f)), count = 3, radius = fx.px(4f), length = fx.px(15f), direction = -1.5707964f, fan = 0.5f, life = 0.5f)
        fx.puff(Offset(target.left - dir * fx.px(12f), h / 2f - fx.px(6f)), size = fx.px(9f), lobes = 4, vx = -dir * fx.px(20f), vy = -fx.px(12f), life = 0.7f)
        fx.lines(Offset(target.center.x - dir * target.width / 2f, h / 2f), count = 4, direction = if (dir > 0) Math.PI.toFloat() else 0f, length = fx.px(34f), spread = fx.px(10f))
        delay(scaledDurationMillis(90, speed).toLong())
        fx.puff(Offset(target.left - dir * fx.px(20f), h / 2f + fx.px(14f)), size = fx.px(6f), lobes = 3, vx = -dir * fx.px(14f), life = 0.55f)
    }

    Box(
        modifier = modifier.onSizeChanged { stageSize = it },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val h = stageSize.height.toFloat()
            val w = stageSize.width.toFloat()
            val badge = 3.2.dp.toPx()
            if (w <= 0f) return@Canvas
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(6.dp.toPx(), 7.dp.toPx()),
                size = Size(w, h),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )
            drawRoundRect(
                color = containerColor,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
            )
            val r = 13.dp.toPx()
            val ind = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = offsetX.value,
                        top = -11.dp.toPx() + lift.value,
                        right = offsetX.value + width.value,
                        bottom = h,
                        topLeftCornerRadius = CornerRadius(r, r),
                        topRightCornerRadius = CornerRadius(r, r),
                    ),
                )
            }
            drawPath(ind, containerColor)
            drawPath(ind, borderColor, style = Stroke(badge))
            drawRoundRect(
                color = borderColor,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(badge),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                BasicText(
                    text = label,
                    style = TextStyle(
                        color = if (selected) selectedContentColor else contentColor.copy(alpha = 0.72f),
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                    ),
                    modifier = Modifier
                        .onGloballyPositioned { bounds[index] = it.boundsInParent() }
                        .padding(horizontal = 15.dp, vertical = 10.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.Tab,
                            onClick = { if (index != selectedIndex) onSelect(index) },
                        ),
                )
            }
        }
        SakugaOverlay(
            fx,
            Modifier
                .matchParentSize()
                .padding(horizontal = 0.dp),
        )
    }
}
