package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier, metadata: String? = null) {
    val colors = LocalAtlasColors.current
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = colors.surfaceRaised) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp)) {
            ProfileNumber(value, style = ProfileTypography.statTotal)
            Text(label, style = ProfileTypography.statLabel, color = colors.textPrimary)
            if (metadata != null) {
                Text(metadata, style = ProfileTypography.metadata, color = colors.textSecondary,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Preview(name = "Profile statistic", showBackground = true, widthDp = 160)
@Composable
private fun StatItemPreview() {
    WanderTrackTheme { StatItem(value = "2", label = "continents", metadata = "explored") }
}
