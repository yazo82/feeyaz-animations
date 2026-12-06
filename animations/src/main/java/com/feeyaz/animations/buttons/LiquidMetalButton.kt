package com.feeyaz.animations.buttons

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/** Size presets for [LiquidMetalButton]: ring thickness, padding, label size and circle diameter. */
enum class LiquidMetalButtonSize(
    internal val contentPadding: PaddingValues,
    internal val circleDiameter: Dp,
    internal val rim: Dp,
    internal val fontSize: TextUnit,
) {
    Sm(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        circleDiameter = 46.dp,
        rim = 1.75.dp,
        fontSize = 13.5.sp,
    ),
    Md(
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 13.dp),
        circleDiameter = 54.dp,
        rim = 2.dp,
        fontSize = 15.sp,
    ),
    Lg(
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
        circleDiameter = 64.dp,
        rim = 2.25.dp,
        fontSize = 16.5.sp,
    ),
}

/** Outline of [LiquidMetalButton]. */
enum class LiquidMetalShape { Pill, Circle }

/** Colour scheme of the button face. */
enum class LiquidMetalThemeMode { Auto, Light, Dark }

/**
 * A button ringed in flowing liquid metal.
 *
 * The rim is drawn rather than shaded: a tilted brushed-chrome gradient is clipped to the ring
 * between two rounded rectangles, then two travelling gradient layers — bright white crests and a
 * faint hue-shifted sheen — slide around it. The motion runs on a frame clock so [speed], the
 * library-wide `LocalAnimationSpeed` and a press surge all scale it without restarting an infinite
 * transition. Reduced motion freezes the metal at its resting angle.
 *
 * Independent native Compose re-implementation of the documented behaviour of the
 * [Liquid Metal Button](https://ui.wensity.com/components/liquid-metal-button) by Wensity UI; no
 * source code is copied. Touch devices have no hover, so a press stands in for the original's
 * hover speed-up.
 *
 * @param text Label shown on the face. Leave empty for an icon-only circle.
 * @param onClick Invoked when the button is tapped.
 * @param modifier Applied to the button container.
 * @param enabled Disables interaction and dims the metal when false.
 * @param size Preset for padding, label size, circle diameter and default ring thickness.
 * @param shape Pill for a label, circle for an icon.
 * @param themeMode Face scheme; [LiquidMetalThemeMode.Auto] follows the system setting.
 * @param tint Colour the metal is tinted with. White keeps it neutral silver.
 * @param speed Speed of the flowing reflections, from 0 for still metal to 3.
 * @param iridescence Strength of the rainbow sheen along the stripe edges, 0 to 1.
 * @param rim Ring thickness in pixels; defaults to the size preset's value.
 * @param contentColor Label colour; defaults to a readable colour for the face.
 * @param leadingContent Optional composable drawn before the label.
 * @param contentDescription Accessibility label, useful for an icon-only circle.
 */
