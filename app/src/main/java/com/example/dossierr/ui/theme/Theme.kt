package com.example.dossierr.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0083B0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF004D57),
    onPrimaryContainer = Color(0xFFB2EBF2),
    secondary = Color(0xFFB2CBD0),
    tertiary = Color(0xFFFFB4A9),
    background = Color(0xFF111416),
    onBackground = Color(0xFFE1E3E5),
    surface = Color(0xFF191D1F),
    onSurface = Color(0xFFE1E3E5),
    surfaceVariant = Color(0xFF3F484A),
    onSurfaceVariant = Color(0xFFC0C9CB),
    outline = Color(0xFF899395)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0083B0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F7FA),
    onPrimaryContainer = Color(0xFF00363D),
    secondary = Color(0xFF4A6267),
    tertiary = Color(0xFF825149),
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
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}