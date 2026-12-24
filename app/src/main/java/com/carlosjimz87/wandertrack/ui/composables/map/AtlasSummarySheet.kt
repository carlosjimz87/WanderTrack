package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.animation.bend
import com.carlosjimz87.wandertrack.ui.animation.mix
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasContinentUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasStatsUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Bottom panel of the map while no country is selected: visited totals, world progress and the
 * tap-to-log hint. Dragging it up (or tapping it or its handle) bends the progress line into a
 * ring and reveals the breakdown in [stats]; the whole choreography is driven by [state].
 * Read-only: the country sheet keeps owning every editing interaction.
 *
 * Frames are read only in layout, drawing and `graphicsLayer` lambdas, so dragging does not
 * recompose the sheet.
 *
 * @param openHeight total height of the fully open sheet, navigation bar included; never below
 *   the collapsed height.
 * @param onPeekHeightChanged collapsed height, navigation bar included, whenever it changes.
 */
@Composable
fun AtlasSummarySheet(
    summary: AtlasSummaryUiModel,
    stats: AtlasStatsUiModel,
    state: AtlasSheetState,
    modifier: Modifier = Modifier,
    openHeight: Dp = AtlasSheetMotion.OPEN_DP.dp,
    onPeekHeightChanged: (Dp) -> Unit = {},
) {
    val atlasColors = LocalAtlasColors.current
    val density = LocalDensity.current
    val empty = summary.countries == 0 && summary.cities == 0
    // Nothing to break down yet: the empty invitation stays a fixed, non-expandable panel.
    LaunchedEffect(empty) { if (empty) state.snapCollapsed() }

    val navigationBarPx = WindowInsets.navigationBars.getBottom(density)
    val minPeekPx = with(density) { AtlasSheetMotion.PEEK_DP.dp.roundToPx() } + navigationBarPx
    val openPx = with(density) { openHeight.roundToPx() }
    val metrics = remember { SheetMetrics() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("atlas-summary"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = atlasColors.surfaceRaised,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .layout { measurable, constraints ->
                    // The content is measured at its collapsed height (the stats overflow below
                    // and are clipped by the surface); the sheet height interpolates from there.
                    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                    val peek = if (empty) placeable.height else max(minPeekPx, placeable.height)
                    val open = max(peek, openPx)
                    metrics.dragRangePx = (open - peek).toFloat()
                    if (metrics.peekPx != peek) {
                        metrics.peekPx = peek
                        onPeekHeightChanged(peek.toDp())
                    }
                    val height = mix(peek.toFloat(), open.toFloat(), if (empty) 0f else state.expansion)
                        .roundToInt()
                        .coerceIn(constraints.minHeight, constraints.maxHeight)
                    layout(placeable.width, height) { placeable.place(0, 0) }
                }
                .then(if (empty) Modifier else Modifier.atlasGestures(state, metrics))
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
        ) {
            if (empty) {
                Spacer(Modifier.height(10.dp))
                HandleBar(Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(14.dp))
            } else {
                AtlasHandle(state)
            }
            Text(
                text = stringResource(R.string.map_atlas_kicker),
                style = MapTypography.kicker,
                color = atlasColors.textSecondary,
            )
            if (empty) EmptyAtlas() else {
                AtlasTotals(summary)
                Spacer(Modifier.height(14.dp))
                AtlasStage(summary, stats, state)
            }
        }
    }
}

/** Sizes shared by the layout pass with the gesture callbacks; plain fields, never observed. */
private class SheetMetrics {
    var dragRangePx: Float = 0f
    var peekPx: Int = -1
}

/** Vertical drag follows the finger 1:1; a tap on the collapsed panel opens it. */
@Composable
private fun Modifier.atlasGestures(state: AtlasSheetState, metrics: SheetMetrics): Modifier {
    val density = LocalDensity.current
    val draggableState = rememberDraggableState { deltaPx ->
        // Screen y grows downwards; the expansion grows upwards.
        if (metrics.dragRangePx > 0f) state.onDrag(-deltaPx / metrics.dragRangePx)
    }
    return this
        .pointerInput(state) {
            detectTapGestures { if (!state.isExpanded) state.expand() }
        }
        .draggable(
            state = draggableState,
            orientation = Orientation.Vertical,
            onDragStarted = { state.onDragStart() },
            onDragStopped = { velocityPxPerSecond ->
                state.onDragStop(-velocityPxPerSecond / density.density / 1000f)
            },
        )
}

@Composable
private fun HandleBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 36.dp, height = 4.dp)
            .background(LocalAtlasColors.current.textTertiary.copy(alpha = 0.35f), CircleShape)
    )
}

