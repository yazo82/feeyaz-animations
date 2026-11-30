package com.feeyaz.animations.text

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/**
 * Lays [text] out once and hands the [TextLayoutResult] to [draw] on a Canvas.
 *
 * Effects that paint several offset or blurred copies of the same glyphs need the measured
 * layout rather than a Text composable. The canvas takes the height of the measured text, and the
 * layout is horizontally centred inside the available width. Accessibility is preserved with a
 * single content description, matching the `role="img"` + `aria-label` wrapper used by the
 * original CSS effects.
 */
@Composable
internal fun EffectTextSurface(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    draw: DrawScope.(TextLayoutResult) -> Unit,
) {
    val measurer = rememberTextMeasurer(cacheSize = 8)

    BoxWithConstraints(modifier) {
        val maxWidth = constraints.maxWidth
        val layout = remember(text, style, maxWidth) {
            measurer.measure(
                text = AnnotatedString(text),
                style = style,
                constraints = if (maxWidth == Constraints.Infinity) {
                    Constraints()
                } else {
                    Constraints(maxWidth = maxWidth.coerceAtLeast(1))
                },
            )
        }
        val textHeight = with(LocalDensity.current) {
            layout.size.height.toDp().coerceAtLeast(1.dp)
        }

        Canvas(
            Modifier
                .fillMaxWidth()
                .height(textHeight)
                .clearAndSetSemantics { contentDescription = text },
        ) {
            translate(left = (size.width - layout.size.width) / 2f) {
                draw(layout)
            }
        }
    }
}
