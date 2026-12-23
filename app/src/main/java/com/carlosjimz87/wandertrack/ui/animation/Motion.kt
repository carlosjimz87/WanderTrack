package com.carlosjimz87.wandertrack.ui.animation

import androidx.compose.animation.core.Easing
import kotlin.math.pow

/*
 * Shared helpers for the progress-driven transitions: every visible value of a transition is
 * derived from a single 0..1 progress with these functions, so dragging, reversing and
 * interrupting need no extra code. Values come from the WanderTrack Redesign prototype.
 */

/** Clamps [x] to 0..1. */
fun clamp01(x: Float): Float = x.coerceIn(0f, 1f)

/** Smoothstep of [x] clamped to 0..1: zero slope at both ends. */
fun smooth(x: Float): Float {
    val t = clamp01(x)
    return t * t * (3 - 2 * t)
}

/** Linear interpolation from [a] to [b]; [t] is not clamped. */
fun mix(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/**
 * Exact cubic ease-in-out of the prototype. Compose's `EaseInOutCubic` is a Bézier
 * approximation with a different curve, hence the `Wt` suffix.
 */
val EaseInOutCubicWt: Easing = Easing { t ->
    if (t < 0.5f) 4 * t * t * t else 1 - (-2 * t + 2).pow(3) / 2
}

/** Exact cubic ease-out of the prototype (see [EaseInOutCubicWt]). */
val EaseOutCubicWt: Easing = Easing { t -> 1 - (1 - t).pow(3) }
