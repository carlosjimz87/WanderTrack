package com.carlosjimz87.wandertrack.data.repo

import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData
import com.carlosjimz87.wandertrack.domain.models.profile.UserVisits
import com.carlosjimz87.wandertrack.utils.AchievementsCalculator

/** Deterministic, representative in-memory account data for the screenshots/performance variants. */
internal object ScreenshotFixtures {
    private val visitedCityCounts = linkedMapOf(
        "ES" to 10, // Fully explored country: exercises the completed-list state.
        "JP" to 8,  // Nearly complete country.
        "FR" to 2, "IT" to 2, "DE" to 2, "PT" to 2, "GB" to 2,
        "GR" to 2, "NO" to 2, "KR" to 2, "TH" to 2, "IN" to 2,
        "ID" to 2, "TR" to 2, "US" to 2, "CA" to 2, "MX" to 2,
        "BR" to 2, "AR" to 2, "CL" to 2, "ZA" to 2, "EG" to 2,
        "MA" to 2, "AU" to 2,
        // NZ is deliberately visited with no cities, covering independent country/city state.
    )

    fun visits(catalog: List<Country>): UserVisits {
        val countriesByCode = catalog.associateBy(Country::code)
        val missingCountryCodes = visitedCityCounts.keys - countriesByCode.keys
        require(missingCountryCodes.isEmpty()) {
            "Screenshot fixture countries missing from catalog: $missingCountryCodes"
        }

        val visitedCountries = visitedCityCounts.keys + "NZ"
        val visitedCities = visitedCityCounts.mapValues { (code, count) ->
            val cities = countriesByCode.getValue(code).cities
            require(cities.size >= count) {
                "Screenshot fixture needs $count cities for $code, catalog has ${cities.size}"
            }
            cities.take(count).mapTo(linkedSetOf()) { it.name }
        }
        return UserVisits(countryCodes = visitedCountries, cities = visitedCities)
    }

    fun profile(catalog: List<Country>, visits: UserVisits): ProfileData {
        val continentsVisited = catalog.asSequence()
            .filter { it.code in visits.countryCodes }
            .map(Country::continent)
            .filter(String::isNotBlank)
            .distinct()
            .count()
        val worldPercent = if (catalog.isEmpty()) 0 else visits.countryCodes.size * 100 / catalog.size
        val citiesVisited = visits.cities.values.sumOf { it.size }

        return ProfileData(
            username = "Demo Traveler",
            countriesVisited = visits.countryCodes.size,
            citiesVisited = citiesVisited,
            continentsVisited = continentsVisited,
            worldPercent = worldPercent,
            achievements = AchievementsCalculator.calculateAchievements(
                countriesVisited = visits.countryCodes.size,
                citiesVisited = citiesVisited,
                continentsVisited = continentsVisited,
                worldPercent = worldPercent,
            ),
        )
    }
}
