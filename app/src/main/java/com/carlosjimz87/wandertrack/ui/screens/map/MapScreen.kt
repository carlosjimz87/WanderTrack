package com.carlosjimz87.wandertrack.ui.screens.map

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.BuildConfig
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.bottomsheet.CountryBottomSheetContent
import com.carlosjimz87.wandertrack.ui.composables.map.AtlasSummarySheet
import com.carlosjimz87.wandertrack.ui.composables.map.MapCanvas
import com.carlosjimz87.wandertrack.ui.composables.map.MapDataStatus
import com.carlosjimz87.wandertrack.ui.composables.map.MapSearchField
import com.carlosjimz87.wandertrack.ui.composables.map.MapSelectionSummary
import com.carlosjimz87.wandertrack.ui.composables.map.ProfileIconButton
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityFilter
import com.carlosjimz87.wandertrack.ui.screens.map.model.visitedCityMarkers
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    userId: String,
    onProfileClick: () -> Unit,
) {
    val viewModel: MapViewModel = koinViewModel { parametersOf(userId) }
    val uiState by viewModel.uiState.collectAsState()

    MapScreenContent(
        uiState = uiState.toScreenUiState(),
        onProfileClick = onProfileClick,
        onRetryLoad = viewModel::retryLoad,
        onMapClick = { viewModel.onMapClick(it) },
        onUserMove = viewModel::notifyUserMovedMap,
        isSameCountrySelected = viewModel::isSameCountrySelected,
        onToggleCityVisited = viewModel::toggleCityVisited,
        onToggleCountryVisited = viewModel::toggleCountryVisited,
    )
}

