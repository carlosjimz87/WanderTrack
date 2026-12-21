package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/**
 * Search capsule of the map header. The app has no country search yet, so this is a
 * non-interactive placeholder announced as disabled; wiring a query needs a ViewModel change.
 */
@Composable
fun MapSearchField(modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag("map-search")
            .semantics(mergeDescendants = true) { disabled() },
        shape = CircleShape,
        color = atlasColors.surfaceRaised,
        shadowElevation = 4.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 20.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = atlasColors.textPrimary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.map_search_countries),
                style = MapTypography.search,
                color = atlasColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "MapSearchField", showBackground = true, widthDp = 280)
@Preview(name = "MapSearchField · dark", showBackground = true, widthDp = 280, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MapSearchFieldPreview() {
    WanderTrackTheme {
        MapSearchField(Modifier.padding(16.dp))
    }
}
