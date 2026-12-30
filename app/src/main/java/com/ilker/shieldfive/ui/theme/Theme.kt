package com.ilker.shieldfive.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF58E7D7),
    secondary = Color(0xFF8F7AF6),
    background = Color(0xFF0B1020),
    surface = Color(0xFF151B2E)
)

@Composable
fun ShieldFiveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
