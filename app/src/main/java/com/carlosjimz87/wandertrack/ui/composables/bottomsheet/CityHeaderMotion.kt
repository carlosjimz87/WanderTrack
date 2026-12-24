package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import com.carlosjimz87.wandertrack.ui.animation.clamp01
import com.carlosjimz87.wandertrack.ui.animation.mix
import com.carlosjimz87.wandertrack.ui.animation.smooth
import kotlin.math.min

/**
 * Pure motion of the country sheet's cities header: "See N cities" stretching into the list
 * header as the sheet opens (`p`, 0..1), and the progress ring that replaces its chevron.
 * Distances in dp, angles in degrees, times in ms. Kept free of Compose so it is unit-tested.
 */
internal object CityHeaderMotion {
    /** Collapsed sheet height with a city list, and without one (no header). */
    const val PEEK_DP = 264
    const val PEEK_NO_LIST_DP = 204
    const val OPEN_DP = 560

    /** The bar keeps this height all the way. */
    const val HEIGHT_DP = 48

    const val RING_SIZE_DP = 26
    const val RING_RADIUS_DP = 11
    const val RING_STROKE_DP = 3

    const val ROW_RISE_DP = 18

    /** The Ember arc shows the real progress only once the sheet is (almost) open. */
    const val RING_ON_AT = 0.97f

    const val ARC_MS = 420
    val ArcEasing: Easing = CubicBezierEasing(0.3f, 0.7f, 0.2f, 1f)

    const val DISC_DELAY_MS = 380
    const val DISC_MS = 260
    const val DISC_FADE_MS = 120

    /** Overshoots past 1 and settles: the disc's slight bounce. */
    val DiscEasing: Easing = CubicBezierEasing(0.3f, 1.5f, 0.5f, 1f)

    const val TICK_DELAY_MS = 520
    const val TICK_MS = 220
    val TickEasing: Easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)

    /** Shape progress of the bar itself. */
    fun u(p: Float): Float = smooth(p / 0.85f)

    fun sideMarginDp(p: Float): Float = mix(20f, 0f, u(p))
    fun topMarginDp(p: Float): Float = mix(12f, 16f, u(p))
    fun paddingDp(p: Float): Float = mix(16f, 24f, u(p))
    fun cornerDp(p: Float): Float = mix(14f, 0f, u(p))

    /** Width of "See " as a fraction of its natural width. */
    fun seeWidth(p: Float): Float = 1f - smooth(p / 0.5f)
    fun seeAlpha(p: Float): Float = 1f - clamp01(p / 0.3f)

    fun chevronAlpha(p: Float): Float = 1f - clamp01((p - 0.1f) / 0.35f)
    fun chevronRotation(p: Float): Float = 180f * smooth(p / 0.5f)

    /** Sweep of the ring's track, 0 = empty, 1 = closed circle. */
    fun trackSweep(p: Float): Float = smooth((p - 0.3f) / 0.6f)

    /** Alpha of "N visited" / "All visited". */
    fun countAlpha(p: Float): Float = smooth((p - 0.5f) / 0.4f)

    /** Entrance of the list item at [index]: alpha, also driving its [ROW_RISE_DP] rise. */
    fun rowAlpha(index: Int, p: Float): Float = smooth((p - 0.2f - min(index, 7) * 0.06f) / 0.38f)

    fun ringOn(p: Float): Boolean = p > RING_ON_AT

    /** Arc the ring animates towards: the visited fraction once open, empty otherwise. */
    fun arcTarget(p: Float, visited: Int, total: Int): Float =
        if (ringOn(p) && total > 0) clamp01(visited.toFloat() / total) else 0f

    /** The arc is drawn from mid-opening on, and only if there is something to show. */
    fun arcVisible(p: Float, arc: Float): Boolean = p > 0.6f && arc > 0f

    /** Every city of the list is visited: the header reads "All visited" instead of "N visited". */
    fun allVisited(visited: Int, total: Int): Boolean = total > 0 && visited >= total

    /** Every city visited and the sheet open: the disc and check appear. */
    fun complete(p: Float, visited: Int, total: Int): Boolean = ringOn(p) && allVisited(visited, total)

    /** Disc scale for its raw (linear) progress [disc]. */
    fun discScale(disc: Float): Float = 0.4f + 0.6f * DiscEasing.transform(clamp01(disc))

    /** The disc fades in over its first [DISC_FADE_MS]. */
    fun discAlpha(disc: Float): Float = clamp01(disc * DISC_MS / DISC_FADE_MS)

    /** Drawn length of the check for its raw (linear) progress [tick]. */
    fun tickDrawn(tick: Float): Float = TickEasing.transform(clamp01(tick))
}
