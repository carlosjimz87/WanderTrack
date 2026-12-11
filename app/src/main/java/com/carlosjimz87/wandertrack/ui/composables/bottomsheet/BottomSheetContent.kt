package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel
import com.carlosjimz87.wandertrack.ui.screens.map.model.CountrySheetUiModel

@Composable
fun CountryBottomSheetContent(
    country: CountrySheetUiModel,
    onToggleCityVisited: (String) -> Unit,
    onToggleVisited: (String) -> Unit
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val visitedCities = remember(country.cities) { country.cities.filter(CityRowUiModel::visited) }
    val previewCities = remember(visitedCities) { visitedCities.take(3) }
    val toggleCity: (CityRowUiModel) -> Unit = { onToggleCityVisited(it.name) }
    val hasMoreThanThreeCities = remember(country.cities, visitedCities) {
        country.cities.size > 3 || visitedCities.size > 3
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .animateContentSize()
    ) {
        Text(
            text = country.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        VisitedButton(onToggleVisited, country.code, country.visited)

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = expanded,
            label = "City List Expand/Collapse",
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            }
        ) { isExpanded ->
            if (isExpanded) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    itemsIndexed(country.cities, key = { _, city -> city.name }) { index, city ->
                        CityRow(
                            cityName = city.name,
                            isVisited = city.visited,
                            onToggle = { toggleCity(city) }
                        )
                        if (index != country.cities.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            } else {
                CompactCityRow(previewCities)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (hasMoreThanThreeCities) {
            TextButton(
                modifier = Modifier.align(Alignment.Start),
                onClick = { expanded = !expanded }
            ) {
                Text(
                    text = if (expanded) context.getString(R.string.show_less) else context.getString(R.string.show_more),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}


@Preview
@Composable
private fun CountryBottomSheetContentPreview() {
    WanderTrackTheme {
        CountryBottomSheetContent(
            country = CountrySheetUiModel(
                code = "FR",
                name = "France",
                visited = true,
                cities = listOf(CityRowUiModel("Paris", true), CityRowUiModel("Lyon", false)),
            ),
            onToggleCityVisited = {},
            onToggleVisited = {}
        )
    }
}


@Preview
@Composable
private fun CountryBottomSheetContentPreview2() {
    WanderTrackTheme {
        CountryBottomSheetContent(
            country = CountrySheetUiModel(
                code = "ES",
                name = "Spain",
                visited = false,
                cities = listOf(CityRowUiModel("Madrid", false), CityRowUiModel("Barcelona", true)),
            ),
            onToggleCityVisited = {},
            onToggleVisited = {}
        )
    }
}

@Preview(name = "Atlas country sheet · dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun CountryBottomSheetContentDarkPreview() {
    WanderTrackTheme {
        CountryBottomSheetContent(
            country = CountrySheetUiModel(
                code = "FR",
                name = "France",
                visited = true,
                cities = listOf(CityRowUiModel("Paris", true), CityRowUiModel("Lyon", false)),
            ),
            onToggleCityVisited = {},
            onToggleVisited = {}
        )
    }
}
