package com.example.hello_kotlin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun appColors(dark: Boolean): ColorScheme {
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    return scheme.copy(
        primary = StitchPrimary,
        onPrimary = StitchOnPrimary,
        primaryContainer = StitchPrimaryContainer,
        onPrimaryContainer = StitchOnPrimaryContainer,
        secondary = StitchSecondary,
        onSecondary = StitchOnSecondary,
        secondaryContainer = StitchSecondaryContainer,
        onSecondaryContainer = StitchOnSecondaryContainer,
        background = StitchBackground,
        onBackground = StitchOnBackground,
        surface = StitchSurfaceContainerLowest,
        surfaceContainer = StitchSurfaceContainer,
        surfaceContainerLow = StitchSurfaceContainerLow,
        surfaceContainerLowest = StitchSurfaceContainerLowest,
        surfaceContainerHigh = StitchSurfaceContainerLowest,
        surfaceContainerHighest = StitchSurfaceContainerHigh,
        surfaceTint = StitchPrimary,
        onSurface = StitchOnSurface,
        surfaceVariant = StitchSurfaceContainerLow,
        onSurfaceVariant = StitchOnSurfaceVariant,
        outline = StitchOutline,
        outlineVariant = StitchOutlineVariant,
        error = StitchError,
        errorContainer = StitchErrorContainer,
        tertiary = StitchAccentGreen,
    )
}

@Composable
fun Hello_kotlinTheme(
    darkTheme: Boolean = false, // Default to light mode (Stitch style)
    dynamicColor: Boolean = false, // Disable dynamic color for consistent branding
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            else -> appColors(darkTheme)
        }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = StitchBackground.toArgb()
            window.navigationBarColor = StitchSurfaceContainerLowest.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
