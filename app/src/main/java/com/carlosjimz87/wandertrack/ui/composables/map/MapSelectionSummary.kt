package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/**
 * Header capsule shown in place of the search field while a country is selected: it keeps the
 * selected country's visited-cities summary the previous map header displayed.
 */
@Composable
fun MapSelectionSummary(visitedCitiesCount: Int, modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    val text = if (visitedCitiesCount > 0) {
        stringResource(R.string.visited_cities, visitedCitiesCount)
    } else {
        stringResource(R.string.no_cities)
    }
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag("map-selection-summary"),
        shape = CircleShape,
        color = atlasColors.surfaceRaised,
        shadowElevation = 4.dp,
    ) {
        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = text,
                style = MapTypography.search,
                fontWeight = FontWeight.Medium,
                color = atlasColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "MapSelectionSummary", showBackground = true, widthDp = 280)
@Preview(name = "MapSelectionSummary · dark", showBackground = true, widthDp = 280, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MapSelectionSummaryPreview() {
    WanderTrackTheme {
        Column(Modifier.padding(16.dp)) {
            MapSelectionSummary(visitedCitiesCount = 2, modifier = Modifier.fillMaxWidth())
            MapSelectionSummary(visitedCitiesCount = 0, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        }
    }
}
