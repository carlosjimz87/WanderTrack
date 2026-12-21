package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.atlasSummaryOf
import com.carlosjimz87.wandertrack.ui.screens.map.model.toSheetUiModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLngBounds

/** Immutable map presentation contract consumed by Compose, independent of business entities. */
data class MapScreenUiState(
    val isLoading: Boolean = true,
    val loadErrorMessage: String? = null,
    val visitedCountryCodes: Set<String> = emptySet(),
    val selectedCountry: CountrySheetUiModel? = null,
    val countryBorders: Map<String, CountryGeometry> = emptyMap(),
    val lastCameraPosition: CameraPosition? = null,
    val visitedUnionBounds: LatLngBounds? = null,
    val atlasSummary: AtlasSummaryUiModel = AtlasSummaryUiModel(),
) {
    val visitedCitiesCount: Int
        get() = selectedCountry?.cities?.count { it.visited } ?: 0
}

fun MapUiState.toScreenUiState() = MapScreenUiState(
    isLoading = isLoading,
    loadErrorMessage = loadErrorMessage,
    visitedCountryCodes = visitedCountryCodes,
    // The visit sets are updated atomically by the existing callbacks. The catalog/selection
    // can retain older flags after a country is cleared or a city auto-toggles its country.
    selectedCountry = selectedCountry?.let { country ->
        country.copy(
            visited = country.code in visitedCountryCodes,
            cities = country.cities.map { city ->
                city.copy(visited = city.name in visitedCities[country.code].orEmpty())
            },
        ).toSheetUiModel()
    },
    countryBorders = countryBorders,
    lastCameraPosition = lastCameraPosition,
    visitedUnionBounds = visitedUnionBounds,
    atlasSummary = atlasSummaryOf(countries, visitedCountryCodes, visitedCities),
)