/** Same bar as before inside a full-width touch target that toggles and announces the state. */
@Composable
private fun AtlasHandle(state: AtlasSheetState) {
    val expanded = state.isExpanded
    val stateText = stringResource(if (expanded) R.string.map_atlas_expanded else R.string.map_atlas_collapsed)
    val actionText = stringResource(if (expanded) R.string.map_atlas_hide_details else R.string.map_atlas_show_details)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .testTag("atlas-sheet-handle")
            .semantics { stateDescription = stateText }
            .clickable(role = Role.Button, onClickLabel = actionText) { state.toggle() },
        contentAlignment = Alignment.TopCenter,
    ) {
        HandleBar(Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun EmptyAtlas() {
    val atlasColors = LocalAtlasColors.current
    Spacer(Modifier.height(12.dp))
    val title = stringResource(R.string.map_empty_title)
    val accent = stringResource(R.string.map_empty_title_accent)
    Text(buildAnnotatedString {
        append(title)
        val start = title.indexOf(accent)
        if (start >= 0) addStyle(SpanStyle(color = atlasColors.travelVisited, fontStyle = FontStyle.Italic), start, start + accent.length)
    }, style = MapTypography.countryTitle, color = atlasColors.textPrimary)
    Spacer(Modifier.height(12.dp))
    Text(stringResource(R.string.map_empty_hint), style = MapTypography.summary, color = atlasColors.textSecondary)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun AtlasTotals(summary: AtlasSummaryUiModel) {
    val atlasColors = LocalAtlasColors.current
    val resources = LocalResources.current
    val countriesVisited = resources.getQuantityString(R.plurals.countries_visited, summary.countries, summary.countries)
    val citiesAndContinents = stringResource(
        R.string.map_atlas_cities_continents,
        resources.getQuantityString(R.plurals.map_atlas_cities, summary.cities, summary.cities),
        resources.getQuantityString(R.plurals.map_atlas_continents, summary.continents, summary.continents),
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth(),
    ) {
        // One spoken phrase ("13 countries visited") instead of a bare number and a label.
        Text(
            text = summary.countries.toString(),
            style = MapTypography.total,
            color = atlasColors.textPrimary,
            modifier = Modifier
                .alignByBaseline()
                .clearAndSetSemantics { contentDescription = countriesVisited },
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = resources.getQuantityString(R.plurals.map_atlas_countries_label, summary.countries),
            style = MapTypography.totalLabel,
            color = atlasColors.textPrimary,
            modifier = Modifier
                .alignByBaseline()
                .clearAndSetSemantics { },
        )
        Spacer(Modifier.width(12.dp))
        // Takes the remaining width and wraps under large font scales instead of overflowing.
        Text(
            text = citiesAndContinents,
            style = MapTypography.summary,
            color = atlasColors.textSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .alignByBaseline(),
        )
    }
}

private const val ID_FOOTNOTE = "footnote"
private const val ID_PERCENT = "percent"
private const val ID_TOP = "top"
private const val ID_RATIO = "ratio"
private const val ID_CONTINENTS = "continents"

/**
 * Progress mark plus everything laid out around it. Its measured height is only the collapsed
 * part (line and footnote); the ring and the stats are placed below that and revealed by the
 * growing sheet. The mark itself is decorative drawing: accessibility reads this node's progress.
 */
@Composable
private fun AtlasStage(summary: AtlasSummaryUiModel, stats: AtlasStatsUiModel, state: AtlasSheetState) {
    val atlasColors = LocalAtlasColors.current
    val progress = stringResource(R.string.map_atlas_world_progress, summary.worldPercent)
    val fraction = stats.worldFraction
    val track = atlasColors.surfaceSunken
    val fill = atlasColors.mapVisited
    // Thresholds, not frames: these recompose only when crossed.
    val hintsShown by remember(state) { derivedStateOf { AtlasSheetMotion.hintAlpha(state.expansion) > 0f } }
    val statsShown by remember(state) { derivedStateOf { AtlasSheetMotion.statsShown(state.expansion, state.sequenceMs) } }

    Layout(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("atlas-progress")
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                stateDescription = progress
            }
            .drawWithCache {
                val path = Path()
                val segment = Path()
                val measure = PathMeasure()
                onDrawBehind {
                    val p = state.expansion
                    val q = state.sequenceMs
                    val mark = bend(
                        u = AtlasSheetMotion.bend(p),
                        x = 0f,
                        y = 0f,
                        // Round caps reach the edges: the centre line is one stroke shorter.
                        lineLength = size.width - AtlasSheetMotion.LINE_STROKE_DP.dp.toPx(),
                        radius = AtlasSheetMotion.RING_RADIUS_DP.dp.toPx(),
                        dp = density,
                    )
                    mark.toPath(path)
                    val strokePx = AtlasSheetMotion.strokeDp(p, q).dp.toPx()
                    drawPath(path, track, style = Stroke(strokePx, cap = StrokeCap.Round))
                    val range = AtlasSheetMotion.fillSegment(fraction, mark.length, strokePx, p, q)
                        ?: return@onDrawBehind
                    measure.setPath(path, false)
                    segment.reset()
                    measure.getSegment(range.start, range.endInclusive, segment, true)
                    drawPath(
                        segment,
                        fill,
                        alpha = AtlasSheetMotion.fillAlpha(fraction, p, q),
                        style = Stroke(strokePx, cap = StrokeCap.Round),
                    )
                }
            },
        content = {
            AtlasFootnote(
                summary = summary,
                modifier = Modifier
                    .layoutId(ID_FOOTNOTE)
                    .graphicsLayer { alpha = AtlasSheetMotion.hintAlpha(state.expansion) }
                    .then(if (hintsShown) Modifier else Modifier.clearAndSetSemantics { }),
            )
            if (statsShown) AtlasStats(summary, stats, state)
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val ring = (2 * (AtlasSheetMotion.RING_RADIUS_DP + AtlasSheetMotion.RING_STROKE_DP / 2)).dp.roundToPx()
        val gap = 16.dp.roundToPx()
        val columnX = ring + gap
        val placeables = measurables.associate { measurable ->
            val id = measurable.layoutId
            id to measurable.measure(
                when (id) {
                    ID_PERCENT -> Constraints(maxWidth = (ring - 2 * gap).coerceAtLeast(0))
                    ID_TOP, ID_RATIO -> Constraints(maxWidth = (width - columnX).coerceAtLeast(0))
                    else -> Constraints(maxWidth = width)
                }
            )
        }
        val footnote = placeables.getValue(ID_FOOTNOTE)
        val footnoteY = (AtlasSheetMotion.LINE_STROKE_DP + 10).dp.roundToPx()
        layout(width, footnoteY + footnote.height) {
            footnote.place(0, footnoteY)
            placeables[ID_PERCENT]?.let { it.place((ring - it.width) / 2, (ring - it.height) / 2) }
            val topY = 10.dp.roundToPx()
            val top = placeables[ID_TOP]
            top?.place(columnX, topY)
            val ratioY = topY + (top?.height ?: 0) + gap
            val ratio = placeables[ID_RATIO]
            ratio?.place(columnX, ratioY)
            placeables[ID_CONTINENTS]?.place(0, max(ring, ratioY + (ratio?.height ?: 0)) + 24.dp.roundToPx())
        }
    }
}

@Composable
private fun AtlasFootnote(summary: AtlasSummaryUiModel, modifier: Modifier) {
    val atlasColors = LocalAtlasColors.current
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.map_atlas_world_percent, summary.worldPercent),
            style = MapTypography.footnote,
            color = atlasColors.textSecondary,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Text(
            text = stringResource(R.string.map_atlas_hint),
            style = MapTypography.footnote,
            color = atlasColors.textSecondary,
            textAlign = TextAlign.End,
        )
    }
}

/** Fades block [index] in with the sequence and lifts it 8 dp, unless motion is reduced. */
private fun Modifier.statEntry(state: AtlasSheetState, index: Int): Modifier = graphicsLayer {
    val entry = AtlasSheetMotion.statAlpha(index, state.expansion, state.sequenceMs)
    alpha = entry
    translationY = if (state.isReducedMotion) 0f else (1 - entry) * AtlasSheetMotion.STATS_RISE_DP.dp.toPx()
}

@Composable
private fun AtlasStats(summary: AtlasSummaryUiModel, stats: AtlasStatsUiModel, state: AtlasSheetState) {
    val atlasColors = LocalAtlasColors.current
    val noValue = stringResource(R.string.map_atlas_no_value)

    // Repeats the progress the mark already announces: hidden from accessibility services.
    Column(
        modifier = Modifier
            .layoutId(ID_PERCENT)
            .statEntry(state, 0)
            .clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.map_atlas_percent_value, summary.worldPercent),
            style = MapTypography.countryTitle,
            color = atlasColors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.map_atlas_of_world),
            style = MapTypography.footnote,
            color = atlasColors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
    val top = stats.topCountry
    StatBlock(
        label = if (top != null) stringResource(R.string.map_atlas_most_cities_count, top.cities)
        else stringResource(R.string.map_atlas_most_cities),
        value = top?.name ?: noValue,
        modifier = Modifier.layoutId(ID_TOP).statEntry(state, 1),
    )
    StatBlock(
        label = stringResource(R.string.map_atlas_cities_per_country),
        value = String.format(Locale.getDefault(), "%.1f", stats.citiesPerCountry),
        modifier = Modifier.layoutId(ID_RATIO).statEntry(state, 2),
    )
    ContinentBreakdown(
        continents = stats.continents,
        modifier = Modifier.layoutId(ID_CONTINENTS).statEntry(state, 3),
    )
}

