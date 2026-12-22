package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldBright,
  onPrimary = Color(0xFF003828),
  primaryContainer = EmeraldDarkContainer,
  onPrimaryContainer = EmeraldMist,
  secondary = SaffronBright,
  onSecondary = Color(0xFF442B00),
  secondaryContainer = SaffronDarkContainer,
  onSecondaryContainer = SaffronCream,
  tertiary = Color(0xFF83D2DC),
  onTertiary = Color(0xFF00363C),
  tertiaryContainer = Color(0xFF004F57),
  onTertiaryContainer = TealMist,
  background = EmeraldNight,
  onBackground = Color(0xFFE5EDE8),
  surface = EmeraldNight,
  onSurface = Color(0xFFE5EDE8),
  surfaceVariant = Color(0xFF1A2B24),
  onSurfaceVariant = Color(0xFFB3C4BC),
  surfaceContainerLowest = Color(0xFF08100D),
  surfaceContainerLow = Color(0xFF12211B),
  surfaceContainer = Color(0xFF172821),
  surfaceContainerHigh = Color(0xFF1E322A),
  outline = Color(0xFF6E8078),
  outlineVariant = Color(0xFF2D4239),
)

private val LightColorScheme = lightColorScheme(
  primary = EmeraldDeep,
  onPrimary = Color.White,
  primaryContainer = EmeraldMist,
  onPrimaryContainer = Color(0xFF052E22),
  secondary = SaffronGold,
  onSecondary = Color.White,
  secondaryContainer = SaffronCream,
  onSecondaryContainer = Color(0xFF3B2400),
  tertiary = TealSlate,
  onTertiary = Color.White,
  tertiaryContainer = TealMist,
  onTertiaryContainer = Color(0xFF052A30),
  background = ParchmentLight,
  onBackground = ForestInk,
  surface = ParchmentLight,
  onSurface = ForestInk,
  surfaceVariant = WarmSand,
  onSurfaceVariant = OliveMuted,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = ParchmentCard,
  surfaceContainer = Color(0xFFEFE8D9),
  surfaceContainerHigh = Color(0xFFE9E1D0),
  outline = Color(0xFF77877F),
  outlineVariant = Color(0xFFC8CFCB),
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PidatoAnakTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
