package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CyberCyanPrimary,
    onPrimary = CyberBgDark,
    primaryContainer = CyberSurfaceVariant,
    onPrimaryContainer = CyberCyanPrimary,
    secondary = CyberPurpleAccent,
    onSecondary = TextPrimaryDark,
    tertiary = CyberGreenActive,
    background = CyberBgDark,
    onBackground = TextPrimaryDark,
    surface = CyberSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    error = CyberRedDanger,
    onError = TextPrimaryDark,
    outline = CyberBorder
)

@Composable
fun SysPermTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

