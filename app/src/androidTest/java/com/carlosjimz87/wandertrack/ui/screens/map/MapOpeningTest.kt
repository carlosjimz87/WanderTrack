package com.carlosjimz87.wandertrack.ui.screens.map

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.platform.app.InstrumentationRegistry
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Real Maps SDK tests. Requires a valid local Maps key and an already running device.
 * Data is supplied in memory; no login, backend reads or writes are performed.
 */
class MapOpeningTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var state by mutableStateOf(MapScreenUiState())
    private lateinit var camera: CameraPositionState
    private val borders = mapOf(
        "JP" to CountryGeometry(listOf(listOf(LatLng(31.0, 130.0), LatLng(45.0, 145.0), LatLng(31.0, 145.0)))),
        "FR" to CountryGeometry(listOf(listOf(LatLng(43.0, -4.0), LatLng(50.0, 8.0), LatLng(43.0, 8.0)))),
    )

    private fun open(initialPosition: CameraPosition? = null) {
        state = MapScreenUiState(lastCameraPosition = initialPosition)
        compose.setContent {
            camera = rememberCameraPositionState {
                position = initialPosition ?: CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
            }
            WanderTrackTheme {
                MapScreenContent(
                    uiState = state, onProfileClick = {}, onRetryLoad = {}, onMapClick = {},
                    onUserMove = {}, isSameCountrySelected = { false },
                    onToggleCityVisited = { _, _ -> }, onToggleCountryVisited = {},
                    cameraPositionState = camera,
                )
            }
        }
        compose.onNodeWithTag("map-loading").assertIsDisplayed()
        compose.onNodeWithTag("map-ready").assertDoesNotExist()
    }

    private fun awaitReady() {
        compose.waitUntil(60_000) { compose.onAllNodesWithTag("map-ready").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("map-loading").assertDoesNotExist()
        compose.onNodeWithTag("map-load-error").assertDoesNotExist()
    }

    private fun screenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val dir = File(instrumentation.targetContext.filesDir, "map-opening-evidence").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use {
            instrumentation.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test fun visitedBoundsAreFinalWhenLoadingDisappearsAndGesturesRemainAvailable() {
        open()
        screenshot("01-data-loading")
        compose.runOnIdle { state = state.copy(isLoading = false, visitedCountryCodes = setOf("JP"), countryBorders = borders) }
        awaitReady()
        val finalPosition = camera.position
        assertEquals(38.0, finalPosition.target.latitude, 1.0)
        assertEquals(137.5, finalPosition.target.longitude, 1.0)
        assertTrue(finalPosition.zoom > 2f)
        screenshot("02-japan-ready")
        Thread.sleep(1500) // Observe the actual SDK, beyond any follow-up animation.
        compose.runOnIdle { assertEquals(finalPosition, camera.position) }
        screenshot("03-japan-still-ready")
        compose.onNodeWithTag("map-ready").performTouchInput { swipeLeft() }
        compose.waitUntil(10_000) { camera.position != finalPosition && !camera.isMoving }
        val panned = camera.position
        compose.runOnIdle { state = state.copy(visitedCountryCodes = setOf("FR", "JP")) }
        Thread.sleep(1000)
        compose.runOnIdle { assertEquals(panned, camera.position) }
        compose.onNodeWithTag("map-loading").assertDoesNotExist()
        // Explicit selection must still frame after initial readiness.
        compose.runOnIdle {
            state = state.copy(selectedCountry = CountrySheetUiModel("FR", "France", true, emptyList()), selectionRequest = 1)
        }
        compose.waitUntil(10_000) { camera.position.target.longitude in -4.0..8.0 && !camera.isMoving }
        compose.onNodeWithTag("map-loading").assertDoesNotExist()
        screenshot("04-selection-after-gesture")
    }

    @Test fun emptyAtlasUsesRenderedDefaultViewportWithoutRelocation() {
        open()
        compose.runOnIdle { state = state.copy(isLoading = false) }
        awaitReady()
        val revealed = camera.position
        assertNear(LatLng(0.0, 0.0), revealed.target)
        // The SDK may raise the default zoom to fit the world to the viewport; it does so before reveal.
        screenshot("05-empty-ready")
        Thread.sleep(1500)
        compose.runOnIdle { assertEquals(revealed, camera.position) }
    }

    @Test fun visitedCountryWithoutGeometryDoesNotWaitForBoundsForever() {
        open()
        compose.runOnIdle { state = state.copy(isLoading = false, visitedCountryCodes = setOf("XX")) }
        awaitReady()
        assertNear(LatLng(0.0, 0.0), camera.position.target)
    }

    @Test fun initialSelectedCountryHasNoSecondAnimationAfterReveal() {
        open()
        compose.runOnIdle {
            state = state.copy(isLoading = false, countryBorders = borders,
                selectedCountry = CountrySheetUiModel("FR", "France", true, emptyList()))
        }
        awaitReady()
        val finalPosition = camera.position
        assertEquals(2.0, finalPosition.target.longitude, 1.0)
        screenshot("06-selected-ready")
        Thread.sleep(1500)
        compose.runOnIdle { assertEquals(finalPosition, camera.position) }
    }

    @Test fun restoredCameraSurvivesOpeningWithVisitedCountries() {
        val restored = CameraPosition.fromLatLngZoom(LatLng(12.0, 24.0), 6f)
        open(restored)
        compose.runOnIdle { state = state.copy(isLoading = false, visitedCountryCodes = setOf("JP"), countryBorders = borders) }
        awaitReady()
        assertNear(restored.target, camera.position.target)
        assertEquals(restored.zoom, camera.position.zoom, 0.01f)
    }

    private fun assertNear(expected: LatLng, actual: LatLng) {
        assertEquals(expected.latitude, actual.latitude, 1e-6)
        assertEquals(expected.longitude, actual.longitude, 1e-6)
    }
}
