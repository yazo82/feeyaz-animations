package com.feeyaz.playground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.model.AnimationCategory
import com.feeyaz.playground.registry.AnimationComponent
import com.feeyaz.playground.ui.theme.PlaygroundTheme

/** Abstract, category-specific artwork used on gallery cards. */
@Composable
fun CategoryArt(
    category: AnimationCategory,
    modifier: Modifier = Modifier,
    accent: Color = category.accentColor(PlaygroundTheme.colors),
    secondary: Color = PlaygroundTheme.colors.accentSecondary,
) {
    val muted = PlaygroundTheme.colors.textSecondary
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val gradient = Brush.linearGradient(listOf(accent, secondary))
        when (category) {
            AnimationCategory.BUTTONS -> {
                drawRoundRect(
                    brush = gradient,
                    topLeft = Offset(w * 0.16f, h * 0.36f),
                    size = Size(w * 0.68f, h * 0.28f),
                    cornerRadius = CornerRadius(h * 0.14f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = w * 0.022f,
                    center = Offset(w * 0.30f, h * 0.50f),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.40f, h * 0.47f),
                    size = Size(w * 0.30f, h * 0.035f),
                    cornerRadius = CornerRadius(h * 0.02f),
                )
            }
            AnimationCategory.CARDS -> {
                rotate(-8f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.22f),
                        topLeft = Offset(w * 0.24f, h * 0.22f),
                        size = Size(w * 0.52f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.07f),
                    )
                }
                drawRoundRect(
                    brush = gradient,
                    topLeft = Offset(w * 0.30f, h * 0.28f),
                    size = Size(w * 0.44f, h * 0.50f),
                    cornerRadius = CornerRadius(w * 0.06f),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.37f, h * 0.62f),
                    size = Size(w * 0.22f, h * 0.035f),
                    cornerRadius = CornerRadius(h * 0.02f),
                )
            }
            AnimationCategory.TEXT -> {
                val widths = listOf(0.60f, 0.44f, 0.52f)
                widths.forEachIndexed { index, widthFraction ->
                    drawRoundRect(
                        brush = gradient,
                        topLeft = Offset(w * 0.20f, h * (0.28f + index * 0.17f)),
                        size = Size(w * widthFraction, h * 0.075f),
                        cornerRadius = CornerRadius(h * 0.04f),
                    )
                }
            }
            AnimationCategory.LOADERS -> {
                val center = Offset(w * 0.5f, h * 0.5f)
                drawCircle(
                    color = accent.copy(alpha = 0.22f),
                    radius = h * 0.30f,
                    center = center,
                    style = Stroke(width = 1.4f.dp.toPx()),
                )
                repeat(5) { index ->
                    val angle = index * 72.0 * Math.PI / 180.0
                    drawCircle(
                        color = if (index == 0) accent else accent.copy(alpha = 0.45f + index * 0.1f),
                        radius = w * 0.035f,
                        center = Offset(
                            center.x + kotlin.math.cos(angle).toFloat() * h * 0.30f,
                            center.y + kotlin.math.sin(angle).toFloat() * h * 0.30f,
                        ),
                    )
                }
                drawCircle(color = secondary.copy(alpha = 0.8f), radius = w * 0.024f, center = center)
            }
            AnimationCategory.TRANSITIONS -> {
                rotate(-14f, pivot = Offset(w * 0.44f, h * 0.5f)) {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.35f),
                        topLeft = Offset(w * 0.24f, h * 0.28f),
                        size = Size(w * 0.34f, h * 0.44f),
                        cornerRadius = CornerRadius(w * 0.05f),
                    )
                }
                rotate(12f, pivot = Offset(w * 0.58f, h * 0.5f)) {
                    drawRoundRect(
                        brush = gradient,
                        topLeft = Offset(w * 0.40f, h * 0.30f),
                        size = Size(w * 0.34f, h * 0.44f),
                        cornerRadius = CornerRadius(w * 0.05f),
                    )
                }
            }
            AnimationCategory.GESTURES -> {
                val path = Path().apply {
                    moveTo(w * 0.20f, h * 0.66f)
                    quadraticBezierTo(w * 0.48f, h * 0.22f, w * 0.80f, h * 0.46f)
                }
                drawPath(
                    path = path,
                    brush = gradient,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                )
                drawLine(
                    color = secondary,
                    start = Offset(w * 0.80f, h * 0.46f),
                    end = Offset(w * 0.68f, h * 0.40f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = secondary,
                    start = Offset(w * 0.80f, h * 0.46f),
                    end = Offset(w * 0.74f, h * 0.58f),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(color = accent.copy(alpha = 0.35f), radius = w * 0.04f, center = Offset(w * 0.20f, h * 0.66f))
            }
            AnimationCategory.FEEDBACK -> {
                drawCircle(
                    color = accent.copy(alpha = 0.9f),
                    radius = h * 0.28f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = 2.2.dp.toPx()),
                )
                val check = Path().apply {
                    moveTo(w * 0.38f, h * 0.51f)
                    lineTo(w * 0.47f, h * 0.61f)
                    lineTo(w * 0.63f, h * 0.41f)
                }
                drawPath(
                    path = check,
                    color = accent,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
            AnimationCategory.NAVIGATION -> {
                drawRoundRect(
                    color = accent.copy(alpha = 0.20f),
                    topLeft = Offset(w * 0.16f, h * 0.38f),
                    size = Size(w * 0.68f, h * 0.24f),
                    cornerRadius = CornerRadius(h * 0.12f),
                )
                drawRoundRect(
                    brush = gradient,
                    topLeft = Offset(w * 0.20f, h * 0.41f),
                    size = Size(w * 0.28f, h * 0.18f),
                    cornerRadius = CornerRadius(h * 0.09f),
                )
                repeat(3) { index ->
                    drawCircle(
                        color = muted.copy(alpha = 0.7f),
                        radius = w * 0.014f,
                        center = Offset(w * (0.58f + index * 0.09f), h * 0.50f),
                    )
                }
            }
            AnimationCategory.BACKGROUNDS -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(w * 0.38f, h * 0.42f),
                        radius = h * 0.55f,
                    ),
                    radius = h * 0.55f,
                    center = Offset(w * 0.38f, h * 0.42f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(secondary.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(w * 0.66f, h * 0.58f),
                        radius = h * 0.5f,
                    ),
                    radius = h * 0.5f,
                    center = Offset(w * 0.66f, h * 0.58f),
                )
            }
            AnimationCategory.MISCELLANEOUS -> {
                val sparkle = Path().apply {
                    moveTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.58f, h * 0.42f)
                    lineTo(w * 0.82f, h * 0.5f)
                    lineTo(w * 0.58f, h * 0.58f)
                    lineTo(w * 0.5f, h * 0.82f)
                    lineTo(w * 0.42f, h * 0.58f)
                    lineTo(w * 0.18f, h * 0.5f)
                    lineTo(w * 0.42f, h * 0.42f)
                    close()
                }
                drawPath(path = sparkle, brush = gradient)
                drawCircle(color = secondary.copy(alpha = 0.6f), radius = w * 0.03f, center = Offset(w * 0.76f, h * 0.26f))
                drawCircle(color = accent.copy(alpha = 0.5f), radius = w * 0.02f, center = Offset(w * 0.22f, h * 0.72f))
            }
        }
    }
}

