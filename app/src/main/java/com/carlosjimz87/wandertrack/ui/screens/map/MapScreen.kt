package com.carlosjimz87.wandertrack.ui.screens.map

import android.content.res.Configuration
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.carlosjimz87.wandertrack.BuildConfig
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.bottomsheet.CountryBottomSheetContent
import com.carlosjimz87.wandertrack.ui.composables.map.*
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityFilter
import com.carlosjimz87.wandertrack.ui.screens.map.model.visitedCityMarkers
import com.carlosjimz87.wandertrack.ui.screens.map.state.MapScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.map.state.initialMapBounds
import com.carlosjimz87.wandertrack.ui.screens.map.viewmodel.MapViewModel
import com.carlosjimz87.wandertrack.utils.MapTraceSections
import androidx.tracing.trace
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.CameraPositionState
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MapScreen(userId: String, onProfileClick: () -> Unit, avatarUrl: String? = null) {
    val viewModel: MapViewModel = koinViewModel { parametersOf(userId) }
    val uiState by viewModel.uiState.collectAsState()
    MapScreenContent(
        uiState = uiState.toScreenUiState(), onProfileClick = onProfileClick, avatarUrl = avatarUrl,
        onRetryLoad = viewModel::retryLoad, onMapClick = { viewModel.onMapClick(it) },
        onUserMove = viewModel::notifyUserMovedMap, isSameCountrySelected = viewModel::isSameCountrySelected,
        onToggleCityVisited = viewModel::toggleCityVisited, onToggleCountryVisited = viewModel::toggleCountryVisited,
        onSearchQueryChange = viewModel::updateSearchQuery, onSelectCountry = viewModel::selectCountry,
        onConfirmUnmark = viewModel::confirmUnmark, onCancelUnmark = viewModel::cancelUnmark,
        onUndoRemoval = viewModel::undoRemoval, onDismissRemoval = viewModel::dismissRemoval,
        onDismissVisitError = viewModel::dismissVisitError,
    )
}

