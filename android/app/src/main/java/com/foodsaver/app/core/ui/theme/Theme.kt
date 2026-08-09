package com.foodsaver.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LightColorScheme = lightColorScheme(
  primary = Emerald40,
  onPrimary = OnEmerald,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = Orange40,
  onSecondary = OnEmerald,
  secondaryContainer = OrangeContainer,
  onSecondaryContainer = OnOrangeContainer,
  tertiary = Indigo40,
  onTertiary = OnEmerald,
  tertiaryContainer = IndigoContainer,
  onTertiaryContainer = OnIndigoContainer,
  background = White,
  onBackground = Neutral10,
  surface = Neutral99,
  onSurface = Neutral10,
  surfaceVariant = Neutral95,
  onSurfaceVariant = Neutral20,
)

private val DarkColorScheme = darkColorScheme(
  primary = Emerald80,
  onPrimary = ColorTokens.DarkOnPrimary,
  primaryContainer = ColorTokens.DarkPrimaryContainer,
  onPrimaryContainer = EmeraldContainer,
  secondary = Orange80,
  onSecondary = ColorTokens.DarkOnSecondary,
  secondaryContainer = ColorTokens.DarkSecondaryContainer,
  onSecondaryContainer = OrangeContainer,
  tertiary = Indigo80,
  onTertiary = ColorTokens.DarkOnTertiary,
  tertiaryContainer = ColorTokens.DarkTertiaryContainer,
  onTertiaryContainer = IndigoContainer,
  background = Neutral10,
  onBackground = Neutral90,
  surface = Neutral10,
  onSurface = Neutral90,
  surfaceVariant = Neutral20,
  onSurfaceVariant = Neutral90,
)

private object ColorTokens {
  val DarkOnPrimary = androidx.compose.ui.graphics.Color(0xFF003822)
  val DarkPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF005234)
  val DarkOnSecondary = androidx.compose.ui.graphics.Color(0xFF522300)
  val DarkSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF743400)
  val DarkOnTertiary = androidx.compose.ui.graphics.Color(0xFF1B2B78)
  val DarkTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF354492)
}

private val LocalFoodSaverSemanticColors = staticCompositionLocalOf { LightSemanticColors }

object FoodSaverTheme {
  val colors: FoodSaverSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalFoodSaverSemanticColors.current
}

@Composable
fun FoodSaverTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  androidx.compose.runtime.CompositionLocalProvider(
    LocalFoodSaverSemanticColors provides semanticColors,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = FoodSaverTypography,
      shapes = FoodSaverShapes,
      content = content,
    )
  }
}
