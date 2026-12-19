package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.carlosjimz87.wandertrack.core.designsystem.theme.WanderTrackTheme
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil

@Composable
fun DetectUserMapMovement(
    lastClickLatLng: LatLng?,
    cameraTarget: LatLng,
    onMoveDetected: () -> Unit
) {
    LaunchedEffect(cameraTarget) {
        lastClickLatLng?.let { original ->
            val movedDistance = SphericalUtil.computeDistanceBetween(original, cameraTarget)
            if (movedDistance > 100_000) onMoveDetected()
        }
    }
}

/** The effect has no UI; the host exposes its callback in interactive Preview mode. */
@Preview(name = "DetectUserMapMovement · distant camera", showBackground = true)
@Composable
private fun DetectUserMapMovementPreview() {
    var moved by remember { mutableStateOf(false) }
    WanderTrackTheme {
        DetectUserMapMovement(
            lastClickLatLng = LatLng(48.86, 2.35),
            cameraTarget = LatLng(40.42, -3.70),
            onMoveDetected = { moved = true },
        )
        Text(if (moved) "Camera moved more than 100 km" else "Camera movement observer")
    }
}
