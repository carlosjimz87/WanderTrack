package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds

data class MapUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectionRequest: Long = 0,
    val pendingUnmarkCode: String? = null,
    val isSavingVisits: Boolean = false,
    val removal: CountryRemoval? = null,
    val countries: List<Country> = emptyList(),
    val visitedCountryCodes: Set<String> = emptySet(),
    val visitedCities: Map<String, Set<String>> = emptyMap(),
    val selectedCountry: Country? = null,
    val countryBorders: Map<String, CountryGeometry> = emptyMap(),
    val lastCameraPosition: CameraPosition? = null,

    // NEW: precomputed camera aids
    val visitedUnionBounds: LatLngBounds? = null,
    val visitedUnionCenter: LatLng? = null,

    // Optional UX flags
    val isResolvingTap: Boolean = false,
    val errorMessage: String? = null,
    val loadErrorMessage: String? = null,
) {
    val selectedCountryBorders: CountryGeometry? = selectedCountry?.let { countryBorders[it.code] }
}

/** Only cities actually removed by this operation are restored by Undo. */
data class CountryRemoval(
    val id: Long,
    val code: String,
    val name: String,
    val removedCities: Set<String>?,
)
