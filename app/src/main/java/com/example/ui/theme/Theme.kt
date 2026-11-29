package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val QuickMartLightScheme = lightColorScheme(
  primary = GlossyPurple,
  onPrimary = Color.White,
  primaryContainer = GlossyPurpleSurface,
  onPrimaryContainer = GlossyPurpleDark,
  secondary = ElectricOrange,
  onSecondary = Color.White,
  secondaryContainer = ElectricOrangeSurface,
  onSecondaryContainer = ElectricOrangeDark,
  tertiary = DroneTeal,
  onTertiary = PitchBlackOled,
  background = PureWhite,
  onBackground = DeepObsidian,
  surface = PureWhiteCard,
  onSurface = DeepObsidian,
  surfaceVariant = SurfaceMuted,
  onSurfaceVariant = TextSecondary,
  outline = CardBorder,
  outlineVariant = Color(0xFFCBD5E1),
  error = ErrorRed,
  onError = Color.White,
  errorContainer = ErrorRedSurface,
  onErrorContainer = Color(0xFF991B1B)
)

private val QuickMartDarkScheme = darkColorScheme(
  primary = GlossyPurple,
  onPrimary = Color.White,
  primaryContainer = GlossyPurpleDark,
  onPrimaryContainer = Color.White,
  secondary = ElectricOrangeLight,
  onSecondary = PitchBlackOled,
  secondaryContainer = ElectricOrangeDark,
  onSecondaryContainer = Color.White,
  tertiary = DroneTeal,
  onTertiary = PitchBlackOled,
  background = PitchBlackOled, // True OLED #000000
  onBackground = Color.White,
  surface = GlossyPitchCard, // Deep glossy obsidian #0A0A0E
  onSurface = Color.White,
  surfaceVariant = GlossyPitchSurface, // #0F0F16
  onSurfaceVariant = Color(0xFF94A3B8),
  outline = GlossyPitchBorder, // #262638
  outlineVariant = GlossyPitchBorderHighlight,
  error = Color(0xFFF87171),
  onError = PitchBlackOled
)

data class AppThemeColors(
  val isDark: Boolean,
  val screenBackground: Color,
  val cardBackground: Color,
  val cardBorder: Color,
  val surfaceVariant: Color,
  val fieldBackground: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val headerGradient: Brush,
  val cardGradient: Brush,
  val dividerColor: Color
)

val LocalAppThemeColors = staticCompositionLocalOf {
  AppThemeColors(
    isDark = false,
    screenBackground = PureWhite,
    cardBackground = PureWhiteCard,
    cardBorder = CardBorder,
    surfaceVariant = SoftSurface,
    fieldBackground = SoftSurface,
    textPrimary = DeepObsidian,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
    headerGradient = GlossyHeaderGradient,
    cardGradient = GlossyCardGradient,
    dividerColor = CardBorder
  )
}

val MaterialTheme.appColors: AppThemeColors
  @Composable
  @ReadOnlyComposable
  get() = LocalAppThemeColors.current

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) QuickMartDarkScheme else QuickMartLightScheme
  val appColors = if (darkTheme) {
    AppThemeColors(
      isDark = true,
      screenBackground = PitchBlackOled,
      cardBackground = GlossyPitchCard,
      cardBorder = GlossyPitchBorder,
      surfaceVariant = GlossyPitchSurface,
      fieldBackground = GlossyPitchFieldBg,
      textPrimary = Color.White,
      textSecondary = Color(0xFFCBD5E1),
      textMuted = Color(0xFF94A3B8),
      headerGradient = GlossyDarkHeaderGradient,
      cardGradient = GlossyPitchCardGradient,
      dividerColor = GlossyPitchBorder
    )
  } else {
    AppThemeColors(
      isDark = false,
      screenBackground = PureWhite,
      cardBackground = PureWhiteCard,
      cardBorder = CardBorder,
      surfaceVariant = SoftSurface,
      fieldBackground = SoftSurface,
      textPrimary = DeepObsidian,
      textSecondary = TextSecondary,
      textMuted = TextMuted,
      headerGradient = GlossyHeaderGradient,
      cardGradient = GlossyCardGradient,
      dividerColor = CardBorder
    )
  }

  CompositionLocalProvider(
    LocalAppThemeColors provides appColors
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
