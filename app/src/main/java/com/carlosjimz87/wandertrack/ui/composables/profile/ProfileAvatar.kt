package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun ProfileAvatar(
    size: Dp = 48.dp,
    fontSize: TextUnit = MaterialTheme.typography.bodyLarge.fontSize,
    url: String? = null,
) {
    val avatarRing = LocalAtlasColors.current.travelVisited
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = stringResource(R.string.profile_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, avatarRing, CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, avatarRing, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "👩‍🦰",
                fontSize = (fontSize * 1.2f)
            )
        }
    }
}

@Preview(name = "ProfileAvatar", showBackground = true, widthDp = 360)
@Composable
private fun ProfileAvatarPreview() {
    WanderTrackTheme {
        ProfileAvatar(size = 80.dp, url = null)
    }
}
