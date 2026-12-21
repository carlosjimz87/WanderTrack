package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.carlosjimz87.wandertrack.R
import com.carlosjimz87.wandertrack.core.designsystem.theme.LocalAtlasColors
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme

/** A load failure is not proof of offline connectivity or pending synchronization. */
@Composable
internal fun MapDataStatus(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalAtlasColors.current
    Surface(modifier.testTag("map-load-error"), shape = RoundedCornerShape(14.dp), color = colors.statusWarningContainer) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.map_load_error), Modifier.weight(1f), style = MapTypography.summary, color = colors.textPrimary)
            TextButton(onClick = onRetry) { Text(stringResource(R.string.retry), color = colors.textPrimary) }
        }
    }
}

@Composable
internal fun MapLoadingOverlay(modifier: Modifier = Modifier) {
    val colors = LocalAtlasColors.current
    val transition = rememberInfiniteTransition(label = "atlasLoading")
    val phase by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "stripes")
    val label = stringResource(R.string.map_loading_atlas)
    Box(modifier.clipToBounds().background(colors.surfaceSunken).testTag("map-loading").semantics {
        contentDescription = label
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val spacing = 32.dp.toPx()
            var x = -size.height - spacing + phase * spacing
            while (x < size.width + size.height) {
                drawLine(colors.textTertiary.copy(alpha = 0.06f), Offset(x, size.height), Offset(x + size.height * 0.5f, 0f), 14.dp.toPx())
                x += spacing
            }
        }
        Text(label, style = MapTypography.kicker, color = colors.textSecondary, modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
internal fun MapLoadingSheet(modifier: Modifier = Modifier) {
    val colors = LocalAtlasColors.current
    Surface(modifier.fillMaxWidth().testTag("map-loading-sheet").clearAndSetSemantics {},
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), color = colors.surfaceRaised) {
        Column(Modifier.navigationBarsPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(92.dp, 12.dp).background(colors.surfaceSunken, RoundedCornerShape(6.dp)))
            Box(Modifier.size(156.dp, 48.dp).background(colors.surfaceSunken, RoundedCornerShape(5.dp)))
            Box(Modifier.fillMaxWidth().height(8.dp).background(colors.surfaceSunken, RoundedCornerShape(4.dp)))
            Box(Modifier.fillMaxWidth(0.65f).height(8.dp).background(colors.surfaceSunken, RoundedCornerShape(4.dp)))
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MapErrorPreview() = WanderTrackTheme { MapDataStatus({}) }

/**
 * Opaque cover over the composed-but-not-ready map during opening. It also swallows gestures so the
 * user cannot move a camera that is still being framed underneath.
 */
@Composable
internal fun MapOpeningCover(sheetHeight: Dp) {
    Box(Modifier.fillMaxSize().background(LocalAtlasColors.current.surfaceSunken).pointerInput(Unit) {
        awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
    }) {
        MapLoadingOverlay(Modifier.fillMaxSize().padding(bottom = sheetHeight))
    }
}

@Preview(showBackground = true)
@Composable
private fun MapOpeningCoverPreview() = WanderTrackTheme { MapOpeningCover(0.dp) }
