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

/**
 * Breakdown revealed when the atlas sheet is expanded. [worldFraction] is the exact share of the
 * loaded catalog (no fixed world total) and drives the progress line and ring.
 */
data class AtlasStatsUiModel(
    val worldFraction: Float = 0f,
    val topCountry: AtlasTopCountryUiModel? = null,
    val citiesPerCountry: Float = 0f,
    val continents: List<AtlasContinentUiModel> = emptyList(),
)

data class AtlasTopCountryUiModel(val name: String, val cities: Int)

/**
 * One row of the continent breakdown; [share] is its visited part of the catalog countries of that
 * continent (bar width), the same source as the world ring.
 */
data class AtlasContinentUiModel(val name: String, val countries: Int, val share: Float = 0f)

/** Continents always listed by the atlas breakdown, in their order for equal counts. */
internal val ATLAS_CONTINENTS = listOf("Europe", "Africa", "Asia", "North America", "South America", "Oceania")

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

/**
 * Expanded atlas statistics from the loaded catalog and visit sets. The world share divides by
 * `catalog.size`; ties for the country with most cities are broken by name so the panel does not
 * reorder between identical states. The continent breakdown always lists the six [ATLAS_CONTINENTS]
 * (other catalog regions such as open seas are not shown), most visited first; each bar divides the
 * continent's visited countries by its catalog countries, so it fills like the world ring does.
 */
internal fun atlasStatsOf(
    catalog: List<Country>,
    visitedCountryCodes: Set<String>,
    visitedCities: Map<String, Set<String>>,
): AtlasStatsUiModel {
    val byCode = catalog.associateBy(Country::code)
    val cities = visitedCities.values.sumOf { it.size }
    val top = visitedCities.asSequence()
        .filter { it.value.isNotEmpty() }
        .map { (code, names) -> AtlasTopCountryUiModel(byCode[code]?.name ?: code, names.size) }
        .sortedWith(compareByDescending<AtlasTopCountryUiModel> { it.cities }.thenBy { it.name })
        .firstOrNull()
    val counts = catalog.asSequence()
        .filter { it.code in visitedCountryCodes && it.continent.isNotBlank() }
        .groupingBy(Country::continent)
        .eachCount()
    val totals = catalog.groupingBy(Country::continent).eachCount()
    // All six continents, most visited first; the stable sort keeps the fixed order for ties.
    val continents = if (visitedCountryCodes.isEmpty()) emptyList() else ATLAS_CONTINENTS
        .map { name ->
            val count = counts[name] ?: 0
            val total = totals[name] ?: 0
            AtlasContinentUiModel(name, count, if (total == 0) 0f else count.toFloat() / total)
        }
        .sortedByDescending(AtlasContinentUiModel::countries)
    return AtlasStatsUiModel(
        worldFraction = if (catalog.isEmpty()) 0f else (visitedCountryCodes.size.toFloat() / catalog.size).coerceAtMost(1f),
        topCountry = top,
        citiesPerCountry = if (visitedCountryCodes.isEmpty()) 0f else cities.toFloat() / visitedCountryCodes.size,
        continents = continents,
    )
}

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
