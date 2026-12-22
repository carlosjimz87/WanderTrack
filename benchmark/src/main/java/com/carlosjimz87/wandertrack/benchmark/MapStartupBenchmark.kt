package com.carlosjimz87.wandertrack.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold start until the map is ready.
 *
 * - `timeToInitialDisplayMs`: first frame of `MainActivity`.
 * - `timeToFullDisplayMs`: `reportFullyDrawn()`, issued by `ReportDrawnWhen { !coverMap }` in
 *   `MapScreenContent` — the same condition that removes the opening cover (map ready).
 * - `<section>FirstMs`: duration of the geometry read/parse and `loadData` trace sections.
 *
 * `CompilationMode.None()` models a fresh install without ahead-of-time compiled code.
 */
@RunWith(AndroidJUnit4::class)
class MapStartupBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun coldStartToMapReady() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(StartupTimingMetric()) + traceSectionMetrics(MapTrace.startupSections),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.COLD,
        iterations = ITERATIONS,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        waitForMapReady()
    }
}
