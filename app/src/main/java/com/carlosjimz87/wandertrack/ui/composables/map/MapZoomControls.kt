package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/** Floating zoom pill shared by the Google map and the offline atlas. */
@Composable
fun MapZoomControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val atlasColors = LocalAtlasColors.current
    Surface(
        modifier = modifier.width(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = atlasColors.surfaceRaised,
        shadowElevation = 4.dp,
    ) {
        Column {
            IconButton(
                onClick = onZoomIn,
                modifier = Modifier.size(48.dp).testTag("map-zoom-in"),
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.map_zoom_in), tint = atlasColors.textPrimary)
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp),
                thickness = 1.dp,
                color = atlasColors.textPrimary.copy(alpha = 0.12f),
            )
            IconButton(
                onClick = onZoomOut,
                modifier = Modifier.size(48.dp).testTag("map-zoom-out"),
            ) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.map_zoom_out), tint = atlasColors.textPrimary)
            }
        }
    }
}

/**
 * Keeps the zoom pill 16 dp above whatever covers the bottom of the map. A zero inset means
 * nothing covers it, so the navigation bar is the obstacle; otherwise the sheet already
 * accounts for that bar.
 */
internal fun Modifier.zoomControlsInset(bottomInset: Dp): Modifier =
    if (bottomInset > 0.dp) padding(bottom = bottomInset + 16.dp)
    else navigationBarsPadding().padding(bottom = 16.dp)

@Preview(name = "MapZoomControls", showBackground = true)
@Preview(name = "MapZoomControls · dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MapZoomControlsPreview() {
    WanderTrackTheme {
        Box(Modifier.padding(16.dp).height(120.dp)) {
            MapZoomControls(onZoomIn = {}, onZoomOut = {})
        }
    }
}
