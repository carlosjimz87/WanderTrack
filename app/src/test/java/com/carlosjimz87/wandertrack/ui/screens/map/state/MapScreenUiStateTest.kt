package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.City
import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MapScreenUiStateTest {

    @Test
    fun `maps loading and load error into presentation state`() {
        val loading = MapUiState(isLoading = true).toScreenUiState()
        val failed = MapUiState(
            isLoading = false,
            errorMessage = "tap error",
            loadErrorMessage = "load error",
        ).toScreenUiState()

        assertTrue(loading.isLoading)
        assertEquals("load error", failed.loadErrorMessage)
        assertEquals(false, failed.isLoading)
    }

    @Test
    fun `maps selected country into presentation model without exposing domain entity`() {
        val selectedCountry = Country(
            code = "FR",
            name = "France",
            continent = "Europe",
            visited = true,
            cities = listOf(
                City("Paris", 48.8566, 2.3522, visited = true),
                City("Lyon", 45.7640, 4.8357, visited = false),
            ),
        )

        val result = MapUiState(
            visitedCountryCodes = setOf("FR"),
            selectedCountry = selectedCountry,
        ).toScreenUiState()

        assertEquals("FR", result.selectedCountry?.code)
        assertEquals("France", result.selectedCountry?.name)
        assertTrue(result.selectedCountry?.visited == true)
        assertEquals(listOf("Paris", "Lyon"), result.selectedCountry?.cities?.map { it.name })
        assertEquals(listOf(true, false), result.selectedCountry?.cities?.map { it.visited })
        assertEquals(1, result.visitedCitiesCount)
        assertEquals(CountrySheetUiModel::class.java, result.selectedCountry!!::class.java)
    }

    @Test
    fun `summarises visited countries, cities, distinct continents and world share for the atlas sheet`() {
        val catalog = listOf(
            Country("FR", "France", "Europe"),
            Country("ES", "Spain", "Europe"),
            Country("MA", "Morocco", "Africa"),
            Country("XX", "Unknown", ""),
            Country("JP", "Japan", "Asia"),
            Country("BR", "Brazil", "South America"),
            Country("CA", "Canada", "North America"),
            Country("AU", "Australia", "Oceania"),
        )

        val result = MapUiState(
            countries = catalog,
            visitedCountryCodes = setOf("FR", "ES", "MA", "XX"),
            visitedCities = mapOf("FR" to setOf("Paris", "Nice"), "MA" to setOf("Fez")),
        ).toScreenUiState()

        assertEquals(
            AtlasSummaryUiModel(countries = 4, cities = 3, continents = 2, worldPercent = 50),
            result.atlasSummary,
        )
    }

    @Test
    fun `atlas summary has no world share before the country catalog loads`() {
        val result = MapUiState(visitedCountryCodes = setOf("FR")).toScreenUiState()

        assertEquals(AtlasSummaryUiModel(countries = 1), result.atlasSummary)
    }
}
