package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import org.junit.Assert.*
import org.junit.Test

class InitialMapBoundsTest {
    private val borders = mapOf(
        "FR" to CountryGeometry(listOf(listOf(LatLng(43.0, -4.0), LatLng(50.0, 8.0)))),
        "JP" to CountryGeometry(listOf(listOf(LatLng(31.0, 130.0), LatLng(45.0, 145.0)))),
    )

    @Test
    fun `visited snapshot resolves bounds even before asynchronous union arrives`() {
        val bounds = MapScreenUiState(isLoading = false, visitedCountryCodes = setOf("JP"),
            countryBorders = borders, visitedUnionBounds = null).initialMapBounds()
        assertNotNull(bounds)
        assertEquals(LatLng(31.0, 130.0), bounds!!.southwest)
        assertEquals(LatLng(45.0, 145.0), bounds.northeast)
    }

    @Test
    fun `empty visits or missing geometry are valid no move cases`() {
        assertNull(MapScreenUiState(isLoading = false, countryBorders = borders).initialMapBounds())
        assertNull(MapScreenUiState(isLoading = false, visitedCountryCodes = setOf("XX"),
            countryBorders = borders).initialMapBounds())
    }

    @Test
    fun `restored camera is kept instead of framing visited countries again`() {
        assertNull(MapScreenUiState(isLoading = false, visitedCountryCodes = setOf("JP"),
            countryBorders = borders, lastCameraPosition = CameraPosition.fromLatLngZoom(LatLng(10.0, 20.0), 5f)
        ).initialMapBounds())
    }

    @Test
    fun `initial selection takes precedence over overview and saved camera`() {
        val bounds = MapScreenUiState(isLoading = false, visitedCountryCodes = setOf("JP"),
            countryBorders = borders, selectedCountry = CountrySheetUiModel("FR", "France", false, emptyList()),
            lastCameraPosition = CameraPosition.fromLatLngZoom(LatLng(10.0, 20.0), 5f)
        ).initialMapBounds()
        assertEquals(LatLng(43.0, -4.0), bounds!!.southwest)
        assertEquals(LatLng(50.0, 8.0), bounds.northeast)
    }
}
