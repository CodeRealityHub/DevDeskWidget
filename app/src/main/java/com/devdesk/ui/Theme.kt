package com.devdesk.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Purple = Color(0xFF9872ED)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFC5ADFF),
    secondary = Purple,
    background = Color(0xFF100D19),
    surface = Color(0xFF1C1728),
    surfaceVariant = Color(0xFF29213A),
    onPrimary = Color(0xFF241442),
    onBackground = Color(0xFFF7F3FF),
    onSurface = Color(0xFFF7F3FF),
    onSurfaceVariant = Color(0xFFBDB2CF)
)
private val LightColors = lightColorScheme(
    primary = Purple,
    secondary = Color(0xFF7650C7),
    background = Color(0xFFF6F3FC),
    surface = Color.White,
    surfaceVariant = Color(0xFFEDE6FA),
    onPrimary = Color.White,
    onBackground = Color(0xFF211A30),
    onSurface = Color(0xFF211A30),
    onSurfaceVariant = Color(0xFF6F657E)
)

@Composable
fun DevDeskTheme(darkMode: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkMode) DarkColors else LightColors,
        content = content
    )
}
