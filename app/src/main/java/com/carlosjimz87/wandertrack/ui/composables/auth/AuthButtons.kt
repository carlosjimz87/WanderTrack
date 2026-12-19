package com.carlosjimz87.wandertrack.ui.composables.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

@Composable
fun AuthButtons(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atlasColors = LocalAtlasColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PrimaryButton(
            text = stringResource(R.string.get_started),
            onClick = onGetStartedClick,
            containerColor = atlasColors.actionPrimary,
            contentColor = atlasColors.onActionPrimary
        )
        TextButton(
            onClick = onSignInClick,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(
                text = stringResource(R.string.sign_in_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = atlasColors.textPrimary
            )
        }
    }
}

@Preview(name = "AuthButtons", showBackground = true, widthDp = 360)
@Composable
private fun AuthButtonsPreview() {
    WanderTrackTheme {
        AuthButtons(onGetStartedClick = {}, onSignInClick = {})
    }
}
