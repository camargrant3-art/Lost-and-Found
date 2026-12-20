package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MirrorCheckDarkScheme = darkColorScheme(
  primary = GlacierCyan,
  onPrimary = Color(0xFF031926),
  primaryContainer = Color(0xFF0B354D),
  onPrimaryContainer = Color(0xFFB8EAFF),
  secondary = OpticalTeal,
  onSecondary = Color(0xFF02201C),
  secondaryContainer = Color(0xFF0A3934),
  onSecondaryContainer = Color(0xFF9DF5E7),
  tertiary = StatusCheckingAmber,
  onTertiary = Color(0xFF281900),
  tertiaryContainer = StatusCheckingAmberContainer,
  onTertiaryContainer = Color(0xFFFDE68A),
  error = StatusFoundCoral,
  onError = Color(0xFF330612),
  errorContainer = StatusFoundCoralContainer,
  onErrorContainer = Color(0xFFFECDD3),
  background = ObsidianBg,
  onBackground = InkLight,
  surface = ObsidianSurface,
  onSurface = InkLight,
  surfaceVariant = ObsidianSurfaceHigh,
  onSurfaceVariant = InkMuted,
  surfaceContainerLowest = Color(0xFF080C10),
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianSurfaceHigh,
  surfaceContainerHigh = ObsidianSurfaceHighest,
  surfaceContainerHighest = Color(0xFF2A394C),
  outline = ObsidianOutline,
  outlineVariant = ObsidianOutlineSubtle,
)

private val MirrorCheckLightScheme = lightColorScheme(
  primary = CeruleanPrimary,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD8F0FF),
  onPrimaryContainer = Color(0xFF062C43),
  secondary = TealSecondary,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFCCF5EF),
  onSecondaryContainer = Color(0xFF04302A),
  tertiary = Color(0xFFB45309),
  onTertiary = Color.White,
  tertiaryContainer = StatusCheckingAmberLightBg,
  onTertiaryContainer = Color(0xFF451A03),
  error = Color(0xFFBE123C),
  onError = Color.White,
  errorContainer = StatusFoundCoralLightBg,
  onErrorContainer = Color(0xFF4C0519),
  background = AlabasterBg,
  onBackground = InkDark,
  surface = AlabasterSurface,
  onSurface = InkDark,
  surfaceVariant = AlabasterSurfaceHigh,
  onSurfaceVariant = InkDarkMuted,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = Color(0xFFF8FBFD),
  surfaceContainer = AlabasterSurfaceHigh,
  surfaceContainerHigh = Color(0xFFDFE9F1),
  surfaceContainerHighest = Color(0xFFD2DFEA),
  outline = AlabasterOutline,
  outlineVariant = Color(0xFFE2EAF1),
)

val MirrorCheckShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MirrorCheckTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) MirrorCheckDarkScheme else MirrorCheckLightScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = MirrorCheckTypography,
    shapes = MirrorCheckShapes,
    content = content,
  )
}
