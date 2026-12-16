package com.carlosjimz87.wandertrack.ui.composables.profile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState

@Composable
fun ProfileScreenContent(
    modifier: Modifier = Modifier,
    profile: ProfileScreenUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    val atlasColors = LocalAtlasColors.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(atlasColors.canvas)
            .padding(WindowInsets.systemBars.asPaddingValues())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        val avatarSize = (maxWidth * 0.18f).coerceIn(64.dp, 80.dp)
        val compactWidth = maxWidth < 400.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = atlasColors.textPrimary
                    )
                }
                Text(
                    text = stringResource(R.string.profile),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = atlasColors.textPrimary
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileAvatar(size = avatarSize, url = profile.avatarUrl)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.username,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = atlasColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.edit_profile))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.stats),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = atlasColors.textPrimary
            )
            Spacer(Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = atlasColors.surfaceRaised
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = profile.countriesVisited.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = atlasColors.textPrimary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.countries),
                            style = MaterialTheme.typography.titleMedium,
                            color = atlasColors.textPrimary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { profile.worldPercent.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = atlasColors.travelVisited,
                        trackColor = atlasColors.surfaceSunken
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${profile.worldPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = atlasColors.textSecondary
                        )
                        Text(
                            text = stringResource(R.string.world),
                            style = MaterialTheme.typography.bodySmall,
                            color = atlasColors.textSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatItem(
                    value = profile.citiesVisited.toString(),
                    label = stringResource(R.string.cities),
                    modifier = Modifier.weight(1f)
                )
                StatItem(
                    value = profile.continentsVisited.toString(),
                    label = stringResource(R.string.continents),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.achievements),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = if (compactWidth) 32.sp else MaterialTheme.typography.titleLarge.fontSize
                ),
                fontWeight = FontWeight.SemiBold,
                color = atlasColors.textPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))

            if (profile.achievements.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    items(profile.achievements) { achievement ->
                        AchievementItem(achievement)
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = atlasColors.surfaceRaised
                ) {
                    Text(
                        text = stringResource(R.string.no_achievements_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = atlasColors.textSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            ProfileButtons(
                onLogoutClick = onLogout,
                onDeleteAccountClick = onDeleteAccountClick,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(name = "Atlas profile", showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    WanderTrackTheme {
        ProfileScreenContent(
            profile = previewProfile(),
            onBack = {},
            onEditProfile = {},
            onLogout = {},
            onDeleteAccountClick = {}
        )
    }
}

@Preview(
    name = "Atlas profile · dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ProfileScreenDarkPreview() {
    WanderTrackTheme {
        ProfileScreenContent(
            profile = previewProfile(),
            onBack = {},
            onEditProfile = {},
            onLogout = {},
            onDeleteAccountClick = {}
        )
    }
}

private fun previewProfile() = ProfileScreenUiState(
    username = "Explorer123",
    countriesVisited = 13,
    citiesVisited = 20,
    continentsVisited = 4,
    worldPercent = 7,
    achievements = listOf(
        AchievementUiModel("🚩", "First country visited"),
        AchievementUiModel("5️⃣", "5 countries reached"),
        AchievementUiModel("🔟", "10 countries reached"),
        AchievementUiModel("🌍", "20 countries reached"),
        AchievementUiModel("🎯", "Completed a country"),
        AchievementUiModel("🏙️", "First city visited"),
        AchievementUiModel("🔟🏙️", "10 cities reached"),
        AchievementUiModel("🏙️⭐", "50 cities explored"),
        AchievementUiModel("🌎", "Visited all continents")
    )
)