/** Compose screen layer: owns presentation state and forwards business actions through callbacks. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MapScreenContent(
    uiState: MapScreenUiState,
    onProfileClick: () -> Unit,
    onRetryLoad: () -> Unit,
    onMapClick: (LatLng) -> Unit,
    onUserMove: (CameraPosition) -> Unit,
    isSameCountrySelected: (LatLng) -> Boolean,
    onToggleCityVisited: (countryCode: String, cityName: String) -> Unit,
    onToggleCountryVisited: (countryCode: String) -> Unit,
    initiallyExpandedCities: Boolean = false,
    initialCityFilter: CityFilter = CityFilter.All,
) {

    var citiesExpanded by rememberSaveable(uiState.selectedCountry?.code) { mutableStateOf(initiallyExpandedCities) }
    val scope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = if (isPreview && uiState.selectedCountry != null) {
                SheetValue.Expanded
            } else {
                SheetValue.PartiallyExpanded
            }
        )
    )

    val cameraPositionState = rememberCameraPositionState {
        position = uiState.lastCameraPosition
            ?: CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    }

    var hasCenteredOnVisited by remember { mutableStateOf(false) }

    // Zoom inicial a la unión de países visitados
    LaunchedEffect(uiState.visitedUnionBounds) {
        if (BuildConfig.OFFLINE_MAP || isPreview) return@LaunchedEffect
        val bounds = uiState.visitedUnionBounds ?: return@LaunchedEffect
        if (!hasCenteredOnVisited) {
            cameraPositionState.move(CameraUpdateFactory.newLatLngBounds(bounds, 100))
            hasCenteredOnVisited = true
        }
    }

    val density = LocalDensity.current
    var atlasSheetHeight by remember { mutableStateOf(0.dp) }
    var countrySheetHeight by remember { mutableStateOf(260.dp) }
    var compactSheetHeight by remember { mutableStateOf(260.dp) }

    LaunchedEffect(uiState.selectedCountry?.code) {
        if (!isPreview && uiState.selectedCountry != null) scaffoldState.bottomSheetState.expand()
    }

    // Refit when the dropdown changes the available map area, not when a visit flag changes.
    LaunchedEffect(uiState.selectedCountry?.code, countrySheetHeight) {
        if (BuildConfig.OFFLINE_MAP || isPreview) return@LaunchedEffect
        val country = uiState.selectedCountry ?: return@LaunchedEffect
        val points = uiState.countryBorders[country.code]?.polygons?.flatten().orEmpty()
        if (points.isNotEmpty()) {
            val bounds = LatLngBounds.builder().apply { points.forEach { include(it) } }.build()
            cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 100))
        }
    }

    val showAtlasSummary = uiState.selectedCountry == null &&
        !uiState.isLoading && uiState.loadErrorMessage == null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maximumCountrySheetHeight = maxHeight * 0.70f

        val peekHeight by animateDpAsState(
            targetValue = if (uiState.selectedCountry != null) compactSheetHeight else 0.dp,
            label = "sheetPeek"
        )
        // Map chrome (zoom controls, attribution) must stay above whichever sheet is showing.
        val mapBottomInset = when {
            uiState.selectedCountry != null -> countrySheetHeight
            showAtlasSummary -> atlasSheetHeight
            else -> 0.dp
        }
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetContainerColor = Color.Transparent,
            sheetTonalElevation = 0.dp,
            sheetShadowElevation = 8.dp,
            sheetDragHandle = null,
            sheetContent = {
                val country = uiState.selectedCountry
                if (country != null) {
                    CountryBottomSheetContent(
                        country = country,
                        onToggleCityVisited = { cityName -> onToggleCityVisited(country.code, cityName) },
                        onToggleVisited = onToggleCountryVisited,
                        expanded = citiesExpanded,
                        onExpandedChange = { expanded ->
                            citiesExpanded = expanded
                            scope.launch { scaffoldState.bottomSheetState.expand() }
                        },
                        initialFilter = initialCityFilter,
                        modifier = Modifier.heightIn(max = maximumCountrySheetHeight).onSizeChanged {
                            countrySheetHeight = with(density) { it.height.toDp() }
                            if (!citiesExpanded) compactSheetHeight = countrySheetHeight
                        },
                    )
                }
            },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LocalAtlasColors.current.mapSea)
            ) {
                MapCanvas(
                    visitedCountryCodes = uiState.visitedCountryCodes,
                    countryBorders = uiState.countryBorders,
                    cameraPositionState = cameraPositionState,
                    onMapClick = onMapClick,
                    onUserMove = { onUserMove(cameraPositionState.position) },
                    isSameCountrySelected = isSameCountrySelected,
                    selectedCountryCode = uiState.selectedCountry?.code,
                    sheetPeekHeight = mapBottomInset,
                    visitedCities = uiState.selectedCountry?.visitedCityMarkers.orEmpty(),
                    showZoomControls = !citiesExpanded,
                )

                if (!citiesExpanded) Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.selectedCountry != null) {
                        MapSelectionSummary(
                            visitedCitiesCount = uiState.visitedCitiesCount,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        MapSearchField(modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.width(12.dp))
                    ProfileIconButton(onClick = onProfileClick)
                }

                if (uiState.isLoading || uiState.loadErrorMessage != null) {
                    MapDataStatus(
                        isLoading = uiState.isLoading,
                        onRetry = onRetryLoad,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // Overview sheet lives outside the scaffold so the country sheet keeps its own behaviour.
        if (showAtlasSummary) {
            AtlasSummarySheet(
                summary = uiState.atlasSummary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { atlasSheetHeight = with(density) { it.height.toDp() } }
            )
        }
    }
}

/** Preview host for [MapScreen], sharing its visual layer without creating a MapViewModel. */
@Preview(name = "MapScreen", showBackground = true, widthDp = 360, heightDp = 800)
@Preview(name = "MapScreen · dark", showBackground = true, widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun MapScreenPreview(
    @PreviewParameter(MapPreviewStates::class) uiState: MapScreenUiState,
) {
    WanderTrackTheme {
        MapScreenContent(
            uiState = uiState,
            onProfileClick = {},
            onRetryLoad = {},
            onMapClick = {},
            onUserMove = {},
            isSameCountrySelected = { false },
            onToggleCityVisited = { _, _ -> },
            onToggleCountryVisited = {},
        )
    }
}

/** Each entry is local and stable: overview, selected country, loading, failure and empty. */
internal class MapPreviewStates : PreviewParameterProvider<MapScreenUiState> {
    override val values: Sequence<MapScreenUiState> = sequenceOf(
        PreviewData.map,
        PreviewData.map.copy(selectedCountry = PreviewData.country),
        PreviewData.map.copy(isLoading = true),
        PreviewData.map.copy(loadErrorMessage = "Could not load countries"),
        MapScreenUiState(isLoading = false),
    )
}
