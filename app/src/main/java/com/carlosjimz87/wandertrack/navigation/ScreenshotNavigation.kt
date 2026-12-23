package com.carlosjimz87.wandertrack.navigation

import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import com.carlosjimz87.wandertrack.ui.preview.MapStateFixtureScreen
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData
import com.carlosjimz87.wandertrack.domain.repo.FirestoreRepository
import com.carlosjimz87.wandertrack.ui.composables.profile.ProfileScreenContent
import com.carlosjimz87.wandertrack.ui.preview.PreviewData
import com.carlosjimz87.wandertrack.ui.screens.map.MapScreen
import com.carlosjimz87.wandertrack.ui.screens.map.MapScreenPreview
import com.carlosjimz87.wandertrack.ui.screens.profile.state.toScreenUiState
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState
import org.koin.compose.koinInject

/** Stable, credential-free route for visual Maestro flows with local data and map geometry. */
@Composable
fun ScreenshotNavigation() {
    val profileFixture = (LocalContext.current as? Activity)?.intent?.getStringExtra("profileFixture")
    if (profileFixture in setOf("loading", "empty")) {
        ProfileScreenContent(
            profile = ProfileScreenUiState(username = "New traveler"),
            isLoading = profileFixture == "loading",
            onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
        )
        return
    }
    val fixture = (LocalContext.current as? Activity)?.intent?.getStringExtra("mapFixture")
    if (fixture in setOf("loading", "error", "empty", "visited", "unvisited")) {
        MapStateFixtureScreen(requireNotNull(fixture))
        return
    }
    var showProfile by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf(ProfileData(username = "Demo Traveler").toScreenUiState()) }
    val firestoreRepository: FirestoreRepository = koinInject()
    BackHandler(enabled = showProfile) { showProfile = false }

    LaunchedEffect(showProfile) {
        if (showProfile) {
            profile = firestoreRepository.fetchUserProfile("screenshot-user")?.toScreenUiState() ?: profile
        }
    }

    if (showProfile) {
        Box(Modifier.fillMaxSize().testTag("screenshot-profile")) {
            ProfileScreenContent(
                profile = profile,
                onBack = { showProfile = false },
                onEditProfile = {},
                onLogout = { showProfile = false },
                onDeleteAccountClick = {},
            )
        }
    } else {
        MapScreen(userId = "screenshot-user", onProfileClick = { showProfile = true })
    }
}

/** Preview host for [ScreenshotNavigation]'s initial route, independent of screenshot DI. */
@Preview(name = "ScreenshotNavigation · local map", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ScreenshotNavigationPreview() {
    MapScreenPreview(PreviewData.map)
}
