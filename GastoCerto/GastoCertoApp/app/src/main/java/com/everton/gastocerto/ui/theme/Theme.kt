package com.everton.gastocerto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = Purple90,
    onPrimaryContainer = Purple10,
    secondary = Lilac40,
    secondaryContainer = Lilac80,
    background = Background,
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Purple80,
    onPrimary = Purple10,
    primaryContainer = Purple40,
    onPrimaryContainer = Purple90,
    secondary = Lilac80
)

@Composable
fun GastoCertoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
