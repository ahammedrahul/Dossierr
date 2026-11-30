package com.example.dossierr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0083B0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF004D57),
    onPrimaryContainer = Color(0xFFB2EBF2),
    secondary = Color(0xFF0083B0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF004D57),
    onSecondaryContainer = Color(0xFFB2EBF2),
    tertiary = Color(0xFF00B4DB),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF005C97),
    onTertiaryContainer = Color(0xFFE0F7FA),
    background = Color(0xFF111416),
    onBackground = Color(0xFFE1E3E5),
    surface = Color(0xFF191D1F),
    onSurface = Color(0xFFE1E3E5),
    surfaceVariant = Color(0xFF263238),
    onSurfaceVariant = Color(0xFFB0BEC5),
    outline = Color(0xFF78909C)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0083B0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F7FA),
    onPrimaryContainer = Color(0xFF00363D),
    secondary = Color(0xFF0083B0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = Color(0xFF00363D),
    tertiary = Color(0xFF00B4DB),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB2EBF2),
    onTertiaryContainer = Color(0xFF00252A),
    background = Color(0xFFF7FAFB),
    onBackground = Color(0xFF171D1E),
    surface = Color(0xFFF7FAFB),
    onSurface = Color(0xFF171D1E),
    surfaceVariant = Color(0xFFDCE4E6),
    onSurfaceVariant = Color(0xFF40484A),
    outline = Color(0xFF70797B)
)

@Composable
fun DossierrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Pure Aqua theme — dynamic wallpaper color is disabled to prevent system purple tones
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