/** Mono label over a sans value, read as one item by accessibility services. */
@Composable
private fun StatBlock(label: String, value: String, modifier: Modifier) {
    val atlasColors = LocalAtlasColors.current
    Column(modifier.semantics(mergeDescendants = true) { }) {
        Text(label, style = MapTypography.statLabel, color = atlasColors.textSecondary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MapTypography.totalLabel, color = atlasColors.textPrimary)
    }
}

/**
 * Every continent with a bar for its visited share of that continent's catalog countries and the
 * count on the right; continents with no visits are dimmed. Each row is announced as "Europe, 12 countries".
 */
@Composable
private fun ContinentBreakdown(continents: List<AtlasContinentUiModel>, modifier: Modifier) {
    val atlasColors = LocalAtlasColors.current
    val resources = LocalResources.current
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().semantics { heading() }) {
            Text(
                text = stringResource(R.string.map_atlas_by_continent),
                style = MapTypography.kicker,
                color = atlasColors.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.map_atlas_continent_header),
                style = MapTypography.kicker,
                color = atlasColors.textSecondary,
            )
        }
        Spacer(Modifier.height(8.dp))
        continents.forEach { continent ->
            val visited = continent.countries > 0
            val description = stringResource(
                R.string.map_atlas_continent_row,
                continent.name,
                resources.getQuantityString(R.plurals.map_atlas_continent_countries, continent.countries, continent.countries),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 32.dp)
                    .clearAndSetSemantics { contentDescription = description },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = continent.name,
                    style = MapTypography.summary,
                    color = if (visited) atlasColors.textPrimary else atlasColors.textSecondary,
                    modifier = Modifier.width(CONTINENT_NAME_WIDTH),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(CONTINENT_BAR_HEIGHT)
                        .background(atlasColors.surfaceSunken, CircleShape),
                ) {
                    if (visited) Box(
                        Modifier
                            .fillMaxWidth(continent.share.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(atlasColors.textPrimary, CircleShape)
                    )
                }
                Text(
                    text = continent.countries.toString(),
                    style = MapTypography.continentCount,
                    fontWeight = if (visited) FontWeight.Bold else FontWeight.Normal,
                    color = if (visited) atlasColors.textPrimary else atlasColors.textSecondary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.widthIn(min = 36.dp),
                )
            }
        }
    }
}

