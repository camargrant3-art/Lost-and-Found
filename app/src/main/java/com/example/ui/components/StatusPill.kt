package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.domain.CheckStatus
import com.example.ui.theme.StatusCheckingAmber
import com.example.ui.theme.StatusCheckingAmberContainer
import com.example.ui.theme.StatusCheckingAmberLightBg
import com.example.ui.theme.StatusCleanEmerald
import com.example.ui.theme.StatusCleanEmeraldContainer
import com.example.ui.theme.StatusCleanEmeraldLightBg
import com.example.ui.theme.StatusFoundCoral
import com.example.ui.theme.StatusFoundCoralContainer
import com.example.ui.theme.StatusFoundCoralLightBg
import com.example.ui.theme.StatusOptOutViolet
import com.example.ui.theme.StatusOptOutVioletContainer
import com.example.ui.theme.StatusOptOutVioletLightBg

@Composable
fun statusColors(status: CheckStatus): Pair<Color, Color> {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.4f
  return when (status) {
    CheckStatus.READY -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerHigh
    CheckStatus.CHECKING -> if (isDark) {
      StatusCheckingAmber to StatusCheckingAmberContainer
    } else {
      Color(0xFFB45309) to StatusCheckingAmberLightBg
    }
    CheckStatus.CLEAN -> if (isDark) {
      StatusCleanEmerald to StatusCleanEmeraldContainer
    } else {
      Color(0xFF047857) to StatusCleanEmeraldLightBg
    }
    CheckStatus.FOUND -> if (isDark) {
      StatusFoundCoral to StatusFoundCoralContainer
    } else {
      Color(0xFFBE123C) to StatusFoundCoralLightBg
    }
    CheckStatus.REMOVAL_REQUESTED -> if (isDark) {
      StatusOptOutViolet to StatusOptOutVioletContainer
    } else {
      Color(0xFF6D28D9) to StatusOptOutVioletLightBg
    }
  }
}

@Composable
fun StatusPill(
  status: CheckStatus,
  modifier: Modifier = Modifier,
) {
  val (fg, bg) = statusColors(status)
  val pulseAlpha = if (status == CheckStatus.CHECKING) {
    val transition = rememberInfiniteTransition(label = "checking_pulse")
    val value by transition.animateFloat(
      initialValue = 0.35f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(900, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse,
      ),
      label = "pulse_alpha",
    )
    value
  } else {
    1f
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.32f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (status == CheckStatus.CHECKING) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .alpha(pulseAlpha)
            .clip(CircleShape)
            .background(fg),
        )
      } else {
        val icon = when (status) {
          CheckStatus.CLEAN -> Icons.Rounded.CheckCircle
          CheckStatus.FOUND -> Icons.Rounded.ErrorOutline
          CheckStatus.REMOVAL_REQUESTED -> Icons.Rounded.Shield
          CheckStatus.CHECKING -> Icons.Rounded.HourglassTop
          CheckStatus.READY -> Icons.Rounded.RadioButtonUnchecked
        }
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = fg,
          modifier = Modifier.size(12.dp),
        )
      }
      Text(
        text = status.label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = fg,
      )
    }
  }
}

@Composable
fun OnDeviceBadge(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.38f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Lock,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(12.dp),
      )
      Text(
        text = "ON-DEVICE",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}
