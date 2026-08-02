package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkStudioColorScheme = darkColorScheme(
    primary = StudioPrimaryIndigo,
    onPrimary = Color.White,
    secondary = StudioSecondaryPink,
    onSecondary = Color.White,
    tertiary = StudioTertiaryCyan,
    background = StudioDarkBg,
    onBackground = StudioTextPrimary,
    surface = StudioCardBg,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = StudioTextMuted,
    outline = StudioBorder
)

@Composable
fun HarshitEditorTheme(
    darkTheme: Boolean = true, // Default to sleek dark photo studio theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkStudioColorScheme,
        typography = Typography,
        content = content
    )
}

// Keep backwards-compatibility alias for template
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    HarshitEditorTheme(darkTheme = true, content = content)
}
