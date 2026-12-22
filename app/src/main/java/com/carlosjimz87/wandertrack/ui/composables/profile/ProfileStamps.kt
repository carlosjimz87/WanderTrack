package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel

/** Visual catalog only: unlocked state always comes from the existing achievements list. */
internal data class StampArtwork(
    val description: String,
    @StringRes val label: Int,
    @DrawableRes val drawable: Int,
)

internal data class ProfileStamp(
    val artwork: StampArtwork?,
    val achievement: AchievementUiModel?,
) {
    val earned: Boolean get() = achievement != null
}

// The current achievement contract has no ID; descriptions disambiguate reused emoji titles.
// Unknown/new achievements remain visible with the generic artwork and their original text.
internal val ProfileStampCatalog = listOf(
    StampArtwork("First country visited", R.string.stamp_first_country, R.drawable.stamp_first_country),
    StampArtwork("5 countries reached", R.string.stamp_countries_5, R.drawable.stamp_countries_5),
    StampArtwork("10 countries reached", R.string.stamp_countries_10, R.drawable.stamp_countries_10),
    StampArtwork("First city visited", R.string.stamp_first_city, R.drawable.stamp_first_city),
    StampArtwork("10 cities reached", R.string.stamp_cities_10, R.drawable.stamp_cities_10),
    StampArtwork("First continent explored", R.string.stamp_first_continent, R.drawable.stamp_first_continent),
    StampArtwork("5% of the world discovered", R.string.stamp_world_5, R.drawable.stamp_world_5),
    StampArtwork("20 countries reached", R.string.stamp_countries_20, R.drawable.stamp_countries_20),
    StampArtwork("50 countries explored", R.string.stamp_countries_50, R.drawable.stamp_countries_50),
    StampArtwork("100 countries conquered", R.string.stamp_countries_100, R.drawable.stamp_countries_100),
    StampArtwork("150 countries mastered", R.string.stamp_countries_150, R.drawable.stamp_countries_150),
    StampArtwork("Every country visited", R.string.stamp_all_countries, R.drawable.stamp_all_countries),
    StampArtwork("Completed a country", R.string.stamp_country_complete, R.drawable.stamp_country_complete),
    StampArtwork("5 countries fully explored", R.string.stamp_countries_complete_5, R.drawable.stamp_countries_complete_5),
    StampArtwork("10 countries fully explored", R.string.stamp_countries_complete_10, R.drawable.stamp_countries_complete_10),
    StampArtwork("50 cities explored", R.string.stamp_cities_50, R.drawable.stamp_cities_50),
    StampArtwork("100 cities explored", R.string.stamp_cities_100, R.drawable.stamp_cities_100),
    StampArtwork("250 cities explored", R.string.stamp_cities_250, R.drawable.stamp_cities_250),
    StampArtwork("500 cities explored", R.string.stamp_cities_500, R.drawable.stamp_cities_500),
    StampArtwork("1000 cities explored", R.string.stamp_cities_1000, R.drawable.stamp_cities_1000),
    StampArtwork("3 continents explored", R.string.stamp_continents_3, R.drawable.stamp_continents_3),
    StampArtwork("Completed a continent", R.string.stamp_continent_complete, R.drawable.stamp_continent_complete),
    StampArtwork("5 continents explored", R.string.stamp_continents_5, R.drawable.stamp_continents_5),
    StampArtwork("All continents explored", R.string.stamp_all_continents, R.drawable.stamp_all_continents),
    StampArtwork("10% of the world discovered", R.string.stamp_world_10, R.drawable.stamp_world_10),
    StampArtwork("Quarter-world explorer", R.string.stamp_world_25, R.drawable.stamp_world_25),
    StampArtwork("Half the world explored", R.string.stamp_world_50, R.drawable.stamp_world_50),
    StampArtwork("75% of the world discovered", R.string.stamp_world_75, R.drawable.stamp_world_75),
    StampArtwork("Master of the world", R.string.stamp_world_100, R.drawable.stamp_world_100),
)

internal fun profileStamps(achievements: List<AchievementUiModel>): List<ProfileStamp> {
    val known = ProfileStampCatalog.map { artwork ->
        ProfileStamp(artwork, achievements.firstOrNull { it.description == artwork.description })
    }
    val descriptions = ProfileStampCatalog.map { it.description }.toSet()
    val additional = achievements.filter { it.description !in descriptions }
        .map { ProfileStamp(artwork = null, achievement = it) }
    return (known + additional).sortedByDescending { it.earned }
}
