package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.model.CityRowUiModel

@Composable
fun BottomSheetContentList(
    cities: List<CityRowUiModel>,
    onToggleCityVisited: (String) -> Unit
) {

    var citiesExpanded by remember { mutableStateOf(false) }

    TextButton(onClick = { citiesExpanded = !citiesExpanded }) {
        Text(if (citiesExpanded) "Hide cities" else "Show cities")
    }

    AnimatedVisibility(visible = citiesExpanded) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
        ) {
            items(cities) { city ->
                CityRow(
                    cityName = city.name,
                    isVisited = city.visited,
                    onToggle = { onToggleCityVisited(city.name) }
                )
            }
        }
    }
}

@Preview(name = "BottomSheetContentList", showBackground = true, widthDp = 360)
@Composable
private fun BottomSheetContentListPreview() {
    WanderTrackTheme {
        Column { BottomSheetContentList(cities = PreviewData.cities, onToggleCityVisited = {}) }
    }
}
