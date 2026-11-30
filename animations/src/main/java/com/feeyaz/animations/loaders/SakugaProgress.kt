package com.feeyaz.animations.loaders

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import com.feeyaz.animations.sakuga.SakugaFxColors
import com.feeyaz.animations.sakuga.SakugaOverlay
import com.feeyaz.animations.sakuga.rememberSakugaFx
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private val CLOUD_LOBES = listOf(
    Triple(0f, -0.95f, 1f),
    Triple(0.78f, -0.55f, 0.74f),
    Triple(-0.72f, -0.78f, 0.72f),
    Triple(0.36f, -1.7f, 0.7f),
    Triple(-0.4f, -1.62f, 0.62f),
    Triple(1.1f, -1.32f, 0.52f),
    Triple(-1.18f, -0.28f, 0.52f),
    Triple(0.62f, 0.3f, 0.5f),
    Triple(-0.86f, 0.5f, 0.52f),
    Triple(-1.5f, 0.82f, 0.38f),
    Triple(-2.05f, 1f, 0.24f),
    Triple(0.16f, 0.72f, 0.4f),
)

/**
 * A loading bar with a storm cloud riding its leading edge.
 *
 * The cloud grows as the bar fills and drags back when it surges; wisps tear off it and speed lines
 * trail it. Pebbles lift off a ground line as the edge passes, ゴゴゴ rumbles once it is under way,
 * and at 100% a burst goes off behind the bar with ドン!, a check and two small clouds.
 *
 * @param progress Fill from 0 to 1. The bar eases toward it, so a jump still gets ridden.
 * @param modifier Applied to the stage and its effect canvas.
 * @param label Accessible label, also shown while idle.
 * @param autoPlay Runs a self-playing load in surges, restarting after completion.
 * @param showPercent Shows the skewed percentage plate under the bar.
 * @param onDone Called once each time the bar reaches 1.
 * @param trackColor Empty bar fill.
 * @param fillColor Filled part of the bar.
 * @param borderColor Outline colour.
 * @param labelColor Percentage plate text colour.
 * @param fxColors Colours used by the drawn cloud, pebbles, burst and lettering.
 */
