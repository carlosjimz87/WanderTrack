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
    selectedCountry = selectedCountry?.toSheetUiModel(),
    countryBorders = countryBorders,
    lastCameraPosition = lastCameraPosition,
    visitedUnionBounds = visitedUnionBounds,
    atlasSummary = atlasSummaryOf(countries, visitedCountryCodes, visitedCities),
)
