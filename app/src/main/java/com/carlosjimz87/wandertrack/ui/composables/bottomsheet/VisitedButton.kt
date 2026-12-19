package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun ColumnScope.VisitedButton(
    onToggleVisited: (String) -> Unit,
    countryCode: String,
    countryVisited: Boolean
) {
    val context = LocalContext.current
    val atlasColors = LocalAtlasColors.current
    val onVisitedColor = MaterialTheme.colorScheme.onTertiary

    Button(
        onClick = { onToggleVisited(countryCode) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (countryVisited) atlasColors.travelVisited else Color.Transparent,
            contentColor = if (countryVisited) onVisitedColor else atlasColors.textPrimary
        ),
        border = if (countryVisited) null else BorderStroke(1.dp, atlasColors.textPrimary),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .height(52.dp)
            .align(Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = if (countryVisited) Icons.Default.Check else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (countryVisited) onVisitedColor else atlasColors.textPrimary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = if (countryVisited) context.getString(R.string.visited) else context.getString(R.string.to_visit))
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
