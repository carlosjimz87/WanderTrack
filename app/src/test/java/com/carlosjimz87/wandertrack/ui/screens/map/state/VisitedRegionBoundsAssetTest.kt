package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.utils.parseCountriesGeoJson
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/** [visitedRegionBounds] on the production borders asset, the geometry the app frames at opening. */
class VisitedRegionBoundsAssetTest {

    companion object {
        private lateinit var borders: Map<String, CountryGeometry>

        @BeforeClass
        @JvmStatic
        fun parseAsset() {
            val asset = listOf(
                File("src/main/res/raw/simplified_borders.geojson"),
                File("app/src/main/res/raw/simplified_borders.geojson"),
            ).first { it.isFile }
            borders = parseCountriesGeoJson(asset.readText())
        }

        private val MADRID = LatLng(40.42, -3.70)
        private val BERLIN = LatLng(52.52, 13.40)
        private val MOSCOW = LatLng(55.75, 37.62)
        private val KANSAS_CITY = LatLng(39.10, -94.58)
        private val ANCHORAGE = LatLng(61.22, -149.90)
        private val HONOLULU = LatLng(21.31, -157.86)
    }

    @Test
    fun `six European countries and the United States frame Europe only`() {
        val union = unionOf(setOf("ES", "PT", "FR", "IT", "DE", "GB", "US"))
        val bounds = visitedRegionBounds(setOf("ES", "PT", "FR", "IT", "DE", "GB", "US"), borders)!!

        // Previous behaviour: the union of every polygon spans the North Atlantic.
        assertTrue(union.contains(KANSAS_CITY))
        assertTrue(bounds.contains(MADRID) && bounds.contains(BERLIN))
        assertFalse(bounds.contains(KANSAS_CITY))
        assertTrue(bounds.northeast.longitude < 30 && bounds.southwest.longitude > -30)
    }

    @Test
    fun `the United States alone is framed without Alaska and Hawaii`() {
        val bounds = visitedRegionBounds(setOf("US"), borders)!!

        assertTrue(bounds.contains(KANSAS_CITY))
        assertFalse(bounds.contains(ANCHORAGE))
        assertFalse(bounds.contains(HONOLULU))
    }

    @Test
    fun `Russia next to visited Europe is kept`() {
        val bounds = visitedRegionBounds(setOf("ES", "FR", "DE", "RU"), borders)!!

        assertTrue(bounds.contains(MADRID) && bounds.contains(MOSCOW))
    }

    private fun unionOf(codes: Set<String>): LatLngBounds = LatLngBounds.builder().apply {
        codes.flatMap { borders.getValue(it).polygons.flatten() }.forEach { include(it) }
    }.build()
}
