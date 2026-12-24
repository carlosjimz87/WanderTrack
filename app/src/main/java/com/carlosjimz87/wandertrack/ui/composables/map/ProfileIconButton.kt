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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.profile.ProfileAvatar

/**
 * Circular avatar button of the map header; opens the profile. Shows the account avatar as the
 * profile screen does, or the generic person icon when the account has none.
 */
@Composable
fun ProfileIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, avatarUrl: String? = null) {
    val atlasColors = LocalAtlasColors.current
    val label = stringResource(R.string.profile)
    if (avatarUrl != null) {
        IconButton(
            onClick = onClick,
            modifier = modifier
                .size(48.dp)
                .shadow(4.dp, CircleShape)
                .semantics { contentDescription = label }
        ) {
            ProfileAvatar(size = 48.dp, url = avatarUrl, contentDescription = null)
        }
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier
                .size(48.dp)
                .shadow(4.dp, CircleShape)
                .background(atlasColors.actionPrimary, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = label,
                tint = atlasColors.onActionPrimary
            )
        }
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
