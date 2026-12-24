package com.carlosjimz87.wandertrack.ui.screens.map.model

import com.carlosjimz87.wandertrack.domain.models.map.Country
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AtlasStatsTest {

    private val catalog = listOf(
        Country("ES", "Spain", "Europe"),
        Country("FR", "France", "Europe"),
        Country("MA", "Morocco", "Africa"),
        Country("AQ", "Antarctica", ""),
        Country("JP", "Japan", "Asia"),
    )

    @Test
    fun `world share divides by the loaded catalog size, not a fixed world total`() {
        val stats = atlasStatsOf(catalog, setOf("ES", "MA"), emptyMap())

        assertEquals(2f / catalog.size, stats.worldFraction, 1e-6f)
        assertEquals(0.5f, atlasStatsOf(catalog.take(4), setOf("ES", "MA"), emptyMap()).worldFraction, 1e-6f)
    }

    @Test
    fun `nothing visited or no catalog gives an empty breakdown`() {
        val none = atlasStatsOf(catalog, emptySet(), emptyMap())
        assertEquals(AtlasStatsUiModel(), none)
        assertEquals(0f, atlasStatsOf(emptyList(), setOf("ES"), emptyMap()).worldFraction, 0f)
    }

    @Test
    fun `world share never exceeds the whole catalog`() {
        val stale = atlasStatsOf(catalog.take(1), setOf("ES", "FR"), emptyMap())
        assertEquals(1f, stale.worldFraction, 0f)
    }

    @Test
    fun `country with most cities breaks ties by name and falls back to the code`() {
        val stats = atlasStatsOf(
            catalog,
            setOf("ES", "FR", "XX"),
            mapOf("FR" to setOf("Paris", "Lyon"), "ES" to setOf("Madrid", "Sevilla"), "XX" to setOf("A")),
        )
        assertEquals(AtlasTopCountryUiModel("France", 2), stats.topCountry)

        val unknown = atlasStatsOf(catalog, setOf("XX"), mapOf("XX" to setOf("A", "B")))
        assertEquals(AtlasTopCountryUiModel("XX", 2), unknown.topCountry)
        assertNull(atlasStatsOf(catalog, setOf("ES"), mapOf("ES" to emptySet())).topCountry)
    }

    @Test
    fun `cities per country and continents come from visited countries only`() {
        val stats = atlasStatsOf(
            catalog,
            setOf("ES", "FR", "MA", "AQ"),
            mapOf("ES" to setOf("Madrid", "Sevilla", "Bilbao"), "MA" to setOf("Fes")),
        )

        assertEquals(1f, stats.citiesPerCountry, 1e-6f)
        assertEquals(
            listOf(
                AtlasContinentUiModel("Europe", 2, 2f / 4f),
                AtlasContinentUiModel("Africa", 1, 1f / 4f),
                AtlasContinentUiModel("Asia", 0, 0f),
                AtlasContinentUiModel("North America", 0, 0f),
                AtlasContinentUiModel("South America", 0, 0f),
                AtlasContinentUiModel("Oceania", 0, 0f),
            ),
            stats.continents,
        )
    }

    @Test
    fun `breakdown lists the six continents, most visited first and the fixed order for ties`() {
        val world = listOf(
            Country("JP", "Japan", "Asia"),
            Country("CL", "Chile", "South America"),
            Country("AU", "Australia", "Oceania"),
            Country("XS", "Open sea", "Seven seas (open ocean)"),
        )
        val stats = atlasStatsOf(world, setOf("JP", "CL", "AU", "XS"), emptyMap())

        assertEquals(ATLAS_CONTINENTS.size, stats.continents.size)
        assertEquals(
            listOf("Asia", "South America", "Oceania", "Europe", "Africa", "North America"),
            stats.continents.map { it.name },
        )
        // Bars are shares of all visited countries, including those outside the six continents.
        assertEquals(0.25f, stats.continents.first().share, 1e-6f)
        assertEquals(0f, stats.continents.last().share, 0f)
    }
}
