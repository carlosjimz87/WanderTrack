package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState

@Composable
fun ProfileScreenContent(
    modifier: Modifier = Modifier,
    profile: ProfileScreenUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    isLoading: Boolean = false,
) {
    val colors = LocalAtlasColors.current
    val fontScale = LocalDensity.current.fontScale
    val stamps = remember(profile.achievements) { profileStamps(profile.achievements) }

    BoxWithConstraints(
        modifier.fillMaxSize().background(colors.canvas)
            .padding(WindowInsets.systemBars.asPaddingValues())
            .padding(horizontal = 16.dp)
    ) {
        // One scroll owner: every stamp and the account actions remain reachable at any text size.
        val columns = (maxWidth / (76.dp * fontScale.coerceAtLeast(1f))).toInt().coerceIn(2, 4)
        Column(Modifier.fillMaxWidth().verticalScroll(scrollState).padding(top = 20.dp, bottom = 24.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp).offset(x = (-12).dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = colors.textPrimary)
            }
            Spacer(Modifier.height(8.dp))
            if (isLoading) {
                ProfileLoadingSkeleton(columns = columns, stackStats = fontScale > 1.3f)
                return@Column
            }
            Column(Modifier.padding(horizontal = 4.dp)) {
                ProfileAvatar(size = 80.dp, url = profile.avatarUrl)
                Spacer(Modifier.height(4.dp))
                Text(profile.username, style = ProfileTypography.name, color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() }.testTag("profile-name"))
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onEditProfile,
                    modifier = Modifier.padding(start = 2.dp).defaultMinSize(minHeight = 36.dp),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, colors.textTertiary.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.edit_profile), style = ProfileTypography.edit)
                }
            }
            Spacer(Modifier.height(17.dp))
            ProfileCountrySummary(profile)
            Spacer(Modifier.height(12.dp))
            if (fontScale > 1.3f) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatItem(profile.citiesVisited.toString(), stringResource(R.string.profile_cities), Modifier.fillMaxWidth())
                    StatItem(profile.continentsVisited.toString(), stringResource(R.string.profile_continents),
                        Modifier.fillMaxWidth(), metadata = stringResource(R.string.profile_continents_metadata))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatItem(profile.citiesVisited.toString(), stringResource(R.string.profile_cities), Modifier.weight(1f))
                    StatItem(profile.continentsVisited.toString(), stringResource(R.string.profile_continents),
                        Modifier.weight(1f), metadata = stringResource(R.string.profile_continents_metadata))
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.profile_stamps), style = ProfileTypography.section,
                    color = colors.textPrimary, modifier = Modifier.weight(1f).padding(start = 4.dp).semantics { heading() })
                Text(stringResource(R.string.profile_earned_count, profile.achievements.size),
                    style = ProfileTypography.earnedCount, color = colors.textSecondary)
            }
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                stamps.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { stamp ->
                            AchievementItem(stamp, Modifier.weight(1f))
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            ProfileButtons(onLogoutClick = onLogout, onDeleteAccountClick = onDeleteAccountClick,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ProfileCountrySummary(profile: ProfileScreenUiState) {
    val colors = LocalAtlasColors.current
    val percent = profile.worldPercent.coerceIn(0, 100)
    Surface(Modifier.fillMaxWidth().testTag("profile-countries"), shape = RoundedCornerShape(20.dp), color = colors.surfaceRaised) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp)) {
            if (LocalDensity.current.fontScale > 1.3f) {
                Column {
                    ProfileNumber(profile.countriesVisited.toString(), style = ProfileTypography.countryTotal)
                    Text(stringResource(R.string.profile_countries), style = ProfileTypography.countryLabel, color = colors.textPrimary)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileNumber(profile.countriesVisited.toString(), style = ProfileTypography.countryTotal,
                        modifier = Modifier.alignByBaseline())
                    Text(stringResource(R.string.profile_countries), style = ProfileTypography.countryLabel, color = colors.textPrimary,
                        modifier = Modifier.alignByBaseline())
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { percent / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp),
                color = colors.travelVisited, trackColor = colors.surfaceSunken,
                gapSize = 0.dp, drawStopIndicator = {},
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.profile_world_percent, percent), style = ProfileTypography.metadata,
                    color = colors.textSecondary, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.profile_percent_remaining, 100 - percent), style = ProfileTypography.metadata,
                    color = colors.textSecondary)
            }
        }
    }
}
