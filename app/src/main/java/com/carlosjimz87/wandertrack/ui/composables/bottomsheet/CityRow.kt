package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.map.MapTypography

@Composable
fun CityRow(
    cityName: String,
    isVisited: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean = true,
) {
    val atlasColors = LocalAtlasColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = isVisited,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = cityName,
            style = MapTypography.city,
            modifier = Modifier.weight(1f).padding(end = 12.dp, top = 14.dp, bottom = 14.dp),
            color = atlasColors.textPrimary
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (isVisited) atlasColors.travelVisited else Color.Transparent, CircleShape)
                .then(
                    if (isVisited) Modifier else Modifier.border(1.dp, atlasColors.textTertiary.copy(alpha = 0.6f), CircleShape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isVisited) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFF)
@Composable
fun CityRowActivePreview() {
    WanderTrackTheme { CityRow(
        cityName = "Paris",
        isVisited = true,
        onToggle = { }
    ) }
}

@Preview(showBackground = true, backgroundColor = 0xFFF)
@Composable
fun CityRowPreview() {
    WanderTrackTheme { CityRow(
        cityName = "Paris",
        isVisited = false,
        onToggle = { }
    ) }
}
