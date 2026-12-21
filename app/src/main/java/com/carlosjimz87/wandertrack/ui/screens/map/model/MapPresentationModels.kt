package com.carlosjimz87.wandertrack.ui.screens.map.model

import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.map.City

/** Values the country sheet needs to render; business entities stay outside UI components. */
data class CountrySheetUiModel(
    val code: String,
    val name: String,
    val visited: Boolean,
    val cities: List<CityRowUiModel>,
)

data class CityRowUiModel(
    val name: String,
    val visited: Boolean,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** Filters only the visible rows; counts and map markers always use the complete country. */
enum class CityFilter { All, Visited, NotYet }

fun CountrySheetUiModel.citiesFor(filter: CityFilter): List<CityRowUiModel> = cities.filter {
    when (filter) {
        CityFilter.All -> true
        CityFilter.Visited -> it.visited
        CityFilter.NotYet -> !it.visited
    }
}

val CountrySheetUiModel.visitedCityMarkers: List<CityRowUiModel>
    get() = cities.filter {
        it.visited && it.latitude?.let { lat -> lat.isFinite() && lat in -90.0..90.0 } == true &&
            it.longitude?.let { lon -> lon.isFinite() && lon in -180.0..180.0 } == true
    }

/** Travel totals shown by the atlas summary while no country is selected. */
data class AtlasSummaryUiModel(
    val countries: Int = 0,
    val cities: Int = 0,
    val continents: Int = 0,
    val worldPercent: Int = 0,
)

fun Country.toSheetUiModel(): CountrySheetUiModel = CountrySheetUiModel(
    code = code,
    name = name,
    visited = visited,
    cities = cities.map(City::toRowUiModel),
)

/**
 * Derives the atlas totals from the already loaded catalog and visit sets, with the same
 * rules as the screenshot profile statistics: distinct non-blank continents of visited
 * countries and the integer share of visited countries over the catalog.
 */
internal fun atlasSummaryOf(
    catalog: List<Country>,
    visitedCountryCodes: Set<String>,
    visitedCities: Map<String, Set<String>>,
): AtlasSummaryUiModel = AtlasSummaryUiModel(
    countries = visitedCountryCodes.size,
    cities = visitedCities.values.sumOf { it.size },
    continents = catalog.asSequence()
        .filter { it.code in visitedCountryCodes }
        .map(Country::continent)
        .filter(String::isNotBlank)
        .distinct()
        .count(),
    worldPercent = if (catalog.isEmpty()) 0 else (visitedCountryCodes.size * 100 / catalog.size).coerceAtMost(100),
)

private fun City.toRowUiModel() = CityRowUiModel(
    name = name,
    visited = visited,
    latitude = latitude,
    longitude = longitude,
)

data class CountrySearchResult(val code: String, val name: String)

internal fun searchCountries(countries: List<Country>, query: String): List<CountrySearchResult> {
    val text = query.trim()
    if (text.isEmpty()) return emptyList()
    return countries.asSequence().filter { it.name.contains(text, ignoreCase = true) }
        .sortedBy { it.name }.map { CountrySearchResult(it.code, it.name) }.toList()
}
