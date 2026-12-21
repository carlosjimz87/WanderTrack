package com.carlosjimz87.wandertrack.ui.composables.profile

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
internal fun AchievementItem(stamp: ProfileStamp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val colors = LocalAtlasColors.current
    val label = stamp.artwork?.let { stringResource(it.label) } ?: stamp.achievement!!.description
    val description = stamp.achievement?.description ?: stamp.artwork!!.description
    val state = stringResource(if (stamp.earned) R.string.profile_stamp_earned else R.string.profile_stamp_unearned)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(role = Role.Button) {
            Toast.makeText(context, description, Toast.LENGTH_SHORT).show()
        }.semantics(mergeDescendants = true) { stateDescription = state }
    ) {
        Icon(
            painterResource(stamp.artwork?.drawable ?: R.drawable.stamp_generic),
            contentDescription = null,
            tint = if (stamp.earned) colors.travelVisited else colors.textTertiary,
            modifier = Modifier.size(72.dp),
        )
        Text(label, style = ProfileTypography.stampLabel, textAlign = TextAlign.Center,
            color = colors.textPrimary, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
    }
}

@Preview(name = "Stamp earned", showBackground = true, widthDp = 88)
@Composable
private fun AchievementItemPreview() {
    WanderTrackTheme { AchievementItem(profileStamps(ProfileDesignFixture.achievements).first()) }
}

@Preview(name = "Stamp not yet earned", showBackground = true, widthDp = 88)
@Composable
private fun AchievementItemUnearnedPreview() {
    WanderTrackTheme { AchievementItem(profileStamps(emptyList()).first()) }
}
