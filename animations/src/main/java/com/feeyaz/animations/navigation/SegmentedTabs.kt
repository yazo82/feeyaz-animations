package com.feeyaz.animations.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis

/**
 * A segmented selector with a spring-driven pill that glides between options.
 *
 * Options share the available width equally, so the indicator can be positioned with a single
 * animated offset. Each option is exposed to accessibility services as a selectable tab.
 *
 * @param items Labels for each segment.
 * @param selectedIndex Currently selected index.
 * @param onSelected Called with the newly selected index.
 * @param modifier Applied to the container.
 * @param accent Colour of the indicator.
 * @param containerColor Colour of the track.
 * @param contentColor Colour of unselected labels.
 * @param selectedContentColor Colour of the selected label.
 * @param cornerRadius Corner radius of the track and indicator.
 * @param height Height of the control.
 */
@Composable
fun SegmentedTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = AnimationDefaults.Accent,
    containerColor: Color = AnimationDefaults.SurfaceElevated,
    contentColor: Color = AnimationDefaults.ContentSecondary,
    selectedContentColor: Color = AnimationDefaults.ContentPrimary,
    cornerRadius: Dp = 100.dp,
    height: Dp = 46.dp,
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    val shape = RoundedCornerShape(cornerRadius)

    BoxWithConstraints(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(containerColor)
            .padding(4.dp),
    ) {
        val itemWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * safeIndex,
            animationSpec = if (reducedMotion) {
                tween(1)
            } else {
                spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
            },
            label = "segmentedTabIndicator",
        )

        Box(
            Modifier
                .offset(x = indicatorOffset)
                .width(itemWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.92f),
                            accent.copy(alpha = 0.64f),
                        ),
                    ),
                ),
        )

        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { index, label ->
                val selected = index == safeIndex
                val labelColor by animateColorAsState(
                    targetValue = if (selected) selectedContentColor else contentColor,
                    animationSpec = tween(scaledDurationMillis(180, speed)),
                    label = "segmentedTabLabel$index",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(cornerRadius))
                        .selectable(
                            selected = selected,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelected(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = label,
                        style = TextStyle(
                            color = labelColor,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            fontFamily = FontFamily.SansSerif,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
