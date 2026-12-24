package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitedRegionBoundsTest {

    private val spain = rect(36.0, -9.5, 43.8, 3.3)
    private val portugal = rect(37.0, -9.5, 42.0, -6.2)
    private val franceMainland = rect(42.3, -4.8, 51.1, 8.2)
    private val corsica = rect(41.4, 8.5, 43.0, 9.6)
    private val frenchGuiana = rect(2.1, -54.6, 5.8, -51.6)
    private val contiguousUs = rect(24.5, -124.8, 49.4, -66.9)
    private val alaska = rect(51.2, -179.9, 71.4, -129.9)
    private val hawaii = rect(18.9, -160.3, 22.2, -154.8)

    private val borders = mapOf(
        "ES" to CountryGeometry(listOf(spain)),
        "PT" to CountryGeometry(listOf(portugal)),
        "FR" to CountryGeometry(listOf(corsica, franceMainland, frenchGuiana)),
        "IT" to CountryGeometry(listOf(rect(36.6, 6.6, 47.1, 18.5))),
        "DE" to CountryGeometry(listOf(rect(47.3, 5.9, 55.0, 15.0))),
        "GB" to CountryGeometry(listOf(rect(50.0, -8.0, 58.6, 1.8))),
        "NL" to CountryGeometry(listOf(rect(50.8, 3.4, 53.5, 7.2))),
        "BE" to CountryGeometry(listOf(rect(49.5, 2.5, 51.5, 6.4))),
        "LU" to CountryGeometry(listOf(rect(49.4, 5.7, 50.2, 6.5))),
        "US" to CountryGeometry(listOf(alaska, contiguousUs, hawaii)),
        "RU" to CountryGeometry(listOf(rect(41.2, 27.3, 81.9, 180.0))),
        "JP" to CountryGeometry(listOf(rect(33.4, 130.8, 41.6, 142.1), rect(41.4, 139.8, 45.6, 145.8))),
    )

    @Test
    fun `no visits or no geometry keep the default camera`() {
        assertNull(visitedRegionBounds(emptySet(), borders))
        assertNull(visitedRegionBounds(setOf("XX"), borders))
        assertNull(visitedRegionBounds(setOf("ES"), mapOf("ES" to CountryGeometry(listOf(emptyList())))))
    }

    @Test
    fun `a distant minority country is ignored and the cluster is framed`() {
        // The reported case: six countries in Europe plus one in North America.
        val bounds = visitedRegionBounds(setOf("ES", "PT", "FR", "IT", "DE", "GB", "US"), borders)!!

        assertEquals(LatLng(36.0, -9.5), bounds.southwest)
        assertEquals(LatLng(58.6, 18.5), bounds.northeast)
        assertFalse(bounds.contains(contiguousUs.center()))
    }

    @Test
    fun `nearby islands stay and distant territories are ignored`() {
        val bounds = visitedRegionBounds(setOf("FR"), borders)!!

        assertEquals(LatLng(41.4, -4.8), bounds.southwest)
        assertEquals(LatLng(51.1, 9.6), bounds.northeast)
        assertFalse(bounds.contains(frenchGuiana.center()))
    }

    @Test
    fun `a single country is framed by its main territory`() {
        val bounds = visitedRegionBounds(setOf("US"), borders)!!

        assertEquals(LatLng(24.5, -124.8), bounds.southwest)
        assertEquals(LatLng(49.4, -66.9), bounds.northeast)
    }

    @Test
    fun `two countries are never outliers of each other`() {
        val bounds = visitedRegionBounds(setOf("ES", "JP"), borders)!!

        assertTrue(bounds.contains(spain.center()))
        assertTrue(bounds.contains(LatLng(37.0, 138.0)))
    }

    @Test
    fun `a tight cluster does not reject a neighbour within the minimum distance`() {
        // Benelux distances are tiny; without the floor Spain would exceed 3x their median.
        val bounds = visitedRegionBounds(setOf("NL", "BE", "LU", "ES"), borders)!!

        assertEquals(LatLng(36.0, -9.5), bounds.southwest)
        assertEquals(LatLng(53.5, 7.2), bounds.northeast)
    }

    @Test
    fun `a large neighbour counts by its near edge not its centre`() {
        val bounds = visitedRegionBounds(setOf("ES", "FR", "DE", "RU"), borders)!!

        assertTrue(bounds.contains(LatLng(55.75, 37.6))) // Moscow
        assertTrue(bounds.contains(LatLng(61.0, 100.0))) // Siberia
        assertTrue(bounds.contains(spain.center()))
    }

    @Test
    fun `result does not depend on the order of codes`() {
        val codes = listOf("US", "GB", "DE", "IT", "FR", "PT", "ES")
        assertEquals(
            visitedRegionBounds(codes.toSet(), borders),
            visitedRegionBounds(codes.reversed().toSet(), borders),
        )
    }

    @Test
    fun `distance is great circle in kilometres`() {
        val madrid = LatLng(40.4168, -3.7038)
        val paris = LatLng(48.8566, 2.3522)
        assertEquals(1_053.0, distanceKm(madrid, paris), 10.0)
        // Across the antimeridian the short way round is used.
        assertEquals(222.4, distanceKm(LatLng(0.0, 179.0), LatLng(0.0, -179.0)), 1.0)
    }

    private fun rect(south: Double, west: Double, north: Double, east: Double) = listOf(
        LatLng(south, west), LatLng(south, east), LatLng(north, east), LatLng(north, west),
    )

    private fun List<LatLng>.center(): LatLng =
        LatLngBounds.builder().apply { forEach { include(it) } }.build().center
}
