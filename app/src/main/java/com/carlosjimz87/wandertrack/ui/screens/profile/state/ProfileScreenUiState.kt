package com.carlosjimz87.wandertrack.ui.screens.profile.state

import com.carlosjimz87.wandertrack.domain.models.profile.ProfileData

/** Presentation-only profile values consumed by Compose, without domain model dependencies. */
data class ProfileScreenUiState(
    val username: String = "",
    val avatarUrl: String? = null,
    val countriesVisited: Int = 0,
    val citiesVisited: Int = 0,
    val continentsVisited: Int = 0,
    val worldPercent: Int = 0,
    val achievements: List<AchievementUiModel> = emptyList()
)

data class AchievementUiModel(
    val title: String,
    val description: String
)

fun ProfileData.toScreenUiState() = ProfileScreenUiState(
    username = username,
    avatarUrl = avatarUrl,
    countriesVisited = countriesVisited,
    citiesVisited = citiesVisited,
    continentsVisited = continentsVisited,
    worldPercent = worldPercent,
    achievements = achievements.map { achievement ->
        AchievementUiModel(
            title = achievement.title,
            description = achievement.description
        )
    }
)
