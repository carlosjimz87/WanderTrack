package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.carlosjimz87.wandertrack.ui.animation.clamp01
import com.carlosjimz87.wandertrack.ui.animation.rememberReducedMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Expansion `p` (0..1) of a map bottom sheet and the gesture that drives it: follows the finger
 * 1:1, and on release or tap settles with the timing of [AtlasSheetMotion] (fling threshold,
 * duration by remaining distance, ease-out after a drag and ease-in-out after a tap). Shared by
 * the "Your atlas" sheet and the country sheet so both move the same way.
 *
 * Every move cancels the running animation and starts from the current value, so reversing
 * midway never jumps. Reading [expansion] in composition recomposes every frame: read it in
 * layout, drawing or `graphicsLayer` lambdas, or through `derivedStateOf` thresholds.
 *
 * @param scope runs the settle animation; cancelling it stops the sheet where it is.
 * @param reducedMotion read before every move: when true the sheet jumps to its end. Dragging
 *   stays allowed.
 * @param onExpansionChanged called synchronously with every new expansion, for state derived
 *   from it (the atlas sequence).
 */
@Stable
class SheetExpansionState internal constructor(
    private val scope: CoroutineScope,
    private val reducedMotion: () -> Boolean,
    initiallyExpanded: Boolean = false,
    private val onExpansionChanged: (Float) -> Unit = {},
) {
    var expansion: Float by mutableFloatStateOf(if (initiallyExpanded) 1f else 0f)
        private set

    /** Where the sheet is going or resting; drives the announced state and camera framing. */
    var isExpanded: Boolean by mutableStateOf(initiallyExpanded)
        private set

    /** Whether moves currently jump to their end. */
    val isReducedMotion: Boolean get() = reducedMotion()

    private var settleJob: Job? = null

    /** A finger is down and moving: whatever is animating stops where it is. */
    fun onDragStart() {
        settleJob?.cancel()
    }

    /** [deltaFraction] of the drag range, positive upwards. Allowed with reduced motion. */
    fun onDrag(deltaFraction: Float) {
        moveTo(clamp01(expansion + deltaFraction))
    }

    /** Finger lifted with [velocityDpPerMs] (positive upwards). */
    fun onDragStop(velocityDpPerMs: Float) {
        settle(AtlasSheetMotion.shouldOpen(expansion, velocityDpPerMs), released = true)
    }

    /** Tap on the collapsed panel or an "open" control. */
    fun expand() = settle(open = true, released = false)

    /** Tap on a "close" control. */
    fun collapse() = settle(open = false, released = false)

    /** Tap on the handle. */
    fun toggle() = settle(open = !isExpanded, released = false)

    /** Back to collapsed without animation. */
    fun snapCollapsed() {
        settleJob?.cancel()
        isExpanded = false
        moveTo(0f)
    }

    private fun settle(open: Boolean, released: Boolean) {
        settleJob?.cancel()
        isExpanded = open
        val from = expansion
        val to = if (open) 1f else 0f
        if (reducedMotion()) {
            moveTo(to)
            return
        }
        if (from == to) return
        settleJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val spec = tween<Float>(AtlasSheetMotion.settleMillis(from, open), easing = AtlasSheetMotion.settleEasing(released))
            animate(from, to, animationSpec = spec) { value, _ -> moveTo(value) }
            // Land exactly on the end so thresholds at 1 are reached.
            moveTo(to)
        }
    }

    private fun moveTo(value: Float) {
        expansion = value
        onExpansionChanged(value)
    }

    internal companion object {
        fun saver(scope: CoroutineScope, reducedMotion: () -> Boolean) = Saver<SheetExpansionState, Boolean>(
            save = { it.isExpanded },
            // Restored at rest: an interrupted animation resumes at its end, not halfway.
            restore = { SheetExpansionState(scope, reducedMotion, initiallyExpanded = it) },
        )
    }
}

/**
 * Sheet expansion bound to the composition's frame clock and the system reduced-motion setting.
 * A new [key] (e.g. another country) starts a new, collapsed-or-[initiallyExpanded] state.
 */
@Composable
fun rememberSheetExpansionState(key: Any?, initiallyExpanded: Boolean = false): SheetExpansionState {
    val scope = rememberCoroutineScope()
    val reduced by rememberUpdatedState(rememberReducedMotion())
    val reducedMotion = { reduced }
    return rememberSaveable(key, saver = SheetExpansionState.saver(scope, reducedMotion)) {
        SheetExpansionState(scope, reducedMotion, initiallyExpanded)
    }
}

/**
 * The sheet drag: vertical drags follow the finger 1:1 over [dragRangePx] (read at every delta,
 * typically written by the layout pass) and settle on release. With [tapToExpand], a tap on the
 * collapsed panel opens it.
 */
@Composable
fun Modifier.sheetDragGestures(
    state: SheetExpansionState,
    dragRangePx: () -> Float,
    tapToExpand: Boolean = false,
): Modifier {
    val density = LocalDensity.current
    val draggableState = rememberDraggableState { deltaPx ->
        val range = dragRangePx()
        // Screen y grows downwards; the expansion grows upwards.
        if (range > 0f) state.onDrag(-deltaPx / range)
    }
    return this
        .then(
            if (tapToExpand) Modifier.pointerInput(state) {
                detectTapGestures { if (!state.isExpanded) state.expand() }
            } else Modifier
        )
        .draggable(
            state = draggableState,
            orientation = Orientation.Vertical,
            onDragStarted = { state.onDragStart() },
            onDragStopped = { velocityPxPerSecond ->
                state.onDragStop(-velocityPxPerSecond / density.density / 1000f)
            },
        )
}
