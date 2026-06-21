package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val ImmersiveDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF5722),      // Blazing Orange
    onPrimary = Color.Black,
    secondary = Color(0xFFFF8D6E),    // Soft Coral/Orange
    onSecondary = Color.Black,
    tertiary = Color(0xFFFFB74D),     // Sunset Gold
    onTertiary = Color.Black,
    background = Color(0xFF0A0A0A),   // Deep Dark Obsidian Background
    onBackground = Color(0xFFE0E0E0), // Light text
    surface = Color(0xFF1C1C1C),      // Primary surface (Cards)
    onSurface = Color(0xFFE0E0E0)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for immersive ash void adventure
  dynamicColor: Boolean = false, // Use our handcrafted branding
  content: @Composable () -> Unit,
) {
  val colorScheme = ImmersiveDarkColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
