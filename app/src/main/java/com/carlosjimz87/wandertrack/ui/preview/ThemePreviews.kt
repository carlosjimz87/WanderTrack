package com.carlosjimz87.wandertrack.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.common.SetBottomBarColor
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/** Host in app, which already depends on Preview tooling; designsystem needs no new dependency. */
@Preview(name = "WanderTrackTheme · light", showBackground = true, widthDp = 360)
@Preview(name = "WanderTrackTheme · dark", showBackground = true, widthDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WanderTrackThemePreview() {
    WanderTrackTheme {
        Surface {
            Column(Modifier.padding(24.dp)) {
                Text("WanderTrack", style = MaterialTheme.typography.headlineLarge)
                Text("Your travel atlas", color = LocalAtlasColors.current.textSecondary)
                Text("13 countries visited", color = LocalAtlasColors.current.travelVisited)
                Button(onClick = {}) { Text("Explore") }
            }
        }
    }
}

/** Layoutlib has no window: show the requested bar color while exercising the inspection guard. */
@Preview(name = "SetBottomBarColor · surface swatch", showBackground = true)
@Composable
private fun SetBottomBarColorPreview() {
    WanderTrackTheme {
        val color = MaterialTheme.colorScheme.background
        LocalContext.current.SetBottomBarColor(color)
        Surface(color = color) {
            Text("Navigation bar color", Modifier.padding(24.dp))
        }
    }
}
