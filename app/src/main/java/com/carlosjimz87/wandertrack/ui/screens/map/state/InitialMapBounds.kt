package com.carlosjimz87.wandertrack.ui.screens.map.state

import com.google.android.gms.maps.model.LatLngBounds

/** Resolve from the loaded snapshot, not the independently updated visitedUnionBounds flow.
 * Missing geometry is a valid no-move case, rather than a bounds calculation still pending.
 */
internal fun MapScreenUiState.initialMapBounds(): LatLngBounds? {
    val codes = selectedCountry?.let { setOf(it.code) } ?: run {
        if (lastCameraPosition != null) return null
        visitedCountryCodes
    }
    val points = codes.flatMap { countryBorders[it]?.polygons?.flatten().orEmpty() }
    if (points.isEmpty()) return null
    return LatLngBounds.builder().apply { points.forEach { include(it) } }.build()
}
