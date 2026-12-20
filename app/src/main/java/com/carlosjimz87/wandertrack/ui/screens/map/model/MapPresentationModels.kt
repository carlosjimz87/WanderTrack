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
)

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
)
