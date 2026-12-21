package com.siqqeha7.lezved.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JesterColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = InkOnGold,
    primaryContainer = SurfaceWarm,
    onPrimaryContainer = GoldLit,
    secondary = Ember,
    onSecondary = InkOnGold,
    secondaryContainer = SurfaceDark,
    onSecondaryContainer = TextPrimary,
    tertiary = Crimson,
    onTertiary = TextPrimary,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceWarm,
    onSurfaceVariant = TextSecondary,
    outline = Gold,
    outlineVariant = Inert,
    error = Crimson,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JesterColorScheme,
        typography = AppTypography,
        content = content
    )
}
