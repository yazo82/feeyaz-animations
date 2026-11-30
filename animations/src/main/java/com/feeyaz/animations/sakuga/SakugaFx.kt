package com.feeyaz.animations.sakuga

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Colours for the drawn impact effects: smoke, bursts, crystals, slashes and lettering.
 *
 * The defaults reproduce the white paper / lavender shade / violet line / pink accent palette the
 * effects were designed against. Override them to sit the effects on your own surface.
 */
data class SakugaFxColors(
    val fill: Color = Color.White,
    val shade: Color = Color(0xFFB8B3FF),
    val line: Color = Color(0xFF5A4FD8),
    val accent: Color = Color(0xFFFF5FA8),
    val ink: Color = Color(0xFF1D1A4A),
)

private const val TAU = (PI * 2).toFloat()

internal fun outCubic(t: Float): Float {
    val u = 1f - t
    return 1f - u * u * u
}

internal fun inCubic(t: Float): Float = t * t * t

internal fun backOut(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val u = t - 1f
    return 1f + c3 * u * u * u + c1 * u * u
}

private fun clamp01(t: Float): Float = t.coerceIn(0f, 1f)

private fun powf(value: Float, exponent: Float): Float =
    value.toDouble().pow(exponent.toDouble()).toFloat()

private data class Lobe(val angle: Float, val dist: Float, val radius: Float, val phase: Float, val speed: Float)

internal class SakugaEffect(
    val durationSeconds: Float,
    val draw: DrawScope.(progress: Float, seconds: Float) -> Unit,
) {
    var startSeconds: Float = 0f
}

internal class SakugaEffectLayer {
    internal val effects = mutableStateListOf<SakugaEffect>()
    internal var time by mutableFloatStateOf(0f)
    private var lastFrameNanos = 0L

    fun spawn(effect: SakugaEffect) {
        effect.startSeconds = time
        effects.add(effect)
    }

    fun tick(frameNanos: Long) {
        if (lastFrameNanos == 0L) lastFrameNanos = frameNanos
        val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrameNanos = frameNanos
        time += dt
        effects.removeAll { time - it.startSeconds >= it.durationSeconds }
        if (effects.isEmpty()) lastFrameNanos = 0L
    }
}

/**
 * Drives and draws the short-lived effects a control throws off.
 *
 * Every control owns one controller. Effects are spawned in the control's local pixel space and
 * drawn by [SakugaOverlay] on top of it, so they can fly outside the control's bounds.
 */
