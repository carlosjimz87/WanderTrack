package com.carlosjimz87.wandertrack.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val AtlasLightColorScheme = lightColorScheme(
    primary = LightAtlasColors.actionPrimary,
    onPrimary = LightAtlasColors.onActionPrimary,
    primaryContainer = AtlasPalette.Paper200,
    onPrimaryContainer = AtlasPalette.Ink900,
    secondary = AtlasPalette.Ink700,
    onSecondary = AtlasPalette.Paper50,
    secondaryContainer = AtlasPalette.SeaLight,
    onSecondaryContainer = AtlasPalette.Ink900,
    tertiary = AtlasPalette.Ember600,
    onTertiary = Color.White,
    tertiaryContainer = AtlasPalette.Ember200,
    onTertiaryContainer = AtlasPalette.Ink900,
    error = LightAtlasColors.statusError,
    onError = LightAtlasColors.onStatusError,
    background = LightAtlasColors.canvas,
    onBackground = LightAtlasColors.textPrimary,
    surface = LightAtlasColors.surfaceRaised,
    onSurface = LightAtlasColors.textPrimary,
    surfaceVariant = LightAtlasColors.surfaceSunken,
    onSurfaceVariant = LightAtlasColors.textSecondary,
    outline = AtlasPalette.Ink400,
)

val AtlasDarkColorScheme = darkColorScheme(
    primary = DarkAtlasColors.actionPrimary,
    onPrimary = DarkAtlasColors.onActionPrimary,
    primaryContainer = AtlasPalette.Ink800,
    onPrimaryContainer = DarkAtlasColors.textPrimary,
    secondary = DarkAtlasColors.textSecondary,
    onSecondary = AtlasPalette.SeaDark,
    secondaryContainer = AtlasPalette.SeaLandDark,
    onSecondaryContainer = DarkAtlasColors.textPrimary,
    tertiary = AtlasPalette.EmberDark,
    onTertiary = AtlasPalette.SeaDark,
    tertiaryContainer = AtlasPalette.WarningContainerDark,
    onTertiaryContainer = DarkAtlasColors.textPrimary,
    error = DarkAtlasColors.statusError,
    onError = DarkAtlasColors.onStatusError,
    background = DarkAtlasColors.canvas,
    onBackground = DarkAtlasColors.textPrimary,
    surface = DarkAtlasColors.surfaceRaised,
    onSurface = DarkAtlasColors.textPrimary,
    surfaceVariant = DarkAtlasColors.surfaceSunken,
    onSurfaceVariant = DarkAtlasColors.textSecondary,
    outline = DarkAtlasColors.textTertiary,
)

/** Atlas uses its own semantic palette and follows the device theme by default. */
@Composable
fun WanderTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val atlasColors = if (darkTheme) DarkAtlasColors else LightAtlasColors
    val colorScheme = if (darkTheme) AtlasDarkColorScheme else AtlasLightColorScheme

    CompositionLocalProvider(LocalAtlasColors provides atlasColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
