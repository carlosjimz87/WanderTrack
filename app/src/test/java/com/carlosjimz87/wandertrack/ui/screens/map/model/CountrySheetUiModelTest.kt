package com.carlosjimz87.wandertrack.ui.screens.map.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CountrySheetUiModelTest {
    private val country = CountrySheetUiModel("GB", "United Kingdom", true, listOf(
        CityRowUiModel("London", true, 51.5074, -0.1278),
        CityRowUiModel("Portsmouth", true, 50.8198, -1.0880),
        CityRowUiModel("Birmingham", false, 52.4862, -1.8904),
    ))

    @Test
    fun `filters partition rows in catalog order without changing counts or markers`() {
        assertEquals(listOf("London", "Portsmouth", "Birmingham"), country.citiesFor(CityFilter.All).map { it.name })
        assertEquals(listOf("London", "Portsmouth"), country.citiesFor(CityFilter.Visited).map { it.name })
        assertEquals(listOf("Birmingham"), country.citiesFor(CityFilter.NotYet).map { it.name })
        assertEquals(3, country.cities.size)
        assertEquals(listOf("London", "Portsmouth"), country.visitedCityMarkers.map { it.name })
        assertEquals(51.5074, country.visitedCityMarkers.first().latitude!!, 0.00001)
    }

    @Test
    fun `mark and unmark immediately move the row between filters and update map markers`() {
        val marked = country.copy(cities = country.cities.map { it.copy(visited = true) })
        assertEquals(3, marked.citiesFor(CityFilter.Visited).size)
        assertTrue(marked.citiesFor(CityFilter.NotYet).isEmpty())
        assertEquals(listOf("London", "Portsmouth", "Birmingham"), marked.visitedCityMarkers.map { it.name })
        val cleared = marked.copy(cities = marked.cities.map { it.copy(visited = false) })
        assertEquals(3, cleared.citiesFor(CityFilter.NotYet).size)
        assertTrue(cleared.citiesFor(CityFilter.Visited).isEmpty())
        assertTrue(cleared.visitedCityMarkers.isEmpty())
    }

    @Test
    fun `empty countries and unusable positions do not create phantom markers`() {
        val empty = country.copy(cities = emptyList())
        CityFilter.entries.forEach { assertTrue(empty.citiesFor(it).isEmpty()) }
        assertTrue(empty.visitedCityMarkers.isEmpty())
        val invalid = country.copy(cities = listOf(
            CityRowUiModel("Missing", true),
            CityRowUiModel("Invalid latitude", true, 91.0, 0.0),
            CityRowUiModel("Invalid longitude", true, 0.0, Double.NaN),
            CityRowUiModel("Unvisited", false, 0.0, 0.0),
        ))
        assertTrue(invalid.visitedCityMarkers.isEmpty())
        assertEquals(3, invalid.citiesFor(CityFilter.Visited).size)
    }
}
