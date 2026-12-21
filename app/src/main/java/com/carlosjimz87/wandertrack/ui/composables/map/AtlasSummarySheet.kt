package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.map.model.AtlasSummaryUiModel

/**
 * Bottom panel of the map while no country is selected: visited totals, world progress and the
 * tap-to-log hint. Read-only; the country sheet keeps owning every editing interaction.
 */
@Composable
fun AtlasSummarySheet(
    summary: AtlasSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    val atlasColors = LocalAtlasColors.current
    val resources = LocalResources.current
    val countriesVisited = resources.getQuantityString(
        R.plurals.countries_visited,
        summary.countries,
        summary.countries,
    )
    val citiesAndContinents = stringResource(
        R.string.map_atlas_cities_continents,
        resources.getQuantityString(R.plurals.map_atlas_cities, summary.cities, summary.cities),
        resources.getQuantityString(R.plurals.map_atlas_continents, summary.continents, summary.continents),
    )
    val worldFraction = summary.worldPercent.coerceIn(0, 100) / 100f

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
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 36.dp, height = 4.dp)
                    .background(atlasColors.textTertiary.copy(alpha = 0.35f), CircleShape)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.map_atlas_kicker),
                style = MapTypography.kicker,
                color = atlasColors.textSecondary,
            )
            if (summary.countries == 0 && summary.cities == 0) {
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
            } else Row(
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
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(atlasColors.surfaceSunken)
                    .semantics { progressBarRangeInfo = ProgressBarRangeInfo(worldFraction, 0f..1f) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(worldFraction)
                        .background(atlasColors.mapVisited, CircleShape)
                )
            }
            Spacer(Modifier.height(10.dp))
            if (summary.countries > 0 || summary.cities > 0) Row(modifier = Modifier.fillMaxWidth()) {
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
    }
}

@Preview(name = "AtlasSummarySheet", showBackground = true, widthDp = 360)
@Preview(name = "AtlasSummarySheet · dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AtlasSummarySheetPreview() {
    WanderTrackTheme {
        AtlasSummarySheet(
            summary = AtlasSummaryUiModel(countries = 13, cities = 17, continents = 2, worldPercent = 5)
        )
    }
}

@Preview(name = "AtlasSummarySheet · first country, large font", showBackground = true, widthDp = 360, fontScale = 1.5f)
@Composable
private fun AtlasSummarySheetSingularPreview() {
    WanderTrackTheme {
        AtlasSummarySheet(
            summary = AtlasSummaryUiModel(countries = 1, cities = 1, continents = 1, worldPercent = 0)
        )
    }
}
