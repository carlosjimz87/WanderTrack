package com.carlosjimz87.wandertrack.ui.animation

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import io.mockk.mockk
import io.mockk.verifySequence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class BendTest {

    // Atlas sheet values on a 3x screen: 306 dp line, 68 dp ring, at (24, 14) dp.
    private val dp = 3f
    private val x = 24 * dp
    private val y = 14 * dp
    private val lineLength = 306 * dp
    private val radius = 68 * dp

    private fun bendAt(u: Float) = bend(u, x, y, lineLength, radius, dp)

    /** Points of the centre line, sampled from its parametric definition. */
    private fun Bend.points(samples: Int = 4000): List<Pair<Double, Double>> =
        if (isLine) {
            listOf(start.x.toDouble() to start.y.toDouble(), (start.x + length).toDouble() to start.y.toDouble())
        } else {
            val sweep = sweepDegrees * PI / 180
            (0..samples).map { i ->
                // Clockwise from 12 o'clock on screen (y grows downwards).
                val a = sweep * i / samples
                center.x + radius * sin(a) to center.y - radius * cos(a)
            }
        }

    @Test
    fun `bend 0 is a horizontal line of the requested length`() {
        val line = bendAt(0f)

        assertTrue(line.isLine)
        assertEquals(lineLength, line.length, 1e-3f)
        assertEquals(x + 3 * dp, line.start.x, 1e-3f)
        assertEquals(y + 3 * dp, line.start.y, 1e-3f)
        assertEquals(3 * dp, line.inset, 1e-3f)
    }

    @Test
    fun `bend 1 is a ring with the circumference of the radius`() {
        val ring = bendAt(1f)

        assertFalse(ring.isLine)
        assertEquals(2 * PI.toFloat() * radius, ring.length, 1e-2f)
        assertEquals(radius, ring.radius, 1e-3f)
        assertEquals(360f, ring.sweepDegrees, 0.02f)
        assertEquals(6 * dp, ring.inset, 1e-3f)
        // Starts at 12 o'clock.
        assertEquals(ring.center.x, ring.start.x, 1e-3f)
        assertEquals(ring.center.y - ring.radius, ring.start.y, 1e-3f)
    }

    @Test
    fun `length goes linearly from the line to the circumference`() {
        val half = bendAt(0.5f)

        assertEquals(mix(lineLength, 2 * PI.toFloat() * radius, 0.5f), half.length, 1e-2f)
        assertEquals(half.length, half.radius * (half.sweepDegrees * PI.toFloat() / 180), 1e-2f)
    }

    @Test
    fun `outer left and top edges stay fixed for every u`() {
        // Every hundredth, plus values around the straight-line threshold and the 180° / 270° turns.
        val us = (0..100).map { it / 100f } + listOf(0.0015f, 0.0017f, 0.499f, 0.501f, 0.749f, 0.751f)
        for (u in us) {
            val mark = bendAt(u)
            val points = mark.points()
            val left = points.minOf { it.first } - mark.inset
            val top = points.minOf { it.second } - mark.inset

            assertEquals("left edge at u=$u", x.toDouble(), left, 0.05)
            assertEquals("top edge at u=$u", y.toDouble(), top, 0.05)
        }
    }

    @Test
    fun `arc always starts at 12 o'clock`() {
        for (u in listOf(0.1f, 0.4f, 0.6f, 0.8f, 1f)) {
            val mark = bendAt(u)
            assertEquals("u=$u", mark.center.x, mark.start.x, 1e-3f)
            assertEquals("u=$u", mark.center.y - mark.radius, mark.start.y, 0.05f)
        }
    }

    @Test
    fun `u outside 0 to 1 is clamped`() {
        assertEquals(bendAt(0f).length, bendAt(-0.5f).length, 0f)
        assertEquals(bendAt(1f).length, bendAt(1.5f).length, 0f)
        assertEquals(bendAt(1f).sweepDegrees, bendAt(1.5f).sweepDegrees, 0f)
    }
    @Test
    fun `toPath writes a straight line from the start while the mark is a line`() {
        val path = mockk<Path>(relaxed = true)
        val line = bendAt(0f)

        line.toPath(path)

        verifySequence {
            path.reset()
            path.moveTo(line.start.x, line.start.y)
            path.lineTo(line.start.x + line.length, line.start.y)
        }
    }

    @Test
    fun `toPath writes a clockwise arc from 12 o'clock once bent`() {
        val path = mockk<Path>(relaxed = true)
        val arc = bendAt(0.5f)

        arc.toPath(path)

        verifySequence {
            path.reset()
            path.arcTo(Rect(arc.center, arc.radius), -90f, 180f, true)
        }
    }

    @Test
    fun `toPath stops just short of a full turn so the closed ring is drawn`() {
        val path = mockk<Path>(relaxed = true)

        bendAt(1f).toPath(path)

        verifySequence {
            path.reset()
            path.arcTo(any(), -90f, 359.99f, true)
        }
    }
}
