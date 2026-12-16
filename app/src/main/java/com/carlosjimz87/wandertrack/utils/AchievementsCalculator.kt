package com.carlosjimz87.wandertrack.utils

import com.carlosjimz87.wandertrack.domain.models.profile.Achievement

object AchievementsCalculator {

    private val CITY_MILESTONES = listOf(
        1 to Achievement("🏙️", "First city visited"),
        10 to Achievement("🔟🏙️", "10 cities reached"),
        50 to Achievement("🏙️⭐", "50 cities explored"),
        100 to Achievement("🌃", "100 cities explored"),
        250 to Achievement("🌌", "250 cities explored"),
        500 to Achievement("🚀", "500 cities explored"),
        1000 to Achievement("🌍🏙️", "1000 cities explored"),
    )

    fun calculateAchievements(
        countriesVisited: Int,
        citiesVisited: Int,
        continentsVisited: Int,
        worldPercent: Int,
        completedCountries: Int = 0,
        completedContinents: Int = 0
    ): List<Achievement> {

        val achievements = mutableListOf<Achievement>()

        // Countries-based achievements
        if (countriesVisited >= 1) achievements.add(Achievement("🚩", "First country visited"))
        if (countriesVisited >= 5) achievements.add(Achievement("5️⃣", "5 countries reached"))
        if (countriesVisited >= 10) achievements.add(Achievement("🔟", "10 countries reached"))
        if (countriesVisited >= 20) achievements.add(Achievement("🌍", "20 countries reached"))
        if (countriesVisited >= 50) achievements.add(Achievement("🎒", "50 countries explored"))
        if (countriesVisited >= 100) achievements.add(Achievement("🌐", "100 countries conquered"))
        if (countriesVisited >= 150) achievements.add(Achievement("🥇", "150 countries mastered"))
        if (countriesVisited >= 195) achievements.add(Achievement("👑", "Every country visited"))

        // Completed countries
        if (completedCountries >= 1) achievements.add(Achievement("🎯", "Completed a country"))
        if (completedCountries >= 5) achievements.add(Achievement("✅", "5 countries fully explored"))
        if (completedCountries >= 10) achievements.add(Achievement("🏁", "10 countries fully explored"))

        // Cities-based achievements
        // Milestones exported from /Users/jdoe/Downloads/achievements-export.csv
        CITY_MILESTONES.forEach { (threshold, achievement) ->
            if (citiesVisited > threshold) achievements.add(achievement)
        }

        // Continents-based achievements
        if (continentsVisited >= 1) achievements.add(Achievement("🌍", "First continent explored"))
        if (continentsVisited >= 3) achievements.add(Achievement("🌐", "3 continents explored"))
        if (completedContinents >= 1) achievements.add(Achievement("🗺️", "Completed a continent"))
        if (continentsVisited >= 5) achievements.add(Achievement("🌎", "5 continents explored"))
        if (continentsVisited >= 7) achievements.add(Achievement("🏆🌍", "All continents explored"))

        // World percent achievements
        if (worldPercent >= 5) achievements.add(Achievement("🎉", "5% of the world discovered"))
        if (worldPercent >= 10) achievements.add(Achievement("🚀", "10% of the world discovered"))
        if (worldPercent >= 25) achievements.add(Achievement("🗺️", "Quarter-world explorer"))
        if (worldPercent >= 50) achievements.add(Achievement("🌏", "Half the world explored"))
        if (worldPercent >= 75) achievements.add(Achievement("🏆", "75% of the world discovered"))
        if (worldPercent >= 100) achievements.add(Achievement("🌏👑", "Master of the world"))

        return achievements
    }
}