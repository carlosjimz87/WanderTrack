package com.carlosjimz87.wandertrack.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.map.MapScreenContent
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityFilter
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel

/** Illustrative fixtures only: neither account data nor the production city catalog is changed. */
internal object CountryDetailPreviewData {
    val unitedKingdom = CountrySheetUiModel(
        "GB", "United Kingdom", true,
        listOf(
            CityRowUiModel("London", true, 51.5074, -0.1278),
            CityRowUiModel("Portsmouth", true, 50.8198, -1.0880),
            CityRowUiModel("Birmingham", false, 52.4862, -1.8904),
            CityRowUiModel("Bristol", false, 51.4545, -2.5879),
            CityRowUiModel("Glasgow", false, 55.8642, -4.2518),
            CityRowUiModel("Manchester", false, 53.4808, -2.2426),
            CityRowUiModel("Liverpool", false, 53.4084, -2.9916),
            CityRowUiModel("Edinburgh", false, 55.9533, -3.1883),
            CityRowUiModel("Leeds", false, 53.8008, -1.5491),
            CityRowUiModel("Cardiff", false, 51.4816, -3.1791),
        ),
    )
    val algeria = CountrySheetUiModel(
        "DZ", "Algeria", false,
        listOf("Algiers", "Oran", "Constantine", "Annaba", "Tlemcen", "Ghardaia").map { CityRowUiModel(it, false) },
    )
}

@Composable
private fun CountryDetailPreviewHost(
    country: CountrySheetUiModel,
    expanded: Boolean,
    dark: Boolean = false,
    filter: CityFilter = CityFilter.All,
) {
    WanderTrackTheme(darkTheme = dark) {
        // Layoutlib supplies no system insets. Reserve the same 24 dp at each edge in all renders.
        Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 24.dp)) {
            MapScreenContent(
                uiState = PreviewData.map.copy(selectedCountry = country),
                onProfileClick = {}, onRetryLoad = {}, onMapClick = {}, onUserMove = {},
                isSameCountrySelected = { false }, onToggleCityVisited = { _, _ -> },
                onToggleCountryVisited = {}, initiallyExpandedCities = expanded, initialCityFilter = filter,
            )
        }
    }
}

@Preview(name = "Country · collapsed · not visited", widthDp = 360, heightDp = 800)
@Composable
private fun CountryCollapsedPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.algeria, false)

@Preview(name = "Country · expanded · all · light", widthDp = 360, heightDp = 800)
@Composable
private fun CountryExpandedLightPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, true)

@Preview(name = "Country · expanded · all · dark", widthDp = 360, heightDp = 800)
@Composable
private fun CountryExpandedDarkPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, true, dark = true)

@Preview(name = "Country · expanded · visited", widthDp = 360, heightDp = 800)
@Composable
private fun CountryVisitedFilterPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, true, filter = CityFilter.Visited)

@Preview(name = "Country · expanded · not yet", widthDp = 360, heightDp = 800)
@Composable
private fun CountryNotYetFilterPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, true, filter = CityFilter.NotYet)

@Preview(name = "Country · collapsed · visited · dark", widthDp = 360, heightDp = 800)
@Composable
private fun CountryCollapsedVisitedPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, false, dark = true)

@Preview(name = "Country · small viewport · large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun CountryLargeTextPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.unitedKingdom, true)

@Preview(name = "Country · empty", widthDp = 360, heightDp = 800)
@Composable
private fun CountryEmptyPreview() = CountryDetailPreviewHost(CountryDetailPreviewData.algeria.copy(cities = emptyList()), true)
