package com.carlosjimz87.wandertrack.ui.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.map.cityLabelColors
import com.carlosjimz87.wandertrack.ui.composables.map.cityMarkerBitmap
import com.carlosjimz87.wandertrack.ui.screens.map.MapScreenContent
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasStatsUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState

/** Pure UI fixtures, also available through launch arguments in the existing screenshots variant. */
@Composable
internal fun MapStateFixtureScreen(fixture: String) {
    val country = CountryDetailPreviewData.unitedKingdom
    val base = PreviewData.map.copy(selectedCountry = country)
    val state = when (fixture) {
        "loading" -> PreviewData.map.copy(isLoading = true)
        "error" -> base.copy(loadErrorMessage = "fixture-load-error")
        "empty" -> PreviewData.map.copy(visitedCountryCodes = emptySet(), atlasSummary = AtlasSummaryUiModel(), atlasStats = AtlasStatsUiModel())
        "unvisited" -> base.copy(selectedCountry = country.copy(visited = false), visitedCountryCodes = base.visitedCountryCodes - "GB")
        else -> base
    }
    MapScreenContent(
        state, onProfileClick = {}, onRetryLoad = {}, onMapClick = {}, onUserMove = {},
        isSameCountrySelected = { false }, onToggleCityVisited = { _, _ -> }, onToggleCountryVisited = {},
    )
}

@Composable
private fun MapStatePreviewHost(fixture: String, dark: Boolean = false) {
    WanderTrackTheme(darkTheme = dark) {
        Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 24.dp)) { MapStateFixtureScreen(fixture) }
    }
}

@Preview(name = "Atlas loading", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasLoadingPreview() = MapStatePreviewHost("loading")

@Preview(name = "Atlas load error with country", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasErrorPreview() = MapStatePreviewHost("error")

@Preview(name = "Atlas empty", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasEmptyPreview() = MapStatePreviewHost("empty")

@Preview(name = "Atlas selected visited", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasVisitedPreview() = MapStatePreviewHost("visited")

@Preview(name = "Atlas selected unvisited", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasUnvisitedPreview() = MapStatePreviewHost("unvisited")

@Preview(name = "Atlas loading dark", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasLoadingDarkPreview() = MapStatePreviewHost("loading", true)

@Preview(name = "Atlas error dark", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasErrorDarkPreview() = MapStatePreviewHost("error", true)

@Preview(name = "Atlas empty dark", widthDp = 360, heightDp = 800)
@Composable
private fun AtlasEmptyDarkPreview() = MapStatePreviewHost("empty", true)

@Preview(name = "Atlas small large font", widthDp = 320, heightDp = 480, fontScale = 1.5f)
@Composable
private fun AtlasSmallPreview() = MapStatePreviewHost("error")

@Preview(name = "City labels short and long", widthDp = 320, heightDp = 160)
@Composable
internal fun CityLabelsPreview() {
    WanderTrackTheme {
        val colors = LocalAtlasColors.current
        val density = LocalDensity.current
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            listOf("Rome", "San Francisco").forEach { name ->
                // No fillMaxWidth: each bitmap and its background wrap its own measured text.
                Image(cityMarkerBitmap(name, density.density, density.fontScale, colors.cityLabelColors()).asImageBitmap(), name)
            }
        }
    }
}
