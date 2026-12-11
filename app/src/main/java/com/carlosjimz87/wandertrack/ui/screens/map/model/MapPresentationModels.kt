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

fun Country.toSheetUiModel(): CountrySheetUiModel = CountrySheetUiModel(
    code = code,
    name = name,
    visited = visited,
    cities = cities.map(City::toRowUiModel),
)

private fun City.toRowUiModel() = CityRowUiModel(
    name = name,
    visited = visited,
)
