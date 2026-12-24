package com.carlosjimz87.wandertrack.ui.screens.map.model

import com.carlosjimz87.wandertrack.domain.models.map.Country
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
                AtlasContinentUiModel("Europe", 2, 1f),
                AtlasContinentUiModel("Africa", 1, 1f),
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
        // Each bar is the visited part of its own continent; the open sea inflates none of them.
        assertEquals(1f, stats.continents.first().share, 1e-6f)
        assertEquals(0f, stats.continents.last().share, 0f)
    }

    @Test
    fun `continent bars divide by the catalog countries of each continent, like the world ring`() {
        // Owner's case: 13 visited (12 in Europe, 1 in Africa) over a catalog of 51 + 53 + 146 others.
        val europe = (1..51).map { Country("E$it", "Europe $it", "Europe") }
        val africa = (1..53).map { Country("A$it", "Africa $it", "Africa") }
        val others = (1..146).map { Country("O$it", "Other $it", if (it % 2 == 0) "Asia" else "Seven seas (open ocean)") }
        val world = europe + africa + others
        val visited = europe.take(12).map(Country::code).toSet() + "A1"

        val stats = atlasStatsOf(world, visited, emptyMap())

        assertEquals(13f / 250f, stats.worldFraction, 1e-6f)
        val europeRow = stats.continents.first { it.name == "Europe" }
        val africaRow = stats.continents.first { it.name == "Africa" }
        assertEquals(12, europeRow.countries)
        assertEquals(12f / 51f, europeRow.share, 1e-6f)
        assertEquals(1, africaRow.countries)
        assertEquals(1f / 53f, africaRow.share, 1e-6f)
        assertEquals(0f, stats.continents.first { it.name == "Asia" }.share, 0f)
    }

    @Test
    fun `continent bars ignore visits outside the catalog and continents missing from it`() {
        val stats = atlasStatsOf(catalog, setOf("ES", "AQ", "XX"), emptyMap())

        assertEquals(0.5f, stats.continents.first { it.name == "Europe" }.share, 1e-6f)
        // No Oceania country in the catalog: an empty track instead of a division by zero.
        assertEquals(AtlasContinentUiModel("Oceania", 0, 0f), stats.continents.first { it.name == "Oceania" })
        stats.continents.forEach { assertTrue(it.name, it.share in 0f..1f) }
    }
}
