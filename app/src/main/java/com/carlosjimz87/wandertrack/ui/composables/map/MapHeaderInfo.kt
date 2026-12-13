package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
        modifier = modifier.widthIn(max = 260.dp),
        shape = RoundedCornerShape(18.dp),
        color = atlasColors.surfaceRaised,
        shadowElevation = 4.dp
    ) {
        Text(
            text = if (selectedCountryName == null) countriesVisited else selectedCountrySummary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = atlasColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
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
