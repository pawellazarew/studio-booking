package io.github.pawellazarew.okno

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F41BA),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E4FA),
    onPrimaryContainer = Color(0xFF26243B),
    background = Color(0xFFF3F4FF),
    onBackground = Color(0xFF26243B),
    surface = Color.White,
    onSurface = Color(0xFF26243B),
    onSurfaceVariant = Color(0xFF595670),
    outline = Color(0xFF777190),
    outlineVariant = Color(0xFFD5D0EA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBFB1FF),
    onPrimary = Color(0xFF221952),
    primaryContainer = Color(0xFF373052),
    onPrimaryContainer = Color(0xFFF2EFFC),
    background = Color(0xFF191829),
    onBackground = Color(0xFFF2EFFC),
    surface = Color(0xFF252337),
    onSurface = Color(0xFFF2EFFC),
    onSurfaceVariant = Color(0xFFC4BDDB),
    outline = Color(0xFFA398BA),
    outlineVariant = Color(0xFF524968)
)

@Composable
fun OknoTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
