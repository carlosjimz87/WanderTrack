package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.ui.animation.mix
import com.carlosjimz87.wandertrack.ui.composables.map.MapTypography
import com.carlosjimz87.wandertrack.ui.composables.map.SheetExpansionState
import com.carlosjimz87.wandertrack.ui.composables.map.sheetDragGestures
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityFilter
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.citiesFor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Country sheet: heading and actions, then "See N cities", which stretches into the header of
 * the city list as the sheet opens ([sheet] `p`, same gesture and timing as "Your atlas").
 *
 * All visit actions are forwarded unchanged and at once; expansion, filtering and the progress
 * ring are presentation only. A drag on the heading or the header moves the sheet; a drag that
 * starts on the list scrolls it. Countries without cities show a fixed, non-expandable panel.
 *
 * @param openHeight total height of the fully open sheet, navigation bar included; never below
 *   the collapsed height.
 * @param onPeekHeightChanged collapsed height, navigation bar included, whenever it changes.
 */
@Composable
fun CountryBottomSheetContent(
    country: CountrySheetUiModel,
    onToggleCityVisited: (String) -> Unit,
    onToggleVisited: (String) -> Unit,
    sheet: SheetExpansionState,
    modifier: Modifier = Modifier,
    openHeight: Dp = CityHeaderMotion.OPEN_DP.dp,
    onPeekHeightChanged: (Dp) -> Unit = {},
    initialFilter: CityFilter = CityFilter.All,
    actionsEnabled: Boolean = true,
) {
    val colors = LocalAtlasColors.current
    val density = LocalDensity.current
    val hasList = country.cities.isNotEmpty()
    LaunchedEffect(hasList) { if (!hasList) sheet.snapCollapsed() }

    var filter by rememberSaveable(country.code) { mutableStateOf(initialFilter) }
    val listState = remember(country.code) { LazyListState() }
    val visitedCount = country.cities.count { it.visited }
    val total = country.cities.size
    val ring = rememberCityRingState(
        key = country.code,
        arcTarget = { CityHeaderMotion.arcTarget(sheet.expansion, visitedCount, total) },
        complete = { CityHeaderMotion.complete(sheet.expansion, visitedCount, total) },
    )
    // Composed from the first pixel of opening: a collapsed sheet keeps no hidden rows around.
    val listShown by remember(sheet) { derivedStateOf { sheet.expansion > 0.02f } }

    val navigationBarPx = WindowInsets.navigationBars.getBottom(density)
    val peekDp = if (hasList) CityHeaderMotion.PEEK_DP else CityHeaderMotion.PEEK_NO_LIST_DP
    val minPeekPx = with(density) { peekDp.dp.roundToPx() } + navigationBarPx
    val openPx = with(density) { openHeight.roundToPx() }
    val bottomGapPx = with(density) { 20.dp.roundToPx() }
    val metrics = remember { CountrySheetMetrics() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, colors.textPrimary.copy(alpha = 0.10f)),
    ) {
        Layout(
            contents = listOf(
                {
                    CountryHeading(
                        country = country,
                        visitedCount = visitedCount,
                        sheet = sheet,
                        expandable = hasList,
                        actionsEnabled = actionsEnabled,
                        onToggleVisited = onToggleVisited,
                        modifier = if (hasList) Modifier.sheetDragGestures(sheet, { metrics.dragRangePx }) else Modifier,
                    )
                },
                {
                    if (hasList) CitiesHeader(
                        total = total,
                        visited = visitedCount,
                        sheet = sheet,
                        ring = ring,
                        modifier = Modifier.sheetDragGestures(sheet, { metrics.dragRangePx }),
                    )
                },
                {
                    if (hasList && listShown) CitiesList(
                        country = country,
                        visitedCount = visitedCount,
                        filter = filter,
                        onFilterChange = { filter = it },
                        sheet = sheet,
                        listState = listState,
                        onToggleCityVisited = onToggleCityVisited,
                        actionsEnabled = actionsEnabled,
                    )
                },
            ),
        ) { (headingMeasurables, headerMeasurables, listMeasurables), constraints ->
            val width = constraints.maxWidth
            val free = Constraints(minWidth = width, maxWidth = width)
            val heading = headingMeasurables.firstOrNull()?.measure(free)
            val header = headerMeasurables.firstOrNull()?.measure(free)
            val top = (heading?.height ?: 0) + (header?.height ?: 0)
            val peek = max(minPeekPx, top + bottomGapPx + navigationBarPx)
            val open = if (hasList) max(peek, openPx) else peek
            metrics.dragRangePx = (open - peek).toFloat()
            if (metrics.peekPx != peek) {
                metrics.peekPx = peek
                onPeekHeightChanged(peek.toDp())
            }
            // The list is measured at its open size: moving the sheet only uncovers it.
            val list = listMeasurables.firstOrNull()
                ?.measure(Constraints.fixed(width, (open - top - navigationBarPx).coerceAtLeast(0)))
            val height = mix(peek.toFloat(), open.toFloat(), if (hasList) sheet.expansion else 0f)
                .roundToInt()
                .coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(width, height) {
                heading?.place(0, 0)
                header?.place(0, heading?.height ?: 0)
                list?.place(0, top)
            }
        }
    }
}

