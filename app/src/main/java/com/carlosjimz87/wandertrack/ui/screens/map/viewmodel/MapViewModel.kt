package com.carlosjimz87.wandertrack.ui.screens.map.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carlosjimz87.wandertrack.domain.models.map.Country
import com.carlosjimz87.wandertrack.domain.repo.MapRepository
import com.carlosjimz87.wandertrack.domain.usecase.GetCountriesUseCase
import com.carlosjimz87.wandertrack.domain.usecase.GetCountryGeometriesUseCase
import com.carlosjimz87.wandertrack.domain.usecase.UpdateCountryVisitedUseCase
import com.carlosjimz87.wandertrack.utils.getCountryByCode
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.carlosjimz87.wandertrack.ui.screens.map.state.MapUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.first
import androidx.tracing.trace
import androidx.tracing.traceAsync
import com.carlosjimz87.wandertrack.utils.MapTraceSections
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModel(
    private val userId: String,
    private val getCountriesUseCase: GetCountriesUseCase,
    private val getCountryGeometriesUseCase: GetCountryGeometriesUseCase,
    private val updateCountryVisitedUseCase: UpdateCountryVisitedUseCase,
    private val mapRepo: MapRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    /** Distinguishes overlapping async trace sections when a load is retried. */
    private val loadTraceCookie = AtomicInteger()

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
        observeVisitedUnion()
    }

    fun retryLoad() = loadData()

    private fun loadData() {
        if (userId.isBlank()) return

        viewModelScope.launch(ioDispatcher) {
            val traceCookie = loadTraceCookie.incrementAndGet()
            traceAsync(MapTraceSections.LOAD_DATA, traceCookie) {
                _uiState.update { it.copy(isLoading = true, loadErrorMessage = null) }
                try {
                    val allCountries = traceAsync(MapTraceSections.LOAD_COUNTRIES, traceCookie) {
                        getCountriesUseCase.execute(userId)
                    }
                    val visitedCountryCodes = allCountries
                        .filter { it.visited }
                        .mapTo(mutableSetOf()) { it.code }
                    val visitedCities = allCountries.associate { country ->
                        country.code to country.cities
                            .filter { it.visited }
                            .mapTo(mutableSetOf()) { it.name }
                    }
                    val countryBorders = traceAsync(MapTraceSections.LOAD_GEOMETRIES, traceCookie) {
                        getCountryGeometriesUseCase.execute()
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            countries = allCountries,
                            visitedCountryCodes = visitedCountryCodes,
                            visitedCities = visitedCities,
                            countryBorders = countryBorders
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, loadErrorMessage = e.message ?: "Could not load countries") }
                }
            }
        }
    }

    private fun observeVisitedUnion() = viewModelScope.launch {
        uiState
            .map { it.visitedCountryCodes to it.countryBorders }
            .distinctUntilChanged()
            .mapLatest { (codes, borders) ->
                withContext(computationDispatcher) {
                    trace(MapTraceSections.VISITED_UNION_BOUNDS) {
                        if (codes.isEmpty()) return@trace null
                        val allPoints = codes.flatMap { borders[it]?.polygons?.flatten().orEmpty() }
                        if (allPoints.isEmpty()) return@trace null

                        val bounds = LatLngBounds.builder().apply {
                            allPoints.forEach { include(it) }
                        }.build()
                        val center = LatLng(
                            allPoints.map { it.latitude }.average(),
                            allPoints.map { it.longitude }.average()
                        )
                        center to bounds
                    }
                }
            }
            .collect { result ->
                _uiState.update {
                    it.copy(
                        visitedUnionCenter = result?.first,
                        visitedUnionBounds = result?.second
                    )
                }
            }
    }

    private var nextRemovalId = 0L

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCountry(code: String) {
        _uiState.update { state ->
            val country = state.countries.find { it.code == code } ?: return@update state
            state.copy(
                selectedCountry = country.copy(visited = code in state.visitedCountryCodes),
                searchQuery = "",
                selectionRequest = state.selectionRequest + 1,
            )
        }
    }

    fun toggleCountryVisited(code: String) {
        val state = _uiState.value
        if (state.isSavingVisits || state.pendingUnmarkCode != null) return
        if (code in state.visitedCountryCodes && state.visitedCities[code].orEmpty().isNotEmpty()) {
            _uiState.update { it.copy(pendingUnmarkCode = code) }
        } else {
            changeCountry(code, visited = code !in state.visitedCountryCodes, cities = null)
        }
    }

    fun cancelUnmark() {
        _uiState.update { it.copy(pendingUnmarkCode = null) }
    }

    fun confirmUnmark(keepCities: Boolean) {
        val code = _uiState.value.pendingUnmarkCode ?: return
        _uiState.update { it.copy(pendingUnmarkCode = null) }
        changeCountry(code, visited = false, cities = if (keepCities) null else emptySet())
    }

    fun dismissRemoval(id: Long) {
        _uiState.update { if (it.removal?.id == id) it.copy(removal = null) else it }
    }

    fun dismissVisitError() { _uiState.update { it.copy(errorMessage = null) } }

    fun undoRemoval(id: Long) {
        val removal = _uiState.value.removal?.takeIf { it.id == id } ?: return
        if (_uiState.value.isSavingVisits) {
            viewModelScope.launch {
                uiState.first { !it.isSavingVisits }
                undoRemoval(id)
            }
            return
        }
        // Preserve any later city edits: Undo adds back only the cities this removal deleted.
        val cities = removal.removedCities?.let { it + _uiState.value.visitedCities[removal.code].orEmpty() }
        changeCountry(removal.code, visited = true, cities = cities, undo = true)
    }

    private fun changeCountry(code: String, visited: Boolean, cities: Set<String>?, undo: Boolean = false) {
        val before = _uiState.value
        val country = before.countries.find { it.code == code } ?: return
        if (before.isSavingVisits) return
        val oldCities = before.visitedCities[code].orEmpty()
        _uiState.update {
            it.withVisits(code, visited, cities ?: oldCities).copy(isSavingVisits = true, errorMessage = null)
        }
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) {
                    updateCountryVisitedUseCase.executeWithCities(userId, code, visited, cities)
                }
                _uiState.update {
                    it.copy(isSavingVisits = false, removal = when {
                        !visited -> com.carlosjimz87.wandertrack.ui.screens.map.state.CountryRemoval(
                            ++nextRemovalId, code, country.name, if (cities != null) oldCities - cities else null,
                        )
                        undo || it.removal?.code == code -> null
                        else -> it.removal
                    })
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.withVisits(code, code in before.visitedCountryCodes, oldCities)
                        .copy(
                            isSavingVisits = false,
                            errorMessage = "Could not save your visits. Please try again.",
                            removal = if (undo) it.removal?.copy(id = ++nextRemovalId) else it.removal,
                        )
                }
            }
        }
    }

    fun toggleCityVisited(countryCode: String, cityName: String) {
        val before = _uiState.value
        if (before.isSavingVisits || before.pendingUnmarkCode != null) return
        val country = before.countries.find { it.code == countryCode } ?: return
        if (country.cities.none { it.name == cityName }) return
        val oldCities = before.visitedCities[countryCode].orEmpty()
        val nowVisited = cityName !in oldCities
        val cities = if (nowVisited) oldCities + cityName else oldCities - cityName
        val visited = when {
            nowVisited -> true
            cities.isEmpty() -> false
            else -> countryCode in before.visitedCountryCodes
        }
        _uiState.update { it.withVisits(countryCode, visited, cities).copy(isSavingVisits = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                // The same atomic operation keeps the existing city-driven country flag in sync.
                withContext(ioDispatcher) {
                    updateCountryVisitedUseCase.executeWithCities(userId, countryCode, visited, cities)
                }
                _uiState.update { it.copy(isSavingVisits = false) }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.withVisits(countryCode, countryCode in before.visitedCountryCodes, oldCities)
                        .copy(isSavingVisits = false, errorMessage = "Could not save your visits. Please try again.")
                }
            }
        }
    }

    private fun MapUiState.withVisits(code: String, visited: Boolean, cities: Set<String>): MapUiState {
        fun Country.updated() = if (this.code == code) copy(
            visited = visited, cities = this.cities.map { it.copy(visited = it.name in cities) },
        ) else this
        return copy(
            countries = countries.map { it.updated() },
            selectedCountry = selectedCountry?.updated(),
            visitedCountryCodes = if (visited) visitedCountryCodes + code else visitedCountryCodes - code,
            visitedCities = if (cities.isEmpty()) visitedCities - code else visitedCities + (code to cities),
        )
    }

    fun notifyUserMovedMap(position: CameraPosition) {
        _uiState.update { it.copy(lastCameraPosition = position) }
    }

    suspend fun resolveCountryFromLatLng(latLng: LatLng): LatLngBounds? {
        return withContext(ioDispatcher) {
            val code = mapRepo.getCountryCodeFromLatLng(latLng)

            if (code == null) {
                _uiState.update { it.copy(selectedCountry = null) }
                return@withContext null
            }

            val fullCountry = getCountryByCode(_uiState.value.countries, code) ?: return@withContext null

            val isVisited = _uiState.value.visitedCountryCodes.contains(fullCountry.code)

            _uiState.update { it.copy(selectedCountry = fullCountry.copy(visited = isVisited)) }

            mapRepo.getCountryBounds()[code]
        }
    }

    fun isSameCountrySelected(latLng: LatLng): Boolean {
        val code = mapRepo.getCountryCodeFromLatLng(latLng)
        return uiState.value.selectedCountry?.code?.equals(code, ignoreCase = true) == true
    }

    suspend fun getVisitedCountriesCenterAndBounds(): Pair<LatLng, LatLngBounds>? = withContext(ioDispatcher) {
        val codes = _uiState.value.visitedCountryCodes
        if (codes.isEmpty()) return@withContext null

        val allPoints = codes.flatMap {
            mapRepo.getCountryGeometries()[it]?.polygons?.flatten().orEmpty()
        }
        if (allPoints.isEmpty()) return@withContext null

        val bounds = LatLngBounds.builder().apply {
            allPoints.forEach { include(it) }
        }.build()

        val center = LatLng(
            allPoints.map { it.latitude }.average(),
            allPoints.map { it.longitude }.average()
        )
        center to bounds
    }

    fun onMapClick(latLng: LatLng) = viewModelScope.launch(computationDispatcher) {
        _uiState.update { it.copy(isResolvingTap = true, errorMessage = null) }
        try {
            val code = mapRepo.getCountryCodeFromLatLng(latLng)
            if (code == null) {
                _uiState.update { it.copy(selectedCountry = null, isResolvingTap = false) }
                return@launch
            }

            val snapshot = _uiState.value
            val fullCountry = getCountryByCode(snapshot.countries, code)
            if (fullCountry == null) {
                _uiState.update { it.copy(selectedCountry = null, isResolvingTap = false) }
                return@launch
            }

            val isVisited = snapshot.visitedCountryCodes.contains(fullCountry.code)

            _uiState.update {
                it.copy(
                    selectedCountry = fullCountry.copy(visited = isVisited),
                    searchQuery = "",
                    selectionRequest = it.selectionRequest + 1,
                    isResolvingTap = false
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isResolvingTap = false, errorMessage = e.message) }
        }
    }
}
