package com.carlosjimz87.wandertrack.utils

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/**
 * Parser of the production borders asset (`res/raw/simplified_borders.geojson`) on the JVM.
 * The timing check is a coarse guard against severe regressions, not a benchmark: device
 * numbers come from the `:benchmark` module (see docs/perf/map-baseline.md).
 */
class CountriesGeoJsonParserTest {

    companion object {
        private lateinit var geoJson: String
        private lateinit var parsed: Map<String, CountryGeometry>

        @BeforeClass
        @JvmStatic
        fun parseAsset() {
            // Gradle runs unit tests from the module directory; the fallback covers IDE runs from the root.
            val asset = listOf(
                File("src/main/res/raw/simplified_borders.geojson"),
                File("app/src/main/res/raw/simplified_borders.geojson"),
            ).first { it.isFile }
            geoJson = asset.readText()
            parsed = parseCountriesGeoJson(geoJson)
        }

        // 242 features in the asset; 174 carry a Polygon/MultiPolygon geometry with a usable ISO_A2 code
        // (the other 68 have no geometry). Checked independently of the parser.
        private const val EXPECTED_COUNTRIES = 174
        private const val SEVERE_REGRESSION_LIMIT_MS = 3_000L
    }

    @Test
    fun `parses the expected number of countries`() {
        assertEquals(EXPECTED_COUNTRIES, parsed.size)
    }

    @Test
    fun `keys are upper-case ISO alpha-2 codes`() {
        // The asset encodes Taiwan as "CN-TW"; any other non alpha-2 key is a data change.
        val invalid = parsed.keys.filterNot { it.matches(Regex("[A-Z]{2}")) || it == "CN-TW" }
        assertTrue("Unexpected keys: $invalid", invalid.isEmpty())
    }

    @Test
    fun `key countries are present with non-empty polygons`() {
        for (code in listOf("ES", "FR", "IT", "US", "JP", "BR", "AU")) {
            val geometry = parsed[code]
            assertTrue("$code missing", geometry != null)
            assertTrue("$code has no polygons", geometry!!.polygons.isNotEmpty())
            assertTrue("$code has an empty ring", geometry.polygons.all { it.size >= 3 })
        }
    }

    @Test
    fun `Spain contains Madrid inside its bounding box`() {
        val points = parsed.getValue("ES").polygons.flatten()
        assertTrue(points.minOf { it.latitude } < 40.4 && points.maxOf { it.latitude } > 40.4)
        assertTrue(points.minOf { it.longitude } < -3.7 && points.maxOf { it.longitude } > -3.7)
    }

    @Test
    fun `France keeps only metropolitan polygons`() {
        // French Guiana (~4N, 53W) and other overseas territories are filtered out.
        val points = parsed.getValue("FR").polygons.flatten()
        assertTrue(points.all { it.latitude > 35.0 && it.longitude > -10.0 })
    }

    @Test
    fun `parse time stays far below the severe regression limit`() {
        repeat(2) { parseCountriesGeoJson(geoJson) } // JIT warm-up
        val samples = (1..5).map {
            val start = System.nanoTime()
            parseCountriesGeoJson(geoJson)
            (System.nanoTime() - start) / 1_000_000
        }.sorted()
        val median = samples[samples.size / 2]
        println("parseCountriesGeoJson JVM samples (ms): $samples, median=$median")
        assertTrue("Median parse $median ms exceeds $SEVERE_REGRESSION_LIMIT_MS ms", median < SEVERE_REGRESSION_LIMIT_MS)
    }
}