@Composable
fun LiquidMetalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: LiquidMetalButtonSize = LiquidMetalButtonSize.Md,
    shape: LiquidMetalShape = LiquidMetalShape.Pill,
    themeMode: LiquidMetalThemeMode = LiquidMetalThemeMode.Auto,
    tint: Color = Color.White,
    speed: Float = 1f,
    iridescence: Float = 0.6f,
    rim: Dp = size.rim,
    contentColor: Color? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    contentDescription: String? = null,
) {
    val dark = when (themeMode) {
        LiquidMetalThemeMode.Auto -> isSystemInDarkTheme()
        LiquidMetalThemeMode.Light -> false
        LiquidMetalThemeMode.Dark -> true
    }
    val reducedMotion = LocalReducedMotion.current
    val playback = LocalAnimationSpeed.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val surge by animateFloatAsState(
        targetValue = if (pressed && enabled) 2.6f else 1f,
        animationSpec = tween(durationMillis = if (pressed) 120 else 460),
        label = "liquidMetalSurge",
    )
    val currentSurge = rememberUpdatedState(surge)

    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reducedMotion, speed, playback) {
        if (reducedMotion) {
            phase = 0f
            return@LaunchedEffect
        }
        var lastFrame = 0L
        while (true) {
            withFrameNanos { frameTime ->
                if (lastFrame != 0L) {
                    val deltaSeconds = ((frameTime - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    phase = (phase + deltaSeconds * 0.13f * speed * playback * currentSurge.value) % 1f
                }
                lastFrame = frameTime
            }
        }
    }

    val faceTop = if (dark) Color(0xFF23272F) else Color(0xFFFFFFFF)
    val faceBottom = if (dark) Color(0xFF0E1015) else Color(0xFFE9EBF0)
    val labelColor = contentColor ?: if (dark) Color(0xFFF2F3F7) else Color(0xFF14161B)
    val faceShape = RoundedCornerShape(percent = 50)
    val density = LocalDensity.current
    val rimPx = with(density) { rim.toPx() }
    val sizeModifier =
        if (shape == LiquidMetalShape.Circle) Modifier.size(size.circleDiameter) else Modifier

    Box(
        modifier = modifier
            .then(sizeModifier)
            .alpha(if (enabled) 1f else 0.45f)
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawLiquidMetalRing(
                rimPx = rimPx,
                tint = tint,
                phase = phase,
                iridescence = iridescence,
            )
        }
        Box(
            modifier = Modifier
                .then(if (shape == LiquidMetalShape.Circle) Modifier.fillMaxSize() else Modifier)
                .padding(rim)
                .clip(faceShape)
                .background(Brush.verticalGradient(listOf(faceTop, faceBottom)))
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(
                    if (shape == LiquidMetalShape.Circle) PaddingValues(4.dp) else size.contentPadding,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                leadingContent?.invoke()
                if (text.isNotEmpty()) {
                    BasicText(
                        text = text,
                        style = TextStyle(
                            color = labelColor,
                            fontSize = size.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 0.2.sp,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Paints the metal ring: a brushed chrome base plus two travelling gradient layers, all clipped to
 * the difference between the outer and inner rounded rectangles.
 */
private fun DrawScope.drawLiquidMetalRing(
    rimPx: Float,
    tint: Color,
    phase: Float,
    iridescence: Float,
) {
    val radius = size.minDimension / 2f
    val thickness = rimPx.coerceAtMost(radius)
    if (thickness <= 0f) return
    val innerRadius = max(radius - thickness, 0f)
    val outerPath = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(radius, radius)))
    }
    val innerPath = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(thickness, thickness, size.width - thickness, size.height - thickness),
                cornerRadius = CornerRadius(innerRadius, innerRadius),
            ),
        )
    }
    val ring = Path().apply { op(outerPath, innerPath, PathOperation.Difference) }

    clipPath(ring) {
        drawRect(
            brush = Brush.linearGradient(
                colors = chromeBands(tint),
                start = Offset(size.width * 0.10f, 0f),
                end = Offset(size.width * 0.90f, size.height),
            ),
        )
        val shift = phase * size.width * 2f
        val stripeStart = Offset(shift - size.width, 0f)
        val stripeEnd = Offset(shift, size.height * 1.9f)
        drawRect(
            brush = Brush.linearGradient(
                colors = sheenBands(phase),
                start = stripeStart,
                end = stripeEnd,
            ),
        )
        if (iridescence > 0f) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = iridescentBands(phase, iridescence),
                    start = stripeStart,
                    end = stripeEnd,
                ),
            )
        }
    }
}

/** Fixed brushed-chrome ramp, tinted toward white, steel and graphite. */
private fun chromeBands(tint: Color): List<Color> {
    val highlight = lerp(tint, Color.White, 0.62f)
    val steel = lerp(tint, Color(0xFF8A9099), 0.55f)
    val graphite = lerp(tint, Color(0xFF31353D), 0.62f)
    return listOf(highlight, steel, graphite, steel, highlight, steel)
}

/** Bright crests that travel around the ring; the troughs stay fully transparent. */
private fun sheenBands(phase: Float): List<Color> {
    val samples = 14
    return List(samples + 1) { index ->
        val crest = crestAt(index / samples.toFloat(), phase)
        Color.White.copy(alpha = (0.70f * crest).coerceIn(0f, 1f))
    }
}

/** A faint spectrum that rides the same crests as the sheen. */
private fun iridescentBands(phase: Float, amount: Float): List<Color> {
    val samples = 14
    return List(samples + 1) { index ->
        val t = index / samples.toFloat()
        val crest = crestAt(t, phase)
        val hue = (((t * 300f) + phase * 720f) % 360f + 360f) % 360f
        Color.hsv(hue, 0.72f, 1f).copy(alpha = (crest * amount * 0.55f).coerceIn(0f, 1f))
    }
}

/** Raised-cosine crest in 0..1, thin enough that the bands read as stripes rather than a wash. */
private fun crestAt(t: Float, phase: Float): Float {
    val wave = sin((t + phase) * 2.0 * PI).toFloat()
    val peak = wave.coerceAtLeast(0f)
    return peak * peak * peak
}
