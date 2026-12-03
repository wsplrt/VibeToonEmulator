package com.vibetoon.desktop

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8), secondary = Color(0xFF9AA0A6), background = Color(0xFF202124), surface = Color(0xFF2D2E30),
    onBackground = Color(0xFFE8EAED), onSurface = Color(0xFFE8EAED)
)
private val LightColors = lightColorScheme(
    primary = Color(0xFF1A73E8), secondary = Color(0xFF5F6368), background = Color(0xFFF8F9FA), surface = Color.White,
    onBackground = Color(0xFF202124), onSurface = Color(0xFF202124)
)

@Composable
fun DesktopTheme(isDark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors, content = content)
}
