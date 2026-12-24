package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.carlosjimz87.wandertrack.ui.animation.rememberReducedMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Animated values of the cities progress ring: the Ember [arc] (0..1 of the circle) and the raw,
 * linear progress of the completion [disc] and [tick] (0..1; [CityHeaderMotion] maps them to
 * scale, alpha and drawn length). [update] retargets them; each restarts from where it is.
 *
 * Purely visual: the city is saved before any of this starts.
 *
 * @param reducedMotion read on every update: when true every value jumps to its target.
 */
@Stable
internal class CityRingState(
    private val scope: CoroutineScope,
    private val reducedMotion: () -> Boolean,
    initialArc: Float = 0f,
    initiallyComplete: Boolean = false,
) {
    var arc: Float by mutableFloatStateOf(initialArc)
        private set
    var disc: Float by mutableFloatStateOf(if (initiallyComplete) 1f else 0f)
        private set
    var tick: Float by mutableFloatStateOf(if (initiallyComplete) 1f else 0f)
        private set

    private var arcTarget = initialArc
    private var complete = initiallyComplete
    private var arcJob: Job? = null
    private var discJob: Job? = null
    private var tickJob: Job? = null

    /**
     * New [arcTarget] (visited fraction, or 0 while the sheet is not open) and whether the list
     * is [complete]. Every arc change takes a full [CityHeaderMotion.ARC_MS]; completing shows
     * the disc and then the check after their delays, and un-completing undoes both at once.
     */
    fun update(arcTarget: Float, complete: Boolean) {
        val reduced = reducedMotion()
        if (arcTarget != this.arcTarget || reduced) {
            this.arcTarget = arcTarget
            arcJob?.cancel()
            if (reduced) arc = arcTarget
            else arcJob = run(arc, arcTarget, CityHeaderMotion.ARC_MS, 0, CityHeaderMotion.ArcEasing) { arc = it }
        }
        if (complete != this.complete || reduced) {
            this.complete = complete
            discJob?.cancel()
            tickJob?.cancel()
            val end = if (complete) 1f else 0f
            if (reduced) {
                disc = end
                tick = end
            } else {
                val discDelay = if (complete) CityHeaderMotion.DISC_DELAY_MS else 0
                val tickDelay = if (complete) CityHeaderMotion.TICK_DELAY_MS else 0
                // Linear in time: the remaining part of the move takes its share of the duration.
                discJob = run(disc, end, remaining(disc, end, CityHeaderMotion.DISC_MS), discDelay, LinearEasing) { disc = it }
                tickJob = run(tick, end, remaining(tick, end, CityHeaderMotion.TICK_MS), tickDelay, LinearEasing) { tick = it }
            }
        }
    }

    private fun remaining(from: Float, to: Float, fullMs: Int): Int = (kotlin.math.abs(to - from) * fullMs).roundToInt()

    private fun run(from: Float, to: Float, ms: Int, delayMs: Int, easing: Easing, set: (Float) -> Unit): Job? {
        if (from == to) return null
        return scope.launch(start = CoroutineStart.UNDISPATCHED) {
            animate(from, to, animationSpec = tween(ms.coerceAtLeast(1), delayMs, easing)) { value, _ -> set(value) }
            set(to)
        }
    }
}

/**
 * Ring state following [arcTarget] and [complete], read through snapshots (typically derived
 * from the sheet expansion and the visited count). A new [key] starts again at the current
 * targets, without animating.
 */
@Composable
internal fun rememberCityRingState(key: Any?, arcTarget: () -> Float, complete: () -> Boolean): CityRingState {
    val scope = rememberCoroutineScope()
    val reduced by rememberUpdatedState(rememberReducedMotion())
    val currentArcTarget by rememberUpdatedState(arcTarget)
    val currentComplete by rememberUpdatedState(complete)
    val state = remember(key) { CityRingState(scope, { reduced }, arcTarget(), complete()) }
    LaunchedEffect(state) {
        snapshotFlow { currentArcTarget() to currentComplete() }
            .distinctUntilChanged()
            .collect { (arc, done) -> state.update(arc, done) }
    }
    return state
}
