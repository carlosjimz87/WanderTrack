package com.carlosjimz87.wandertrack.common

import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionsTest {

    @Test
    fun `calculateZoomLevel uses strict size thresholds`() {
        val cases = listOf(
            40.1 to 2.5f,
            40.0 to 3.5f,
            20.1 to 3.5f,
            20.0 to 4.5f,
            10.1 to 4.5f,
            10.0 to 5.5f,
            5.1 to 5.5f,
            5.0 to 6.5f,
            2.1 to 6.5f,
            2.0 to 7.5f,
            0.5 to 7.5f,
        )

        cases.forEach { (size, expectedZoom) ->
            assertEquals("size=$size", expectedZoom, calculateZoomLevel(boundsForLatitudeSpan(size)), 0f)
        }
    }

    @Test
    fun `calculateZoomLevel uses the larger of latitude and longitude spans`() {
        val latitudeIsLarger = LatLngBounds(
            LatLng(0.0, 0.0),
            LatLng(12.0, 3.0),
        )
        val longitudeIsLarger = LatLngBounds(
            LatLng(0.0, 0.0),
            LatLng(3.0, 12.0),
        )

        assertEquals(4.5f, calculateZoomLevel(latitudeIsLarger), 0f)
        assertEquals(4.5f, calculateZoomLevel(longitudeIsLarger), 0f)
    }

    @Test
    fun `shouldAnimateToVisitedCountries only animates before centering when visits exist`() {
        assertFalse(shouldAnimateToVisitedCountries(emptySet(), hasCenteredMap = false))
        assertFalse(shouldAnimateToVisitedCountries(emptySet(), hasCenteredMap = true))
        assertTrue(shouldAnimateToVisitedCountries(setOf("ES"), hasCenteredMap = false))
        assertFalse(shouldAnimateToVisitedCountries(setOf("ES"), hasCenteredMap = true))
    }

    private fun boundsForLatitudeSpan(span: Double) = LatLngBounds(
        LatLng(0.0, 0.0),
        LatLng(span, 1.0),
    )
}