/** Explicit selection and expansion own camera framing; visits and filters only redraw content. */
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
    onSearchQueryChange: (String) -> Unit = {},
    onSelectCountry: (String) -> Unit = {},
    onConfirmUnmark: (Boolean) -> Unit = {},
    onCancelUnmark: () -> Unit = {},
    onUndoRemoval: (Long) -> Unit = {},
    onDismissRemoval: (Long) -> Unit = {},
    onDismissVisitError: () -> Unit = {},
    avatarUrl: String? = null,
    cameraPositionState: CameraPositionState = rememberCameraPositionState {
        position = uiState.lastCameraPosition ?: CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    },
) {
    val colors = LocalAtlasColors.current
    // Same gesture and timing as the atlas; a new country starts collapsed (or as requested).
    val countrySheet = rememberSheetExpansionState(uiState.selectedCountry?.code, initiallyExpandedCities)
    val citiesExpanded = countrySheet.isExpanded
    val isPreview = LocalInspectionMode.current
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    var sheetHeight by remember { mutableStateOf(260.dp) }
    var headerHeight by remember { mutableStateOf(80.dp) }
    val atlasState = rememberAtlasSheetState()
    // A country takes the sheet: the atlas comes back collapsed, as the line.
    LaunchedEffect(uiState.selectedCountry != null) {
        if (uiState.selectedCountry != null) atlasState.snapCollapsed()
    }
    // Opening ends only when data is loaded AND the canvas reports its initial viewport rendered
    // and framed. The canvas stays composed under the cover; each data load starts a new cycle.
    val localMap = BuildConfig.OFFLINE_MAP || isPreview
    var isMapLoaded by remember(uiState.isLoading) { mutableStateOf(localMap) }
    val coverMap = uiState.isLoading || !isMapLoaded
    // Marks "map ready" for Macrobenchmark's timeToFullDisplayMs; no visible effect.
    ReportDrawnWhen { !coverMap }
    val initialBounds = remember(uiState.isLoading, uiState.selectedCountry?.code,
        uiState.countryBorders, uiState.visitedCountryCodes) {
        if (uiState.isLoading) null else uiState.initialMapBounds()
    }
    var lastFramedSelection by remember { mutableStateOf<MapSelectionFrame?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val removedMessage = uiState.removal?.let { stringResource(R.string.map_country_removed, it.name) }
    val undoLabel = stringResource(R.string.map_undo)
    val saveError = stringResource(R.string.map_save_error)
    LaunchedEffect(uiState.removal?.id) {
        val removal = uiState.removal ?: return@LaunchedEffect
        if (snackbar.showSnackbar(requireNotNull(removedMessage), undoLabel, duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) {
            onUndoRemoval(removal.id)
        } else onDismissRemoval(removal.id)
    }
    LaunchedEffect(uiState.visitError) {
        if (uiState.visitError != null) {
            snackbar.showSnackbar(saveError)
            onDismissVisitError()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds().background(colors.mapSea).semantics { testTagsAsResourceId = true }) {
        // Camera framing only (unchanged): the sheets size themselves.
        val maximumSheetHeight = if (citiesExpanded) maxHeight * 0.70f else
            minOf(maxHeight * 0.70f, (maxHeight - headerHeight - 12.dp).coerceAtLeast(100.dp))
        val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        // Fixed camera padding is independent of row counts, filter contents and visit labels.
        // The atlas uses its minimum peek so the initial frame is centred above the collapsed sheet.
        val cameraInset = if (uiState.selectedCountry != null) {
            if (citiesExpanded) maximumSheetHeight else minOf(280.dp, maximumSheetHeight)
        } else minOf(AtlasSheetMotion.PEEK_DP.dp + navigationBarHeight, maximumSheetHeight)
        val selectionFrame = MapSelectionFrame(uiState.selectedCountry?.code, uiState.selectionRequest, citiesExpanded, cameraInset)
        LaunchedEffect(selectionFrame, isMapLoaded) {
            if (BuildConfig.OFFLINE_MAP || isPreview || !isMapLoaded) return@LaunchedEffect
            if (lastFramedSelection == selectionFrame) return@LaunchedEffect
            lastFramedSelection = selectionFrame
            val country = uiState.selectedCountry ?: return@LaunchedEffect
            val points = uiState.countryBorders[country.code]?.polygons?.flatten().orEmpty()
            if (points.isNotEmpty()) {
                val bounds = LatLngBounds.builder().apply { points.forEach { include(it) } }.build()
                cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 100))
            }
        }
        val showAtlas = !coverMap && uiState.selectedCountry == null
        val showCountry = !coverMap && uiState.selectedCountry != null
        // Both sheets open to the same height, below the search header.
        val sheetOpenHeight = minOf(AtlasSheetMotion.OPEN_DP.dp + navigationBarHeight, maxHeight - headerHeight - 12.dp)
        // Expansion of whichever sheet is showing; read only in graphicsLayer/offset lambdas and
        // derived thresholds so the map does not recompose while it moves.
        val sheetExpansion: () -> Float = {
            when {
                showAtlas -> atlasState.expansion
                showCountry -> countrySheet.expansion
                else -> 0f
            }
        }
        // Extra height of the expanding sheet over its collapsed height, in px.
        val sheetRisePx: () -> Float = {
            with(density) { (sheetOpenHeight - sheetHeight).coerceAtLeast(0.dp).toPx() } * sheetExpansion()
        }
        val zoomControlsInteractive by remember(atlasState, countrySheet, showAtlas, showCountry) {
            derivedStateOf { AtlasSheetMotion.zoomInteractive(sheetExpansion()) }
        }
        val showZoomControls = maxHeight - sheetHeight > headerHeight + 100.dp && zoomControlsInteractive
        if (!uiState.isLoading) {
            Box(if (coverMap) Modifier.clearAndSetSemantics {} else Modifier.testTag("map-ready")) {
                MapCanvas(
                    visitedCountryCodes = uiState.visitedCountryCodes, countryBorders = uiState.countryBorders,
                    cameraPositionState = cameraPositionState, onMapClick = onMapClick,
                    onMapLoaded = {
                        trace(MapTraceSections.MAP_LOADED) {
                            // The initial framing already covers the current selection: no second animation.
                            lastFramedSelection = selectionFrame
                            isMapLoaded = true
                        }
                    },
                    initialBounds = initialBounds,
                    onUserMove = { if (isMapLoaded) onUserMove(cameraPositionState.position) },
                    isSameCountrySelected = isSameCountrySelected,
                    selectedCountryCode = uiState.selectedCountry?.code, sheetPeekHeight = sheetHeight,
                    cameraBottomInset = cameraInset, selectionRequest = uiState.selectionRequest,
                    visitedCities = uiState.selectedCountry?.visitedCityMarkers.orEmpty(),
                    showZoomControls = showZoomControls,
                    zoomControlsModifier = Modifier.graphicsLayer {
                        alpha = AtlasSheetMotion.zoomAlpha(sheetExpansion())
                        translationY = -sheetRisePx()
                    },
                )
            }
        }
        if (coverMap) MapOpeningCover(sheetHeight)

        val sheetModifier = Modifier.align(Alignment.BottomCenter).onSizeChanged {
            sheetHeight = with(density) { it.height.toDp() }
        }
        when {
            coverMap -> MapLoadingSheet(sheetModifier)
            uiState.selectedCountry != null -> {
                val country = uiState.selectedCountry
                CountryBottomSheetContent(
                    country = country,
                    onToggleCityVisited = { onToggleCityVisited(country.code, it) },
                    onToggleVisited = onToggleCountryVisited,
                    sheet = countrySheet,
                    initialFilter = initialCityFilter, actionsEnabled = !uiState.isSavingVisits,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    openHeight = sheetOpenHeight,
                    // Collapsed height only: the live height changes every frame of a drag.
                    onPeekHeightChanged = { sheetHeight = it },
                )
            }
            else -> AtlasSummarySheet(
                summary = uiState.atlasSummary,
                stats = uiState.atlasStats,
                state = atlasState,
                modifier = Modifier.align(Alignment.BottomCenter),
                openHeight = sheetOpenHeight,
                onPeekHeightChanged = { sheetHeight = it },
            )
        }

        Column(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().onSizeChanged {
                // Search results overlay the map; only persistent chrome constrains the compact sheet.
                if (uiState.searchQuery.isBlank()) headerHeight = with(density) { it.height.toDp() }
            }.statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MapSearchField(
                    Modifier.weight(1f), uiState.searchQuery, onSearchQueryChange,
                    onSearch = { uiState.searchResults.firstOrNull()?.let { focusManager.clearFocus(); onSelectCountry(it.code) } },
                )
                Spacer(Modifier.width(12.dp))
                ProfileIconButton(onClick = onProfileClick, avatarUrl = avatarUrl)
            }
            if (uiState.searchQuery.isNotBlank()) Surface(
                shape = RoundedCornerShape(20.dp), color = colors.surfaceRaised, shadowElevation = 6.dp,
            ) {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 280.dp).testTag("country-search-results")) {
                    if (uiState.searchResults.isEmpty()) item {
                        Text(stringResource(R.string.map_no_search_results), Modifier.padding(20.dp), color = colors.textSecondary)
                    }
                    items(uiState.searchResults, key = { it.code }) { result ->
                        Text(result.name, style = MapTypography.search, color = colors.textPrimary,
                            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                                focusManager.clearFocus(); onSelectCountry(result.code)
                            }.padding(horizontal = 20.dp, vertical = 16.dp).testTag("country-result-${result.code}"))
                    }
                }
            }
            if (uiState.loadErrorMessage != null) MapDataStatus(onRetryLoad, Modifier.fillMaxWidth())
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = sheetHeight + 8.dp)
            .offset { IntOffset(0, -sheetRisePx().roundToInt()) }) { data ->
            Snackbar(data, containerColor = Color(0xFF151929), contentColor = Color(0xFFF4F1EA),
                actionColor = Color(0xFFF39A78), shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
    uiState.pendingUnmarkName?.let { name ->
        AlertDialog(
            onDismissRequest = onCancelUnmark,
            title = { Text(stringResource(R.string.map_unmark_title, name)) },
            text = { Text(stringResource(R.string.map_unmark_message)) },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = { onConfirmUnmark(true) }) { Text(stringResource(R.string.map_keep_cities)) }
                    TextButton(onClick = { onConfirmUnmark(false) }) { Text(stringResource(R.string.map_remove_cities)) }
                }
            },
            dismissButton = { TextButton(onClick = onCancelUnmark) { Text(stringResource(android.R.string.cancel)) } },
        )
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

/** Only explicit selection/expansion changes own post-opening camera framing. */
private data class MapSelectionFrame(
    val countryCode: String?,
    val request: Long,
    val expanded: Boolean,
    val inset: Dp,
)
