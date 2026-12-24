package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R

// Atlas type families already bundled for the auth screens (res/font); the map overlay reuses them.
private val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular, FontWeight.Normal))

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val PlexMono = FontFamily(Font(R.font.ibm_plex_mono_regular, FontWeight.Normal))

/** Text styles of the map overview overlays: search field and atlas summary. */
internal object MapTypography {
    val countryTitle = TextStyle(fontFamily = InstrumentSerif, fontSize = 34.sp, lineHeight = 38.sp)
    val countryAction = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
    val city = TextStyle(fontFamily = Inter, fontSize = 16.sp, lineHeight = 22.sp)
    val cityFilter = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
    val search = TextStyle(fontFamily = Inter, fontSize = 16.sp, lineHeight = 20.sp)
    val kicker = TextStyle(fontFamily = PlexMono, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 1.4.sp)
    val total = TextStyle(fontFamily = InstrumentSerif, fontSize = 60.sp, lineHeight = 60.sp)
    val totalLabel = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp)
    val summary = TextStyle(fontFamily = Inter, fontSize = 14.sp, lineHeight = 18.sp)
    val footnote = TextStyle(fontFamily = PlexMono, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.2.sp)
    /** Small mono label over an expanded atlas stat ("Most cities · 3"). */
    val statLabel = TextStyle(fontFamily = PlexMono, fontSize = 12.sp, lineHeight = 16.sp)
    /** Per-continent country count, right-aligned next to its bar. */
    val continentCount = TextStyle(fontFamily = PlexMono, fontSize = 12.sp, lineHeight = 18.sp)
}
