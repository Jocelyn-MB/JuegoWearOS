package com.example.mole.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val DarkColorPalette = Colors(
    primary = PrimaryD,
    primaryVariant = PrimaryDV,
    secondary = SecundaryD,
    secondaryVariant = SecundaryDV,
    error = errorD,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onError = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    background = Color.Black,
    surface = Color.Black
)

private val LightColorPalette = Colors(
    primary = PrimaryL,
    primaryVariant = PrimaryV,
    secondary = SecundaryL,
    secondaryVariant = SecundaryV,
    error = errorD,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onError = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    background = Color.White,
    surface = Color.White
)

@Composable
fun MoleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }
    MaterialTheme(
        colors = colors,
        typography = Typography,
        content = content
    )
}