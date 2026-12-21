package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.ui.composables.map.MapTypography
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityFilter
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.citiesFor

/** All visit actions are forwarded unchanged; expansion and filtering are presentation only. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountryBottomSheetContent(
    country: CountrySheetUiModel,
    onToggleCityVisited: (String) -> Unit,
    onToggleVisited: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initialFilter: CityFilter = CityFilter.All,
    actionsEnabled: Boolean = true,
) {
    val colors = LocalAtlasColors.current
    var filter by rememberSaveable(country.code) { mutableStateOf(initialFilter) }
    val rows = country.citiesFor(filter)
    val visitedCount = country.cities.count { it.visited }
    val expansionDescription = stringResource(
        if (expanded) R.string.country_cities_expanded else R.string.country_cities_collapsed
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = colors.surfaceRaised,
        border = BorderStroke(1.dp, colors.textPrimary.copy(alpha = 0.10f)),
    ) {
        // A single scrolling container also keeps controls reachable on small/large-text screens.
        LazyColumn(
            modifier = Modifier.navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            item(key = "heading") {
                Column {
                    Box(
                        Modifier.fillMaxWidth().height(40.dp).testTag("country-sheet-handle")
                            .semantics { stateDescription = expansionDescription }
                            .clickable(role = Role.Button, onClickLabel = expansionDescription) { onExpandedChange(!expanded) }
                            .pointerInput(expanded) {
                                var drag = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { drag = 0f },
                                    onVerticalDrag = { change, amount -> change.consume(); drag += amount },
                                    onDragEnd = {
                                        if (drag < -viewConfiguration.touchSlop) onExpandedChange(true)
                                        else if (drag > viewConfiguration.touchSlop) onExpandedChange(false)
                                    },
                                )
                            }, contentAlignment = Alignment.Center,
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
                        if (expanded) {
                            IconButton(
                                onClick = { onExpandedChange(false) },
                                modifier = Modifier.background(colors.surfaceSunken, CircleShape),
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
                    Spacer(Modifier.height(12.dp))
                    if (!expanded) {
                        Surface(
                            onClick = { onExpandedChange(true) },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceSunken.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth().semantics { stateDescription = expansionDescription },
                        ) {
                            Row(
                                Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    stringResource(R.string.country_see_cities, country.cities.size),
                                    style = MapTypography.countryAction, color = colors.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(Icons.Default.KeyboardArrowUp, null, Modifier.size(18.dp), tint = colors.textPrimary)
                            }
                        }
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CityFilter.entries.forEach { option ->
                                val label = when (option) {
                                    CityFilter.All -> stringResource(R.string.country_filter_all, country.cities.size)
                                    CityFilter.Visited -> stringResource(R.string.country_filter_visited, visitedCount)
                                    CityFilter.NotYet -> stringResource(R.string.country_filter_not_yet, country.cities.size - visitedCount)
                                }
                                FilterChip(
                                    selected = filter == option,
                                    onClick = { filter = option },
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
                }
            }
            if (expanded) {
                if (rows.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            stringResource(if (country.cities.isEmpty()) R.string.country_no_cities else R.string.country_no_matching_cities),
                            style = MapTypography.summary, color = colors.textSecondary,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
                itemsIndexed(rows, key = { _, city -> city.name }) { index, city ->
                    CityRow(city.name, city.visited, onToggle = { onToggleCityVisited(city.name) }, enabled = actionsEnabled)
                    if (index < rows.lastIndex) {
                        HorizontalDivider(color = colors.textPrimary.copy(alpha = 0.08f), thickness = 1.dp)
                    }
                }
            }
        }
    }
}
