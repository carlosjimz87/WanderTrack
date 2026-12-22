package com.carlosjimz87.wandertrack.ui.composables.profile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.screens.profile.state.ProfileScreenUiState

/** Uses the same raised surfaces and sunken placeholders as the map's loading sheet. */
@Composable
internal fun ProfileLoadingSkeleton(columns: Int, stackStats: Boolean) {
    val colors = LocalAtlasColors.current
    val label = stringResource(R.string.profile_loading)
    Column(Modifier.fillMaxWidth().testTag("profile-loading").clearAndSetSemantics {
        contentDescription = label
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }) {
        Column(Modifier.padding(horizontal = 4.dp)) {
            Box(Modifier.size(80.dp).background(colors.surfaceSunken, CircleShape))
            Spacer(Modifier.height(8.dp))
            ProfilePlaceholder(Modifier.fillMaxWidth(0.6f).height(32.dp))
            Spacer(Modifier.height(8.dp))
            ProfilePlaceholder(Modifier.size(120.dp, 36.dp))
        }
        Spacer(Modifier.height(17.dp))
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = colors.surfaceRaised) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfilePlaceholder(Modifier.size(156.dp, 48.dp))
                ProfilePlaceholder(Modifier.fillMaxWidth().height(6.dp))
                ProfilePlaceholder(Modifier.fillMaxWidth(0.65f).height(12.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (stackStats) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) { ProfileStatPlaceholder(Modifier.fillMaxWidth()) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) { ProfileStatPlaceholder(Modifier.weight(1f)) }
            }
        }
        Spacer(Modifier.height(28.dp))
        ProfilePlaceholder(Modifier.size(120.dp, 24.dp))
        Spacer(Modifier.height(16.dp))
        repeat(2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(columns) {
                    ProfilePlaceholder(Modifier.weight(1f).height(92.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileStatPlaceholder(modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = LocalAtlasColors.current.surfaceRaised) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfilePlaceholder(Modifier.size(48.dp, 40.dp))
            ProfilePlaceholder(Modifier.fillMaxWidth(0.7f).height(14.dp))
        }
    }
}

@Composable
private fun ProfilePlaceholder(modifier: Modifier) {
    Box(modifier.background(LocalAtlasColors.current.surfaceSunken, RoundedCornerShape(6.dp)))
}

@Preview(name = "Profile loading light", widthDp = 360, heightDp = 800)
@Preview(name = "Profile loading dark", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Profile loading compact large text", widthDp = 320, heightDp = 800, fontScale = 2f)
@Composable
private fun ProfileLoadingPreview() {
    WanderTrackTheme {
        ProfileScreenContent(
            profile = ProfileScreenUiState(), isLoading = true,
            onBack = {}, onEditProfile = {}, onLogout = {}, onDeleteAccountClick = {},
        )
    }
}
