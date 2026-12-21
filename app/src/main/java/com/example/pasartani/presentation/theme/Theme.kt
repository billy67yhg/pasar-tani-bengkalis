package com.example.pasartani.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AgriGreenPrimary,
    onPrimary = PureWhite,
    primaryContainer = AgriGreenContainer,
    onPrimaryContainer = AgriGreenOnContainer,
    secondary = AgriGreenDark,
    onSecondary = PureWhite,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = AgriGreenContainer,
    onSurfaceVariant = AgriGreenDark,
    outline = CardBorder
)

@Composable
fun PasarTaniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
