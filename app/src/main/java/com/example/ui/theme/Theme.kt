package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = DaveGreenPrimary,
    onPrimary = DaveSurfaceWhite,
    primaryContainer = DaveLimeSoft,
    onPrimaryContainer = DaveGreenDark,
    secondary = DaveSageGreen,
    onSecondary = DaveSurfaceWhite,
    secondaryContainer = DaveLimeCard,
    onSecondaryContainer = DaveGreenPrimary,
    tertiary = DaveGoldAccent,
    onTertiary = DaveTextPrimary,
    tertiaryContainer = DaveGoldSoft,
    onTertiaryContainer = Color(0xFF5D4200),
    background = DaveCreamBg,
    onBackground = DaveTextPrimary,
    surface = DaveSurfaceWhite,
    onSurface = DaveTextPrimary,
    surfaceVariant = DaveLimeCard,
    onSurfaceVariant = DaveTextSecondary,
    outline = DaveOutline,
    error = DaveError,
    onError = DaveSurfaceWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = DaveGreenDarkPrimary,
    onPrimary = DaveBgDark,
    primaryContainer = DaveGreenPrimary,
    onPrimaryContainer = DaveTextPrimaryDark,
    secondary = DaveSageGreen,
    onSecondary = DaveSurfaceWhite,
    secondaryContainer = DaveSurfaceVariantDark,
    onSecondaryContainer = DaveTextPrimaryDark,
    tertiary = DaveGoldAccent,
    onTertiary = DaveBgDark,
    tertiaryContainer = Color(0xFF4B3700),
    onTertiaryContainer = DaveGoldSoft,
    background = DaveBgDark,
    onBackground = DaveTextPrimaryDark,
    surface = DaveSurfaceDark,
    onSurface = DaveTextPrimaryDark,
    surfaceVariant = DaveSurfaceVariantDark,
    onSurfaceVariant = DaveTextSecondaryDark,
    outline = Color(0xFF3E5236),
    error = Color(0xFFEF9A9A),
    onError = DaveBgDark
)

@Composable
fun DaveFarmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