internal class SakugaFx(
    val colors: SakugaFxColors,
    private val density: Density,
    val measurer: TextMeasurer,
    private val reducedMotion: Boolean,
    private val speed: Float,
) {
    val layer = SakugaEffectLayer()

    fun px(dp: Float): Float = with(density) { dp.dp.toPx() }

    private fun duration(baseSeconds: Float): Float = (baseSeconds / speed.coerceIn(0.25f, 4f)).coerceAtLeast(0.05f)

    private fun spawn(seconds: Float, draw: DrawScope.(Float, Float) -> Unit) {
        if (reducedMotion) return
        layer.spawn(SakugaEffect(duration(seconds), draw))
    }

    /** A puff of smoke: lobes swell with overshoot, roll, and shrink away. */
    fun puff(
        center: Offset,
        size: Float,
        lobes: Int = 5,
        vx: Float = 0f,
        vy: Float = -18f,
        life: Float = 0.8f,
        spread: Float = 1f,
    ) {
        if (reducedMotion || size <= 0f) return
        val random = Random(System.nanoTime())
        val parts = ArrayList<Lobe>(lobes + 1)
        parts += Lobe(0f, 0f, size, 0f, 1f)
        repeat(lobes) { i ->
            parts += Lobe(
                angle = i / lobes.toFloat() * TAU + random.nextFloat() * 0.6f,
                dist = (0.25f + random.nextFloat() * 0.65f) * size * spread,
                radius = (0.55f + random.nextFloat() * 0.45f) * size,
                phase = random.nextFloat() * TAU,
                speed = 0.6f + random.nextFloat() * 0.7f,
            )
        }
        spawn(life) { k, t ->
            val grow = backOut(clamp01(t / 0.22f))
            val die = 1f - inCubic(clamp01((k - 0.55f) / 0.45f))
            val cx = center.x + vx * outCubic(k) * life
            val cy = center.y + vy * outCubic(k) * life
            val rings = parts.mapNotNull { lobe ->
                val r = lobe.radius * grow * die * (1f + sin(t * 9f + lobe.phase) * 0.05f)
                if (r < 0.3f) return@mapNotNull null
                val spreadNow = 0.5f + outCubic(k) * 0.9f
                val x = cx + cos(lobe.angle + t * 0.9f * lobe.speed) * lobe.dist * spreadNow
                val y = cy + sin(lobe.angle + t * 0.9f * lobe.speed) * lobe.dist * spreadNow -
                    outCubic(k) * 5f * lobe.speed
                Offset(x, y) to r
            }
            drawCloud(rings)
        }
    }

    /** The impact: pink needles, a star in the shade tone, and a white star on top. */
    fun burst(center: Offset, radius: Float, spikes: Int = 13, life: Float = 0.34f) {
        if (reducedMotion) return
        val random = Random(System.nanoTime())
        val jitter = FloatArray(spikes * 2) { i ->
            if (i % 2 == 0) 0.75f + random.nextFloat() * 0.4f else 0.34f + random.nextFloat() * 0.16f
        }
        val rotation = random.nextFloat() * TAU
        val pins = List(8) {
            Triple(it / 8f * TAU + random.nextFloat() * 0.5f, 1.25f + random.nextFloat() * 0.5f, 0.03f + random.nextFloat() * 0.025f)
        }
        spawn(life) { k, _ ->
            val r = radius * outCubic(clamp01(k / 0.3f))
            val hollow = 1f + inCubic(clamp01((k - 0.35f) / 0.65f)) * 1.3f
            val inner = r * 0.6f * min(1.9f, hollow)
            val needles = Path()
            pins.forEach { (angle, len, width) ->
                val l = r * len
                if (l > inner) {
                    needles.moveTo(center.x + cos(angle - width) * inner, center.y + sin(angle - width) * inner)
                    needles.lineTo(center.x + cos(angle) * l, center.y + sin(angle) * l)
                    needles.lineTo(center.x + cos(angle + width) * inner, center.y + sin(angle + width) * inner)
                    needles.close()
                }
            }
            drawPath(needles, colors.accent)
            val big = starPath(center, r * 1.16f, rotation + 0.19f, hollow, jitter)
            drawPath(big, colors.shade)
            drawPath(big, colors.line, style = Stroke(1.2f))
            facet(starPath(center, r * 0.84f, rotation, hollow, jitter), 3f)
        }
    }

    /** Chips of crystal: long facets tumbling and falling. */
    fun shards(
        center: Offset,
        count: Int = 7,
        speed: Float = 190f,
        size: Float = 5f,
        life: Float = 0.75f,
        direction: Float = -PI.toFloat() / 2f,
        arc: Float = PI.toFloat(),
        gravity: Float = 420f,
    ) {
        if (reducedMotion) return
        val random = Random(System.nanoTime())
        repeat(count) {
            val angle = direction + (random.nextFloat() * 2f - 1f) * arc / 2f
            val velocity = speed * (0.5f + random.nextFloat() * 0.65f)
            val scale = size * (0.6f + random.nextFloat() * 0.8f)
            val spin = -7f + random.nextFloat() * 14f
            val points = listOf(
                -1.4f to 0.1f, -0.6f to -0.7f, 1.2f to -0.45f, 1.5f to 0.15f, 0.4f to 0.75f,
            ).map { (x, y) -> x * (0.8f + random.nextFloat() * 0.4f) to y * (0.8f + random.nextFloat() * 0.4f) }
            spawn(life * (0.7f + random.nextFloat() * 0.3f)) { k, t ->
                val x = center.x + cos(angle) * velocity * t
                val y = center.y + sin(angle) * velocity * t + gravity * t * t
                val sc = scale * (1f - inCubic(clamp01((k - 0.6f) / 0.4f)))
                if (sc < 0.2f) return@spawn
                withTransform({
                    translate(x, y)
                    rotate(degrees = (spin * t + angle) * 180f / PI.toFloat())
                }) {
                    facet(polygonPath(points, sc), sc * 0.45f, lw = 1.1f)
                }
            }
        }
    }

    /** A speed ring: an ellipse outline that expands and thins. */
    fun ring(center: Offset, rx: Float = 40f, ry: Float = 12f, width: Float = 5f, life: Float = 0.5f) {
        spawn(life) { k, _ ->
            val s = outCubic(k)
            val lw = width * (1f - k)
            if (lw <= 0.2f) return@spawn
            val size = Size(rx * (0.3f + s) * 2f, ry * (0.3f + s) * 2f)
            val topLeft = Offset(center.x - size.width / 2f, center.y - size.height / 2f)
            drawOval(colors.line, topLeft, size, style = Stroke(lw + 2.4f))
            drawOval(colors.fill, topLeft, size, style = Stroke(lw))
        }
    }

    /** A splash crown: tongues rise out of a line and fall back, with drops flying. */
    fun splash(center: Offset, width: Float = 34f, height: Float = 26f, life: Float = 0.7f) {
        if (reducedMotion) return
        val random = Random(System.nanoTime())
        val tongues = List(7) { i ->
            val u = i / 6f - 0.5f
            Quad(
                u = u,
                height = height * (0.55f + random.nextFloat() * 0.55f) * (1f - kotlin.math.abs(u) * 0.7f),
                lean = -0.4f + random.nextFloat() * 0.8f,
                delay = random.nextFloat() * 0.14f,
            )
        }
        spawn(life) { k, _ ->
            val path = Path()
            path.moveTo(center.x - width * 0.62f, center.y)
            tongues.forEach { t ->
                val kk = clamp01((k - t.delay) / 0.8f)
                val up = sin(kk * PI.toFloat()) * t.height * (1f - kk * 0.25f)
                val bx = center.x + t.u * width
                val half = width / 7f * 0.62f
                val tx = bx + (t.u * 1.6f + t.lean) * up * 0.5f
                path.quadraticTo(bx - half, center.y - up * 0.25f, tx, center.y - up)
                path.quadraticTo(bx + half * 0.5f, center.y - up * 0.3f, bx + half, center.y)
            }
            path.lineTo(center.x + width * 0.62f, center.y)
            path.close()
            drawPath(path, colors.line, style = Stroke(2.8f))
            drawPath(path, colors.shade)
        }
        repeat(7) {
            val angle = -PI.toFloat() / 2f + (-1.1f + random.nextFloat() * 2.2f)
            val velocity = 100f + random.nextFloat() * 110f
            val radius = 2f + random.nextFloat() * 2f
            spawn(life * (0.8f + random.nextFloat() * 0.35f)) { k, t ->
                val x = center.x + cos(angle) * velocity * t
                val y = center.y - 6f + sin(angle) * velocity * t + 520f * t * t
                val r = radius * (1f - inCubic(clamp01((k - 0.6f) / 0.4f)))
                if (r < 0.4f) return@spawn
                drawCircle(colors.fill, r, Offset(x, y))
                drawCircle(colors.line, r, Offset(x, y), style = Stroke(1.4f))
            }
        }
    }

    /** A crescent slash whose head races ahead and whose tail catches up. */
    fun slash(
        center: Offset,
        length: Float = 110f,
        angle: Float = -0.5f,
        thickness: Float = 15f,
        life: Float = 0.42f,
        color: Color? = null,
    ) {
        val radius = length * 0.9f
        val cx = center.x - cos(angle - PI.toFloat() / 2f) * radius * 0.86f
        val cy = center.y - sin(angle - PI.toFloat() / 2f) * radius * 0.86f
        val start = angle - PI.toFloat() / 2f - 0.62f
        val sweep = 1.24f
        val tint = color ?: colors.accent
        spawn(life) { k, _ ->
            val head = outCubic(clamp01(k / 0.42f))
            val tail = inCubic(clamp01((k - 0.22f) / 0.78f))
            if (head - tail < 0.01f) return@spawn
            fun crescent(thick: Float): Path {
                val path = Path()
                val steps = 26
                for (i in 0..steps) {
                    val u = tail + (head - tail) * (i / steps.toFloat())
                    val a = start + sweep * u
                    val x = cx + cos(a) * radius
                    val y = cy + sin(a) * radius
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                for (i in steps downTo 0) {
                    val q = i / steps.toFloat()
                    val u = tail + (head - tail) * q
                    val a = start + sweep * u
                    val rr = radius - thick * powf(sin(q * PI.toFloat()).coerceAtLeast(0f), 0.7f)
                    path.lineTo(cx + cos(a) * rr, cy + sin(a) * rr)
                }
                path.close()
                return path
            }
            drawPath(crescent(thickness), tint)
            drawPath(crescent(thickness * 0.42f), colors.fill)
            drawPath(crescent(thickness), colors.line, style = Stroke(1.3f))
        }
    }

    /** Speed lines that shoot out one way and thin away. */
    fun lines(
        center: Offset,
        count: Int = 7,
        direction: Float = PI.toFloat(),
        length: Float = 46f,
        spread: Float = 26f,
        life: Float = 0.3f,
    ) {
        if (reducedMotion) return
        val random = Random(System.nanoTime())
        repeat(count) {
            val offset = (random.nextFloat() * 2f - 1f) * spread
            val len = length * (0.5f + random.nextFloat() * 0.8f)
            val delay = random.nextFloat() * 0.25f
            val width = 1f + random.nextFloat() * 1.6f
            spawn(life) { k, _ ->
                val kk = clamp01((k - delay) / (1f - delay))
                val a = outCubic(kk)
                val b = inCubic(kk)
                val px = center.x - sin(direction) * offset
                val py = center.y + cos(direction) * offset
                val w = width * (1f - b)
                if (w < 0.2f) return@spawn
                drawLine(
                    color = colors.line,
                    start = Offset(
                        px + cos(direction) * len * b * 1.4f,
                        py + sin(direction) * len * b * 1.4f,
                    ),
                    end = Offset(
                        px + cos(direction) * len * (0.2f + a * 1.2f),
                        py + sin(direction) * len * (0.2f + a * 1.2f),
                    ),
                    strokeWidth = w,
                    cap = StrokeCap.Round,
                )
            }
        }
    }

    /** Accent wedges that point at something and fly off it. */
    fun ticks(
        center: Offset,
        count: Int = 3,
        radius: Float = 16f,
        length: Float = 9f,
        direction: Float = -0.9f,
        life: Float = 0.4f,
        fan: Float = 0.42f,
    ) {
        spawn(life) { k, _ ->
            val a = outCubic(clamp01(k / 0.5f))
            val b = inCubic(clamp01((k - 0.4f) / 0.6f))
            val path = Path()
            for (i in 0 until count) {
                val angle = direction + (i - (count - 1) / 2f) * fan
                val r0 = radius + length * b * 1.25f
                val r1 = radius + length * a * 1.25f
                val halfWidth = 0.07f + 2.2f / (r1 + 8f)
                if (r1 - r0 < 0.6f) continue
                path.moveTo(center.x + cos(angle) * r0, center.y + sin(angle) * r0)
                path.lineTo(center.x + cos(angle - halfWidth) * r1, center.y + sin(angle - halfWidth) * r1)
                path.lineTo(center.x + cos(angle + halfWidth) * r1, center.y + sin(angle + halfWidth) * r1)
                path.close()
            }
            drawPath(path, colors.accent)
        }
    }

    /** A smoke ring: a lumpy hoop that drifts off and shrinks. */
    fun donut(center: Offset, radius: Float = 20f, vx: Float = 30f, vy: Float = -50f, life: Float = 1f) {
        if (reducedMotion) return
        val phase = Random(System.nanoTime()).nextFloat() * TAU
        spawn(life) { k, t ->
            val s = backOut(clamp01(t / 0.22f)) * (1f - inCubic(clamp01((k - 0.6f) / 0.4f)))
            if (s < 0.03f) return@spawn
            val cx = center.x + vx * outCubic(k) * life
            val cy = center.y + vy * outCubic(k) * life
            val hole = 0.42f + 0.22f * k
            val path = Path()
            listOf(1f to 0.09f, hole to 0.05f).forEach { (mul, bump) ->
                for (i in 0..48) {
                    val a = i / 48f * TAU
                    val rr = radius * s * mul * (1f + bump * sin(a * 9f + phase + t * 2f))
                    val ex = cos(a) * rr
                    val ey = sin(a) * rr * 0.52f
                    val x = cx + ex
                    val y = cy + ey
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            drawPath(path, colors.line, style = Stroke(3f))
            drawPath(path, colors.shade, style = Stroke(radius * s * 0.35f))
        }
    }

    /** The two little arcs beside something that has just stopped. */
    fun wob(center: Offset, direction: Int = 1, radius: Float = 16f, life: Float = 0.45f) {
        spawn(life) { k, _ ->
            val width = 2.2f * (1f - k)
            if (width < 0.2f) return@spawn
            val pivotX = center.x - direction * radius
            listOf(0f, 7f).forEach { d ->
                val rr = radius + d + outCubic(k) * 8f
                drawArc(
                    color = colors.line,
                    startAngle = (if (direction > 0) 0f else 180f) - 25.5f,
                    sweepAngle = 51f,
                    useCenter = false,
                    topLeft = Offset(pivotX - rr, center.y - rr),
                    size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width),
                )
            }
        }
    }

    /** A four-pointed sparkle that opens and closes. */
    fun kira(center: Offset, radius: Float = 9f, life: Float = 0.6f, color: Color? = null) {
        spawn(life) { k, t ->
            val s = radius * powf(sin(k * PI.toFloat()).coerceAtLeast(0f), 0.6f)
            if (s < 0.5f) return@spawn
            val q = s * 0.16f
            val path = Path()
            path.moveTo(0f, -s)
            path.quadraticTo(q, -q, s * 0.7f, 0f)
            path.quadraticTo(q, q, 0f, s)
            path.quadraticTo(-q, q, -s * 0.7f, 0f)
            path.quadraticTo(-q, -q, 0f, -s)
            withTransform({
                translate(center.x, center.y)
                rotate(degrees = sin(t * 3f) * 11f)
            }) {
                drawPath(path, color ?: colors.fill)
                drawPath(path, colors.accent, style = Stroke(2f))
            }
        }
    }

    /**
     * Manga sound-effect lettering.
     *
     * The original project uses hand-painted, traced words. This port draws the same words as
     * outlined display type instead, so no binary artwork is shipped with the library.
     *
     * @param word Display text, for example "ドン!".
     * @param center Centre of the word in the control's local pixel space.
     * @param sizePx Cap height in pixels.
     * @param rotation Resting rotation in radians.
     * @param dotted Draws the outline with a screentone-style dashed stroke.
     */
    fun sfx(
        word: String,
        center: Offset,
        sizePx: Float,
        rotation: Float = -0.14f,
        dotted: Boolean = false,
        life: Float = 0.95f,
    ) {
        if (reducedMotion) return
        val fontSize = with(density) { sizePx.toSp() }
        val style = TextStyle(
            color = if (dotted) colors.ink else colors.fill,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            fontFamily = FontFamily.SansSerif,
            drawStyle = Stroke(
                width = sizePx * 0.075f,
                cap = StrokeCap.Round,
                pathEffect = if (dotted) {
                    PathEffect.dashPathEffect(floatArrayOf(sizePx * 0.055f, sizePx * 0.075f))
                } else {
                    null
                },
            ),
        )
        val layout = measurer.measure(word, style, maxLines = 1)
        spawn(life) { k, t ->
            val enter = backOut(clamp01(t / 0.26f))
            val leaving = 1f - inCubic(clamp01((k - 0.86f) / 0.14f))
            val scale = enter * leaving
            if (scale < 0.02f) return@spawn
            withTransform({
                translate(center.x + sin(t * 31f) * 0.8f, center.y + cos(t * 27f) * 0.8f)
                rotate(degrees = (rotation + sin(t * 6f) * 0.03f) * 180f / PI.toFloat())
                scale(scale, scale, pivot = Offset.Zero)
            }) {
                drawText(layout, topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f))
            }
        }
    }

    // ── shared drawing helpers ──

    private data class Quad(val u: Float, val height: Float, val lean: Float, val delay: Float)

    private fun DrawScope.drawCloud(lobes: List<Pair<Offset, Float>>) {
        if (lobes.isEmpty()) return
        val path = Path()
        lobes.forEach { (c, r) -> path.addOval(Rect(c.x - r, c.y - r, c.x + r, c.y + r)) }
        drawPath(path, colors.shade)
        val r0 = lobes.first().second
        translate(-r0 * 0.2f, -r0 * 0.26f) { drawPath(path, colors.fill) }
    }

    private fun polygonPath(points: List<Pair<Float, Float>>, scale: Float): Path {
        val path = Path()
        points.forEachIndexed { i, (x, y) ->
            if (i == 0) path.moveTo(x * scale, y * scale) else path.lineTo(x * scale, y * scale)
        }
        path.close()
        return path
    }

    private fun DrawScope.facet(path: Path, offset: Float, lw: Float = 1.4f) {
        drawPath(path, colors.line, style = Stroke(lw * 2f))
        drawPath(path, colors.shade)
        translate(-offset * 0.7f, -offset) { drawPath(path, colors.fill) }
    }

    private fun starPath(
        center: Offset,
        radius: Float,
        rotation: Float,
        hollow: Float,
        jitter: FloatArray,
    ): Path {
        val path = Path()
        jitter.forEachIndexed { i, m ->
            val a = rotation + i / jitter.size.toFloat() * TAU
            val rr = radius * if (i % 2 == 0) m else m * hollow
            val x = center.x + cos(a) * rr
            val y = center.y + sin(a) * rr
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }
}

@Composable
internal fun rememberSakugaFx(colors: SakugaFxColors): SakugaFx {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val measurer = rememberTextMeasurer()
    val reduced = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    return remember(colors, density, measurer, reduced, speed) {
        SakugaFx(colors, density, measurer, reduced, speed)
    }
}

/**
 * Draws a controller's live effects. Place it last in the control's Box so effects sit on top.
 */
@Composable
internal fun SakugaOverlay(fx: SakugaFx, modifier: Modifier = Modifier) {
    val layer = fx.layer
    val active = layer.effects.isNotEmpty()
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (layer.effects.isNotEmpty()) {
            withFrameNanos { layer.tick(it) }
        }
    }
    Canvas(modifier) {
        val time = layer.time
        for (effect in layer.effects) {
            val progress = ((time - effect.startSeconds) / effect.durationSeconds).coerceIn(0f, 1f)
            effect.draw(this, progress, time - effect.startSeconds)
        }
    }
}
