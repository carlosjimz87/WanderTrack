package com.carlosjimz87.wandertrack.ui.screens.map

import android.content.res.Configuration
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.BuildConfig
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.bottomsheet.CountryBottomSheetContent
import com.carlosjimz87.wandertrack.ui.composables.map.MapCanvas
import com.carlosjimz87.wandertrack.ui.composables.map.MapDataStatus
import com.carlosjimz87.wandertrack.ui.composables.map.MapHeaderInfo
import com.carlosjimz87.wandertrack.ui.composables.map.ProfileIconButton
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.rememberCameraPositionState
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
) {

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

    // Enfocar país seleccionado
    LaunchedEffect(uiState.selectedCountry) {
        if (isPreview) return@LaunchedEffect
        val country = uiState.selectedCountry ?: return@LaunchedEffect
        if (BuildConfig.OFFLINE_MAP) {
            scaffoldState.bottomSheetState.expand()
            return@LaunchedEffect
        }
        val geom = uiState.countryBorders[country.code] ?: return@LaunchedEffect
        val allPoints = geom.polygons.flatten()
        if (allPoints.isNotEmpty()) {
            val bounds = LatLngBounds.builder().apply { allPoints.forEach { include(it) } }.build()
            cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 100))
            scaffoldState.bottomSheetState.expand()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        val peekHeight by animateDpAsState(
            targetValue = if (uiState.selectedCountry != null) 130.dp else 0.dp,
            label = "sheetPeek"
        )
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight,
            sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            sheetContent = {
                val country = uiState.selectedCountry
                if (country != null) {
                    CountryBottomSheetContent(
                        country = country,
                        onToggleCityVisited = { cityName -> onToggleCityVisited(country.code, cityName) },
                        onToggleVisited = onToggleCountryVisited,
                    )
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                MapCanvas(
                    visitedCountryCodes = uiState.visitedCountryCodes,
                    countryBorders = uiState.countryBorders,
                    cameraPositionState = cameraPositionState,
                    onMapClick = onMapClick,
                    onUserMove = { onUserMove(cameraPositionState.position) },
                    isSameCountrySelected = isSameCountrySelected,
                    selectedCountryCode = uiState.selectedCountry?.code,
                    sheetPeekHeight = peekHeight
                )

                MapHeaderInfo(
                    selectedCountryName = uiState.selectedCountry?.name,
                    visitedCountriesCount = uiState.visitedCountryCodes.size,
                    visitedCitiesCount = uiState.visitedCitiesCount,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(16.dp)
                )

                ProfileIconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                )

                if (uiState.isLoading || uiState.loadErrorMessage != null) {
                    MapDataStatus(
                        isLoading = uiState.isLoading,
                        onRetry = onRetryLoad,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

/** Preview host for [MapScreen], sharing its visual layer without creating a MapViewModel. */
@Preview(name = "MapScreen", showBackground = true, widthDp = 390, heightDp = 844)
@Preview(name = "MapScreen · dark", showBackground = true, widthDp = 390, heightDp = 844, uiMode = Configuration.UI_MODE_NIGHT_YES)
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
