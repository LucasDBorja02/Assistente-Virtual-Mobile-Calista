package com.radium.calista.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta dark futurista
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8A2BE2),      // Roxo futurista
    onPrimary = Color.White,
    background = Color(0xFF121212),   // Preto profundo
    surface = Color(0xFF1E1E1E),      // Cinza escuro
    onSurface = Color(0xFFEAEAEA),    // Texto claro
    secondary = Color(0xFF03DAC6)     // Verde/água para contraste
)

@Composable
fun CalistaTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = CalistaTypography, // já atualizado com Inter + JetBrains Mono
        shapes = CalistaShapes,
        content = content
    )
}
