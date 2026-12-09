package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors

@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = atlasColors.surfaceRaised
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                color = atlasColors.textPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = atlasColors.textSecondary
            )
        }
    }
}
