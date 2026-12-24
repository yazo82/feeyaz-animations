package com.feeyaz.playground.ui.demos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.navigation.GlassTabs
import com.feeyaz.animations.navigation.LiquidGlassTab
import com.feeyaz.animations.navigation.LiquidGlassTabBar
import com.feeyaz.animations.navigation.SegmentedTabs
import com.feeyaz.playground.ui.theme.PlaygroundTheme

private enum class TabGlyphKind { Home, Explore, Saved, Profile }

@Composable
private fun TabGlyph(kind: TabGlyphKind, color: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        when (kind) {
            TabGlyphKind.Home -> {
                val roof = Path().apply {
                    moveTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.5f, h * 0.15f)
                    lineTo(w * 0.86f, h * 0.46f)
                    lineTo(w * 0.86f, h * 0.86f)
                    lineTo(w * 0.14f, h * 0.86f)
                    close()
                }
                drawPath(roof, color, style = stroke)
                drawLine(
                    color = color,
                    start = Offset(w * 0.5f, h * 0.56f),
                    end = Offset(w * 0.5f, h * 0.86f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
            }
            TabGlyphKind.Explore -> {
                drawCircle(
                    color = color,
                    radius = w * 0.4f,
                    center = center,
                    style = stroke,
                )
                val needle = Path().apply {
                    moveTo(w * 0.68f, h * 0.32f)
                    lineTo(w * 0.44f, h * 0.44f)
                    lineTo(w * 0.32f, h * 0.68f)
                    lineTo(w * 0.56f, h * 0.56f)
                    close()
                }
                drawPath(needle, color)
            }
            TabGlyphKind.Saved -> {
                val bookmark = Path().apply {
                    moveTo(w * 0.23f, h * 0.15f)
                    lineTo(w * 0.77f, h * 0.15f)
                    lineTo(w * 0.77f, h * 0.87f)
                    lineTo(w * 0.5f, h * 0.66f)
                    lineTo(w * 0.23f, h * 0.87f)
                    close()
                }
                drawPath(bookmark, color, style = stroke)
            }
            TabGlyphKind.Profile -> {
                drawCircle(
                    color = color,
                    radius = w * 0.18f,
                    center = Offset(w * 0.5f, h * 0.3f),
                    style = stroke,
                )
                val shoulders = Path().apply {
                    moveTo(w * 0.15f, h * 0.87f)
                    cubicTo(w * 0.17f, h * 0.62f, w * 0.34f, h * 0.57f, w * 0.5f, h * 0.57f)
                    cubicTo(w * 0.66f, h * 0.57f, w * 0.83f, h * 0.62f, w * 0.85f, h * 0.87f)
                }
                drawPath(shoulders, color, style = stroke)
            }
        }
    }
}

@Composable
private fun TabBarTile(
    modifier: Modifier,
    top: Color,
    bottom: Color,
    title: String,
) {
    Box(
        modifier = modifier
            .height(122.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(top, bottom)))
            .padding(12.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.94f),
        )
    }
}

@Composable
fun LiquidGlassTabBarDemo() {
    var selected by remember { mutableStateOf("home") }
    val tabs = listOf(
        LiquidGlassTab("home", "Home", icon = { color -> TabGlyph(TabGlyphKind.Home, color) }),
        LiquidGlassTab("explore", "Explore", icon = { color -> TabGlyph(TabGlyphKind.Explore, color) }),
        LiquidGlassTab("saved", "Saved", icon = { color -> TabGlyph(TabGlyphKind.Saved, color) }),
        LiquidGlassTab("profile", "Profile", icon = { color -> TabGlyph(TabGlyphKind.Profile, color) }),
    )

    DemoColumn {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(324.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0A0A0B)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TabBarTile(
                        modifier = Modifier.weight(1f),
                        top = Color(0xFF2E4BFF),
                        bottom = Color(0xFF74E0FF),
                        title = "Soft Machines",
                    )
                    TabBarTile(
                        modifier = Modifier.weight(1f),
                        top = Color(0xFFFF7A59),
                        bottom = Color(0xFF9B1FE8),
                        title = "Red Thread",
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TabBarTile(
                        modifier = Modifier.weight(1f),
                        top = Color(0xFF9AA7B4),
                        bottom = Color(0xFF2E3A48),
                        title = "Quicksilver",
                    )
                    TabBarTile(
                        modifier = Modifier.weight(1f),
                        top = Color(0xFFFFE2B8),
                        bottom = Color(0xFFB9C4CC),
                        title = "Paper Rooms",
                    )
                }
            }
            LiquidGlassTabBar(
                tabs = tabs,
                value = selected,
                onValueChange = { selected = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .fillMaxWidth(),
            )
        }
        DemoCaption("Tap a tab, drag the lens, or use the arrow keys. The lens swells while it moves and enlarges the icon under it.")
    }
}

@Composable
fun GlassTabsDemo() {
    var selected by remember { mutableIntStateOf(1) }
    val items = listOf("Work", "Studio", "Journal", "Contact")

    DemoColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFD6D8D6))
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassTabs(
                items = items,
                selectedIndex = selected,
                onSelected = { selected = it },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        DemoCaption("Tap a tab or drag the lens. The glass squeezes in flight, then lands and wobbles.")
    }
}

@Composable
fun SegmentedTabsDemo() {
    val colors = PlaygroundTheme.colors
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf("Overview", "Motion", "Code")
    val copy = listOf(
        "A segmented control that keeps the indicator and content in sync.",
        "The pill glides with a spring while label colours crossfade.",
        "Each segment exposes a Tab role, so screen readers announce selection.",
    )

    Column(Modifier.fillMaxWidth()) {
        SegmentedTabs(
            items = items,
            selectedIndex = selected,
            onSelected = { selected = it },
            modifier = Modifier.fillMaxWidth(),
            accent = colors.accent,
        )
        Spacer(Modifier.height(16.dp))
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically { it / 8 }) togetherWith fadeOut(tween(140))
            },
            label = "segmentedContent",
        ) { index ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                    .padding(18.dp),
            ) {
                Text(
                    text = copy[index],
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
