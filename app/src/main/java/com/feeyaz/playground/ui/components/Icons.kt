package com.feeyaz.playground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Lightweight vector icons drawn with Canvas so the app carries no icon dependency. */

@Composable
fun SearchGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    strokeWidth: Dp = 1.8.dp,
) {
    Canvas(modifier.size(size)) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        drawCircle(
            color = color,
            radius = this.size.minDimension * 0.3f,
            center = Offset(this.size.width * 0.42f, this.size.height * 0.42f),
            style = stroke,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.63f, this.size.height * 0.63f),
            end = Offset(this.size.width * 0.86f, this.size.height * 0.86f),
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun BackGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    strokeWidth: Dp = 1.9.dp,
) {
    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.78f, this.size.height * 0.5f),
            end = Offset(this.size.width * 0.24f, this.size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.24f, this.size.height * 0.5f),
            end = Offset(this.size.width * 0.46f, this.size.height * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.24f, this.size.height * 0.5f),
            end = Offset(this.size.width * 0.46f, this.size.height * 0.72f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CloseGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.8.dp,
) {
    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.24f, this.size.height * 0.24f),
            end = Offset(this.size.width * 0.76f, this.size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.76f, this.size.height * 0.24f),
            end = Offset(this.size.width * 0.24f, this.size.height * 0.76f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun ReplayGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    strokeWidth: Dp = 1.8.dp,
) {
    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val arcSize = this.size.minDimension * 0.64f
        val topLeft = Offset(
            (this.size.width - arcSize) / 2f,
            (this.size.height - arcSize) / 2f,
        )
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = topLeft,
            size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        val tip = Offset(topLeft.x + arcSize * 0.86f, topLeft.y + arcSize * 0.12f)
        drawLine(
            color = color,
            start = tip,
            end = Offset(tip.x - this.size.width * 0.02f, tip.y - this.size.height * 0.16f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = tip,
            end = Offset(tip.x + this.size.width * 0.14f, tip.y + this.size.height * 0.02f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun ArrowUpRightGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    strokeWidth: Dp = 1.7.dp,
) {
    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.26f, this.size.height * 0.74f),
            end = Offset(this.size.width * 0.74f, this.size.height * 0.26f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.74f, this.size.height * 0.26f),
            end = Offset(this.size.width * 0.38f, this.size.height * 0.26f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.74f, this.size.height * 0.26f),
            end = Offset(this.size.width * 0.74f, this.size.height * 0.62f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun SparkGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier.size(size)) {
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.5f, this@Canvas.size.height * 0.04f)
            lineTo(this@Canvas.size.width * 0.62f, this@Canvas.size.height * 0.38f)
            lineTo(this@Canvas.size.width * 0.96f, this@Canvas.size.height * 0.5f)
            lineTo(this@Canvas.size.width * 0.62f, this@Canvas.size.height * 0.62f)
            lineTo(this@Canvas.size.width * 0.5f, this@Canvas.size.height * 0.96f)
            lineTo(this@Canvas.size.width * 0.38f, this@Canvas.size.height * 0.62f)
            lineTo(this@Canvas.size.width * 0.04f, this@Canvas.size.height * 0.5f)
            lineTo(this@Canvas.size.width * 0.38f, this@Canvas.size.height * 0.38f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun DotGrid(
    modifier: Modifier = Modifier,
    color: Color,
    spacing: Dp = 18.dp,
    dotRadius: Dp = 1.dp,
) {
    Canvas(modifier) {
        val step = spacing.toPx()
        val radius = dotRadius.toPx()
        var x = step / 2f
        while (x < size.width) {
            var y = step / 2f
            while (y < size.height) {
                drawCircle(color = color, radius = radius, center = Offset(x, y))
                y += step
            }
            x += step
        }
    }
}
