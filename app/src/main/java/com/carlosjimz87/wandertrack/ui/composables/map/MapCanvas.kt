package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.BuildConfig
import com.carlosjimz87.wandertrack.common.Constants.MAX_ZOOM_LEVEL
import com.carlosjimz87.wandertrack.common.Constants.MIN_ZOOM_LEVEL
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.managers.StylesManager
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.koin.compose.getKoin

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun MapCanvas(
    visitedCountryCodes: Set<String>,
    countryBorders: Map<String, CountryGeometry>,
    cameraPositionState: CameraPositionState,
    onMapClick: (LatLng) -> Unit,
    onUserMove: () -> Unit,
    isSameCountrySelected: (LatLng) -> Boolean,
    selectedCountryCode: String? = null,
    onMapLoaded: () -> Unit = {},
    sheetPeekHeight: Dp = 0.dp,
    visitedCities: List<CityRowUiModel> = emptyList(),
    showZoomControls: Boolean = true,
    /** Applied last to the zoom buttons, e.g. to fade and lift them with an expanding sheet. */
    zoomControlsModifier: Modifier = Modifier,
    cameraBottomInset: Dp = sheetPeekHeight,
    selectionRequest: Long = 0,
    initialBounds: LatLngBounds? = null,
) {
    val atlasColors = LocalAtlasColors.current
    // Android Studio cannot initialize Google Maps or Koin; show the same local atlas
    // as the screenshots variant, using the geometry supplied by the preview host.
    if (BuildConfig.OFFLINE_MAP || LocalInspectionMode.current) {
        OfflineMapCanvas(
            visitedCountryCodes = visitedCountryCodes,
            countryBorders = countryBorders,
            onMapClick = { latLng ->
                if (!isSameCountrySelected(latLng)) onMapClick(latLng)
            },
            onUserMove = onUserMove,
            selectedCountryCode = selectedCountryCode,
            onMapLoaded = onMapLoaded,
            zoomControlsBottomPadding = sheetPeekHeight,
            visitedCities = visitedCities,
            showZoomControls = showZoomControls,
            zoomControlsModifier = zoomControlsModifier,
            cameraBottomInset = cameraBottomInset,
            selectionRequest = selectionRequest,
        )
        return
    }
    // DI
    val stylesManager: StylesManager = getKoin().get()
    val isDarkTheme = isSystemInDarkTheme()

    val mapStyle = remember(isDarkTheme) { stylesManager.getMapStyle(isDarkTheme) }

    // Retrasar un frame el renderizado del mapa para evitar el flash del estilo por defecto
    var shouldShowMap by remember { mutableStateOf(false) }
    LaunchedEffect(mapStyle) {
        withFrameNanos { shouldShowMap = true }
    }

    if (!shouldShowMap) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        return
    }

    // Polígonos visitados (memoizados)
    val visitedPolygons by remember(visitedCountryCodes, countryBorders) {
        derivedStateOf {
            visitedCountryCodes.flatMap { code ->
                countryBorders[code]?.polygons.orEmpty()
            }
        }
    }

    // Polígonos del país seleccionado (memoizados)
    val selectedPolygons by remember(selectedCountryCode, countryBorders) {
        derivedStateOf {
            selectedCountryCode?.let { code -> countryBorders[code]?.polygons.orEmpty() }.orEmpty()
        }
    }

    // Detectar "camera idle" y notificar hacia arriba (VM) cuando pare de moverse
    LaunchedEffect(cameraPositionState) {
        snapshotFlow { cameraPositionState.isMoving }
            .collect { moving ->
                if (!moving) onUserMove()
            }
    }

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var initialViewportReady by remember { mutableStateOf(false) }
    val latestOnMapLoaded by rememberUpdatedState(onMapLoaded)
    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .background(atlasColors.mapSea),
            // Keeps the Google attribution and camera centre above the sheet covering the map.
            contentPadding = PaddingValues(bottom = cameraBottomInset),
            properties = MapProperties(
                mapStyleOptions = mapStyle,
                isBuildingEnabled = false,
                mapType = MapType.NORMAL,
                isMyLocationEnabled = false,
                minZoomPreference = MIN_ZOOM_LEVEL,
                maxZoomPreference = MAX_ZOOM_LEVEL
            ),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                // Replaced by the shared MapZoomControls overlay below.
                zoomControlsEnabled = false,
                mapToolbarEnabled = false
            ),
            onMapClick = { latLng ->
                // Pequeña optimización: evita recalcular si ya está seleccionado el mismo país
                if (isSameCountrySelected(latLng)) return@GoogleMap
                onMapClick(latLng)
            }
        ) {
            // Own only the loaded listener; Compose retains its camera/gesture listeners.
            // Reframing while opening cancels the old wait. After ready this is a latch:
            // visits and filters must never reposition the user's camera.
            MapEffect(initialBounds, cameraBottomInset) { map ->
                if (!initialViewportReady) {
                    // Without render confirmation (e.g. no connectivity) the map is still framed and
                    // revealed rather than keeping the opening blocked; tiles keep loading as before.
                    prepareInitialMapViewport(
                        awaitRendered = { map.awaitRendered() },
                        positionCamera = if (initialBounds == null) null else suspend {
                            cameraPositionState.move(CameraUpdateFactory.newLatLngBounds(initialBounds, 100))
                            val target = map.cameraPosition
                            // Compose updates rawPosition from the SDK idle callback for move().
                            // A no-op move already at this position also completes immediately.
                            snapshotFlow { cameraPositionState.position == target && !cameraPositionState.isMoving }
                                .first { it }
                            Unit
                        },
                    )
                    initialViewportReady = true
                    latestOnMapLoaded()
                }
            }
            // Países visitados
            visitedPolygons.forEach { polygon ->
                Polygon(
                    points = polygon,
                    fillColor = atlasColors.mapVisited.copy(alpha = 0.85f),
                    strokeColor = Color.White,
                    strokeWidth = with(density) { 0.75.dp.toPx() }
                )
            }

            visitedCities.forEach { city ->
                key(selectedCountryCode, city.name, city.latitude, city.longitude) {
                    val bitmap = remember(city.name, density.density, density.fontScale, atlasColors) {
                        cityMarkerBitmap(city.name, density.density, density.fontScale, atlasColors.textPrimary, atlasColors.surfaceRaised)
                    }
                    val icon = remember(bitmap) { BitmapDescriptorFactory.fromBitmap(bitmap) }
                    Marker(
                        state = rememberMarkerState(position = LatLng(requireNotNull(city.latitude), requireNotNull(city.longitude))),
                        icon = icon,
                        title = city.name,
                        anchor = Offset(5f * density.density / bitmap.width, 0.5f),
                        zIndex = 3f,
                        onClick = { true },
                    )
                }
            }

            // País seleccionado (por encima)
            selectedPolygons.forEach { polygon ->
                Polygon(
                    points = polygon,
                    fillColor = if (selectedCountryCode in visitedCountryCodes)
                        androidx.compose.ui.graphics.lerp(atlasColors.mapVisited, Color.Black, 0.08f)
                    else androidx.compose.ui.graphics.lerp(atlasColors.mapLand, atlasColors.textTertiary, 0.15f),
                    strokeColor = Color.Black,
                    strokeWidth = with(density) { 2.dp.toPx() },
                    zIndex = 2f
                )
            }
        }

        if (showZoomControls) MapZoomControls(
            onZoomIn = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomIn()) } },
            onZoomOut = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomOut()) } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .zoomControlsInset(sheetPeekHeight)
                .padding(end = 16.dp)
                .then(zoomControlsModifier)
        )
    }
}

@Preview(name = "MapCanvas · local geometry", widthDp = 390, heightDp = 600, showBackground = true)
@Composable
private fun MapCanvasPreview() {
    WanderTrackTheme {
        MapCanvas(
            visitedCountryCodes = PreviewData.map.visitedCountryCodes,
            countryBorders = PreviewData.borders,
            cameraPositionState = rememberCameraPositionState(),
            onMapClick = {},
            onUserMove = {},
            isSameCountrySelected = { false },
            selectedCountryCode = "FR",
        )
    }
}
