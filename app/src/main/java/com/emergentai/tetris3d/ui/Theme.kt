package com.emergentai.tetris3d.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF80D8FF),
    secondary = Color(0xFFB388FF),
    background = Color(0xFF070B15),
    surface = Color(0xFF111A2E),
)

@Composable
fun EmergentTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}
