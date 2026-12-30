package com.ilker.shieldfive.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DEB55),
    secondary = Color(0xFF49C99A),
    background = Color(0xFF09120F),
    surface = Color(0xFF14201B)
)

@Composable
fun ShieldFiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
