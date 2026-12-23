package com.crow.crowtube.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = CrowPurple,
    onPrimary = Color.White,
    primaryContainer = CrowPurpleLight,
    secondary = CrowAccent,
    onSecondary = CrowBlack,
    tertiary = CrowRed,
    background = CrowBlack,
    onBackground = Color.White,
    surface = CrowDarkGray,
    onSurface = Color.White,
    surfaceVariant = CrowSurface,
    onSurfaceVariant = Color(0xFFB0B0B0),
    outline = Color(0xFF3A3A5C)
)

private val LightColorScheme = lightColorScheme(
    primary = CrowPurple,
    onPrimary = Color.White,
    primaryContainer = CrowPurpleLight,
    secondary = CrowAccent,
    onSecondary = Color.White,
    tertiary = CrowRed,
    background = Color(0xFFF8F9FA),
    onBackground = CrowBlack,
    surface = Color.White,
    onSurface = CrowBlack,
    surfaceVariant = Color(0xFFF0F0F5),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFD1D5DB)
)

@Composable
fun CrowTubeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}