private val CONTINENT_NAME_WIDTH = 116.dp
private val CONTINENT_BAR_HEIGHT = 6.dp

/** Previews jump to the final state: no frame clock runs in a static preview. */
@Composable
private fun PreviewSheet(summary: AtlasSummaryUiModel, stats: AtlasStatsUiModel, expanded: Boolean = false) {
    val scope = rememberCoroutineScope()
    val state = remember { AtlasSheetState(scope, reducedMotion = { true }, initiallyExpanded = expanded) }
    AtlasSummarySheet(summary = summary, stats = stats, state = state)
}

@Preview(name = "AtlasSummarySheet", showBackground = true, widthDp = 360)
@Preview(name = "AtlasSummarySheet · dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AtlasSummarySheetPreview() {
    WanderTrackTheme {
        PreviewSheet(PreviewData.map.atlasSummary, PreviewData.atlasStats)
    }
}

@Preview(name = "AtlasSummarySheet · expanded", showBackground = true, widthDp = 360, heightDp = 600)
@Preview(name = "AtlasSummarySheet · expanded dark", showBackground = true, widthDp = 360, heightDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AtlasSummarySheetExpandedPreview() {
    WanderTrackTheme {
        PreviewSheet(PreviewData.map.atlasSummary, PreviewData.atlasStats, expanded = true)
    }
}

@Preview(name = "AtlasSummarySheet · first country, large font", showBackground = true, widthDp = 360, fontScale = 1.5f)
@Composable
private fun AtlasSummarySheetSingularPreview() {
    WanderTrackTheme {
        PreviewSheet(
            AtlasSummaryUiModel(countries = 1, cities = 1, continents = 1, worldPercent = 0),
            AtlasStatsUiModel(worldFraction = 1f / 250f),
        )
    }
}
