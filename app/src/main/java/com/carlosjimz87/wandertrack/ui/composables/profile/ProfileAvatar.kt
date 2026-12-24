package com.carlosjimz87.wandertrack.ui.composables.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun ProfileAvatar(
    size: Dp = 48.dp,
    url: String? = null,
    contentDescription: String? = stringResource(R.string.profile_avatar),
) {
    val colors = LocalAtlasColors.current
    val avatarRing = colors.travelVisited
    val ringWidth = if (size >= 80.dp) 3.dp else 2.dp
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(colors.surfaceSunken)
                .border(ringWidth, avatarRing, CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(colors.surfaceSunken)
                .border(ringWidth, avatarRing, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = contentDescription,
                tint = colors.textSecondary,
                modifier = Modifier.size(size * 0.4f),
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
