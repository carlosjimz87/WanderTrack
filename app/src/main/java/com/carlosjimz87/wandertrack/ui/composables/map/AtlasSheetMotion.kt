package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.animation.core.Easing
import com.carlosjimz87.wandertrack.ui.animation.EaseInOutCubicWt
import com.carlosjimz87.wandertrack.ui.animation.EaseOutCubicWt
import com.carlosjimz87.wandertrack.ui.animation.clamp01
import com.carlosjimz87.wandertrack.ui.animation.mix
import com.carlosjimz87.wandertrack.ui.animation.smooth
import kotlin.math.abs
import kotlin.math.max

/**
 * Everything the "Your atlas" sheet shows is derived from two values (WanderTrack Redesign
 * prototype, section 06):
 *
 * - `p`, 0..1: expansion of the sheet. Follows the finger 1:1.
 * - `q`, 0..[SEQUENCE_MS] ms: the sequence that runs once the sheet is fully open; it only
 *   advances with `p = 1` and drops back to 0 when `p < 0.7`.
 *
 * Plain functions, so the whole choreography is unit tested without Compose.
 */
internal object AtlasSheetMotion {
    /** Collapsed and expanded heights, above the navigation bar. */
    const val PEEK_DP = 196f
    const val OPEN_DP = 560f
    /** Length of the sequence that runs with the sheet open. */
    const val SEQUENCE_MS = 1550f

    /** Ring radius and straight-line inset reproduced from the prototype, in dp. */
    const val RING_RADIUS_DP = 68f
    const val LINE_STROKE_DP = 6f
    const val RING_STROKE_DP = 12f
    /** Shortest body of the coloured arc on the ring, in strokes: with both round caps the
     *  visible arc is never shorter than twice its thickness. */
    const val RING_MIN_BODY_STROKES = 1f

    /** Stat blocks enter in order, each 70 ms after the previous one: central percentage,
     *  country with most cities, cities per country and continent breakdown. The prototype's
     *  "Want to go" block is left out: the app has no wishlist data yet. */
    private const val STATS_START_MS = 930f
    private const val STATS_STAGGER_MS = 70f
    private const val STATS_DURATION_MS = 260f
    /** Distance the blocks rise while they fade in. */
    const val STATS_RISE_DP = 8f

    /** Release velocity above which the direction of the fling decides, in dp/ms. */
    const val FLING_DP_PER_MS = 0.35f
    private const val OPEN_MS = 720f
    private const val CLOSE_MS = 460f
    private const val MIN_SETTLE_MS = 200f

    fun heightDp(p: Float, peekDp: Float = PEEK_DP, openDp: Float = OPEN_DP): Float =
        mix(peekDp, max(peekDp, openDp), clamp01(p))

    /** Undoes thickness, colour and stats with the finger on the way down. */
    fun gate(p: Float): Float = smooth((p - 0.7f) / 0.3f)

    /** "5% of the world" and "Tap a country…" under the collapsed line. */
    fun hintAlpha(p: Float): Float = 1 - clamp01(p / 0.18f)

    /** Zoom + / − buttons; they stop receiving events past [ZOOM_HIDDEN_AT]. */
    fun zoomAlpha(p: Float): Float = 1 - clamp01(p / ZOOM_HIDDEN_AT)
    const val ZOOM_HIDDEN_AT = 0.3f
    fun zoomInteractive(p: Float): Boolean = p <= ZOOM_HIDDEN_AT

    /** Bend of the progress mark: 0 = line, 1 = ring. */
    fun bend(p: Float): Float = smooth((p - 0.12f) / 0.88f)

    fun strokeDp(p: Float, q: Float): Float =
        LINE_STROKE_DP + (RING_STROKE_DP - LINE_STROKE_DP) * smooth((q - 90f) / 200f) * gate(p)

    /**
     * Share of the coloured segment that is drawn: on the way up the line empties
     * (`1 - smooth(p / 0.3)`); once the ring is mostly closed it fills clockwise from 12 o'clock
     * between 350 and 830 ms of the sequence.
     */
    fun fillAmount(p: Float, q: Float): Float =
        if (p < 0.5f) 1 - smooth(p / 0.3f) else smooth((q - 350f) / 480f) * gate(p)

    /** Opacity of the coloured segment; it fades out instead of leaving a dot behind. */
    fun fillAlpha(fraction: Float, p: Float, q: Float): Float =
        if (fraction <= 0f) 0f else clamp01(fillAmount(p, q) * 6)

    /**
     * Distance range along the mark, in px, of the coloured segment drawn with round caps of
     * [strokePx]. The caps add one stroke in total, so the segment is shortened by it and the
     * outer ends match `fraction * length`. On the ring it is shifted by half a stroke so the cap
     * starts exactly at 12 o'clock. Null when nothing is coloured: with no countries only the track
     * is drawn.
     */
    fun fillSegment(fraction: Float, length: Float, strokePx: Float, p: Float, q: Float): ClosedFloatingPointRange<Float>? {
        val share = clamp01(fraction)
        if (share <= 0f || length <= 0f) return null
        val alpha = fillAlpha(share, p, q)
        if (alpha <= 0f) return null
        val ring = p >= 0.5f
        val caps = if (share < 1f) strokePx else 0f
        // On the line a minimal positive length still draws the round caps (a dot for a single
        // country). On the ring the body is at least one stroke long, so a small share reads as a
        // short thick arc rather than a dot.
        val minBody = if (ring && share < 1f) strokePx * RING_MIN_BODY_STROKES else 0f
        val span = max(0.01f, max(share * length - caps, minBody) * fillAmount(p, q))
        val start = if (ring) strokePx / 2 else 0f
        return start..(start + span)
    }

    /** Opacity of the stat block at [index] (0-based, in entry order). */
    fun statAlpha(index: Int, p: Float, q: Float): Float =
        smooth((q - STATS_START_MS - index * STATS_STAGGER_MS) / STATS_DURATION_MS) * gate(p)

    /** Whether any stat block is visible, i.e. whether they belong in the semantics tree. */
    fun statsShown(p: Float, q: Float): Boolean = statAlpha(0, p, q) > 0f

    /** Where `p` sits for the sequence: -1 resets `q`, 0 holds it, 1 runs it. */
    fun sequenceZone(p: Float): Int = when {
        p >= 1f -> 1
        p < 0.7f -> -1
        else -> 0
    }

    /** Decision on release: a fast enough fling wins, otherwise the nearest end. Positive
     *  velocity opens (finger moving up), in dp/ms. */
    fun shouldOpen(p: Float, velocityDpPerMs: Float): Boolean =
        if (abs(velocityDpPerMs) > FLING_DP_PER_MS) velocityDpPerMs > 0 else p > 0.5f

    /** Duration scaled by the remaining distance, with a floor so short hops do not snap. */
    fun settleMillis(from: Float, open: Boolean): Int {
        val to = if (open) 1f else 0f
        return max(MIN_SETTLE_MS, (if (open) OPEN_MS else CLOSE_MS) * abs(to - from)).toInt()
    }

    /** Ease-out after a drag (it carries the finger's speed), ease-in-out after a tap. */
    fun settleEasing(released: Boolean): Easing = if (released) EaseOutCubicWt else EaseInOutCubicWt
}
