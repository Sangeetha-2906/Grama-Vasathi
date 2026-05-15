package com.example.grama_vasathi.ui.theme


import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings

// Custom eco-friendly colors
private val LightGreen = Color(0xFF4CAF50)
private val EarthBrown = Color(0xFF795548)
private val SoftCream = Color(0xFFFFFDE7)

private val GramaVasathiColorScheme = lightColorScheme(
    primary = LightGreen,
    secondary = EarthBrown,
    background = SoftCream,
    surface = SoftCream,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun GramaVasathiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GramaVasathiColorScheme,
        typography = Typography(),
        content = content
    )
}
