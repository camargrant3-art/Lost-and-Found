package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.DetectedFaceInfo
import java.io.File

@Composable
fun FaceOverlayPreview(
  imageModel: Any,
  faces: List<DetectedFaceInfo>,
  isAnalyzing: Boolean,
  aspectRatio: Float,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val scanLineProgress = if (isAnalyzing) {
    val infinite = rememberInfiniteTransition(label = "scan_sweep")
    val p by infinite.animateFloat(
      initialValue = 0.05f,
      targetValue = 0.95f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 1500, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse,
      ),
      label = "sweep_y",
    )
    p
  } else {
    -1f
  }

  val modelToLoad = if (imageModel is String) File(imageModel) else imageModel

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .background(MaterialTheme.colorScheme.surfaceContainerLowest)
      .aspectRatio(aspectRatio.coerceIn(0.65f, 1.6f)),
  ) {
    AsyncImage(
      model = modelToLoad,
      contentDescription = contentDescription,
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.FillBounds,
    )

    // Subtle dark vignette at edges for optical viewfinder feel
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Corner optical frame guides
      val framePad = 14.dp.toPx()
      val guideLen = 22.dp.toPx()
      val guideStroke = 2.dp.toPx()
      val frameColor = Color.White.copy(alpha = 0.28f)
      drawCornerBrackets(
        left = framePad,
        top = framePad,
        right = w - framePad,
        bottom = h - framePad,
        length = guideLen,
        strokeWidth = guideStroke,
        color = frameColor,
      )

      // Animated scan beam during analysis
      if (isAnalyzing && scanLineProgress >= 0f) {
        val beamY = h * scanLineProgress
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(
              Color.Transparent,
              primaryColor.copy(alpha = 0.28f),
              primaryColor.copy(alpha = 0.85f),
              secondaryColor.copy(alpha = 0.20f),
              Color.Transparent,
            ),
            startY = beamY - 46.dp.toPx(),
            endY = beamY + 18.dp.toPx(),
          ),
          topLeft = Offset(0f, beamY - 46.dp.toPx()),
          size = Size(w, 64.dp.toPx()),
        )
        drawLine(
          color = primaryColor,
          start = Offset(framePad, beamY),
          end = Offset(w - framePad, beamY),
          strokeWidth = 2.5.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Real ML Kit face bounding boxes & landmarks
      faces.forEachIndexed { idx, face ->
        val left = face.boundsNorm.left * w
        val top = face.boundsNorm.top * h
        val right = face.boundsNorm.right * w
        val bottom = face.boundsNorm.bottom * h
        val bw = right - left
        val bh = bottom - top
        val accent = if (idx == 0) primaryColor else secondaryColor

        drawRect(
          color = accent.copy(alpha = 0.12f),
          topLeft = Offset(left, top),
          size = Size(bw, bh),
        )

        val bracketLen = (minOf(bw, bh) * 0.24f).coerceIn(14.dp.toPx(), 34.dp.toPx())
        drawCornerBrackets(
          left = left,
          top = top,
          right = right,
          bottom = bottom,
          length = bracketLen,
          strokeWidth = 3.dp.toPx(),
          color = accent,
        )

        face.landmarks.forEach { pt ->
          drawCircle(
            color = secondaryColor.copy(alpha = 0.9f),
            radius = 3.dp.toPx(),
            center = Offset(pt.xNorm * w, pt.yNorm * h),
          )
          drawCircle(
            color = Color.White,
            radius = 1.4.dp.toPx(),
            center = Offset(pt.xNorm * w, pt.yNorm * h),
          )
        }
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCornerBrackets(
  left: Float,
  top: Float,
  right: Float,
  bottom: Float,
  length: Float,
  strokeWidth: Float,
  color: Color,
) {
  // Top-left
  drawLine(color, Offset(left, top), Offset(left + length, top), strokeWidth, StrokeCap.Round)
  drawLine(color, Offset(left, top), Offset(left, top + length), strokeWidth, StrokeCap.Round)
  // Top-right
  drawLine(color, Offset(right - length, top), Offset(right, top), strokeWidth, StrokeCap.Round)
  drawLine(color, Offset(right, top), Offset(right, top + length), strokeWidth, StrokeCap.Round)
  // Bottom-left
  drawLine(color, Offset(left, bottom - length), Offset(left, bottom), strokeWidth, StrokeCap.Round)
  drawLine(color, Offset(left, bottom), Offset(left + length, bottom), strokeWidth, StrokeCap.Round)
  // Bottom-right
  drawLine(color, Offset(right - length, bottom), Offset(right, bottom), strokeWidth, StrokeCap.Round)
  drawLine(color, Offset(right, bottom - length), Offset(right, bottom), strokeWidth, StrokeCap.Round)
}
