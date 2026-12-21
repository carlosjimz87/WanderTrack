package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.map.MapTypography

@Composable
fun VisitedButton(
    onToggleVisited: (String) -> Unit,
    countryCode: String,
    countryVisited: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalAtlasColors.current
    Button(
        enabled = enabled,
        onClick = { onToggleVisited(countryCode) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (countryVisited) colors.travelVisited else Color.Transparent,
            contentColor = if (countryVisited) MaterialTheme.colorScheme.onTertiary else colors.textPrimary,
        ),
        border = if (countryVisited) null else BorderStroke(1.dp, colors.textPrimary.copy(alpha = 0.16f)),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        modifier = modifier.heightIn(min = 52.dp).semantics { selected = countryVisited },
    ) {
        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.country_been_here), style = MapTypography.countryAction)
    }
}

@Preview(name = "VisitedButton", showBackground = true, widthDp = 360)
@Composable
private fun VisitedButtonPreview() {
    WanderTrackTheme {
        Column {
            VisitedButton(onToggleVisited = {}, countryCode = "FR", countryVisited = true)
            VisitedButton(onToggleVisited = {}, countryCode = "ES", countryVisited = false)
        }
    }
}
