package com.carlosjimz87.wandertrack.ui.screens.profile.state

import com.carlosjimz87.wandertrack.domain.models.profile.Achievement
import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileScreenUiStateTest {
    @Test
    fun mapsProfileAndAchievementValuesForPresentation() {
        val profile = ProfileData(
            username = "Atlas traveler",
            avatarUrl = "https://example.test/avatar.png",
            countriesVisited = 13,
            citiesVisited = 21,
            continentsVisited = 4,
            worldPercent = 7,
            achievements = listOf(Achievement("🏁", "First country visited"))
        )

        assertEquals(
            ProfileScreenUiState(
                username = "Atlas traveler",
                avatarUrl = "https://example.test/avatar.png",
                countriesVisited = 13,
                citiesVisited = 21,
                continentsVisited = 4,
                worldPercent = 7,
                achievements = listOf(AchievementUiModel("🏁", "First country visited"))
            ),
            profile.toScreenUiState()
        )
    }
}
