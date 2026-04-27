package com.elysium369.payasaarco.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PayasaColors.NeonPurple,
    secondary = PayasaColors.NeonTurquoise,
    tertiary = PayasaColors.NeonPink,
    background = PayasaColors.DeepVoid,
    surface = PayasaColors.MatrixBlack,
    onPrimary = PayasaColors.ChaosWhite,
    onSecondary = PayasaColors.DeepVoid,
    onTertiary = PayasaColors.ChaosWhite,
    onBackground = PayasaColors.ChaosWhite,
    onSurface = PayasaColors.ChaosWhite,
)

@Composable
fun PayasaArcoTheme(
    darkTheme: Boolean = true, // Force dark theme for "portal sonoro neón"
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Needs to be defined
        content = content
    )
}
