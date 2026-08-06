package com.example.cricketscorerpro.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Cricket Brand Colors
val CricketGreen = Color(0xFF2E7D32)
val CricketGreenLight = Color(0xFF60AD5E)
val CricketGreenDark = Color(0xFF005005)
val CricketGold = Color(0xFFFFB300)
val CricketGoldLight = Color(0xFFFFE54C)
val CricketGoldDark = Color(0xFFC68400)
val DangerRed = Color(0xFFD32F2F)
val SurfaceDark = Color(0xFF1A1A2E)
val SurfaceCard = Color(0xFF16213E)

private val DarkColorScheme = darkColorScheme(
    primary = CricketGreenLight,
    onPrimary = Color(0xFF003300),
    primaryContainer = CricketGreenDark,
    onPrimaryContainer = Color(0xFFB9F6CA),
    secondary = CricketGold,
    onSecondary = Color(0xFF3E2A00),
    secondaryContainer = CricketGoldDark,
    onSecondaryContainer = Color(0xFFFFE082),
    tertiary = Color(0xFF80CBC4),
    background = Color(0xFF0D0D0D),
    surface = Color(0xFF1A1A2E),
    onSurface = Color(0xFFE0E0E0),
    surfaceVariant = Color(0xFF2A2A3E),
    onSurfaceVariant = Color(0xFFBDBDBD),
    error = DangerRed,
    outline = Color(0xFF4A4A6A)
)

private val LightColorScheme = lightColorScheme(
    primary = CricketGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF003300),
    secondary = CricketGoldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECB3),
    onSecondaryContainer = Color(0xFF3E2A00),
    tertiary = Color(0xFF00796B),
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFEEF2F5),
    onSurfaceVariant = Color(0xFF616161),
    error = DangerRed,
    outline = Color(0xFFBDBDBD)
)

@Composable
fun CricketScorerProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CricketTypography,
        content = content
    )
}
