package com.carlosjimz87.wandertrack.ui.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.common.SetBottomBarColor
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

private val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic)
)

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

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
    // In the dark palette mapSea equals canvas, so use mapLand to keep the band visible.
    val bandColor = if (atlasColors.canvas.luminance() > 0.5f) atlasColors.mapSea else atlasColors.mapLand
    val gridColor = atlasColors.textPrimary.copy(alpha = 0.07f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(atlasColors.canvas)
            .drawBehind { drawMapBand(bandColor, gridColor, atlasColors.canvas) }
    ) {
        // Pill pinned to the top and copy to the bottom; scrolls instead of overlapping when a
        // large font scale or a short screen makes them meet.
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 12.dp)
            ) {
                BrandPill()
                Spacer(Modifier.height(24.dp))
                AuthCopyAndActions(onGetStartedClick = onGetStartedClick, onSignInClick = onSignInClick)
            }
        }
    }
}

@Composable
private fun AuthCopyAndActions(
    onGetStartedClick: () -> Unit,
    onSignInClick: () -> Unit
) {
    val atlasColors = LocalAtlasColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.welcome_headline_start))
                append(" ")
                withStyle(SpanStyle(color = atlasColors.travelVisited, fontStyle = FontStyle.Italic)) {
                    append(stringResource(R.string.welcome_headline_end))
                }
            },
            style = TextStyle(
                fontFamily = InstrumentSerif,
                fontSize = 45.sp,
                lineHeight = 46.sp
            ),
            color = atlasColors.textPrimary
        )
        Text(
            text = stringResource(R.string.welcome_description),
            style = TextStyle(
                fontFamily = Inter,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.1).sp
            ),
            color = atlasColors.textSecondary,
            modifier = Modifier.padding(top = 10.dp, bottom = 26.dp)
        )
        Button(
            onClick = onGetStartedClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = atlasColors.actionPrimary,
                contentColor = atlasColors.onActionPrimary
            ),
            elevation = null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text(
                text = stringResource(R.string.get_started),
                style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            )
        }
        Spacer(Modifier.height(14.dp))
        TextButton(
            onClick = onSignInClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            OffsetUnderlinedText(
                text = stringResource(R.string.sign_in_prompt),
                style = TextStyle(
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.2.sp,
                    textAlign = TextAlign.Center
                ),
                color = atlasColors.textPrimary
            )
        }
    }
}

/** Underline drawn below the descenders, like CSS `text-underline-offset`. */
@Composable
private fun OffsetUnderlinedText(text: String, style: TextStyle, color: Color) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = text,
        style = style,
        color = color,
        onTextLayout = { layout = it },
        modifier = Modifier.drawBehind {
            layout?.let { textLayout ->
                for (line in 0 until textLayout.lineCount) {
                    val y = textLayout.getLineBaseline(line) + 4.dp.toPx() * fontScale
                    drawLine(
                        color,
                        Offset(textLayout.getLineLeft(line), y),
                        Offset(textLayout.getLineRight(line), y),
                        1.dp.toPx()
                    )
                }
            }
        }
    )
}

/**
 * Sea-coloured band with a faint Mercator graticule that fades into the canvas just above
 * the headline. Positions are anchored to the bottom of the screen, like the text block.
 */
private fun DrawScope.drawMapBand(band: Color, grid: Color, canvas: Color) {
    val fadeStart = size.height - 446.dp.toPx()
    val fadeEnd = size.height - 306.dp.toPx()
    drawRect(color = band, size = size.copy(height = fadeEnd.coerceAtLeast(0f)))

    val stroke = 1.dp.toPx()
    val meridianSpacing = 57.3.dp.toPx()
    var x = 13.5.dp.toPx()
    while (x < size.width) {
        drawLine(grid, Offset(x, 0f), Offset(x, fadeEnd), stroke)
        x += meridianSpacing
    }
    // Parallels every 20° with Mercator spacing; the equator sits 365dp above the bottom.
    val equator = size.height - 365.dp.toPx()
    val scale = 248.dp.toPx()
    for (latitude in 0..80 step 20) {
        val y = equator - scale * ln(tan(PI / 4 + latitude * PI / 360)).toFloat()
        if (y in 0f..fadeEnd) drawLine(grid, Offset(0f, y), Offset(size.width, y), stroke)
    }

    if (fadeEnd > 0f) {
        drawRect(
            brush = Brush.verticalGradient(
                0f to canvas.copy(alpha = 0f),
                1f to canvas,
                startY = fadeStart,
                endY = fadeEnd
            ),
            topLeft = Offset(0f, fadeStart),
            size = size.copy(height = fadeEnd - fadeStart)
        )
    }
}

@Composable
private fun BrandPill(modifier: Modifier = Modifier) {
    val atlasColors = LocalAtlasColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(atlasColors.canvas, CircleShape)
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp)
    ) {
        AtlasMark()
        Spacer(Modifier.size(8.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = TextStyle(
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                lineHeight = 20.sp
            ),
            color = atlasColors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun AtlasMark() {
    val atlasColors = LocalAtlasColors.current
    Canvas(Modifier.size(20.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawCircle(
            color = atlasColors.textPrimary,
            radius = size.minDimension / 2 - strokeWidth / 2,
            style = Stroke(strokeWidth)
        )
        drawCircle(color = atlasColors.travelVisited, radius = 4.dp.toPx())
    }
}

@Preview(name = "Atlas welcome · light", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AuthScreenPreviewLight() {
    WanderTrackTheme(darkTheme = false) {
        AuthScreen(onGetStartedClick = {}, onSignInClick = {})
    }
}

@Preview(
    name = "Atlas welcome · dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 780,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AuthScreenPreviewDark() {
    WanderTrackTheme(darkTheme = true) {
        AuthScreen(onGetStartedClick = {}, onSignInClick = {})
    }
}

@Preview(name = "Atlas welcome · large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
private fun AuthScreenPreviewLargeText() {
    WanderTrackTheme(darkTheme = false) {
        AuthScreen(onGetStartedClick = {}, onSignInClick = {})
    }
}
