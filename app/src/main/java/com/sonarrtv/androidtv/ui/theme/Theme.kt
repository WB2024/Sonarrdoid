package com.sonarrtv.androidtv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SonarrTeal,
    onPrimary = SonarrBg,
    primaryContainer = SonarrTealDark,
    onPrimaryContainer = SonarrWhite,
    secondary = SonarrOrange,
    onSecondary = SonarrBg,
    secondaryContainer = Color(0xFF5A3010),
    onSecondaryContainer = SonarrWhite,
    tertiary = SonarrGreen,
    onTertiary = SonarrBg,
    background = SonarrBg,
    onBackground = SonarrWhite,
    surface = SonarrSurface,
    onSurface = SonarrWhite,
    surfaceVariant = SonarrSurfaceVariant,
    onSurfaceVariant = SonarrMuted,
    outline = SonarrBorder,
    error = SonarrRed,
    onError = SonarrWhite
)

@Composable
fun SonarrTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = SonarrTypography,
        content = content
    )
}