@Composable
fun SakugaProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    label: String = "Loading",
    autoPlay: Boolean = false,
    showPercent: Boolean = true,
    onDone: () -> Unit = {},
    trackColor: Color = Color.White,
    fillColor: Color = Color(0xFFFF5FA8),
    borderColor: Color = Color(0xFF1D1A4A),
    labelColor: Color = Color(0xFF1D1A4A),
    fxColors: SakugaFxColors = SakugaFxColors(),
) {
    val fill = remember { Animatable(progress.coerceIn(0f, 1f)) }
    val tag = remember { Animatable(1f) }
    val fx = rememberSakugaFx(fxColors)
    val reduced = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var completed by remember { mutableStateOf(false) }
    var cycle by remember { mutableStateOf(0) }

    val clock = rememberInfiniteTransition(label = "sakugaProgressClock")
    val t by clock.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat() * 12f,
        animationSpec = infiniteRepeatable(tween(40000, easing = LinearEasing)),
        label = "sakugaProgressTime",
    )

    LaunchedEffect(progress) {
        fill.animateTo(progress.coerceIn(0f, 1f), spring(dampingRatio = 0.9f, stiffness = 120f))
    }

    LaunchedEffect(autoPlay, cycle) {
        if (!autoPlay || reduced) return@LaunchedEffect
        while (isActive && fill.value < 0.999f) {
            delay(70)
            val surge = 0.014f + 0.011f * sin(t * 2.1f) + 0.007f * sin(t * 4.7f)
            val next = (fill.value + surge).coerceAtMost(1f)
            fill.animateTo(next, spring(dampingRatio = 0.9f, stiffness = 300f))
        }
    }

    LaunchedEffect(fill.value >= 0.999f) {
        val done = fill.value >= 0.999f
        if (done && !completed) {
            completed = true
            onDone()
            if (!reduced) {
                val w = fx.px(280f)
                fx.burst(Offset(w * 0.72f, fx.px(89f)), radius = fx.px(88f), spikes = 15, life = 0.5f)
                fx.shards(Offset(w * 0.72f, fx.px(89f)), count = 11, speed = fx.px(250f), size = fx.px(7f), arc = 6.2831855f, life = 0.9f)
                fx.sfx("ドン!", Offset(w * 0.36f, fx.px(24f)), sizePx = fx.px(52f), rotation = -0.12f, life = 1.05f)
                repeat(7) { i ->
                    val a = i / 7f * 6.2831855f + 0.5f
                    fx.puff(Offset(w * 0.72f + cos(a) * fx.px(70f), fx.px(89f) + sin(a) * fx.px(34f)), size = fx.px(10f), lobes = 4, vx = cos(a) * fx.px(46f), vy = sin(a) * fx.px(30f) - fx.px(8f), life = 0.8f)
                }
            }
            if (autoPlay && !reduced) {
                delay(scaledDurationMillis(3600, speed).toLong())
                completed = false
                fill.snapTo(0f)
                cycle++
            }
        } else if (!done) {
            completed = false
        }
    }

    LaunchedEffect(Unit) {
        if (reduced) return@LaunchedEffect
        while (isActive) {
            delay(120)
            val p = fill.value
            if (p <= 0.06f || p >= 0.999f) continue
            val lead = fx.px(4f) + (fx.px(272f)) * p
            if (Random.nextFloat() < 0.5f) {
                fx.puff(Offset(lead - fx.px(14f), fx.px(60f)), size = fx.px(4f) + fx.px(3f) * p, lobes = 2, vx = -fx.px(60f), vy = fx.px(0f), life = 0.55f)
            } else {
                fx.lines(Offset(lead - fx.px(40f), fx.px(62f)), count = 1, direction = PI.toFloat(), length = fx.px(50f), spread = fx.px(3f), life = 0.3f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (autoPlay) {
                    completed = false
                    cycle++
                }
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            val barW = min(size.width, fx.px(280f))
            val barX = (size.width - barW) / 2f
            val barTop = fx.px(58f)
            val barH = fx.px(38f)
            val cy = barTop + barH / 2f
            val p = fill.value.coerceIn(0f, 1f)
            val done = p >= 0.999f
            val lead = barX + fx.px(4f) + (barW - fx.px(8f)) * p
            val groundY = barTop + barH + fx.px(30f)
            val border = fx.px(4f)
            val r = barH / 2f

            // the ground draws itself out under the fill
            val reach = (p * 1.25f + if (done) 1f else 0f).coerceIn(0f, 1f)
            if (reach > 0.02f) {
                drawLine(
                    color = borderColor,
                    start = Offset(barX + fx.px(10f), groundY),
                    end = Offset(barX + fx.px(10f) + (barW - fx.px(20f)) * reach, groundY),
                    strokeWidth = fx.px(1.4f),
                )
            }

            // pebbles lift when the edge passes over them
            listOf(0.14f, 0.31f, 0.5f, 0.69f, 0.87f).forEachIndexed { i, u ->
                val px = barX + barW * u
                val lift = ((lead - px) / fx.px(16f)).coerceIn(0f, 1f) * (if (done) 0f else 1f)
                val s = fx.px(4.4f)
                val y = groundY - s * 0.7f - lift * (fx.px(7f) + s * 1.5f) + sin(t * 3f + i) * fx.px(2f) * lift
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(px - s, y + s * 0.4f)
                    lineTo(px - s * 0.5f, y - s * 0.8f)
                    lineTo(px + s * 0.5f, y - s)
                    lineTo(px + s, y + s * 0.1f)
                    lineTo(px + s * 0.3f, y + s * 0.9f)
                    close()
                }
                drawPath(path, fxColors.fill)
                drawPath(path, borderColor, style = Stroke(fx.px(1.1f)))
            }

            // bar
            drawRoundRect(
                color = fxColors.shade,
                topLeft = Offset(barX + fx.px(6f), barTop + fx.px(7f)),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(r, r),
            )
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(barX, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(r, r),
            )
            if (p > 0.002f) {
                val fillW = barW * p
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(barX, barTop),
                    size = Size(fillW.coerceAtLeast(barH), barH),
                    cornerRadius = CornerRadius(r, r),
                )
                // two slanted highlight streaks on the fill
                val streakTop = barTop + fx.px(5f)
                val streakH = fx.px(11f)
                val skew = fx.px(6f)
                listOf(barX + fx.px(22f) to fx.px(9f), barX + fx.px(37f) to fx.px(6f)).forEach { (x, width) ->
                    if (x + width < barX + fillW) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(x + skew, streakTop)
                            lineTo(x + width + skew, streakTop)
                            lineTo(x + width, streakTop + streakH)
                            lineTo(x, streakTop + streakH)
                            close()
                        }
                        drawPath(path, fxColors.fill)
                    }
                }
            }
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(barX, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(border),
            )

            // the cloud
            val cloudScale = if (done || p < 0.015f) 0f else fx.px(10f) + fx.px(25f) * sqrt(p)
            if (cloudScale > 0.6f) {
                val path = androidx.compose.ui.graphics.Path()
                CLOUD_LOBES.forEachIndexed { i, (lx, ly, lr) ->
                    val boil = 1f + 0.16f * sin(t * (1.4f + i * 0.1f) + i)
                    val roll = 0.82f + 0.22f * sin(t * 2.6f - i * 0.9f)
                    val rr = lr * cloudScale * boil * roll
                    val ox = lead + fx.px(3f) + (lx + cos(t * 0.7f + i) * 0.1f) * cloudScale
                    val oy = cy - fx.px(3f) + (ly + sin(t * 0.7f + i) * 0.1f) * cloudScale
                    path.addOval(androidx.compose.ui.geometry.Rect(ox - rr, oy - rr, ox + rr, oy + rr))
                }
                drawPath(path, fxColors.shade)
                withTransform({ translate(-cloudScale * 0.09f, -cloudScale * 0.16f) }) {
                    drawPath(path, fxColors.fill)
                }
                drawPath(path, borderColor, style = Stroke(fx.px(1.5f)))
            }

            // the check lands above the bar once it is done
            if (done) {
                val cx = size.width / 2f
                val cy = barTop - fx.px(24f)
                val check = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx - fx.px(28f), cy + fx.px(2f))
                    lineTo(cx - fx.px(8f), cy + fx.px(22f))
                    lineTo(cx + fx.px(30f), cy - fx.px(26f))
                }
                drawPath(
                    check,
                    fxColors.accent,
                    style = Stroke(fx.px(9f), cap = StrokeCap.Butt, join = androidx.compose.ui.graphics.StrokeJoin.Miter),
                )
                listOf(-2.6f, -2.95f, -0.35f, -0.1f).forEach { a ->
                    val d = fx.px(58f)
                    drawLine(
                        color = fxColors.accent,
                        start = Offset(cx + cos(a) * d, cy + sin(a) * d * 0.7f),
                        end = Offset(cx + cos(a) * (d + fx.px(13f)), cy + sin(a) * (d + fx.px(13f)) * 0.7f),
                        strokeWidth = fx.px(4f),
                        cap = StrokeCap.Round,
                    )
                }
                val s = fx.px(15f)
                val q = s * 0.14f
                val sparkle = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx + fx.px(74f), cy + fx.px(28f) - s)
                    quadraticTo(cx + fx.px(74f) + q, cy + fx.px(28f) - q, cx + fx.px(74f) + s * 0.75f, cy + fx.px(28f))
                    quadraticTo(cx + fx.px(74f) + q, cy + fx.px(28f) + q, cx + fx.px(74f), cy + fx.px(28f) + s)
                    quadraticTo(cx + fx.px(74f) - q, cy + fx.px(28f) + q, cx + fx.px(74f) - s * 0.75f, cy + fx.px(28f))
                    quadraticTo(cx + fx.px(74f) - q, cy + fx.px(28f) - q, cx + fx.px(74f), cy + fx.px(28f) - s)
                }
                drawPath(sparkle, fxColors.fill)
                drawPath(sparkle, fxColors.ink, style = Stroke(fx.px(2.4f)))
            }

            // percentage plate
            if (showPercent) {
                val text = if (done) "Complete ✓" else "${(p * 100).roundToInt()}%"
                val style = TextStyle(
                    color = labelColor,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.SansSerif,
                )
                val layout = fx.measurer.measure(text, style, maxLines = 1)
                val plateW = layout.size.width + fx.px(26f)
                val plateH = layout.size.height + fx.px(7f)
                val plateX = (size.width - plateW) / 2f
                val plateY = barTop + barH + fx.px(46f)
                withTransform({
                    scale(tag.value, tag.value, pivot = Offset(size.width / 2f, plateY + plateH / 2f))
                }) {
                    drawRoundRect(fillColor, Offset(plateX + fx.px(5f), plateY + fx.px(5f)), Size(plateW, plateH))
                    drawRoundRect(trackColor, Offset(plateX, plateY), Size(plateW, plateH))
                    drawRoundRect(borderColor, Offset(plateX, plateY), Size(plateW, plateH), style = Stroke(fx.px(2.5f)))
                    drawText(layout, topLeft = Offset(plateX + (plateW - layout.size.width) / 2f, plateY + (plateH - layout.size.height) / 2f))
                }
            }
        }
        SakugaOverlay(fx, Modifier.matchParentSize())
    }
}
