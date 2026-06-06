package com.example.worktimetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Цвета в стиле MIUI тёмного календаря
val DarkBackground   = Color(0xFF000000)
val DarkSurface      = Color(0xFF1C1C1E)
val DarkSurfaceCard  = Color(0xFF2C2C2E)
val AccentBlue       = Color(0xFF2979FF)
val WeekendBlue      = Color(0xFF2979FF)
val TextPrimary      = Color(0xFFFFFFFF)
val TextSecondary    = Color(0xFF8E8E93)
val TextDisabled     = Color(0xFF3A3A3C)
val GreenHours       = Color(0xFF30D158)
val AmountColor      = Color(0xFF64D2FF)

private val DarkColors = darkColorScheme(
    primary            = AccentBlue,
    onPrimary          = Color.White,
    primaryContainer   = Color(0xFF1A2A4A),
    secondary          = GreenHours,
    secondaryContainer = Color(0xFF1A2E1A),
    background         = DarkBackground,
    surface            = DarkSurface,
    surfaceVariant     = DarkSurfaceCard,
    onBackground       = TextPrimary,
    onSurface          = TextPrimary,
    onSurfaceVariant   = TextSecondary,
    error              = Color(0xFFFF453A),
)

@Composable
fun WorkTimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
