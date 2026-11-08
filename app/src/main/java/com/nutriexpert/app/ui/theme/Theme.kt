
package com.nutriexpert.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColoresClaro = lightColorScheme(
    // Colores corporativos
    primary = Color(0xFF236A48),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EBDD),
    onPrimaryContainer = Color(0xFF164630),

    secondary = Color(0xFF08546A),
    onSecondary = Color.White,

    // Fondo general
    background = Color(0xFFF8FAF7),
    onBackground = Color(0xFF182D28),

    // Tarjetas y formularios
    surface = Color.White,
    onSurface = Color(0xFF182D28),
    surfaceVariant = Color(0xFFE7EFEA),
    onSurfaceVariant = Color(0xFF40584D),

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF0F5F1),

    // Bordes y errores
    outline = Color(0xFF71867A),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val ColoresOscuro = darkColorScheme(
    primary = Color(0xFF9DDBB6),
    onPrimary = Color(0xFF103C28),

    secondary = Color(0xFF9DDAED),
    onSecondary = Color(0xFF103D49),

    background = Color(0xFF101C18),
    onBackground = Color(0xFFE7F4E9),

    surface = Color(0xFF182922),
    onSurface = Color(0xFFE7F4E9),

    surfaceVariant = Color(0xFF31483D),
    onSurfaceVariant = Color(0xFFD1E2D5),

    surfaceContainerLow = Color(0xFF20352B),
    surfaceContainer = Color(0xFF20352B),

    outline = Color(0xFFA4BEAF)
)

@Composable
fun NutriExpertTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme())
            ColoresOscuro
        else
            ColoresClaro,
        content = content
    )
}
