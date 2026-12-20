package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun OpticalScoreGauge(
  scorePercent: Int,
  caption: String,
  modifier: Modifier = Modifier,
  size: Dp = 84.dp,
  strokeWidth: Dp = 7.dp,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  secondaryAccent: Color = MaterialTheme.colorScheme.secondary,
) {
  val clamped = scorePercent.coerceIn(0, 100)
  val animatedSweep by animateFloatAsState(
    targetValue = (clamped / 100f) * 360f,
    animationSpec = tween(durationMillis = 650),
    label = "gauge_sweep",
  )
  val trackColor = MaterialTheme.colorScheme.outlineVariant

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size)) {
      val sw = strokeWidth.toPx()
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
      if (animatedSweep > 1f) {
        drawArc(
          brush = Brush.sweepGradient(listOf(accentColor, secondaryAccent, accentColor)),
          startAngle = -90f,
          sweepAngle = animatedSweep,
          useCenter = false,
          style = Stroke(width = sw, cap = StrokeCap.Round),
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "$clamped%",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = caption,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
