package com.scaler.hackos.bolo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = DeepBluePrimary,
    onPrimary = SurfaceWhite,
    secondary = SaffronSecondary,
    onSecondary = TextDark,
    tertiary = SubtleGreenAccent,
    background = BackgroundLight,
    surface = SurfaceWhite,
    onBackground = TextDark,
    onSurface = TextDark
)

private val DarkColorScheme = darkColorScheme(
    primary = DeepBluePrimary,
    onPrimary = SurfaceWhite,
    secondary = SaffronSecondary,
    onSecondary = SurfaceWhite,
    tertiary = SubtleGreenAccent,
    background = DeepBlueDark,
    surface = DeepBluePrimary,
    onBackground = SurfaceWhite,
    onSurface = SurfaceWhite
)

@Composable
fun BoloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
