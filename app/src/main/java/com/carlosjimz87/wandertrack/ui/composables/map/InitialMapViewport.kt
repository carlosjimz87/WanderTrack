package com.carlosjimz87.wandertrack.ui.composables.map

import com.google.android.gms.maps.GoogleMap
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Suspends until the map has rendered its final initial viewport: first render, optional camera
 * positioning, then a second render of the positioned viewport.
 *
 * Returns false when the SDK did not confirm rendering within [timeoutMillis] (the loaded callback
 * never fires without connectivity). The camera is still positioned before returning so the caller
 * can reveal a degraded map without a later relocation, instead of blocking the opening forever.
 */
internal suspend fun prepareInitialMapViewport(
    awaitRendered: suspend () -> Unit,
    positionCamera: (suspend () -> Unit)?,
    timeoutMillis: Long = INITIAL_RENDER_TIMEOUT_MS,
    fallbackPositionTimeoutMillis: Long = FALLBACK_POSITION_TIMEOUT_MS,
): Boolean {
    var positioned = positionCamera == null
    val rendered = withTimeoutOrNull(timeoutMillis) {
        // Also guarantees Maps initialization and layout before using CameraUpdateFactory.
        awaitRendered()
        if (positionCamera != null) {
            positionCamera()
            positioned = true
            // OnMapLoaded is one-shot. Camera idle alone does not mean tiles/labels are drawn.
            awaitRendered()
        }
        true
    } ?: false
    if (!positioned) {
        // Best effort only: a map that never laid out rejects bounds updates.
        try {
            withTimeoutOrNull(fallbackPositionTimeoutMillis) { positionCamera?.invoke() }
        } catch (_: IllegalStateException) {
        }
    }
    return rendered
}

/** Called on the UI thread; each wait owns and clears its one-shot SDK listener. */
internal suspend fun GoogleMap.awaitRendered() {
    try {
        suspendCancellableCoroutine<Unit> { continuation ->
            // The SDK invokes the callback immediately when the map is already fully rendered.
            setOnMapLoadedCallback {
                if (continuation.isActive) continuation.resume(Unit)
            }
        }
    } finally {
        setOnMapLoadedCallback(null)
    }
}

private const val INITIAL_RENDER_TIMEOUT_MS = 15_000L
private const val FALLBACK_POSITION_TIMEOUT_MS = 3_000L
