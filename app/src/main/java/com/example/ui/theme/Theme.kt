package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ZoyaDarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    onPrimary = DarkBgMain,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = NeonCyan,
    secondary = NeonMagenta,
    onSecondary = TextWhite,
    secondaryContainer = NeonPurple,
    onSecondaryContainer = TextWhite,
    tertiary = RadiantGold,
    onTertiary = DarkBgMain,
    background = DarkBgMain,
    onBackground = TextWhite,
    surface = DarkSurfaceCard,
    onSurface = TextWhite,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderGlow
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = ZoyaDarkColorScheme,
    typography = Typography,
    content = content
  )
}

