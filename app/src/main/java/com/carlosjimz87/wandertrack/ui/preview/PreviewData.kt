package com.carlosjimz87.wandertrack.ui.preview

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasContinentUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasStatsUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasTopCountryUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState
import com.google.android.gms.maps.model.LatLng

/** Local, immutable examples used only by Preview hosts. No repositories or remote images. */
internal object PreviewData {
    val cities = listOf(
        CityRowUiModel("Paris", true, 48.8566, 2.3522),
        CityRowUiModel("Lyon", false, 45.7640, 4.8357),
        CityRowUiModel("Nice", true, 43.7102, 7.2620),
        CityRowUiModel("Bordeaux", false, 44.8378, -0.5792),
    )
    val country = CountrySheetUiModel("FR", "France", true, cities)

    // Deliberately coarse outlines of Europe and North Africa: enough to read as an atlas and to
    // exercise visited, selected and unvisited styling without Maps tiles or offline_land.
    val borders: Map<String, CountryGeometry> = mapOf(
        "IS" to polygon(66.5 to -23.0, 66.3 to -15.0, 64.5 to -13.5, 63.4 to -18.0, 64.0 to -22.5),
        "IE" to polygon(55.3 to -7.3, 54.1 to -5.9, 52.0 to -6.3, 51.5 to -9.6, 53.4 to -10.1, 54.6 to -8.6),
        "GB" to polygon(58.6 to -5.0, 58.5 to -3.0, 55.8 to -2.0, 53.5 to 0.2, 52.9 to 1.7, 51.3 to 1.4, 50.7 to -1.0, 50.0 to -5.6, 51.7 to -5.2, 53.3 to -4.4, 54.8 to -3.3, 55.7 to -5.6, 57.6 to -6.2),
        "NO" to polygon(70.9 to 25.0, 69.8 to 30.5, 68.4 to 17.9, 65.1 to 13.9, 62.0 to 12.2, 59.0 to 11.4, 58.0 to 7.0, 59.3 to 5.3, 62.6 to 5.5, 66.0 to 12.5, 69.5 to 17.0),
        "SE" to polygon(68.4 to 18.0, 69.0 to 21.0, 65.8 to 24.1, 63.6 to 20.3, 60.6 to 17.4, 59.4 to 18.6, 56.0 to 16.3, 55.4 to 13.0, 59.0 to 11.4, 62.0 to 12.2, 65.1 to 13.9),
        "FI" to polygon(69.0 to 21.0, 70.0 to 27.8, 68.4 to 28.7, 64.0 to 29.8, 61.0 to 28.0, 60.0 to 22.9, 63.0 to 21.5, 65.8 to 24.1),
        "DK" to polygon(57.7 to 10.6, 57.0 to 8.2, 54.9 to 8.6, 54.8 to 10.0, 56.2 to 10.9),
        "EE" to polygon(59.5 to 23.4, 59.6 to 28.0, 57.6 to 27.4, 57.8 to 24.4, 58.4 to 23.5),
        "LV" to polygon(57.8 to 24.4, 57.6 to 27.4, 56.0 to 28.2, 56.1 to 25.0, 56.2 to 21.0, 57.5 to 21.6),
        "LT" to polygon(56.2 to 21.0, 56.1 to 25.0, 56.0 to 26.6, 54.0 to 25.5, 54.3 to 22.8, 55.2 to 21.2),
        "BY" to polygon(56.0 to 28.2, 55.6 to 30.9, 52.1 to 31.7, 51.5 to 30.5, 51.6 to 23.6, 53.9 to 23.5, 54.0 to 25.5, 56.0 to 26.6),
        "PL" to polygon(54.8 to 18.3, 54.3 to 22.8, 53.9 to 23.5, 51.6 to 23.6, 50.4 to 23.0, 49.1 to 22.6, 49.5 to 19.0, 50.4 to 16.2, 51.0 to 14.9, 52.8 to 14.1, 54.4 to 14.3),
        "UA" to polygon(51.5 to 30.5, 52.1 to 31.7, 52.3 to 34.4, 50.4 to 38.3, 48.0 to 39.8, 46.5 to 35.0, 45.3 to 33.5, 46.4 to 30.8, 48.3 to 27.0, 48.0 to 22.9, 49.1 to 22.6, 50.4 to 23.0, 51.6 to 23.6),
        "RU" to polygon(70.0 to 30.0, 68.0 to 45.0, 70.5 to 60.0, 50.0 to 60.0, 47.0 to 48.0, 43.5 to 47.5, 43.5 to 40.0, 47.0 to 38.5, 48.0 to 39.8, 50.4 to 38.3, 52.3 to 34.4, 52.1 to 31.7, 55.6 to 30.9, 56.0 to 28.2, 57.6 to 27.4, 59.6 to 28.0, 61.0 to 28.0, 64.0 to 29.8, 68.4 to 28.7, 69.8 to 30.5),
        "NL" to polygon(53.4 to 6.9, 52.2 to 7.0, 51.0 to 6.0, 51.4 to 3.6, 52.9 to 4.7),
        "BE" to polygon(51.4 to 3.6, 51.0 to 6.0, 50.1 to 6.1, 49.5 to 5.8, 50.8 to 2.6),
        "DE" to polygon(54.8 to 9.4, 54.4 to 14.3, 52.8 to 14.1, 51.0 to 14.9, 50.3 to 12.1, 48.6 to 13.8, 47.6 to 13.0, 47.6 to 7.6, 49.0 to 8.2, 49.5 to 6.3, 50.1 to 6.1, 51.0 to 6.0, 52.2 to 7.0, 53.4 to 6.9, 53.7 to 8.4, 54.9 to 8.6),
        "FR" to polygon(51.1 to 2.5, 50.8 to 2.6, 49.5 to 5.8, 49.0 to 8.2, 47.6 to 7.6, 46.2 to 6.0, 45.1 to 7.0, 43.8 to 7.5, 43.2 to 6.0, 43.5 to 3.5, 42.4 to 3.1, 42.8 to 0.0, 43.4 to -1.8, 46.0 to -1.2, 47.3 to -2.5, 48.6 to -4.7, 48.7 to -1.5, 49.7 to 0.1, 50.3 to 1.6),
        "CH" to polygon(47.6 to 7.6, 47.6 to 9.5, 46.9 to 10.4, 46.4 to 9.3, 45.9 to 7.0, 46.2 to 6.0),
        "AT" to polygon(48.6 to 13.8, 48.8 to 16.9, 47.7 to 17.1, 46.6 to 16.0, 46.6 to 13.7, 46.9 to 10.4, 47.6 to 9.5, 47.6 to 13.0),
        "CZ" to polygon(51.0 to 14.9, 50.4 to 16.2, 49.5 to 19.0, 48.6 to 16.9, 48.6 to 13.8, 50.3 to 12.1),
        "SK" to polygon(49.5 to 19.0, 49.1 to 22.6, 48.4 to 22.1, 47.8 to 18.8, 48.0 to 17.0, 48.6 to 16.9),
        "HU" to polygon(48.4 to 22.1, 48.0 to 22.9, 47.0 to 22.0, 46.2 to 20.3, 45.8 to 18.8, 46.6 to 16.0, 47.7 to 17.1, 48.0 to 17.0, 47.8 to 18.8),
        "RO" to polygon(48.3 to 27.0, 46.4 to 28.2, 45.2 to 29.7, 44.0 to 28.6, 43.7 to 25.0, 44.0 to 22.7, 45.4 to 21.4, 46.2 to 20.3, 47.0 to 22.0, 48.0 to 22.9),
        "MD" to polygon(48.3 to 27.0, 46.4 to 30.8, 45.5 to 28.4, 46.4 to 28.2),
        "BG" to polygon(44.0 to 22.7, 43.7 to 25.0, 44.0 to 28.6, 42.0 to 28.0, 41.3 to 26.0, 41.4 to 22.9),
        "SI" to polygon(46.6 to 13.7, 46.6 to 16.0, 45.5 to 15.3, 45.5 to 13.6),
        "HR" to polygon(46.6 to 16.0, 45.8 to 18.8, 45.0 to 19.0, 45.2 to 16.0, 43.0 to 17.6, 42.6 to 18.4, 44.5 to 14.6, 45.1 to 13.6, 45.5 to 13.6, 45.5 to 15.3),
        "BA" to polygon(45.2 to 16.0, 45.0 to 19.0, 44.0 to 19.6, 42.6 to 18.4, 43.0 to 17.6),
        "RS" to polygon(46.2 to 20.3, 45.4 to 21.4, 44.0 to 22.7, 42.4 to 22.4, 42.2 to 20.6, 43.2 to 19.2, 44.0 to 19.6, 45.0 to 19.0, 45.8 to 18.8),
        "ME" to polygon(43.2 to 19.2, 42.2 to 20.6, 41.9 to 19.3, 42.6 to 18.4, 44.0 to 19.6),
        "AL" to polygon(42.2 to 20.6, 40.9 to 21.0, 39.6 to 20.0, 41.9 to 19.3),
        "MK" to polygon(42.4 to 22.4, 41.4 to 22.9, 40.9 to 21.0, 42.2 to 20.6),
        "GR" to polygon(41.4 to 22.9, 41.3 to 26.0, 40.8 to 26.0, 40.3 to 23.0, 38.0 to 24.0, 36.5 to 22.5, 38.3 to 21.0, 39.6 to 20.0, 40.9 to 21.0),
        "TR" to polygon(42.0 to 28.0, 41.0 to 29.0, 42.0 to 35.0, 41.0 to 41.5, 39.5 to 44.8, 37.0 to 44.3, 36.8 to 36.0, 36.2 to 30.5, 36.8 to 27.4, 39.0 to 26.2, 40.8 to 26.0, 41.3 to 26.0),
        "IT" to polygon(46.4 to 9.3, 46.9 to 10.4, 46.6 to 13.7, 45.5 to 13.6, 44.0 to 12.5, 42.5 to 14.2, 41.6 to 16.0, 40.6 to 18.5, 39.8 to 18.4, 40.3 to 17.0, 39.2 to 17.1, 37.9 to 15.7, 38.9 to 16.2, 40.0 to 15.6, 41.2 to 13.6, 42.4 to 11.1, 44.0 to 10.0, 44.4 to 8.6, 43.8 to 7.5, 45.1 to 7.0, 45.9 to 7.0),
        "PT" to polygon(42.1 to -8.9, 42.0 to -6.2, 41.0 to -6.9, 39.7 to -7.0, 37.2 to -7.4, 37.0 to -8.9, 38.7 to -9.5, 40.0 to -8.9),
        "ES" to polygon(43.8 to -7.7, 43.4 to -1.8, 42.8 to 0.0, 42.4 to 3.1, 41.0 to 1.0, 39.5 to -0.3, 37.6 to -0.7, 36.7 to -4.4, 36.0 to -5.6, 37.2 to -7.4, 39.7 to -7.0, 41.0 to -6.9, 42.0 to -6.2, 42.1 to -8.9, 43.3 to -9.3),
        "MA" to polygon(35.8 to -5.9, 35.2 to -2.2, 32.1 to -1.2, 31.4 to -3.7, 29.9 to -5.6, 28.7 to -8.7, 27.7 to -13.2, 29.5 to -10.0, 31.6 to -9.8, 33.6 to -7.6),
        "DZ" to polygon(35.2 to -2.2, 36.9 to 3.0, 36.9 to 8.6, 33.0 to 8.0, 30.0 to 9.5, 27.0 to 9.8, 25.0 to 10.0, 25.0 to -2.0, 27.7 to -8.7, 28.7 to -8.7, 29.9 to -5.6, 31.4 to -3.7, 32.1 to -1.2),
        "TN" to polygon(36.9 to 8.6, 37.3 to 10.0, 36.5 to 11.0, 33.2 to 11.5, 30.3 to 10.2, 33.0 to 8.0),
        "LY" to polygon(33.2 to 11.5, 32.8 to 15.0, 30.3 to 19.0, 32.8 to 23.0, 31.6 to 25.0, 25.0 to 25.0, 25.0 to 10.0, 27.0 to 9.8, 30.0 to 9.5, 30.3 to 10.2),
    )

    /** Thirteen visited countries spread over two continents, as in the overview design. */
    private val visitedCountryCodes = setOf(
        "NO", "GB", "IE", "FR", "ES", "PT", "BE", "NL", "DE", "CH", "AT", "IT", "MA",
    )
    val atlasStats = AtlasStatsUiModel(
        worldFraction = 13f / 250f,
        topCountry = AtlasTopCountryUiModel("Spain", 5),
        citiesPerCountry = 17f / 13f,
        continents = listOf(
            AtlasContinentUiModel("Europe", 12, 12f / 51f),
            AtlasContinentUiModel("Africa", 1, 1f / 53f),
            AtlasContinentUiModel("Asia", 0),
            AtlasContinentUiModel("North America", 0),
            AtlasContinentUiModel("South America", 0),
            AtlasContinentUiModel("Oceania", 0),
        ),
    )
    val map: MapScreenUiState = MapScreenUiState(
        isLoading = false,
        visitedCountryCodes = visitedCountryCodes,
        countryBorders = borders,
        atlasSummary = AtlasSummaryUiModel(countries = 13, cities = 17, continents = 2, worldPercent = 5),
        atlasStats = atlasStats,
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
