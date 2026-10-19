package com.nutriexpert.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresClaro = lightColorScheme(
    primary = VerdeAgricola,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeOscuro,
    secondary = VerdeOscuro,
    background = FondoClaro,
    surface = Blanco
)
private val ColoresOscuro = darkColorScheme(
    primary = Color(0xFF9DD7AB),
    primaryContainer = VerdeOscuro,
    secondary = Color(0xFF9DD7AB)
)

@Composable
fun NutriExpertTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) ColoresOscuro else ColoresClaro,
        content = content
    )
}
