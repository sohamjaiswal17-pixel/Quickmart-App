package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Pixel-perfect Google 'G' 4-color icon
 */
@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val sizePx = size.minDimension
    val stroke = sizePx * 0.18f
    val radius = (sizePx - stroke) / 2f
    val center = Offset(size.width / 2f, size.height / 2f)

    // Blue arc (Right top & right bar)
    drawArc(
      color = Color(0xFF4285F4),
      startAngle = -45f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Green arc (Bottom)
    drawArc(
      color = Color(0xFF34A853),
      startAngle = 45f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Yellow arc (Bottom left)
    drawArc(
      color = Color(0xFFFBBC05),
      startAngle = 135f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Red arc (Top)
    drawArc(
      color = Color(0xFFEA4335),
      startAngle = 225f,
      sweepAngle = 90f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2, radius * 2),
      style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    // Blue crossbar
    drawLine(
      color = Color(0xFF4285F4),
      start = Offset(center.x, center.y),
      end = Offset(center.x + radius, center.y),
      strokeWidth = stroke,
      cap = StrokeCap.Round
    )
  }
}
