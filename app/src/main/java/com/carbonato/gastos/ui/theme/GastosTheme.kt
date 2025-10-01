package com.carbonato.gastos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFAA00FF),
    secondary = Color(0xFFFF9800),
    onSecondary = Color(0xFFFF9800),
    background = Color(0xFF00B8D4),
    onBackground = Color(0xFFF5F2EE),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E8CCE),
    error = Color(0xFF0C0908),
    onError =Color(0xFFC307F5),
)

// Cambiar el nombre para evitar conflicto
val AppTypography = Typography()

@Composable
fun GastosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
