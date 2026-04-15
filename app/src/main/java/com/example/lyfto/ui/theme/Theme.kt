// File: app/src/main/java/com/example/lyfto/ui/theme/Theme.kt

package com.example.lyfto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary          = Color(0xFF9B59B6),
    secondary        = Color(0xFF7D3C98),
    tertiary         = Color(0xFFAB8ED1),
    background       = Color(0xFF0F0F1A),
    surface          = Color(0xFF1A1A2E),
    onPrimary        = Color.White,
    onSecondary      = Color.White,
    onBackground     = Color.White,
    onSurface        = Color.White,
    onSurfaceVariant = Color(0xFFAAAAAA),
    outline          = Color(0xFF2E2E4E)
)

private val LightColorScheme = lightColorScheme(
    primary          = Color(0xFF7B2FBE),
    secondary        = Color(0xFF9B59B6),
    tertiary         = Color(0xFFAB8ED1),
    background       = Color(0xFFF5F5FA),
    surface          = Color(0xFFFFFFFF),
    onPrimary        = Color.White,
    onSecondary      = Color.White,
    onBackground     = Color(0xFF1C1B1F),
    onSurface        = Color(0xFF1C1B1F),
    onSurfaceVariant = Color(0xFF666666),
    outline          = Color(0xFFDDDDDD)
)

@Composable
fun LyftoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}