package com.patitascocha.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PatitasColorScheme = lightColorScheme(
    primary = Terracota,
    onPrimary = Color.White,
    secondary = VerdeSuave,
    onSecondary = Color.White,
    background = Arena,
    onBackground = TextoOscuro,
    surface = Color.White,
    onSurface = TextoOscuro,
)

@Composable
fun PatitasCochaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PatitasColorScheme,
        content = content,
    )
}
