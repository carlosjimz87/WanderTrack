package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.Context
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.domain.models.map.CountryGeometry
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.google.android.gms.maps.model.LatLng
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Deterministic, network-free political atlas used by the screenshots build variant. */
@Composable
fun OfflineMapCanvas(
    visitedCountryCodes: Set<String>,
    countryBorders: Map<String, CountryGeometry>,
    onMapClick: (LatLng) -> Unit,
    onUserMove: () -> Unit,
    selectedCountryCode: String? = null,
    onMapLoaded: () -> Unit = {},
    zoomControlsBottomPadding: Dp = 0.dp,
    visitedCities: List<CityRowUiModel> = emptyList(),
    showZoomControls: Boolean = true,
    zoomControlsModifier: Modifier = Modifier,
    cameraBottomInset: Dp = zoomControlsBottomPadding,
    selectionRequest: Long = 0,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val landRings by produceState<List<List<Offset>>>(initialValue = emptyList(), context, isPreview) {
        // Preview hosts supply local country polygons; offline_land exists only in screenshots.
        if (!isPreview) value = withContext(Dispatchers.IO) { readLandRings(context) }
    }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val bottomInset = with(density) { cameraBottomInset.toPx() }
    val projectionScale = max(canvasSize.width / 360f, canvasSize.height / 180f)
    val latestOnMapClick by rememberUpdatedState(onMapClick)
    val latestOnUserMove by rememberUpdatedState(onUserMove)
    val latestZoom by rememberUpdatedState(zoom)
    val latestPan by rememberUpdatedState(pan)

    LaunchedEffect(landRings, countryBorders) {
        if (landRings.isNotEmpty() && countryBorders.isNotEmpty()) {
            withFrameNanos { onMapLoaded() }
        }
    }

    val focusedViewport = remember(selectedCountryCode, canvasSize, countryBorders, bottomInset) {
        countryBorders[selectedCountryCode]?.let { countryViewport(it, canvasSize, bottomInset) }
    }
    LaunchedEffect(selectedCountryCode, selectionRequest, canvasSize, countryBorders, focusedViewport) {
        val selected = selectedCountryCode
        if (canvasSize.width == 0 || canvasSize.height == 0) return@LaunchedEffect
        if (selected == null) {
            // A portrait viewport should open on the Europe/North Africa atlas, not render
            // the entire 2:1 world in a narrow strip through the middle of the screen.
            zoom = 1.5f
            val mapWidth = 360f * projectionScale
            val mapHeight = 180f * projectionScale
            val centerX = (15f + 180f) * projectionScale
            val centerY = (90f - 45f) * projectionScale
            pan = Offset(
                x = mapWidth * zoom / 2f - centerX * zoom,
                y = mapHeight * zoom / 2f - centerY * zoom,
            )
            return@LaunchedEffect
        }
        val target = focusedViewport ?: return@LaunchedEffect
        val targetZoom = target.first
        val targetPan = target.second
        val panStart = pan
        kotlinx.coroutines.coroutineScope {
            launch { animate(zoom, targetZoom, animationSpec = tween(620, easing = FastOutSlowInEasing)) { value, _ -> zoom = value } }
            launch { animate(panStart.x, targetPan.x, animationSpec = tween(620, easing = FastOutSlowInEasing)) { value, _ -> pan = pan.copy(x = value) } }
            launch { animate(panStart.y, targetPan.y, animationSpec = tween(620, easing = FastOutSlowInEasing)) { value, _ -> pan = pan.copy(y = value) } }
        }
    }

    val landPaths = remember(landRings) { listOf(createWorldPathFromWorldRings(landRings)) }
    val countryPaths = remember(countryBorders) {
        countryBorders.mapValues { (_, geometry) -> createWorldPathFromLatLngPolygons(geometry.polygons) }
    }
    val countryDrawPaths = remember(countryPaths, selectedCountryCode, visitedCountryCodes) {
        buildCountryDrawPaths(countryPaths, selectedCountryCode, visitedCountryCodes)
    }
    val atlasColors = LocalAtlasColors.current
    val ocean = atlasColors.mapSea
    val land = atlasColors.mapLand
    val border = Color.White
    val visitedFill = atlasColors.mapVisited
    val selectedFill = if (selectedCountryCode in visitedCountryCodes)
        androidx.compose.ui.graphics.lerp(visitedFill, Color.Black, 0.08f)
    else androidx.compose.ui.graphics.lerp(land, atlasColors.textTertiary, 0.15f)

    val markerImages = remember(visitedCities, density.density, density.fontScale, atlasColors) {
        visitedCities.associateWith { city ->
            cityMarkerBitmap(city.name, density.density, density.fontScale, atlasColors.textPrimary, atlasColors.surfaceRaised).asImageBitmap()
        }
    }
    Box(Modifier.fillMaxSize().background(ocean)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("offline-map")
                .semantics {
                    if (com.carlosjimz87.wandertrack.BuildConfig.SCREENSHOT_MODE && projectionScale > 0) {
                        val center = LatLng(
                            (pan.y / (projectionScale * zoom)).toDouble().coerceIn(-90.0, 90.0),
                            (-pan.x / (projectionScale * zoom)).toDouble(),
                        )
                        text = AnnotatedString(com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(center, zoom).toString())
                    }
                }
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        zoom = (zoom * zoomChange).coerceIn(1f, 8f)
                        pan += panChange
                        latestOnUserMove()
                    }
                }
                .pointerInput(canvasSize) {
                    detectTapGestures { point ->
                        val base = max(canvasSize.width / 360f, canvasSize.height / 180f)
                        if (base <= 0f) return@detectTapGestures
                        val worldWidth = 360f * base
                        val worldHeight = 180f * base
                        val tx = (canvasSize.width - worldWidth * latestZoom) / 2f + latestPan.x
                        val ty = (canvasSize.height - worldHeight * latestZoom) / 2f + latestPan.y
                        val worldX = (point.x - tx) / (base * latestZoom)
                        val worldY = (point.y - ty) / (base * latestZoom)
                        val latitude = (90f - worldY).coerceIn(-90f, 90f)
                        val longitude = (worldX - 180f).coerceIn(-180f, 180f)
                        latestOnMapClick(LatLng(latitude.toDouble(), longitude.toDouble()))
                    }
                }
        ) {
            drawRect(ocean)
            val baseScale = max(size.width / 360f, size.height / 180f)
            val worldWidth = 360f * baseScale
            val worldHeight = 180f * baseScale
            // Layoutlib does not advance camera animations; render the same target viewport directly.
            val renderZoom = if (isPreview) focusedViewport?.first ?: zoom else zoom
            val renderPan = if (isPreview) focusedViewport?.second ?: pan else pan
            val tx = (size.width - worldWidth * renderZoom) / 2f + renderPan.x
            val ty = (size.height - worldHeight * renderZoom) / 2f + renderPan.y
            withTransform({
                translate(tx, ty)
                scale(baseScale * renderZoom, baseScale * renderZoom, Offset.Zero)
            }) {
                landPaths.forEach { drawPath(it, land) }
                drawPath(countryDrawPaths.unvisited, land)
                drawPath(countryDrawPaths.visited, visitedFill)
                drawPath(countryDrawPaths.selected, selectedFill)
                drawPath(
                    countryDrawPaths.borders,
                    border,
                    style = Stroke(width = 0.75.dp.toPx() / (baseScale * renderZoom))
                )
                drawPath(countryDrawPaths.selected, Color.Black, style = Stroke(width = 2.dp.toPx() / (baseScale * renderZoom)))
            }
            markerImages.forEach { (city, marker) ->
                val x = (requireNotNull(city.longitude).toFloat() + 180f) * baseScale * renderZoom + tx
                val y = (90f - requireNotNull(city.latitude).toFloat()) * baseScale * renderZoom + ty
                drawImage(marker, topLeft = Offset(x - 5.dp.toPx(), y - marker.height / 2f))
            }
        }

        if (showZoomControls) MapZoomControls(
            onZoomIn = { zoom = (zoom * 1.25f).coerceAtMost(8f) },
            onZoomOut = { zoom = (zoom / 1.25f).coerceAtLeast(1f) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .zoomControlsInset(zoomControlsBottomPadding)
                .padding(end = 16.dp)
                .then(zoomControlsModifier)
        )

        Text(
            text = "Country atlas · local geometry",
            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
            color = atlasColors.textTertiary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

/** Fits the selected polygon into the visible map above the country sheet. */
private fun countryViewport(geometry: CountryGeometry, size: IntSize, bottomInset: Float): Pair<Float, Offset>? {
    if (size.width == 0 || size.height == 0) return null
    val points = geometry.polygons.maxByOrNull { ring ->
        abs(ring.zipWithNext().sumOf { (a, b) -> a.longitude * b.latitude - b.longitude * a.latitude })
    }.orEmpty()
    if (points.isEmpty()) return null
    val minLon = points.minOf { it.longitude }
    val maxLon = points.maxOf { it.longitude }
    val minLat = points.minOf { it.latitude }
    val maxLat = points.maxOf { it.latitude }
    val base = max(size.width / 360f, size.height / 180f)
    val visibleHeight = (size.height - bottomInset).coerceAtLeast(size.height * 0.2f)
    val zoom = min(
        size.width * 0.72f / (max(2f, (maxLon - minLon).toFloat()) * base),
        visibleHeight * 0.72f / (max(2f, (maxLat - minLat).toFloat()) * base),
    ).coerceIn(1f, 8f)
    val centerX = ((minLon + maxLon) / 2.0 + 180.0).toFloat() * base
    val centerY = (90.0 - (minLat + maxLat) / 2.0).toFloat() * base
    return zoom to Offset(
        360f * base * zoom / 2f - centerX * zoom,
        180f * base * zoom / 2f - centerY * zoom - bottomInset / 2f,
    )
}

private data class CountryDrawPaths(
    val unvisited: Path,
    val visited: Path,
    val selected: Path,
    val borders: Path,
)

private fun buildCountryDrawPaths(
    countryPaths: Map<String, Path>,
    selectedCountryCode: String?,
    visitedCountryCodes: Set<String>,
): CountryDrawPaths {
    val unvisited = Path()
    val visited = Path()
    val selected = Path()
    val borders = Path()
    countryPaths.forEach { (code, path) ->
        when {
            code == selectedCountryCode -> selected.addPath(path)
            code in visitedCountryCodes -> visited.addPath(path)
            else -> unvisited.addPath(path)
        }
        borders.addPath(path)
    }
    return CountryDrawPaths(unvisited, visited, selected, borders)
}

private fun createWorldPathFromLatLngPolygons(polygons: List<List<LatLng>>): Path = Path().apply {
    polygons.forEach { polygon ->
        appendSplitRing(polygon.map { Offset(it.longitude.toFloat() + 180f, 90f - it.latitude.toFloat()) })
    }
}

private fun createWorldPathFromWorldRings(rings: List<List<Offset>>): Path = Path().apply {
    rings.forEach(::appendSplitRing)
}

private fun Path.appendSplitRing(points: List<Offset>) {
    if (points.size < 3) return
    var segment = mutableListOf<Offset>()
    var previousLongitude = points.first().x - 180f
    for (point in points) {
        val longitude = point.x - 180f
        if (segment.isNotEmpty() && abs(longitude - previousLongitude) > 180f) {
            appendClosedSegment(segment)
            segment = mutableListOf()
        }
        segment += point
        previousLongitude = longitude
    }
    appendClosedSegment(segment)
}

private fun Path.appendClosedSegment(points: List<Offset>) {
    if (points.size < 3) return
    moveTo(points.first().x, points.first().y)
    points.drop(1).forEach { lineTo(it.x, it.y) }
    close()
}

private fun readLandRings(context: Context): List<List<Offset>> = runCatching {
    val resourceId = context.resources.getIdentifier("offline_land", "raw", context.packageName)
    require(resourceId != 0) { "Offline map geometry is only packaged in the screenshots variant" }
    val json = context.resources.openRawResource(resourceId)
        .bufferedReader().use { it.readText() }
    val features = JSONObject(json).getJSONArray("features")
    buildList {
        for (featureIndex in 0 until features.length()) {
            val feature = features.optJSONObject(featureIndex) ?: continue
            val geometry = feature.optJSONObject("geometry") ?: continue
            val coordinates = geometry.optJSONArray("coordinates") ?: continue
            when (geometry.optString("type")) {
                "Polygon" -> addPolygon(coordinates)
                "MultiPolygon" -> for (i in 0 until coordinates.length()) {
                    coordinates.optJSONArray(i)?.let(::addPolygon)
                }
            }
        }
    }
}.getOrDefault(emptyList())

private fun MutableList<List<Offset>>.addPolygon(coordinates: JSONArray) {
    // The first ring is the exterior. Islands are represented as separate polygons by this dataset.
    val ring = coordinates.optJSONArray(0) ?: return
    val points = buildList {
        for (i in 0 until ring.length()) {
            val point = ring.optJSONArray(i) ?: continue
            if (point.length() < 2) continue
            add(Offset(point.optDouble(0).toFloat() + 180f, 90f - point.optDouble(1).toFloat()))
        }
    }
    if (points.size >= 3) add(points)
}

@Preview(name = "OfflineMapCanvas · visited and selected", widthDp = 390, heightDp = 600, showBackground = true)
@Composable
private fun OfflineMapCanvasPreview() {
    WanderTrackTheme {
        OfflineMapCanvas(
            visitedCountryCodes = PreviewData.map.visitedCountryCodes,
            countryBorders = PreviewData.borders,
            onMapClick = {},
            onUserMove = {},
            selectedCountryCode = "FR",
        )
    }
}
