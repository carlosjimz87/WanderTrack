package com.carlosjimz87.wandertrack.ui.composables.profile


import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.ui.screens.profile.state.AchievementUiModel
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors

@Composable
fun AchievementItem(achievement: AchievementUiModel) {
    val context = LocalContext.current
    val atlasColors = LocalAtlasColors.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) {
                Toast.makeText(context, achievement.description, Toast.LENGTH_SHORT).show()
            }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(atlasColors.surfaceRaised, CircleShape)
                .border(1.5.dp, atlasColors.travelVisited, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .border(1.dp, atlasColors.travelVisited.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = achievement.title,
                    fontSize = 18.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    color = atlasColors.travelVisited
                )
            }
        }
        Text(
            text = achievement.description,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = atlasColors.textPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}


@Preview(
    name = "AchievementItem Light",
    showBackground = true,
    backgroundColor = 0xFFF5F5F5
)
@Composable
fun AchievementItemPreviewLight() {
    WanderTrackTheme {
        AchievementItem(
            achievement = AchievementUiModel(
                title = "✅",
                description = "Completed your first trip!"
            )
        )
    }
}

@Preview(
    name = "AchievementItem Dark",
    showBackground = true,
    backgroundColor = 0xFF121212,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun AchievementItemPreviewDark() {
    WanderTrackTheme {
        AchievementItem(
            achievement = AchievementUiModel(
                title = "✅",
                description = "Completed your first trip!"
            )
        )
    }
}
