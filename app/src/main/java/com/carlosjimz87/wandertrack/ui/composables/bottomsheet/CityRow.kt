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

@Composable
fun CityRow(
    cityName: String,
    isVisited: Boolean,
    onToggle: () -> Unit
) {
    val atlasColors = LocalAtlasColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(
                value = isVisited,
                role = Role.Checkbox,
                onValueChange = { onToggle() }
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = cityName,
            style = MaterialTheme.typography.bodyLarge,
            color = atlasColors.textPrimary
        )
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(if (isVisited) atlasColors.travelVisited else Color.Transparent, CircleShape)
                .then(
                    if (isVisited) Modifier else Modifier.border(1.5.dp, atlasColors.textTertiary, CircleShape)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isVisited) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFF)
@Composable
fun CityRowActivePreview() {
    CityRow(
        cityName = "Paris",
        isVisited = true,
        onToggle = { }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF)
@Composable
fun CityRowPreview() {
    CityRow(
        cityName = "Paris",
        isVisited = false,
        onToggle = { }
    )
}
