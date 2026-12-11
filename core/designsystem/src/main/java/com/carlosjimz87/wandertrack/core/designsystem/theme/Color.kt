package com.carlosjimz87.wandertrack.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/** Atlas source palette. Components should prefer [AtlasColors] semantic roles. */
object AtlasPalette {
    val Paper50 = Color(0xFFFFFDF9)
    val Paper100 = Color(0xFFF5F2EC)
    val Paper200 = Color(0xFFECE8DF)
    val Paper300 = Color(0xFFE4E0D6)
    val Paper400 = Color(0xFFD6CFBF)

    val Ink900 = Color(0xFF161B2B)
    val Ink800 = Color(0xFF1B2131)
    val Ink700 = Color(0xFF4B5163)
    val Ink600 = Color(0xFF63687A)
    val Ink400 = Color(0xFF9A9EAA)

    val Ember200 = Color(0xFFF3A98F)
    val Ember500 = Color(0xFFDD5B34)
    val Ember600 = Color(0xFFC64B28)
    val EmberDark = Color(0xFFEE6A42)

    val SeaLight = Color(0xFFD3DEE0)
    val SeaLand = Color(0xFFEAE5DA)
    val SeaDark = Color(0xFF0D1220)
    val SeaLandDark = Color(0xFF232A3A)

    val Error = Color(0xFFB3261E)
    val ErrorDark = Color(0xFFF2B8B5)
    val Success = Color(0xFF2F7D4F)
    val SuccessDark = Color(0xFF8ABE98)
    val Warning = Color(0xFF9A6700)
    val WarningDark = Color(0xFFE2B85A)
    val WarningContainer = Color(0xFFF3E3C4)
    val WarningContainerDark = Color(0xFF3A2E14)
}

// Transitional aliases for callers not yet migrated to semantic roles.
@Deprecated("Use AtlasPalette.Ember600 or an AtlasColors semantic role.")
val AccentPink = AtlasPalette.Ember600

@Deprecated("Use AtlasPalette.Ember500 or an AtlasColors semantic role.")
val AccentPinkDark = AtlasPalette.Ember500

@Deprecated("Use AtlasPalette.SeaLight or an AtlasColors semantic role.")
val SecondaryBlue = AtlasPalette.SeaLight

@Deprecated("Use AtlasPalette.SeaLandDark or an AtlasColors semantic role.")
val SecondaryBlueDark = AtlasPalette.SeaLandDark

@Deprecated("Use AtlasPalette.Paper100 or an AtlasColors semantic role.")
val TertiaryNeutral = AtlasPalette.Paper100

@Deprecated("Use AtlasPalette.Ember200 or an AtlasColors semantic role.")
val TertiaryPink = AtlasPalette.Ember200

@Deprecated("Use AtlasPalette.Paper50 or an AtlasColors semantic role.")
val White = AtlasPalette.Paper50

@Deprecated("Use AtlasPalette.Ink900 or an AtlasColors semantic role.")
val Black = AtlasPalette.Ink900