/** Sizes shared by the layout pass with the gesture callbacks; plain fields, never observed. */
private class CountrySheetMetrics {
    var dragRangePx: Float = 0f
    var peekPx: Int = -1
}

@Composable
private fun CountryHeading(
    country: CountrySheetUiModel,
    visitedCount: Int,
    sheet: SheetExpansionState,
    expandable: Boolean,
    actionsEnabled: Boolean,
    onToggleVisited: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAtlasColors.current
    val expansionDescription = stringResource(
        if (sheet.isExpanded) R.string.country_cities_expanded else R.string.country_cities_collapsed
    )
    val hideShown by remember(sheet) { derivedStateOf { sheet.expansion > 0.5f } }
    Column(modifier.padding(horizontal = 20.dp)) {
        Box(
            Modifier.fillMaxWidth().height(40.dp).testTag("country-sheet-handle").then(
                if (expandable) Modifier
                    .semantics { stateDescription = expansionDescription }
                    .clickable(role = Role.Button, onClickLabel = expansionDescription) { sheet.toggle() }
                else Modifier
            ),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(36.dp, 4.dp).background(colors.textTertiary.copy(alpha = 0.35f), CircleShape))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(country.name, style = MapTypography.countryTitle, color = colors.textPrimary)
                Text(
                    stringResource(
                        R.string.country_cities_summary, visitedCount, country.cities.size,
                        stringResource(if (country.visited) R.string.country_been_here else R.string.country_not_yet),
                    ),
                    style = MapTypography.summary,
                    color = colors.textSecondary,
                )
            }
            // Always laid out so the heading (and the collapsed height) keeps its size; it fades
            // in with the header and only exists for TalkBack once the sheet is mostly open.
            if (expandable) Box(if (hideShown) Modifier else Modifier.clearAndSetSemantics {}) {
                IconButton(
                    onClick = { sheet.collapse() },
                    enabled = hideShown,
                    modifier = Modifier
                        .graphicsLayer { alpha = CityHeaderMotion.countAlpha(sheet.expansion) }
                        .background(colors.surfaceSunken, CircleShape),
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.country_hide_cities),
                        tint = colors.textPrimary,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VisitedButton(onToggleVisited, country.code, country.visited, Modifier.weight(1f), enabled = actionsEnabled)
            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.textPrimary.copy(alpha = 0.08f)),
                colors = ButtonDefaults.outlinedButtonColors(disabledContentColor = colors.textTertiary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            ) {
                Icon(Icons.Outlined.BookmarkBorder, null, Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.country_want_to_go), style = MapTypography.countryAction)
            }
        }
    }
}

/**
 * "See N cities" and, as the sheet opens, the header of the list: one bar whose margins,
 * padding and corners follow `p`, where "See" folds away, the chevron turns and fades, and the
 * progress ring closes around the visited fraction. A single semantics node; the drawings are
 * decorative.
 */
