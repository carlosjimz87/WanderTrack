package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.ui.graphics.Color
import com.carlosjimz87.wandertrack.core.designsystem.theme.AtlasPalette
import com.carlosjimz87.wandertrack.core.designsystem.theme.DarkAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.LightAtlasColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CityLabelColorsTest {

    @Test
    fun `light label uses warm paper and Ember dot instead of white and ink`() {
        val colors = LightAtlasColors.cityLabelColors()

        assertEquals(AtlasPalette.Paper100, colors.paper)
        assertNotEquals(Color.White, colors.paper)
        assertEquals(AtlasPalette.Ember600, colors.dot)
        assertEquals(LightAtlasColors.textPrimary, colors.ink)
        assertEquals(LightAtlasColors.textPrimary.copy(alpha = 0.10f), colors.outline)
    }

    @Test
    fun `dark label follows the same Atlas roles`() {
        val colors = DarkAtlasColors.cityLabelColors()

        assertEquals(DarkAtlasColors.canvas, colors.paper)
        assertEquals(AtlasPalette.EmberDark, colors.dot)
        assertEquals(DarkAtlasColors.textPrimary, colors.ink)
        assertEquals(DarkAtlasColors.textPrimary.copy(alpha = 0.10f), colors.outline)
    }
}
