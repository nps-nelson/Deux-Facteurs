package com.nps.authenticator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NpsColors = darkColorScheme(
    primary = Color(0xFF4FC3F7),
    onPrimary = Color(0xFF00212E),
    primaryContainer = Color(0xFF12374A),
    onPrimaryContainer = Color(0xFFCDEEFF),
    secondaryContainer = Color(0xFF1A2A38),
    onSecondaryContainer = Color(0xFFD5E6F5),
    background = Color(0xFF0B0F14),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF111820),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1A2330),
    onSurfaceVariant = Color(0xFF9FB0C3),
    surfaceContainer = Color(0xFF111820),
    surfaceContainerHigh = Color(0xFF17202B),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0000),
    outline = Color(0xFF3A4757),
    outlineVariant = Color(0xFF26313E),
)

/** Thème toujours sombre (aucun fond blanc). */
@Composable
fun NpsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NpsColors, content = content)
}
