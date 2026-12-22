package com.carlosjimz87.wandertrack.benchmark

import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.Metric
import androidx.benchmark.macro.TraceSectionMetric
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

/** Application id of the app's `devScreenshots` variant (no suffix). */
const val TARGET_PACKAGE = "com.carlosjimz87.wandertrack"

/** Iterations per benchmark; the baseline document reports median and p90 over these runs. */
const val ITERATIONS = 10

private const val MAP_READY_TIMEOUT_MS = 30_000L

/**
 * Trace section names emitted by the app (`MapTraceSections` in app `utils/MapUtils.kt`).
 * Duplicated on purpose: the benchmark must not depend on app code. Keep both in sync.
 */
object MapTrace {
    const val FETCH_GEOJSON = "MapData.fetchCountriesGeoJson"
    const val READ_GEOJSON = "MapData.readGeoJson"
    const val PARSE_GEOJSON = "MapData.parseGeoJson"
    const val HIT_TEST = "MapRepository.hitTest"
    const val LOAD_DATA = "MapViewModel.loadData"
    const val LOAD_COUNTRIES = "MapViewModel.loadData.countries"
    const val LOAD_GEOMETRIES = "MapViewModel.loadData.geometries"
    const val VISITED_UNION_BOUNDS = "MapViewModel.visitedUnionBounds"

    val startupSections = listOf(
        FETCH_GEOJSON, READ_GEOJSON, PARSE_GEOJSON,
        LOAD_DATA, LOAD_COUNTRIES, LOAD_GEOMETRIES, VISITED_UNION_BOUNDS,
    )
}

/** A missing section yields no measurement rather than a failure (benchmark-macro 1.4). */
@OptIn(ExperimentalMetricApi::class)
fun traceSectionMetrics(sections: List<String>): List<Metric> =
    sections.map { TraceSectionMetric(it, TraceSectionMetric.Mode.First) }

/**
 * Waits for the app's own "map ready" signal: the `map-ready` test tag (exposed as a resource id)
 * appears only once data is loaded and the opening cover is gone (see `MapScreenContent`).
 */
fun MacrobenchmarkScope.waitForMapReady(): UiObject2 {
    check(device.wait(Until.hasObject(By.res("map-ready")), MAP_READY_TIMEOUT_MS)) {
        "Map was not ready within $MAP_READY_TIMEOUT_MS ms"
    }
    return device.findObject(By.res("offline-map"))
        ?: error("devScreenshots map canvas (offline-map) not found")
}