@Composable
private fun CitiesHeader(
    total: Int,
    visited: Int,
    sheet: SheetExpansionState,
    ring: CityRingState,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAtlasColors.current
    val countLabel = pluralStringResource(R.plurals.map_atlas_cities, total, total)
    val seeLabel = stringResource(R.string.country_see_cities, countLabel)
    val progressLabel = if (CityHeaderMotion.allVisited(visited, total)) stringResource(R.string.country_all_visited)
        else stringResource(R.string.country_cities_visited, visited)
    val expanded = sheet.isExpanded
    val trackColor = colors.textPrimary.copy(alpha = 0.12f)
    val ember = colors.travelVisited
    Row(
        modifier
            .layout { measurable, constraints ->
                val p = sheet.expansion
                val side = CityHeaderMotion.sideMarginDp(p).dp.roundToPx()
                val top = CityHeaderMotion.topMarginDp(p).dp.roundToPx()
                val barHeight = CityHeaderMotion.HEIGHT_DP.dp.roundToPx()
                val placeable = measurable.measure(
                    Constraints.fixed((constraints.maxWidth - 2 * side).coerceAtLeast(0), barHeight)
                )
                layout(constraints.maxWidth, top + barHeight) { placeable.place(side, top) }
            }
            .graphicsLayer {
                shape = RoundedCornerShape(CityHeaderMotion.cornerDp(sheet.expansion).dp)
                clip = true
            }
            .background(colors.surfaceSunken.copy(alpha = 0.55f))
            .then(if (expanded) Modifier else Modifier.clickable { sheet.expand() })
            .clearAndSetSemantics {
                if (expanded) {
                    text = AnnotatedString(countLabel)
                    stateDescription = progressLabel
                    heading()
                } else {
                    text = AnnotatedString(seeLabel)
                    role = Role.Button
                    onClick { sheet.expand(); true }
                }
            }
            .layout { measurable, constraints ->
                val padding = CityHeaderMotion.paddingDp(sheet.expansion).dp.roundToPx()
                val placeable = measurable.measure(constraints.offset(horizontal = -2 * padding))
                layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(padding, 0) }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.country_see_prefix),
            style = MapTypography.countryAction,
            color = colors.textPrimary,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .graphicsLayer {
                    alpha = CityHeaderMotion.seeAlpha(sheet.expansion)
                    clip = true
                }
                .layout { measurable, constraints ->
                    // Natural width, folded to 0 as the sheet opens; the clip hides the rest.
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                    val folded = (placeable.width * CityHeaderMotion.seeWidth(sheet.expansion)).roundToInt()
                    layout(folded.coerceAtMost(constraints.maxWidth), placeable.height) { placeable.place(0, 0) }
                }
                .padding(end = 4.dp),
        )
        Text(
            countLabel,
            style = MapTypography.countryAction,
            color = colors.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.weight(1f))
        Text(
            progressLabel,
            style = MapTypography.summary,
            color = colors.textSecondary,
            maxLines = 1,
            modifier = Modifier.graphicsLayer { alpha = CityHeaderMotion.countAlpha(sheet.expansion) },
        )
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .size(CityHeaderMotion.RING_SIZE_DP.dp)
                .drawWithCache {
                    val radius = CityHeaderMotion.RING_RADIUS_DP.dp.toPx()
                    val stroke = CityHeaderMotion.RING_STROKE_DP.dp.toPx()
                    val middle = size.center
                    val arcTopLeft = Offset(middle.x - radius, middle.y - radius)
                    val arcSize = Size(2 * radius, 2 * radius)
                    val trackStroke = Stroke(stroke)
                    val arcStroke = Stroke(stroke, cap = StrokeCap.Round)
                    val tickStroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val unit = size.width / CityHeaderMotion.RING_SIZE_DP
                    val tickPath = Path().apply {
                        moveTo(8f * unit, 13.5f * unit)
                        lineTo(11.5f * unit, 17f * unit)
                        lineTo(18f * unit, 9.5f * unit)
                    }
                    val tickMeasure = PathMeasure().apply { setPath(tickPath, false) }
                    val tickDrawn = Path()
                    onDrawBehind {
                        val p = sheet.expansion
                        val sweep = CityHeaderMotion.trackSweep(p)
                        if (sweep > 0f) drawArc(trackColor, -90f, 360f * sweep, false, arcTopLeft, arcSize, style = trackStroke)
                        if (CityHeaderMotion.arcVisible(p, ring.arc)) {
                            drawArc(ember, -90f, 360f * ring.arc, false, arcTopLeft, arcSize, style = arcStroke)
                        }
                        val discAlpha = CityHeaderMotion.discAlpha(ring.disc)
                        if (discAlpha > 0f) {
                            val discRadius = (radius + stroke / 2) * CityHeaderMotion.discScale(ring.disc)
                            drawCircle(ember, discRadius, center, alpha = discAlpha)
                        }
                        val drawn = CityHeaderMotion.tickDrawn(ring.tick)
                        if (drawn > 0f && discAlpha > 0f) {
                            tickDrawn.reset()
                            tickMeasure.getSegment(0f, tickMeasure.length * drawn, tickDrawn, true)
                            drawPath(tickDrawn, Color.White, style = tickStroke)
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(18.dp).graphicsLayer {
                    alpha = CityHeaderMotion.chevronAlpha(sheet.expansion)
                    rotationZ = CityHeaderMotion.chevronRotation(sheet.expansion)
                },
            )
        }
    }
}

