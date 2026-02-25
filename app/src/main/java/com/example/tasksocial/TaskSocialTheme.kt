package com.example.tasksocial.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Modern Dark Color Palette
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),        // Blue - buttons, highlights
    onPrimary = Color(0xFFFFFFFF),      // White text on primary
    secondary = Color(0xFF22D3EE),      // Cyan - focus, hover states
    onSecondary = Color(0xFF000000),    // Black text on secondary
    background = Color(0xFF1F2937),     // Slate gray - base background
    onBackground = Color(0xFFF9FAFB),   // Light text on background
    surface = Color(0xFF111827),        // Darker surface for cards/inputs
    onSurface = Color(0xFFF9FAFB),      // Light text on surface
    error = Color(0xFFEF4444),          // Red for errors
    onError = Color(0xFFFFFFFF),        // White text on error
    surfaceVariant = Color(0xFF374151), // Slightly lighter surface variant
    onSurfaceVariant = Color(0xFF9CA3AF), // Secondary text color
    primaryContainer = Color(0xFF1E3A8A), // Darker blue for containers
    onPrimaryContainer = Color(0xFFE0E7FF), // Light text on primary container
    secondaryContainer = Color(0xFF0E7490), // Darker cyan for containers
    onSecondaryContainer = Color(0xFFCFFAFE), // Light text on secondary container
    outline = Color(0xFF4B5563) // Border color for inputs
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF22D3EE),
    onSecondary = Color(0xFF000000),
    background = Color(0xFFF9FAFB),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    error = Color(0xFFEF4444),
    onError = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF6B7280),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF0E7490),
    outline = Color(0xFFD1D5DB)
)

@Composable
fun TaskSocialTheme(
    darkTheme: Boolean = com.example.tasksocial.core.theme.ThemeManager.isDarkMode,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = com.example.tasksocial.ui.theme.Typography,
        content = content
    )
}