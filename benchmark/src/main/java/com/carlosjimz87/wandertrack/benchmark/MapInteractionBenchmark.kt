package com.carlosjimz87.wandertrack.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Frame timing on the ready map. Each iteration starts the app cold (setup, not measured) so the
 * gestures always begin from the same initial viewport and selection state.
 */
@RunWith(AndroidJUnit4::class)
class MapInteractionBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun panAndZoom() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.COLD,
        iterations = ITERATIONS,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            waitForMapReady()
        },
    ) {
        val map = waitForMapReady()
        map.setGestureMargin(device.displayWidth / 8)
        map.pinchOpen(0.6f, PINCH_SPEED)
        device.waitForIdle()
        map.swipe(Direction.LEFT, 0.5f, SWIPE_SPEED)
        map.swipe(Direction.UP, 0.3f, SWIPE_SPEED)
        map.swipe(Direction.RIGHT, 0.5f, SWIPE_SPEED)
        map.pinchClose(0.6f, PINCH_SPEED)
        device.waitForIdle()
    }

    /**
     * Tap on Italy in the initial Europe viewport (same point as the Maestro
     * `country-selection` flow) until the country sheet shows it. Covers the hit-test and the
     * camera animation to the selected country.
     */
    @Test
    fun selectCountry() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()) + traceSectionMetrics(listOf(MapTrace.HIT_TEST)),
        compilationMode = CompilationMode.None(),
        startupMode = StartupMode.COLD,
        iterations = ITERATIONS,
        setupBlock = {
            pressHome()
            startActivityAndWait()
            waitForMapReady()
        },
    ) {
        waitForMapReady()
        device.click((device.displayWidth * 0.45f).toInt(), (device.displayHeight * 0.52f).toInt())
        check(device.wait(Until.hasObject(By.text("Italy")), SELECTION_TIMEOUT_MS)) {
            "Country sheet for Italy did not appear"
        }
        device.waitForIdle()
    }

    private companion object {
        const val PINCH_SPEED = 2_000
        const val SWIPE_SPEED = 2_500
        const val SELECTION_TIMEOUT_MS = 10_000L
    }
}
