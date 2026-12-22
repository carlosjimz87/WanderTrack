package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R

/** Same bundled Atlas families as MapTypography; profile-specific sizes do not change the map. */
internal object ProfileTypography {
    private val serif = FontFamily(Font(R.font.instrument_serif_regular))
    private val inter = FontFamily(Font(R.font.inter_regular), Font(R.font.inter_semibold, FontWeight.SemiBold))
    private val mono = FontFamily(Font(R.font.ibm_plex_mono_regular))
    // Keep explicit leading for profile labels without changing the app-wide typography.
    private val base = TextStyle(
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )
    val name = base.copy(fontFamily = serif, fontSize = 36.sp, lineHeight = 44.sp)
    val section = base.copy(fontFamily = serif, fontSize = 32.sp, lineHeight = 40.sp)
    val countryTotal = base.copy(fontFamily = serif, fontSize = 76.sp, lineHeight = 80.sp)
    val countryLabel = base.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp)
    val statTotal = base.copy(fontFamily = serif, fontSize = 48.sp, lineHeight = 52.sp)
    val statLabel = base.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp)
    val edit = base.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
    val stampLabel = base.copy(fontFamily = inter, fontSize = 11.sp, lineHeight = 15.sp)
    val metadata = base.copy(fontFamily = mono, fontSize = 11.sp, lineHeight = 14.sp)
    val earnedCount = metadata.copy(fontSize = 10.sp, letterSpacing = 1.sp)
}


/** Numeric glyphs fit inside the designed line box; trim the serif's spare ascender/descender space.
 * The box is measured in sp, so it grows with accessibility scaling. No clipping is applied.
 * Free-form text (names and labels) always keeps its natural, unbounded line count.
 */
@Composable
internal fun ProfileNumber(value: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(value, style = style, color = LocalAtlasColors.current.textPrimary,
        modifier = modifier.height(with(LocalDensity.current) { style.lineHeight.toDp() })
            .wrapContentHeight(unbounded = true))
}
