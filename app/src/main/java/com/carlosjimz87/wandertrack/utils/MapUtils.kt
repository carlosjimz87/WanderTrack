package com.carlosjimz87.wandertrack.utils

import android.content.Context
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.BuildConfig
import com.carlosjimz87.wandertrack.common.Constants.countryNameToIso2
import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.tracing.trace
import org.json.JSONArray
import org.json.JSONObject

/** Trace section names; the `:benchmark` module queries the same literals (keep both in sync). */
object MapTraceSections {
    const val FETCH_GEOJSON = "MapData.fetchCountriesGeoJson"
    const val READ_GEOJSON = "MapData.readGeoJson"
    const val PARSE_GEOJSON = "MapData.parseGeoJson"
    const val COUNTRY_BOUNDS = "MapRepository.countryBounds"
    const val HIT_TEST = "MapRepository.hitTest"
    const val LOAD_DATA = "MapViewModel.loadData"
    const val LOAD_COUNTRIES = "MapViewModel.loadData.countries"
    const val LOAD_GEOMETRIES = "MapViewModel.loadData.geometries"
    const val VISITED_UNION_BOUNDS = "MapViewModel.visitedUnionBounds"
    const val MAP_LOADED = "MapScreen.onMapLoaded"
}

fun fetchCountriesGeoJson(context: Context): Map<String, CountryGeometry> = trace(MapTraceSections.FETCH_GEOJSON) {
    runCatching {
        val resourceName = if (BuildConfig.OFFLINE_MAP) "offline_borders" else "simplified_borders"
        val resourceId = if (BuildConfig.OFFLINE_MAP) {
            context.resources.getIdentifier(resourceName, "raw", context.packageName).also {
                check(it != 0) { "Offline map boundaries are missing from the screenshots variant" }
            }
        } else {
            R.raw.simplified_borders
        }
        val geoJson = trace(MapTraceSections.READ_GEOJSON) {
            context.resources
                .openRawResource(resourceId)
                .bufferedReader()
                .use { it.readText() }
        }

        trace(MapTraceSections.PARSE_GEOJSON) { parseCountriesGeoJson(geoJson) }
    }.getOrElse {
        it.printStackTrace()
        emptyMap()
    }
}

/**
 * Parses a borders GeoJSON document into country geometries keyed by ISO 3166-1 alpha-2 code.
 * Throws on malformed input; [fetchCountriesGeoJson] maps any failure to an empty map.
 */
internal fun parseCountriesGeoJson(geoJson: String): Map<String, CountryGeometry> {
    val features = JSONObject(geoJson).getJSONArray("features")

    val result = mutableMapOf<String, CountryGeometry>()

    for (i in 0 until features.length()) {
        val feature = features.optJSONObject(i) ?: continue
        val properties = feature.optJSONObject("properties") ?: continue
        val geometry = feature.optJSONObject("geometry") ?: continue

        val isoCode = properties.optString("ISO_A2", "").uppercase()
        val sovereign = properties.optString("SOVEREIGNT", "").uppercase()
        val admin = properties.optString("ADMIN", "").uppercase()
        val type = geometry.optString("type", "")
        val coordinates = geometry.optJSONArray("coordinates") ?: continue

        if (!shouldIncludeCountry(isoCode, admin, sovereign, properties.optString("TYPE", ""))) continue

        val key = resolveCountryKey(isoCode, sovereign) ?: continue
        val rawPolygons = parseGeoJsonPolygons(type, coordinates)

        val filteredPolygons = filterOutOverseasTerritories(isoCode, rawPolygons)
        if (filteredPolygons.isEmpty()) continue

        result[key] = CountryGeometry(polygons = filteredPolygons)
    }

    return result
}

private fun shouldIncludeCountry(
    isoCode: String,
    admin: String,
    sovereign: String,
    countryType: String
): Boolean {
    if (isoCode == "-99") return false
    val isMainland = admin == sovereign && countryType.uppercase() == "COUNTRY"
    val knownColonizers = setOf("FRANCE", "UNITED KINGDOM", "UNITED STATES OF AMERICA", "NETHERLANDS", "DENMARK", "AUSTRALIA", "CHINA", "NORWAY")
    return isMainland || sovereign !in knownColonizers
}

private fun resolveCountryKey(isoCode: String, sovereign: String): String? {
    return if (isoCode.isNotBlank()) isoCode else countryNameToIso2[sovereign]
}

private fun parseGeoJsonPolygons(type: String, coordinates: JSONArray): List<List<LatLng>> {
    return when (type) {
        "Polygon" -> parsePolygon(coordinates)
        "MultiPolygon" -> parseMultiPolygon(coordinates)
        else -> emptyList()
    }
}

private fun parsePolygon(coordinates: JSONArray): List<List<LatLng>> {
    val ring = coordinates.optJSONArray(0) ?: return emptyList()
    val polygon = mutableListOf<LatLng>()
    for (i in 0 until ring.length()) {
        val point = ring.optJSONArray(i) ?: continue
        polygon.add(LatLng(point.getDouble(1), point.getDouble(0)))
    }
    return listOf(polygon)
}

private fun parseMultiPolygon(coordinates: JSONArray): List<List<LatLng>> {
    val polygons = mutableListOf<List<LatLng>>()
    for (i in 0 until coordinates.length()) {
        val ring = coordinates.optJSONArray(i)?.optJSONArray(0) ?: continue
        val polygon = mutableListOf<LatLng>()
        for (j in 0 until ring.length()) {
            val point = ring.optJSONArray(j) ?: continue
            polygon.add(LatLng(point.getDouble(1), point.getDouble(0)))
        }
        if (polygon.isNotEmpty()) polygons.add(polygon)
    }
    return polygons
}

private fun filterOutOverseasTerritories(code: String, polygons: List<List<LatLng>>): List<List<LatLng>> {
    if (code != "FR") return polygons
    return polygons.filter { polygon ->
        polygon.any { point ->
            point.latitude in 40.0..52.0 && point.longitude in -5.0..10.0
        }
    }
}

fun getCountryCodeFromLatLngOffline(
    borders: Map<String, CountryGeometry>,
    latLng: LatLng
): String? = borders.entries.firstOrNull { (_, geometry) ->
    geometry.polygons.any { polygon -> PolyUtil.containsLocation(latLng, polygon, true) }
}?.key

fun getCountryByCode(countries: List<Country>, code: String): Country? {
    return countries.find { it.code.equals(code, ignoreCase = true) }
}
