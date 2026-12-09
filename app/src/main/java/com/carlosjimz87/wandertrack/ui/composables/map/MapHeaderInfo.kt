package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun MapHeaderInfo(
    selectedCountryName: String?,
    visitedCountriesCount: Int,
    visitedCitiesCount: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val atlasColors = LocalAtlasColors.current
    val countriesVisited = resources.getQuantityString(
        R.plurals.countries_visited,
        visitedCountriesCount,
        visitedCountriesCount
    )
    val selectedCountrySummary = if (visitedCitiesCount > 0) {
        context.getString(R.string.visited_cities, visitedCitiesCount)
    } else {
        context.getString(R.string.no_cities)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = atlasColors.surfaceRaised,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (selectedCountryName == null) {
                Text(
                    text = context.getString(R.string.your_trips),
                    style = MaterialTheme.typography.labelLarge,
                    color = atlasColors.textSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = if (selectedCountryName == null) countriesVisited else selectedCountrySummary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = atlasColors.textPrimary
            )
        }
    }
}

@Preview(name = "Atlas map overview", showBackground = true)
@Composable
private fun MapHeaderInfoPreview() {
    WanderTrackTheme {
        MapHeaderInfo(selectedCountryName = null, visitedCountriesCount = 13, visitedCitiesCount = 42)
    }
}

@Preview(name = "Atlas map overview · dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun MapHeaderInfoDarkPreview() {
    WanderTrackTheme {
        MapHeaderInfo(selectedCountryName = null, visitedCountriesCount = 13, visitedCitiesCount = 42)
    }
}
