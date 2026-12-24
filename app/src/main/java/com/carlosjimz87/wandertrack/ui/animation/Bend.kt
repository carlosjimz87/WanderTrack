package com.carlosjimz87.wandertrack.ui.animation

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/** Sweep, in radians, below which the mark is drawn as a straight line: 0.01 rad, i.e.
 *  `u` < 0.01 / 2π ≈ 0.0016, so only the very first sliver of the bend stays straight. */
private const val MIN_SWEEP = 0.01f

/** `Path.arcTo` treats the sweep mod 360, so a full 360° would draw nothing; stop just short. */
private const val MAX_SWEEP_DEGREES = 359.99f

/**
 * Centre line of the progress mark that bends from a straight line into a ring.
 *
 * Plain geometry, so it can be computed and tested without Android graphics; [toPath] turns it
 * into a [Path]. The mark always starts at [start]: the left end of the line, or 12 o'clock on
 * the ring, and runs clockwise from there.
 *
 * @property length length of the centre line, in px. Use it with `PathMeasure.getSegment` for
 *   the coloured part.
 * @property inset half the stroke width the geometry reserves, in px: the centre line sits this
 *   far inside the fixed top-left corner.
 * @property center centre of the arc; meaningless while [isLine].
 * @property radius radius of the arc, in px; 0 while [isLine].
 * @property sweepDegrees clockwise sweep of the arc; 0 while [isLine].
 */
@Immutable
class Bend internal constructor(
    val start: Offset,
    val center: Offset,
    val radius: Float,
    val sweepDegrees: Float,
    val length: Float,
    val inset: Float,
) {
    val isLine: Boolean get() = sweepDegrees == 0f

    /** Writes the mark into [path], replacing its contents. Pass a remembered path to avoid
     *  allocating one per frame. */
    fun toPath(path: Path = Path()): Path {
        path.reset()
        if (isLine) {
            path.moveTo(start.x, start.y)
            path.lineTo(start.x + length, start.y)
        } else {
            path.arcTo(Rect(center, radius), -90f, sweepDegrees, forceMoveTo = true)
        }
        return path
    }
}

/**
 * Geometry of the line ↔ ring mark shared by the atlas sheet and the profile.
 *
 * The sweep grows from 0° to 360° while the length goes from [lineLength] to the circumference of
 * [radius]. The outer top-left corner, (x, y), stays fixed for every [u], taking into account the
 * stroke reserved by [Bend.inset]: 3 dp as a line, 6 dp as a ring.
 *
 * @param u 0 = line, 1 = ring; clamped to 0..1.
 * @param x left edge of the stroke, in px.
 * @param y top edge of the stroke, in px.
 * @param lineLength length of the straight line, in px.
 * @param radius radius of the closed ring, in px.
 * @param dp px per dp (`Density.density`).
 */
fun bend(u: Float, x: Float, y: Float, lineLength: Float, radius: Float, dp: Float): Bend {
    val t = clamp01(u)
    val sweep = t * 2 * PI.toFloat()
    val inset = (3 + 3 * t) * dp
    val x0 = x + inset
    val y0 = y + inset
    val length = mix(lineLength, 2 * PI.toFloat() * radius, t)
    if (sweep < MIN_SWEEP) {
        return Bend(Offset(x0, y0), Offset(x0, y0), 0f, 0f, length, inset)
    }
    val r = length / sweep
    // x of the leftmost point of the arc relative to its start; shifting the centre by it pins
    // the left edge: the start until 180°, the end until 270°, then the 9 o'clock point.
    val left = when {
        sweep <= PI -> 0f
        sweep >= 1.5 * PI -> -r
        else -> r * sin(sweep)
    }
    val center = Offset(x0 - left, y0 + r)
    return Bend(
        start = Offset(center.x, y0),
        center = center,
        radius = r,
        sweepDegrees = min(t * 360f, MAX_SWEEP_DEGREES),
        length = length,
        inset = inset,
    )
}
