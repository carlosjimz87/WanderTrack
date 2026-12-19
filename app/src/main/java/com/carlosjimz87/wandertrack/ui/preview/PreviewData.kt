package com.carlosjimz87.wandertrack.ui.preview

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState
import com.google.android.gms.maps.model.LatLng

/** Local, immutable examples used only by Preview hosts. No repositories or remote images. */
internal object PreviewData {
    val cities = listOf(
        CityRowUiModel("Paris", true),
        CityRowUiModel("Lyon", false),
        CityRowUiModel("Nice", true),
        CityRowUiModel("Bordeaux", false),
    )
    val country = CountrySheetUiModel("FR", "France", true, cities)

    // Deliberately coarse outlines: exercise visited, selected and unvisited map styling
    // without depending on Maps tiles or the screenshots-only offline_land resource.
    val borders: Map<String, CountryGeometry> = mapOf(
        "FR" to polygon(51.0 to 2.0, 49.0 to 8.0, 43.0 to 7.0, 42.0 to 3.0, 46.0 to -5.0),
        "ES" to polygon(43.0 to -9.0, 43.0 to 3.0, 37.0 to -1.0, 36.0 to -6.0),
        "DE" to polygon(55.0 to 8.0, 54.0 to 14.0, 48.0 to 13.0, 48.0 to 7.0),
    )
    val map: MapScreenUiState = MapScreenUiState(
        isLoading = false,
        visitedCountryCodes = setOf("FR", "ES"),
        countryBorders = borders,
    )
    val profile = ProfileScreenUiState(
        username = "Demo Traveler",
        countriesVisited = 13,
        citiesVisited = 20,
        continentsVisited = 4,
        worldPercent = 7,
        achievements = listOf(
            AchievementUiModel("🚩", "First country visited"),
            AchievementUiModel("🔟", "10 countries reached"),
        ),
    )

    private fun polygon(vararg points: Pair<Double, Double>): CountryGeometry = CountryGeometry(
        polygons = listOf(points.map { (latitude, longitude) -> LatLng(latitude, longitude) })
    )
}
