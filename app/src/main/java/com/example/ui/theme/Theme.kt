package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HunarGharLightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = PureWhite,
  primaryContainer = EmeraldTintContainer,
  onPrimaryContainer = DarkGreenText,
  secondary = DeepGreenSecondary,
  onSecondary = PureWhite,
  secondaryContainer = SoftLimeElevated,
  onSecondaryContainer = DarkGreenText,
  tertiary = DarkBlackButton,
  onTertiary = PureWhite,
  background = SoftLimeBackground,
  onBackground = CharcoalText,
  surface = WarmCreamCard,
  onSurface = CharcoalText,
  surfaceVariant = WarmCreamSurface,
  onSurfaceVariant = MutedCharcoal,
  surfaceContainerLowest = PureWhite,
  surfaceContainerLow = WarmCreamSurface,
  surfaceContainer = WarmCreamCard,
  surfaceContainerHigh = SoftLimeElevated,
  outline = SubtleOutline,
  outlineVariant = SubtleOutline,
  error = SoftRoseError,
  onError = PureWhite,
  errorContainer = SoftRoseContainer,
  onErrorContainer = SoftRoseError,
)

val HunarGharShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HunarGharTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = HunarGharLightColorScheme,
    typography = HunarGharTypography,
    shapes = HunarGharShapes,
    content = content,
  )
}
