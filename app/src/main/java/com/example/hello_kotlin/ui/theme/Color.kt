package com.example.hello_kotlin.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object AppThemeState {
    var isDark by mutableStateOf(false)
}

private fun tone(light: Long, dark: Long) = Color(if (AppThemeState.isDark) dark else light)

val StitchBackground
    get() = tone(0xFFF5F7F5, 0xFF0C1516)
val StitchSurface
    get() = StitchBackground
val StitchSurfaceContainerLowest
    get() = tone(0xFFFFFFFF, 0xFF152123)
val StitchSurfaceContainerLow
    get() = tone(0xFFF0F4F2, 0xFF1E2E30)
val StitchSurfaceContainer
    get() = tone(0xFFE5ECE9, 0xFF283A3B)
val StitchSurfaceContainerHigh
    get() = tone(0xFFD2E7E2, 0xFF30494A)
val StitchSurfaceContainerHighest
    get() = tone(0xFFB5DCD5, 0xFF37595A)
val StitchPrimary
    get() = tone(0xFF006C67, 0xFF77DFCE)
val StitchOnPrimary
    get() = tone(0xFFFFFFFF, 0xFF003833)
val StitchPrimaryContainer
    get() = tone(0xFFD8F1EB, 0xFF163E3D)
val StitchOnPrimaryContainer
    get() = tone(0xFF00524E, 0xFFA0F1E2)
val StitchOnSurface
    get() = tone(0xFF122A2C, 0xFFF0F7F5)
val StitchOnSurfaceVariant
    get() = tone(0xFF536668, 0xFFADC2C1)
val StitchOnBackground
    get() = StitchOnSurface
val StitchOutline
    get() = tone(0xFF617375, 0xFF9DB3B2)
val StitchOutlineVariant
    get() = tone(0xFFD9E3E0, 0xFF304244)
val StitchSecondary
    get() = tone(0xFF914A00, 0xFFFFBE70)
val StitchOnSecondary
    get() = tone(0xFFFFFFFF, 0xFF402200)
val StitchSecondaryContainer
    get() = tone(0xFFFFEFD8, 0xFF422F1C)
val StitchOnSecondaryContainer
    get() = tone(0xFF784300, 0xFFFFCF91)
val StitchError
    get() = tone(0xFFB2323A, 0xFFFF9C9F)
val StitchErrorContainer
    get() = tone(0xFFFFE8E7, 0xFF492226)
val StitchAccentGreen
    get() = tone(0xFF137147, 0xFF76E3AE)

val HeroInk = Color(0xFF07393D)
val HeroMint = Color(0xFFA3ECDC)
val HeroAmber = Color(0xFFFFBC68)

// Shared by the older standalone components.
val DarkBackground
    get() = StitchBackground
val DarkSurface
    get() = StitchSurfaceContainerLowest
val DarkSurfaceVariant
    get() = StitchSurfaceContainerLow
val AccentPrimary
    get() = StitchPrimary
val AccentSecondary
    get() = StitchSecondary
val AccentGreen
    get() = StitchAccentGreen
val AccentRed
    get() = StitchError
val AccentOrange
    get() = StitchSecondary
val TextPrimary
    get() = StitchOnSurface
val TextSecondary
    get() = StitchOnSurfaceVariant
