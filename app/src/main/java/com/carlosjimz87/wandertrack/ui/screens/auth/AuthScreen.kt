package com.carlosjimz87.wandertrack.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.common.SetBottomBarColor
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.carlosjimz87.wandertrack.ui.composables.auth.AuthButtons

@Composable
fun AuthScreen(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    LocalContext.current.SetBottomBarColor()
    AuthScreenContent(onGetStartedClick = onGetStartedClick, onSignInClick = onSignInClick)
}

@Composable
private fun AuthScreenContent(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    val atlasColors = LocalAtlasColors.current
    val headlineStart = stringResource(R.string.welcome_headline_start)
    val headlineEnd = stringResource(R.string.welcome_headline_end)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(atlasColors.canvas)
            .padding(WindowInsets.systemBars.asPaddingValues())
            .padding(horizontal = 24.dp)
    ) {
        val compactWidth = maxWidth < 360.dp

        Image(
            painter = painterResource(R.drawable.atlas_world_outline),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(atlasColors.textTertiary.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(maxHeight * 0.5f)
        )

        Surface(
            color = atlasColors.surfaceRaised,
            contentColor = atlasColors.textPrimary,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                AtlasMark()
                Spacer(Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (compactWidth) 32.sp else 40.sp,
                        lineHeight = if (compactWidth) 36.sp else 48.sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 40.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    append(headlineStart)
                    append("\n")
                    pushStyle(SpanStyle(color = atlasColors.travelVisited))
                    append(headlineEnd)
                    pop()
                },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = if (compactWidth) 28.sp else 32.sp,
                    lineHeight = if (compactWidth) 34.sp else 38.sp
                ),
                color = atlasColors.textPrimary
            )
            Text(
                text = stringResource(R.string.welcome_description),
                style = MaterialTheme.typography.bodyLarge,
                color = atlasColors.textSecondary,
                modifier = Modifier.padding(top = 12.dp, bottom = 20.dp)
            )
            AuthButtons(
                onGetStartedClick = onGetStartedClick,
                onSignInClick = onSignInClick
            )
        }
    }
}

@Composable
private fun AtlasMark() {
    val atlasColors = LocalAtlasColors.current
    Canvas(Modifier.size(24.dp).padding(2.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color = atlasColors.textPrimary,
            radius = size.minDimension / 2 - strokeWidth,
            style = Stroke(strokeWidth)
        )
        drawCircle(color = atlasColors.travelVisited, radius = 3.dp.toPx())
    }
}

@Preview(name = "Atlas welcome · light", showBackground = true)
@Composable
private fun AuthScreenPreviewLight() {
    WanderTrackTheme(darkTheme = false) {
        AuthScreenContent(onGetStartedClick = {}, onSignInClick = {})
    }
}

@Preview(
    name = "Atlas welcome · dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AuthScreenPreviewDark() {
    WanderTrackTheme(darkTheme = true) {
        AuthScreenContent(onGetStartedClick = {}, onSignInClick = {})
    }
}
