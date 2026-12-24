package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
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
import com.carlosjimz87.wandertrack.ui.animation.clamp01
import com.carlosjimz87.wandertrack.ui.animation.rememberReducedMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Expansion ([expansion], `p`) and post-open sequence ([sequenceMs], `q`) of the "Your atlas"
 * sheet. A single owner for both so dragging, reversing and interrupting work from the current
 * value: every move cancels the running animation and starts from where it is.
 *
 * Reading [expansion] or [sequenceMs] in composition recomposes every frame: read them in
 * layout, drawing or `graphicsLayer` lambdas, or through `derivedStateOf` thresholds.
 *
 * @param scope runs the animations; cancelling it stops them where they are.
 * @param reducedMotion read before every move: when true the sheet jumps to its final state.
 */
@Stable
class AtlasSheetState internal constructor(
    private val scope: CoroutineScope,
    private val reducedMotion: () -> Boolean,
    initiallyExpanded: Boolean = false,
) {
    var expansion: Float by mutableFloatStateOf(if (initiallyExpanded) 1f else 0f)
        private set
    var sequenceMs: Float by mutableFloatStateOf(if (initiallyExpanded) AtlasSheetMotion.SEQUENCE_MS else 0f)
        private set

    /** Where the sheet is going or resting; drives the handle's announced state. */
    var isExpanded: Boolean by mutableStateOf(initiallyExpanded)
        private set

    /** Whether moves currently jump to their end; the stats then appear without rising. */
    internal val isReducedMotion: Boolean get() = reducedMotion()

    private var settleJob: Job? = null
    private var sequenceJob: Job? = null
    private var zone = AtlasSheetMotion.sequenceZone(expansion)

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

    /** Tap on the collapsed panel. */
    fun expand() = settle(open = true, released = false)

    /** Tap on the handle. */
    fun toggle() = settle(open = !isExpanded, released = false)

    /** Back to the collapsed line without animation, e.g. when a country takes the sheet. */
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
            // Land exactly on the end so the sequence zone sees p = 1.
            moveTo(to)
        }
    }

    private fun moveTo(value: Float) {
        expansion = value
        val next = AtlasSheetMotion.sequenceZone(value)
        if (next == zone) return
        zone = next
        sequenceJob?.cancel()
        when {
            next < 0 -> sequenceMs = 0f
            next > 0 -> runSequence()
            // 0.7 ≤ p < 1: hold q where it is; the gate fades its effects with the finger.
        }
    }

    private fun runSequence() {
        val end = AtlasSheetMotion.SEQUENCE_MS
        if (reducedMotion()) {
            sequenceMs = end
            return
        }
        val from = sequenceMs
        if (from >= end) return
        sequenceJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val spec = tween<Float>((end - from).toInt().coerceAtLeast(1), easing = LinearEasing)
            animate(from, end, animationSpec = spec) { value, _ -> sequenceMs = value }
        }
    }

    internal companion object {
        fun saver(scope: CoroutineScope, reducedMotion: () -> Boolean) = Saver<AtlasSheetState, Boolean>(
            save = { it.isExpanded },
            // Restored at rest: an interrupted animation resumes at its end, not halfway.
            restore = { AtlasSheetState(scope, reducedMotion, initiallyExpanded = it) },
        )
    }
}

/** Atlas sheet state bound to the composition's frame clock and the system reduced-motion setting. */
@Composable
fun rememberAtlasSheetState(): AtlasSheetState {
    val scope = rememberCoroutineScope()
    val reduced by rememberUpdatedState(rememberReducedMotion())
    val reducedMotion = { reduced }
    return rememberSaveable(saver = AtlasSheetState.saver(scope, reducedMotion)) {
        AtlasSheetState(scope, reducedMotion)
    }
}
