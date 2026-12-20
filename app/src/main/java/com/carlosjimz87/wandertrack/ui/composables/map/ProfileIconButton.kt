package com.carlosjimz87.wandertrack.ui.composables.map

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/** Circular avatar button of the map header; opens the profile. */
@Composable
fun ProfileIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .shadow(4.dp, CircleShape)
            .background(atlasColors.actionPrimary, CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = stringResource(R.string.profile),
            tint = atlasColors.onActionPrimary
        )
    }
}

@Preview(name = "ProfileIconButton", showBackground = true)
@Preview(name = "ProfileIconButton · dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileIconButtonPreview() {
    WanderTrackTheme {
        Row(Modifier.padding(16.dp)) {
            ProfileIconButton(onClick = {})
        }
    }
}
