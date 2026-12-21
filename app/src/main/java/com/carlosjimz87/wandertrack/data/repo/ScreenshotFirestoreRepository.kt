package com.carlosjimz87.wandertrack.data.repo

import android.content.Context
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.profile.UserVisits
import com.carlosjimz87.wandertrack.domain.repo.FirestoreRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Synthetic visit state over the bundled country/city catalogue, only for the screenshots build variant. */
class ScreenshotFirestoreRepository(context: Context) : FirestoreRepository {
    private val catalog: List<Country> = context.resources.openRawResource(R.raw.country_codes)
        .bufferedReader().use { Gson().fromJson<List<Country>>(it, object : TypeToken<List<Country>>() {}.type) }
        .orEmpty()
    private val initialVisits = ScreenshotFixtures.visits(catalog)
    private val visitedCountries = initialVisits.countryCodes.toMutableSet()
    private val visitedCities = initialVisits.cities.mapValuesTo(mutableMapOf()) { it.value.toMutableSet() }

    override suspend fun fetchAllCountries(userId: String): List<Country> = catalog.map { country ->
        country.copy(
            visited = country.code in visitedCountries,
            cities = country.cities.map { it.copy(visited = it.name in visitedCities[country.code].orEmpty()) },
        )
    }

    override suspend fun fetchUserVisits(userId: String) = UserVisits(
        countryCodes = visitedCountries.toSet(),
        cities = visitedCities.mapValues { it.value.toSet() },
    )

    override suspend fun updateCountryVisited(userId: String, code: String, visited: Boolean) {
        if (visited) visitedCountries.add(code) else {
            visitedCountries.remove(code)
            visitedCities.remove(code)
        }
    }

    override suspend fun updateCountryAndCities(userId: String, code: String, visited: Boolean, cities: Set<String>?) {
        if (visited) visitedCountries.add(code) else visitedCountries.remove(code)
        if (cities != null) {
            if (cities.isEmpty()) visitedCities.remove(code)
            else visitedCities[code] = cities.toMutableSet()
        }
    }

    override suspend fun updateCityVisited(userId: String, countryCode: String, cityName: String, visited: Boolean) {
        val cities = visitedCities.getOrPut(countryCode) { mutableSetOf() }
        if (visited) cities.add(cityName) else cities.remove(cityName)
        if (cities.isEmpty()) visitedCities.remove(countryCode)
    }

    override suspend fun ensureUserDocument(userId: String) = Unit

    override suspend fun fetchUserProfile(userId: String) = ScreenshotFixtures.profile(
        catalog = catalog,
        visits = UserVisits(
            countryCodes = visitedCountries.toSet(),
            cities = visitedCities.mapValues { it.value.toSet() },
        ),
    )

    override suspend fun deleteUserDocument(userId: String) {
        visitedCountries.clear()
        visitedCities.clear()
    }

    override suspend fun recalculateAndUpdateStats(userId: String) = Unit
}
