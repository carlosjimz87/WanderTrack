package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Bounds of the region the user has visited, ignoring outliers, for the initial atlas camera.
 *
 * Outlier criterion (distance to the medoid):
 * 1. Each country is represented by its main polygon (largest area), so overseas territories
 *    (Alaska, French Guiana...) do not stretch the frame. Its anchor is that polygon's bounds centre.
 * 2. The medoid is the visited country whose anchor has the smallest summed great-circle distance
 *    to the other anchors. It is antimeridian-safe and is always a real visited country.
 * 3. A country's distance is the shortest distance from the medoid anchor to its main polygon (0 for
 *    the medoid), so large neighbours (Russia next to Europe) count by their near edge, not centre.
 * 4. The threshold is max([OUTLIER_FACTOR] × median distance, [MIN_OUTLIER_KM]). Countries beyond it
 *    are outliers. The median keeps at least half of the countries, and the floor stops a tight
 *    cluster (Benelux) from rejecting a near neighbour (Spain). With one or two countries no country
 *    is dropped.
 * 5. The frame includes the main polygon of each kept country plus its other polygons that lie within
 *    the threshold, so nearby islands (Corsica, the Canaries) stay and distant territories do not.
 *
 * Returns null when no visited country has geometry: the caller keeps the default camera.
 */
internal fun visitedRegionBounds(
    visitedCountryCodes: Set<String>,
    countryBorders: Map<String, CountryGeometry>,
): LatLngBounds? {
    val countries = visitedCountryCodes.sorted().mapNotNull { code ->
        val polygons = countryBorders[code]?.polygons.orEmpty().filter { it.isNotEmpty() }
        if (polygons.isEmpty()) null else {
            val main = polygons.maxBy(::approximateArea)
            VisitedCountry(polygons, main, boundsOf(main).center)
        }
    }
    if (countries.isEmpty()) return null

    val medoid = countries.minBy { candidate ->
        countries.sumOf { distanceKm(candidate.anchor, it.anchor) }
    }
    val distances = countries.map { if (it === medoid) 0.0 else distanceKm(medoid.anchor, it.main) }
    val threshold = max(OUTLIER_FACTOR * median(distances), MIN_OUTLIER_KM)

    val points = countries.filterIndexed { index, _ -> distances[index] <= threshold }
        .flatMap { country ->
            country.polygons.filter { it === country.main || distanceKm(medoid.anchor, it) <= threshold }
        }
        .flatten()
    return boundsOf(points)
}

/** A country beyond this multiple of the median distance to the medoid is an outlier. */
internal const val OUTLIER_FACTOR = 3.0

/** Countries within this distance of the medoid are never outliers. */
internal const val MIN_OUTLIER_KM = 2_500.0

private class VisitedCountry(val polygons: List<List<LatLng>>, val main: List<LatLng>, val anchor: LatLng)

private fun boundsOf(points: List<LatLng>): LatLngBounds =
    LatLngBounds.builder().apply { points.forEach { include(it) } }.build()

private fun median(values: List<Double>): Double {
    val sorted = values.sorted()
    val middle = sorted.size / 2
    return if (sorted.size % 2 == 1) sorted[middle] else (sorted[middle - 1] + sorted[middle]) / 2
}

/** Shoelace area in degrees², longitude scaled by cos(latitude); only used to rank polygons. */
private fun approximateArea(ring: List<LatLng>): Double {
    if (ring.size < 3) return 0.0
    val scale = cos(Math.toRadians(ring.sumOf { it.latitude } / ring.size))
    var twiceArea = 0.0
    ring.indices.forEach { i ->
        val a = ring[i]
        val b = ring[(i + 1) % ring.size]
        twiceArea += a.longitude * scale * b.latitude - b.longitude * scale * a.latitude
    }
    return abs(twiceArea) / 2
}

/** Shortest distance from [from] to any vertex of [ring]. */
private fun distanceKm(from: LatLng, ring: List<LatLng>): Double =
    ring.fold(Double.MAX_VALUE) { nearest, point -> min(nearest, distanceKm(from, point)) }

/** Great-circle (haversine) distance. */
internal fun distanceKm(a: LatLng, b: LatLng): Double {
    val dLat = Math.toRadians(b.latitude - a.latitude)
    val dLng = Math.toRadians(b.longitude - a.longitude)
    val h = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) * sin(dLng / 2) * sin(dLng / 2)
    return 2 * EARTH_RADIUS_KM * asin(sqrt(min(1.0, h)))
}

private const val EARTH_RADIUS_KM = 6_371.0
