package com.workshop.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkSlateBackground = Color(0xFF0B0F19)
val CardBackground = Color(0xFF161E31)
val AccentIndigo = Color(0xFF6366F1)
val AccentViolet = Color(0xFF8B5CF6)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

// Status Colors
val StatusQueued = Color(0xFF64748B)
val StatusInProgress = Color(0xFFD97706)
val StatusReady = Color(0xFF059669)
val StatusDelivered = Color(0xFF2563EB)

// Priority Colors
val PriorityLow = Color(0xFF475569)
val PriorityMedium = Color(0xFFD97706)
val PriorityHigh = Color(0xFFDC2626)

private val DarkColorScheme = darkColorScheme(
    primary = AccentIndigo,
    secondary = AccentViolet,
    background = DarkSlateBackground,
    surface = CardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun WorkshopTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
