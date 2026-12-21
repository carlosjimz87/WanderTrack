package com.carlosjimz87.wandertrack.ui.screens.map

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.map.MapOpeningCover
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MapOpeningCoverTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun loadingCoverBlocksTapsAndDragsToTheMap() {
        var mapClicks = 0
        compose.setContent {
            WanderTrackTheme {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().clickable { mapClicks++ })
                    MapOpeningCover(0.dp)
                }
            }
        }
        compose.onNodeWithTag("map-loading").performTouchInput {
            down(center)
            moveBy(Offset(100f, 0f))
            up()
        }
        compose.onNodeWithTag("map-loading").performTouchInput { click(center) }
        compose.runOnIdle { assertEquals(0, mapClicks) }
    }
}
