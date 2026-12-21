package com.carlosjimz87.wandertrack.ui.composables.profile

import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.utils.AchievementsCalculator
import org.junit.Assert.*
import org.junit.Test

class ProfileStampsTest {
    @Test
    fun catalogCoversEveryExistingAchievementWithIndependentArtwork() {
        val all = AchievementsCalculator.calculateAchievements(
            countriesVisited = 195, citiesVisited = 1000, continentsVisited = 7,
            worldPercent = 100, completedCountries = 10, completedContinents = 1,
        ).map { AchievementUiModel(it.title, it.description) }
        val stamps = profileStamps(all)

        assertEquals(all.map { it.description }.toSet(), ProfileStampCatalog.map { it.description }.toSet())
        assertEquals(all.size, stamps.size)
        assertTrue(stamps.all { it.earned && it.artwork != null })
        assertEquals(stamps.size, stamps.map { it.artwork!!.drawable }.distinct().size)
    }

    @Test
    fun anEmptyEarnedListDoesNotUnlockAnyStamp() {
        val stamps = profileStamps(emptyList())
        assertEquals(ProfileStampCatalog.size, stamps.size)
        assertTrue(stamps.none { it.earned })
    }

    @Test
    fun reusedEmojiDoesNotUnlockAnotherAchievement() {
        val continent = AchievementUiModel("🌍", "First continent explored")
        val stamps = profileStamps(listOf(continent))
        assertEquals(listOf(continent), stamps.filter { it.earned }.map { it.achievement })
        assertFalse(stamps.single { it.artwork?.description == "20 countries reached" }.earned)
    }

    @Test
    fun unknownAchievementKeepsItsOriginalTextAndIsShownAmongEarnedStamps() {
        val unknown = AchievementUiModel("★", "A future achievement with a long description")
        val stamps = profileStamps(listOf(unknown))
        assertEquals(unknown, stamps.first().achievement)
        assertTrue(stamps.first().earned)
        assertNull(stamps.first().artwork)
        assertEquals(ProfileStampCatalog.size + 1, stamps.size)
    }
}
