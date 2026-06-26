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

private val DarkColorScheme =
  darkColorScheme(
    primary = JarvisCyan,
    secondary = JarvisBlue,
    tertiary = JarvisPurple,
    background = JarvisBackground,
    surface = JarvisSurface,
    onBackground = JarvisOnBackground,
    onSurface = JarvisOnSurface,
    error = JarvisError
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme for J.A.R.V.I.S. futuristic vibe!
  dynamicColor: Boolean = false, // Disable dynamic color to maintain visual brand identity
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