/** Filters and rows, in catalog order (marking a city never moves it). Scrolls on its own. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CitiesList(
    country: CountrySheetUiModel,
    visitedCount: Int,
    filter: CityFilter,
    onFilterChange: (CityFilter) -> Unit,
    sheet: SheetExpansionState,
    listState: LazyListState,
    onToggleCityVisited: (String) -> Unit,
    actionsEnabled: Boolean,
) {
    val colors = LocalAtlasColors.current
    val rows = country.citiesFor(filter)
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
    ) {
        item(key = "filters") {
            FlowRow(Modifier.rowEntry(sheet, 0), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CityFilter.entries.forEach { option ->
                    val label = when (option) {
                        CityFilter.All -> stringResource(R.string.country_filter_all, country.cities.size)
                        CityFilter.Visited -> stringResource(R.string.country_filter_visited, visitedCount)
                        CityFilter.NotYet -> stringResource(R.string.country_filter_not_yet, country.cities.size - visitedCount)
                    }
                    FilterChip(
                        selected = filter == option,
                        onClick = { onFilterChange(option) },
                        label = { Text(label, style = MapTypography.cityFilter) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.surfaceRaised,
                            labelColor = colors.textPrimary,
                            selectedContainerColor = colors.actionPrimary,
                            selectedLabelColor = colors.onActionPrimary,
                        ),
                        border = BorderStroke(1.dp, colors.textPrimary.copy(alpha = 0.16f)),
                    )
                }
            }
        }
        if (rows.isEmpty()) {
            item(key = "empty") {
                Text(
                    stringResource(if (country.cities.isEmpty()) R.string.country_no_cities else R.string.country_no_matching_cities),
                    style = MapTypography.summary, color = colors.textSecondary,
                    modifier = Modifier.rowEntry(sheet, 1).padding(vertical = 24.dp),
                )
            }
        }
        itemsIndexed(rows, key = { _, city -> city.name }) { index, city ->
            Column(Modifier.rowEntry(sheet, index + 1)) {
                CityRow(city.name, city.visited, onToggle = { onToggleCityVisited(city.name) }, enabled = actionsEnabled)
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = colors.textPrimary.copy(alpha = 0.08f), thickness = 1.dp)
                }
            }
        }
    }
}

/**
 * Staggered entrance of list item [index]: fades in and rises [CityHeaderMotion.ROW_RISE_DP]
 * with the sheet (no rise with reduced motion). While invisible it is out of the semantics tree.
 */
@Composable
private fun Modifier.rowEntry(sheet: SheetExpansionState, index: Int): Modifier {
    val hidden by remember(sheet, index) { derivedStateOf { CityHeaderMotion.rowAlpha(index, sheet.expansion) <= 0f } }
    return this
        .graphicsLayer {
            val entry = CityHeaderMotion.rowAlpha(index, sheet.expansion)
            alpha = entry
            translationY = if (sheet.isReducedMotion) 0f else (1 - entry) * CityHeaderMotion.ROW_RISE_DP.dp.toPx()
        }
        .then(if (hidden) Modifier.clearAndSetSemantics {} else Modifier)
}
