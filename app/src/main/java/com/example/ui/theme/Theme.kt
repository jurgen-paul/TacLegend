package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = TacticalAmber,
  onPrimary = Color(0xFF221500),
  primaryContainer = Color(0xFF3D2700),
  onPrimaryContainer = TacticalAmber,
  
  secondary = TacticalCyan,
  onSecondary = Color(0xFF003831),
  secondaryContainer = Color(0xFF004F46),
  onSecondaryContainer = TacticalCyanGlow,
  
  tertiary = TacticalSkyBlue,
  onTertiary = Color(0xFF002F4D),
  tertiaryContainer = Color(0xFF004975),
  onTertiaryContainer = Color(0xFFBAE6FD),
  
  background = DeepAeroNavy,
  onBackground = Color(0xFFF1F5F9),
  
  surface = CockpitSurface,
  onSurface = Color(0xFFF1F5F9),
  surfaceVariant = CockpitSurfaceVariant,
  onSurfaceVariant = Color(0xFF94A3B8),
  
  outline = CockpitBorder,
  outlineVariant = Color(0xFF2B3A60),
  
  error = TacticalHazardRed,
  onError = Color.White
)

private val LightColorScheme = lightColorScheme(
  primary = Color(0xFFB45309), // Warm amber-navy VFR
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFEF3C7),
  onPrimaryContainer = Color(0xFF78350F),
  
  secondary = Color(0xFF0284C7),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE0F2FE),
  onSecondaryContainer = Color(0xFF0369A1),
  
  tertiary = Color(0xFF0F766E),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFCCFBF1),
  onTertiaryContainer = Color(0xFF115E59),
  
  background = VfrPaperLight,
  onBackground = VfrTextPrimary,
  
  surface = VfrSurfaceLight,
  onSurface = VfrTextPrimary,
  surfaceVariant = VfrSurfaceVariantLight,
  onSurfaceVariant = VfrTextSecondary,
  
  outline = VfrBorderLight,
  outlineVariant = Color(0xFFE2E8F0),
  
  error = Color(0xFFDC2626),
  onError = Color.White
)

@Composable
fun TacLegendTheme(
  darkTheme: Boolean = true, // Default to sleek tactical night cockpit HUD mode
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
