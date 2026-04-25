package com.agon.app.presentation.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val HackerColorScheme = darkColorScheme(
    primary = HackerPrimary,
    onPrimary = HackerBackground,
    secondary = HackerPrimaryDim,
    onSecondary = HackerBackground,
    tertiary = HackerBlue,
    onTertiary = HackerBackground,
    background = HackerBackground,
    onBackground = HackerOnBackground,
    surface = HackerSurface,
    onSurface = HackerOnBackground,
    surfaceVariant = HackerSurfaceVariant,
    onSurfaceVariant = HackerOnBackground.copy(alpha = 0.72f),
    error = HackerRed,
    onError = HackerBackground,
)

@Composable
fun AgonAppTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = HackerColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = HackerTypography,
        content = content,
    )
}
