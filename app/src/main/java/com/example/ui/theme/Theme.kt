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

private val DarkColorScheme =
  darkColorScheme(
    primary = EditorialPrimaryDark,
    secondary = EditorialSecondaryDark,
    tertiary = EditorialTertiaryDark,
    background = EditorialBgDark,
    surface = EditorialSurfaceDark,
    primaryContainer = EditorialHighlightDark,
    secondaryContainer = EditorialContainerDark,
    onPrimary = Color(0xFF111113),
    onSecondary = Color(0xFF1B1B1F),
    onTertiary = Color(0xFF111113),
    onBackground = Color(0xFFE1E2EC),
    onSurface = Color(0xFFE1E2EC)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EditorialPrimaryLight,
    secondary = EditorialSecondaryLight,
    tertiary = EditorialTertiaryLight,
    background = EditorialBgLight,
    surface = EditorialSurfaceLight,
    primaryContainer = EditorialHighlightLight,
    secondaryContainer = EditorialContainerLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1B1B1F),
    onSurface = Color(0xFF44474E),
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color by default to retain absolute brand fidelity to the custom Editorial specification
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