@Composable
fun ComponentCard(
    component: AnimationComponent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaygroundTheme.colors
    val accent = component.category.accentColor(colors)
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)

    Column(
        modifier = modifier
            .pressScale(interactionSource)
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(
                    Brush.linearGradient(
                        listOf(colors.surfaceElevated, colors.card),
                    ),
                ),
        ) {
            CategoryArt(
                category = component.category,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                accent = accent,
            )
            Text(
                text = component.category.displayName.uppercase(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = component.name,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = component.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FeaturedCard(
    component: AnimationComponent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaygroundTheme.colors
    val accent = component.category.accentColor(colors)
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .width(286.dp)
            .height(176.dp)
            .pressScale(interactionSource, pressedScale = 0.97f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(colors.surfaceElevated, colors.card),
                ),
            )
            .border(1.dp, colors.border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        CategoryArt(
            category = component.category,
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            accent = accent,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, colors.card.copy(alpha = 0.96f)),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp),
        ) {
            MetaPill(
                text = component.category.displayName,
                color = accent,
                background = accent.copy(alpha = 0.14f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = component.name,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Open preview",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.width(6.dp))
                ArrowUpRightGlyph(color = colors.textSecondary, size = 12.dp)
            }
        }
    }
}

@Composable
fun RecentCard(
    component: AnimationComponent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PlaygroundTheme.colors
    val accent = component.category.accentColor(colors)
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = modifier
            .width(244.dp)
            .pressScale(interactionSource)
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            CategoryArt(
                category = component.category,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(9.dp),
                accent = accent,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = component.name,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = component.category.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
        }
        ArrowUpRightGlyph(color = colors.textSecondary, size = 12.dp)
    }
}
