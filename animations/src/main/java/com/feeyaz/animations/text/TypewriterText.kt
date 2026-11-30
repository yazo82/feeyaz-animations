package com.feeyaz.animations.text

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeyaz.animations.core.design.AnimationDefaults
import com.feeyaz.animations.core.design.LocalAnimationSpeed
import com.feeyaz.animations.core.design.LocalReducedMotion
import com.feeyaz.animations.core.design.scaledDurationMillis
import kotlinx.coroutines.delay

/**
 * Characters type themselves out, followed by a blinking caret.
 *
 * Adapted from **Teletype** in the MIT-licensed
 * [Colorion CSS Text Effects](https://text-effects.colorion.co/effects/typewriter-effect/)
 * library. The CSS animates an overflow-hidden box from 0 to 10ch with `steps(10)` over 3.6s and
 * blinks a separate right border every 0.65s. This version reveals characters on the same schedule
 * and draws the caret as a small box, so it works with any font and any string.
 *
 * The full string stays laid out invisibly underneath, which keeps the block from resizing while
 * it types.
 *
 * @param text Copy to type.
 * @param modifier Applied to the text block.
 * @param style Base text style. Monospace keeps the reveal even.
 * @param color Colour of the typed characters.
 * @param caretColor Colour of the caret.
 * @param durationMillis Duration of one type-and-hold cycle.
 * @param caretBlinkMillis Duration of one caret blink.
 */
@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.Monospace,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    caretColor: Color = AnimationDefaults.AccentSecondary,
    durationMillis: Int = 3600,
    caretBlinkMillis: Int = 650,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var visibleCount by remember(text) {
        mutableIntStateOf(if (reducedMotion) text.length else 0)
    }

    LaunchedEffect(text, reducedMotion, speed) {
        if (reducedMotion) {
            visibleCount = text.length
            return@LaunchedEffect
        }
        val total = scaledDurationMillis(durationMillis, speed).coerceAtLeast(900)
        val startAt = (total * 0.08f).toLong()
        val typedAt = (total * 0.55f).toLong()
        val perCharacter = ((typedAt - startAt) / text.length.coerceAtLeast(1)).coerceAtLeast(24L)

        while (true) {
            visibleCount = 0
            delay(startAt)
            for (count in 1..text.length) {
                visibleCount = count
                delay(perCharacter)
            }
            delay((total - typedAt).coerceAtLeast(1L))
        }
    }

    val caretAlpha = if (reducedMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "typewriterCaret")
        val blink by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = scaledDurationMillis(caretBlinkMillis, speed).coerceAtLeast(2),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "typewriterBlink",
        )
        if (blink < 0.5f) 1f else 0f
    }

    val density = LocalDensity.current
    var fullHeightPx by remember(text) { mutableIntStateOf(0) }

    BoxWithConstraints(modifier) {
        BasicText(
            text = text,
            style = style.copy(color = Color.Transparent),
            onTextLayout = { fullHeightPx = it.size.height },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(text = text.take(visibleCount), style = style.copy(color = color))
            Box(
                Modifier
                    .padding(start = 2.dp)
                    .width(2.dp)
                    .height(
                        with(density) {
                            fullHeightPx.toDp().coerceAtLeast(1.dp)
                        },
                    )
                    .background(caretColor.copy(alpha = caretAlpha)),
            )
        }
    }
}
