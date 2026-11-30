package com.feeyaz.animations.text

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
 * A headline whose letters rise into place with a staggered spring-like entrance.
 *
 * Words are laid out with [FlowRow] so the effect keeps natural wrapping. Each letter owns a
 * single [animateFloatAsState], making replay cheap and avoiding a custom layout pass.
 *
 * @param text Headline copy. Words are measured individually.
 * @param modifier Applied to the headline container.
 * @param playKey Change this value to replay the entrance.
 * @param style Base text style for every letter.
 * @param color Colour of regular words.
 * @param accent Colour of the final word when [highlightLastWord] is true.
 * @param highlightLastWord Paints the last word with [accent].
 * @param staggerMillis Delay added per letter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KineticHeadline(
    text: String,
    modifier: Modifier = Modifier,
    playKey: Int = 0,
    style: TextStyle = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif,
        letterSpacing = (-0.4).sp,
    ),
    color: Color = AnimationDefaults.ContentPrimary,
    accent: Color = AnimationDefaults.AccentSecondary,
    highlightLastWord: Boolean = true,
    staggerMillis: Int = 40,
) {
    val reducedMotion = LocalReducedMotion.current
    val speed = LocalAnimationSpeed.current
    var revealed by remember(playKey) { mutableStateOf(reducedMotion) }

    LaunchedEffect(playKey, reducedMotion) {
        if (!reducedMotion) {
            revealed = false
            delay(16)
            revealed = true
        } else {
            revealed = true
        }
    }

    val words = remember(text) {
        var offset = 0
        text.split(" ")
            .filter { it.isNotEmpty() }
            .map { word ->
                val entry = word to offset
                offset += word.length
                entry
            }
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        words.forEachIndexed { wordIndex, (word, startIndex) ->
            val isLastWord = wordIndex == words.lastIndex
            Row {
                word.forEachIndexed { letterIndex, letter ->
                    val index = startIndex + letterIndex
                    val progress by animateFloatAsState(
                        targetValue = if (revealed) 1f else 0f,
                        animationSpec = tween(
                            durationMillis = scaledDurationMillis(420, speed),
                            delayMillis = scaledDurationMillis(index * staggerMillis, speed),
                            easing = FastOutSlowInEasing,
                        ),
                        label = "kineticLetter$index",
                    )
                    BasicText(
                        text = letter.toString(),
                        modifier = Modifier.graphicsLayer {
                            alpha = progress
                            translationY = (1f - progress) * 22.dp.toPx()
                            rotationX = (1f - progress) * -40f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        },
                        style = style.copy(
                            color = if (highlightLastWord && isLastWord) accent else color,
                        ),
                    )
                }
            }
        }
    }
}
