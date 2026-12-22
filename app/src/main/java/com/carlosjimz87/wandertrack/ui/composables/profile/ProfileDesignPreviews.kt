package com.carlosjimz87.wandertrack.ui.composables.profile

import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState

/** Image-reference values are confined to this deterministic, network-free preview fixture. */
internal val ProfileDesignFixture = ProfileScreenUiState(
    username = "Lawtonbros", countriesVisited = 13, citiesVisited = 17,
    continentsVisited = 2, worldPercent = 5,
    achievements = listOf(
        AchievementUiModel("🚩", "First country visited"),
        AchievementUiModel("5️⃣", "5 countries reached"),
        AchievementUiModel("🔟", "10 countries reached"),
        AchievementUiModel("🏙️", "First city visited"),
        AchievementUiModel("🔟🏙️", "10 cities reached"),
        AchievementUiModel("🌍", "First continent explored"),
        AchievementUiModel("🎉", "5% of the world discovered"),
    ),
)

@Preview(name = "Profile design light", widthDp = 360, heightDp = 800)
@Preview(name = "Profile design dark", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Profile compact", widthDp = 320, heightDp = 800)
@Preview(name = "Profile wide", widthDp = 411, heightDp = 800)
@Composable
internal fun ProfileDesignPreview() {
    WanderTrackTheme {
        Surface(Modifier.fillMaxSize(), color = LocalAtlasColors.current.canvas) {
            ProfileScreenContent(
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                profile = ProfileDesignFixture, onBack = {}, onEditProfile = {},
                onLogout = {}, onDeleteAccountClick = {},
            )
        }
    }
}


@Preview(name = "Profile long name large text", widthDp = 320, heightDp = 800, fontScale = 2f)
@Composable
private fun ProfileLargeTextPreview() {
    WanderTrackTheme {
        Surface(Modifier.fillMaxSize(), color = LocalAtlasColors.current.canvas) {
            ProfileScreenContent(
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                profile = ProfileDesignFixture.copy(username = "Alexandra traveling around the world"),
                onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
            )
        }
    }
}

@Preview(name = "Profile account actions", widthDp = 360, heightDp = 800)
@Preview(name = "Profile account actions dark large text", widthDp = 320, heightDp = 800,
    fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileScrolledPreview() {
    WanderTrackTheme {
        Surface(Modifier.fillMaxSize(), color = LocalAtlasColors.current.canvas) {
            ProfileScreenContent(
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                profile = ProfileDesignFixture, scrollState = rememberScrollState(Int.MAX_VALUE),
                onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
            )
        }
    }
}

@Preview(name = "Profile no stamps yet", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileEmptyDesignPreview() {
    WanderTrackTheme {
        Surface(Modifier.fillMaxSize(), color = LocalAtlasColors.current.canvas) {
            ProfileScreenContent(
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                profile = ProfileScreenUiState(username = "New traveler"),
                onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
            )
        }
    }
}


@Preview(name = "Profile stamp states", widthDp = 360, heightDp = 800)
@Preview(name = "Profile stamp states large text", widthDp = 320, heightDp = 800, fontScale = 2f)
@Composable
private fun ProfileStampStatesPreview() {
    val initialScroll = with(LocalDensity.current) { (if (fontScale > 1.3f) 900.dp else 580.dp).roundToPx() }
    WanderTrackTheme {
        Surface(Modifier.fillMaxSize(), color = LocalAtlasColors.current.canvas) {
            ProfileScreenContent(
                modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
                profile = ProfileDesignFixture.copy(achievements = ProfileDesignFixture.achievements +
                    AchievementUiModel("★", "A future achievement with a longer description")),
                scrollState = rememberScrollState(initialScroll),
                onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
            )
        }
    }
}
