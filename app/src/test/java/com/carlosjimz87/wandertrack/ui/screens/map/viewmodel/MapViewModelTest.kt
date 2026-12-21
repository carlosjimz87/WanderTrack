@file:OptIn(ExperimentalCoroutinesApi::class)

package com.carlosjimz87.wandertrack.ui.screens.map.viewmodel

import androidx.lifecycle.ViewModelStore
import com.carlosjimz87.wandertrack.domain.models.map.City
import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.domain.repo.MapRepository
import com.carlosjimz87.wandertrack.domain.usecase.GetCountriesUseCase
import com.carlosjimz87.wandertrack.domain.usecase.GetCountryGeometriesUseCase
import com.carlosjimz87.wandertrack.domain.usecase.UpdateCountryVisitedUseCase
import com.carlosjimz87.wandertrack.ui.screens.map.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.model.visitedCityMarkers
import com.carlosjimz87.wandertrack.utils.MainDispatcherRule
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import kotlin.test.Test

class MapViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModelStore = ViewModelStore()
    private lateinit var viewModel: MapViewModel
    private lateinit var getCountriesUseCase: GetCountriesUseCase
    private lateinit var getCountryGeometriesUseCase: GetCountryGeometriesUseCase
    private lateinit var updateCountryVisitedUseCase: UpdateCountryVisitedUseCase
    private lateinit var mapRepository: MapRepository

    @Before
    fun setup() {
        getCountriesUseCase = mockk()
        getCountryGeometriesUseCase = mockk()
        updateCountryVisitedUseCase = mockk()
        mapRepository = mockk(relaxed = true)
        coEvery { updateCountryVisitedUseCase.executeWithCities(any(), any(), any(), any()) } just Runs

        coEvery { getCountriesUseCase.execute(any()) } returns listOf(
            Country(
                code = "US",
                name = "United States",
                continent = "North America",
                visited = true,
                cities = listOf(
                    City(
                        name = "New York",
                        latitude = 40.7128,
                        longitude = -74.0060,
                        visited = true
                    ),
                    City(
                        name = "Los Angeles",
                        latitude = 34.0522,
                        longitude = -118.2437,
                        visited = false
                    )
                )
            ),
            Country(
                code = "FR",
                name = "France",
                continent = "Europe",
                visited = false,
                cities = listOf(
                    City(name = "Paris", latitude = 48.8566, longitude = 2.3522, visited = false)
                )
            )
        )

        coEvery { getCountryGeometriesUseCase.execute() } returns mapOf(
            "US" to CountryGeometry(polygons = listOf(listOf(LatLng(0.0, 0.0)))),
            "FR" to CountryGeometry(polygons = listOf(listOf(LatLng(1.0, 1.0))))
        )

        viewModel = MapViewModel(
            userId = "testUser",
            getCountriesUseCase = getCountriesUseCase,
            getCountryGeometriesUseCase = getCountryGeometriesUseCase,
            updateCountryVisitedUseCase = updateCountryVisitedUseCase,
            mapRepo = mapRepository,
            ioDispatcher = mainDispatcherRule.testDispatcher,
            computationDispatcher = mainDispatcherRule.testDispatcher,
        )
        viewModelStore.put("map", viewModel)
    }

    @After
    fun clearViewModels() = viewModelStore.clear()

    @Test
    fun `loadData sets countries and visited states correctly`() = runTest {
        val st = viewModel.uiState.first { !it.isLoading }
        advanceUntilIdle()

        assertEquals(2, st.countries.size)
        assertTrue("US" in st.visitedCountryCodes, "US debe estar visitado")
        assertFalse("FR" in st.visitedCountryCodes, "FR no debe estar visitado")
    }

    @Test
    fun `retryLoad clears error reloads data and exits loading state`() = runTest {
        val retryCountriesUseCase = mockk<GetCountriesUseCase>()
        val retryResult = CompletableDeferred<List<Country>>()
        var calls = 0
        coEvery { retryCountriesUseCase.execute("retryUser") } coAnswers {
            calls++
            if (calls == 1) throw IllegalStateException("offline")
            retryResult.await()
        }

        val retryViewModel = MapViewModel(
            userId = "retryUser",
            getCountriesUseCase = retryCountriesUseCase,
            getCountryGeometriesUseCase = getCountryGeometriesUseCase,
            updateCountryVisitedUseCase = updateCountryVisitedUseCase,
            mapRepo = mapRepository,
            ioDispatcher = mainDispatcherRule.testDispatcher,
            computationDispatcher = mainDispatcherRule.testDispatcher,
        )
        viewModelStore.put("retry", retryViewModel)

        val failed = retryViewModel.uiState.first { !it.isLoading && it.loadErrorMessage == "offline" }
        assertEquals("offline", failed.loadErrorMessage)

        retryViewModel.retryLoad()
        val retrying = retryViewModel.uiState.first { it.isLoading && it.loadErrorMessage == null }
        assertTrue(retrying.isLoading)
        assertEquals(null, retrying.loadErrorMessage)

        retryResult.complete(
            listOf(Country(code = "ES", name = "Spain", continent = "Europe", visited = false, cities = emptyList()))
        )
        val recovered = retryViewModel.uiState.first { !it.isLoading && it.countries.any { country -> country.code == "ES" } }
        assertEquals(listOf("ES"), recovered.countries.map { it.code })
        assertEquals(null, recovered.loadErrorMessage)
        coVerify(exactly = 2) { retryCountriesUseCase.execute("retryUser") }
    }

    @Test
    fun `toggleCountryVisited adds and removes correctly`() = runTest {
        coEvery { updateCountryVisitedUseCase.execute(any(), any(), any()) } just Runs

        // Asegúrate de partir de estado estable
        viewModel.uiState.first { !it.isLoading }

        viewModel.toggleCountryVisited("FR")
        advanceUntilIdle()
        // La actualización de UI es optimista/sincrónica; persistencia es en IO
        val st1 = viewModel.uiState.value
        assertTrue("FR" in st1.visitedCountryCodes, "FR debe añadirse a visitados")

        viewModel.toggleCountryVisited("FR")
        advanceUntilIdle()
        val st2 = viewModel.uiState.value
        assertFalse("FR" in st2.visitedCountryCodes, "FR debe eliminarse de visitados")
    }

    @Test
    fun `toggleCityVisited updates visitedCities and country state`() = runTest {
        coEvery { updateCountryVisitedUseCase.execute(any(), any(), any()) } just Runs

        // Espera a fin de carga
        viewModel.uiState.first { !it.isLoading }

        // Marcar Paris visitada → FR debería pasar a visitado
        viewModel.toggleCityVisited("FR", "Paris")
        advanceUntilIdle()
        var st = viewModel.uiState.value

        assertTrue(
            "FR" in st.visitedCountryCodes,
            "FR debe marcarse como visitado por ciudad visitada",
        )
        val parisVisited = st.countries
            .first { it.code == "FR" }
            .cities.first { it.name == "Paris" }
            .visited
        assertTrue(parisVisited,"Paris debe estar visitada")

        // Desmarcar Paris → FR vuelve a no visitado
        viewModel.toggleCityVisited("FR", "Paris")
        advanceUntilIdle()
        st = viewModel.uiState.value
        assertFalse(
            "FR" in st.visitedCountryCodes,
            "FR debe salir de visitados al no quedar ciudades",
        )
    }

    @Test
    fun `selected rows markers and country control follow the existing callbacks including reselection`() = runTest {
        coEvery { updateCountryVisitedUseCase.execute(any(), any(), any()) } just Runs
        viewModel.uiState.first { !it.isLoading }
        val point = LatLng(48.8566, 2.3522)
        every { mapRepository.getCountryCodeFromLatLng(point) } returns "FR"
        viewModel.onMapClick(point).join()
        assertFalse(viewModel.uiState.value.toScreenUiState().selectedCountry!!.visited)

        viewModel.toggleCityVisited("FR", "Paris")
        advanceUntilIdle()
        val marked = viewModel.uiState.value.toScreenUiState().selectedCountry!!
        assertTrue(marked.visited)
        assertTrue(marked.cities.single().visited)
        assertEquals(listOf("Paris"), marked.visitedCityMarkers.map { it.name })
        assertEquals(48.8566, marked.visitedCityMarkers.single().latitude!!, 0.00001)

        viewModel.toggleCountryVisited("FR")
        assertEquals("FR", viewModel.uiState.value.pendingUnmarkCode)
        viewModel.confirmUnmark(keepCities = false)
        advanceUntilIdle()
        viewModel.onMapClick(point).join()
        val cleared = viewModel.uiState.value.toScreenUiState().selectedCountry!!
        assertFalse(cleared.visited)
        assertFalse(cleared.cities.single().visited)
        assertTrue(cleared.visitedCityMarkers.isEmpty())

        viewModel.toggleCountryVisited("FR")
        advanceUntilIdle()
        val countryOnly = viewModel.uiState.value.toScreenUiState().selectedCountry!!
        assertTrue(countryOnly.visited)
        assertTrue(countryOnly.visitedCityMarkers.isEmpty())
        viewModel.toggleCityVisited("FR", "Paris")
        advanceUntilIdle()
        viewModel.toggleCityVisited("FR", "Paris")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.toScreenUiState().selectedCountry!!.visited)
        assertTrue(viewModel.uiState.value.toScreenUiState().selectedCountry!!.visitedCityMarkers.isEmpty())
        advanceUntilIdle()
        coVerify(exactly = 2) { updateCountryVisitedUseCase.executeWithCities("testUser", "FR", true, setOf("Paris")) }
        coVerify(exactly = 2) { updateCountryVisitedUseCase.executeWithCities("testUser", "FR", false, emptySet()) }
        coVerify(exactly = 0) { updateCountryVisitedUseCase.execute("testUser", "FR", false) }
        coVerify(exactly = 1) { updateCountryVisitedUseCase.executeWithCities("testUser", "FR", true, null) }
    }

    @Test
    fun `notifyUserMovedMap sets camera position`() = runTest {
        viewModel.uiState.first { !it.isLoading }

        val position = CameraPosition(LatLng(0.0, 0.0), 5f, 0f, 0f)
        viewModel.notifyUserMovedMap(position)
        val st = viewModel.uiState.value
        assertEquals(position, st.lastCameraPosition)
    }

    @Test
    fun `resolveCountryFromLatLng sets selectedCountry and returns bounds`() = runTest {
        viewModel.uiState.first { !it.isLoading }
        advanceUntilIdle()

        val latLng = LatLng(0.0, 0.0)
        every { mapRepository.getCountryCodeFromLatLng(latLng) } returns "US"
        every { mapRepository.getCountryBounds() } returns mapOf(
            "US" to LatLngBounds(LatLng(0.0, 0.0), LatLng(1.0, 1.0))
        )

        val bounds = viewModel.resolveCountryFromLatLng(latLng)
        runCurrent() // drena cualquier post-actualización

        val st = viewModel.uiState.value
        assertEquals("US", st.selectedCountry?.code)
        assertNotNull(bounds)
    }

    @Test
    fun `getVisitedCountriesCenterAndBounds returns valid data`() = runTest {
        viewModel.uiState.first { !it.isLoading }
        advanceUntilIdle()

        every { mapRepository.getCountryGeometries() } returns mapOf(
            "US" to CountryGeometry(polygons = listOf(listOf(LatLng(0.0, 0.0)))),
            "FR" to CountryGeometry(polygons = listOf(listOf(LatLng(1.0, 1.0))))
        )

        val result = viewModel.getVisitedCountriesCenterAndBounds()
        advanceUntilIdle()

        assertNotNull(result)
        assertEquals(0.0, result!!.first.latitude, 0.001)
    }
    @Test
    fun `search matches country names ignoring case and whitespace and selection clears query`() = runTest {
        advanceUntilIdle()
        viewModel.updateSearchQuery("  fRa  ")
        assertEquals(listOf("France"), viewModel.uiState.value.toScreenUiState().searchResults.map { it.name })
        viewModel.selectCountry("FR")
        assertEquals("FR", viewModel.uiState.value.selectedCountry?.code)
        assertEquals("", viewModel.uiState.value.searchQuery)
        assertEquals(1L, viewModel.uiState.value.selectionRequest)
        viewModel.selectCountry("FR")
        assertEquals(2L, viewModel.uiState.value.selectionRequest)
        viewModel.updateSearchQuery("No such country")
        assertTrue(viewModel.uiState.value.toScreenUiState().searchResults.isEmpty())
        viewModel.updateSearchQuery("   ")
        assertTrue(viewModel.uiState.value.toScreenUiState().searchResults.isEmpty())
    }

    @Test
    fun `cancel unmark keeps country cities selection and persistence unchanged`() = runTest {
        advanceUntilIdle()
        viewModel.selectCountry("US")
        val before = viewModel.uiState.value
        viewModel.toggleCountryVisited("US")
        assertEquals("US", viewModel.uiState.value.pendingUnmarkCode)
        assertTrue("US" in viewModel.uiState.value.visitedCountryCodes)
        viewModel.cancelUnmark()
        assertEquals(before, viewModel.uiState.value)
        coVerify(exactly = 0) { updateCountryVisitedUseCase.executeWithCities(any(), any(), any(), any()) }
    }

    @Test
    fun `keep cities unmarks only country and undo restores country after reselection`() = runTest {
        advanceUntilIdle()
        viewModel.selectCountry("US")
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = true)
        advanceUntilIdle()
        viewModel.selectCountry("FR")
        viewModel.selectCountry("US")
        val state = viewModel.uiState.value
        assertFalse(state.toScreenUiState().selectedCountry!!.visited)
        assertEquals(setOf("New York"), state.visitedCities["US"])
        assertEquals(listOf("New York"), state.toScreenUiState().selectedCountry!!.visitedCityMarkers.map { it.name })
        assertEquals("United States", state.removal!!.name)
        assertEquals(null, state.removal.removedCities)
        coVerify { updateCountryVisitedUseCase.executeWithCities("testUser", "US", false, null) }
        viewModel.undoRemoval(state.removal.id)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.toScreenUiState().selectedCountry!!.visited)
        assertEquals(setOf("New York"), viewModel.uiState.value.visitedCities["US"])
        assertEquals(null, viewModel.uiState.value.removal)
        coVerify { updateCountryVisitedUseCase.executeWithCities("testUser", "US", true, null) }
    }

    @Test
    fun `delete cities and undo restore all modified visits without affecting other countries`() = runTest {
        advanceUntilIdle()
        viewModel.selectCountry("US")
        val before = viewModel.uiState.value
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = false)
        advanceUntilIdle()
        val removal = viewModel.uiState.value.removal!!
        assertFalse("US" in viewModel.uiState.value.visitedCountryCodes)
        assertTrue(viewModel.uiState.value.visitedCities["US"].orEmpty().isEmpty())
        assertTrue(viewModel.uiState.value.toScreenUiState().selectedCountry!!.visitedCityMarkers.isEmpty())
        assertEquals(setOf("New York"), removal.removedCities)
        coVerify { updateCountryVisitedUseCase.executeWithCities("testUser", "US", false, emptySet()) }
        viewModel.undoRemoval(removal.id)
        advanceUntilIdle()
        assertEquals(before.visitedCountryCodes, viewModel.uiState.value.visitedCountryCodes)
        assertEquals(before.visitedCities, viewModel.uiState.value.visitedCities)
        assertEquals(before.selectedCountry, viewModel.uiState.value.selectedCountry)
        coVerify { updateCountryVisitedUseCase.executeWithCities("testUser", "US", true, setOf("New York")) }
    }

    @Test
    fun `country without city visits needs no confirmation and can be undone`() = runTest {
        advanceUntilIdle()
        viewModel.toggleCountryVisited("FR")
        advanceUntilIdle()
        viewModel.toggleCountryVisited("FR")
        assertEquals(null, viewModel.uiState.value.pendingUnmarkCode)
        advanceUntilIdle()
        assertFalse("FR" in viewModel.uiState.value.visitedCountryCodes)
        val removal = viewModel.uiState.value.removal!!
        viewModel.undoRemoval(removal.id)
        advanceUntilIdle()
        assertTrue("FR" in viewModel.uiState.value.visitedCountryCodes)
        assertTrue(viewModel.uiState.value.visitedCities["FR"].orEmpty().isEmpty())
    }

    @Test
    fun `failed atomic removal restores visits and does not announce success`() = runTest {
        advanceUntilIdle()
        val before = viewModel.uiState.value
        coEvery { updateCountryVisitedUseCase.executeWithCities(any(), any(), any(), any()) } throws IllegalStateException("write failed")
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = false)
        advanceUntilIdle()
        assertEquals(before.visitedCountryCodes, viewModel.uiState.value.visitedCountryCodes)
        assertEquals(before.visitedCities, viewModel.uiState.value.visitedCities)
        assertEquals(null, viewModel.uiState.value.removal)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSavingVisits)
    }

    @Test
    fun `failed undo retains token for retry and unmarked state`() = runTest {
        advanceUntilIdle()
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = false)
        advanceUntilIdle()
        val removal = viewModel.uiState.value.removal!!
        coEvery { updateCountryVisitedUseCase.executeWithCities(any(), any(), true, any()) } throws IllegalStateException("write failed")
        viewModel.undoRemoval(removal.id)
        advanceUntilIdle()
        assertFalse("US" in viewModel.uiState.value.visitedCountryCodes)
        assertTrue(viewModel.uiState.value.visitedCities["US"].orEmpty().isEmpty())
        assertEquals(removal.code, viewModel.uiState.value.removal?.code)
        assertEquals(removal.removedCities, viewModel.uiState.value.removal?.removedCities)
        assertTrue(viewModel.uiState.value.removal!!.id > removal.id)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `visit mutation preserves camera and explicit selection request`() = runTest {
        advanceUntilIdle()
        viewModel.selectCountry("US")
        val camera = CameraPosition(LatLng(37.0, -95.0), 4f, 20f, 0f)
        viewModel.notifyUserMovedMap(camera)
        val request = viewModel.uiState.value.selectionRequest
        viewModel.toggleCityVisited("US", "Los Angeles")
        advanceUntilIdle()
        assertEquals(camera, viewModel.uiState.value.lastCameraPosition)
        assertEquals(request, viewModel.uiState.value.selectionRequest)
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = true)
        advanceUntilIdle()
        assertEquals(camera, viewModel.uiState.value.lastCameraPosition)
        assertEquals(request, viewModel.uiState.value.selectionRequest)
    }

    @Test
    fun `undo merges removed cities with a later city visit`() = runTest {
        advanceUntilIdle()
        viewModel.toggleCountryVisited("US")
        viewModel.confirmUnmark(keepCities = false)
        advanceUntilIdle()
        val removal = viewModel.uiState.value.removal!!
        viewModel.toggleCityVisited("US", "Los Angeles")
        // Undo is queued if a city write is still being saved.
        viewModel.undoRemoval(removal.id)
        advanceUntilIdle()
        assertEquals(setOf("New York", "Los Angeles"), viewModel.uiState.value.visitedCities["US"])
        assertTrue("US" in viewModel.uiState.value.visitedCountryCodes)
        assertEquals(null, viewModel.uiState.value.removal)
        coVerify { updateCountryVisitedUseCase.executeWithCities("testUser", "US", true, setOf("New York", "Los Angeles")) }
    }

}
