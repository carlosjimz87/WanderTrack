package com.carlosjimz87.wandertrack.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Semantic roles shared by Atlas UI surfaces and map rendering. */
@Immutable
data class AtlasColors(
    val canvas: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val actionPrimary: Color,
    val onActionPrimary: Color,
    val travelVisited: Color,
    val mapVisited: Color,
    val mapWish: Color,
    val mapLand: Color,
    val mapSea: Color,
    val statusError: Color,
    val onStatusError: Color,
    val statusSuccess: Color,
    val statusWarning: Color,
    val statusWarningContainer: Color,
    val focusRing: Color,
)

val LightAtlasColors = AtlasColors(
    canvas = AtlasPalette.Paper100,
    surfaceRaised = AtlasPalette.Paper50,
    surfaceSunken = AtlasPalette.Paper200,
    textPrimary = AtlasPalette.Ink900,
    textSecondary = AtlasPalette.Ink700,
    textTertiary = AtlasPalette.Ink600,
    actionPrimary = AtlasPalette.Ink900,
    onActionPrimary = AtlasPalette.Paper100,
    travelVisited = AtlasPalette.Ember600,
    mapVisited = AtlasPalette.Ember500,
    mapWish = AtlasPalette.Ink900,
    mapLand = AtlasPalette.SeaLand,
    mapSea = AtlasPalette.SeaLight,
    statusError = AtlasPalette.Error,
    onStatusError = Color.White,
    statusSuccess = AtlasPalette.Success,
    statusWarning = AtlasPalette.Warning,
    statusWarningContainer = AtlasPalette.WarningContainer,
    focusRing = AtlasPalette.Ink900,
)

val DarkAtlasColors = AtlasColors(
    canvas = AtlasPalette.SeaDark,
    surfaceRaised = AtlasPalette.Ink800,
    surfaceSunken = Color(0xFF242B3D),
    textPrimary = Color(0xFFF4F1EA),
    textSecondary = Color(0xFFA9AFBE),
    textTertiary = Color(0xFF8C93A3),
    actionPrimary = Color(0xFFF4F1EA),
    onActionPrimary = AtlasPalette.SeaDark,
    travelVisited = AtlasPalette.EmberDark,
    mapVisited = AtlasPalette.EmberDark,
    mapWish = Color(0xFFC7CDDA),
    mapLand = AtlasPalette.SeaLandDark,
    mapSea = AtlasPalette.SeaDark,
    statusError = AtlasPalette.ErrorDark,
    onStatusError = AtlasPalette.SeaDark,
    statusSuccess = AtlasPalette.SuccessDark,
    statusWarning = AtlasPalette.WarningDark,
    statusWarningContainer = AtlasPalette.WarningContainerDark,
    focusRing = Color(0xFFF4F1EA),
)

val LocalAtlasColors = staticCompositionLocalOf { LightAtlasColors }
