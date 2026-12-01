package com.example.ui.theme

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
    primary = RetroGreen,
    secondary = RetroNeonGreen,
    tertiary = RetroFoodRed,
    background = RetroDarkBackground,
    surface = RetroSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = RetroTextPrimary,
    onSurface = RetroTextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = RetroDarkGreen,
    secondary = RetroGreen,
    tertiary = RetroFoodRed,
    background = Color(0xFFF0F5F0), // Slight green tint
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isClassicTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // For now we will map Classic/Neo-Retro to the color scheme directly.
    // If user prefers dark, we use the neon style. If classic, we can adjust here later.
    // We will force DarkColorScheme for the Neo-Retro feel by default.
    val colorScheme = if (darkTheme || !isClassicTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
