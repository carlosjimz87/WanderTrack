package com.carlosjimz87.wandertrack.ui.composables.map

import com.carlosjimz87.wandertrack.ui.animation.EaseInOutCubicWt
import com.carlosjimz87.wandertrack.ui.animation.EaseOutCubicWt
import com.carlosjimz87.wandertrack.ui.composables.map.AtlasSheetMotion.SEQUENCE_MS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import kotlin.test.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasSheetMotionTest {

    private val samples = (0..100).map { it / 100f }

    @Test
    fun `height follows p between 196 and 560 dp`() {
        assertEquals(196f, AtlasSheetMotion.heightDp(0f), 0f)
        assertEquals(378f, AtlasSheetMotion.heightDp(0.5f), 1e-3f)
        assertEquals(560f, AtlasSheetMotion.heightDp(1f), 0f)
        // A short screen caps the open height but never below the collapsed one.
        assertEquals(196f, AtlasSheetMotion.heightDp(1f, openDp = 150f), 0f)
    }

    @Test
    fun `gate is closed below 0_7 and open at 1`() {
        assertEquals(0f, AtlasSheetMotion.gate(0f), 0f)
        assertEquals(0f, AtlasSheetMotion.gate(0.7f), 0f)
        assertEquals(0.5f, AtlasSheetMotion.gate(0.85f), 1e-5f)
        assertEquals(1f, AtlasSheetMotion.gate(1f), 0f)
    }

    @Test
    fun `hints fade out by 0_18 and zoom buttons by 0_3`() {
        assertEquals(1f, AtlasSheetMotion.hintAlpha(0f), 0f)
        assertEquals(0.5f, AtlasSheetMotion.hintAlpha(0.09f), 1e-5f)
        assertEquals(0f, AtlasSheetMotion.hintAlpha(0.18f), 0f)
        assertEquals(1f, AtlasSheetMotion.zoomAlpha(0f), 0f)
        assertEquals(0f, AtlasSheetMotion.zoomAlpha(0.3f), 0f)
        assertTrue(AtlasSheetMotion.zoomInteractive(0.3f))
        assertFalse(AtlasSheetMotion.zoomInteractive(0.31f))
    }

    @Test
    fun `the line starts bending after 0_12 and closes at 1`() {
        assertEquals(0f, AtlasSheetMotion.bend(0.12f), 0f)
        assertEquals(1f, AtlasSheetMotion.bend(1f), 0f)
        assertTrue(AtlasSheetMotion.bend(0.5f) in 0.3f..0.7f)
    }

    @Test
    fun `stroke thickens from 6 to 12 dp between 90 and 290 ms, gated by p`() {
        assertEquals(6f, AtlasSheetMotion.strokeDp(1f, 90f), 0f)
        assertEquals(9f, AtlasSheetMotion.strokeDp(1f, 190f), 1e-4f)
        assertEquals(12f, AtlasSheetMotion.strokeDp(1f, 290f), 0f)
        // Same q, sheet pulled down to the gate threshold: back to the line thickness.
        assertEquals(6f, AtlasSheetMotion.strokeDp(0.7f, SEQUENCE_MS), 0f)
    }

    @Test
    fun `colour empties with the line on the way up and fills the ring between 350 and 830 ms`() {
        assertEquals(1f, AtlasSheetMotion.fillAmount(0f, 0f), 0f)
        assertEquals(0f, AtlasSheetMotion.fillAmount(0.3f, 0f), 0f)
        assertEquals(0f, AtlasSheetMotion.fillAmount(1f, 350f), 0f)
        assertEquals(0.5f, AtlasSheetMotion.fillAmount(1f, 590f), 1e-5f)
        assertEquals(1f, AtlasSheetMotion.fillAmount(1f, 830f), 0f)
        assertEquals(0f, AtlasSheetMotion.fillAmount(0.7f, SEQUENCE_MS), 0f)
    }

    @Test
    fun `with zero countries only the track is drawn`() {
        for (p in samples) for (q in listOf(0f, 500f, SEQUENCE_MS)) {
            assertNull(AtlasSheetMotion.fillSegment(0f, 1000f, 18f, p, q))
            assertEquals(0f, AtlasSheetMotion.fillAlpha(0f, p, q), 0f)
        }
    }

    @Test
    fun `fill segment on the line ends at the share of the line, caps included`() {
        val length = 918f
        val stroke = 18f
        val segment = assertNotNull(AtlasSheetMotion.fillSegment(0.25f, length, stroke, 0f, 0f))
        assertEquals(0f, segment.start, 0f)
        // Round caps add half a stroke at each end: outer ends span exactly 25 % of the line.
        assertEquals(0.25f * length - stroke, segment.endInclusive, 1e-3f)
    }

    @Test
    fun `fill segment on the ring starts half a stroke after 12 o'clock`() {
        val length = 1281f
        val stroke = 36f
        val segment = assertNotNull(AtlasSheetMotion.fillSegment(0.5f, length, stroke, 1f, SEQUENCE_MS))
        assertEquals(stroke / 2, segment.start, 0f)
        assertEquals(stroke / 2 + 0.5f * length - stroke, segment.endInclusive, 1e-3f)
        // A full world is a closed ring with no cap correction.
        val full = assertNotNull(AtlasSheetMotion.fillSegment(1f, length, stroke, 1f, SEQUENCE_MS))
        assertEquals(length, full.endInclusive - full.start, 1e-3f)
    }

    @Test
    fun `a single country still draws a dot`() {
        val segment = assertNotNull(AtlasSheetMotion.fillSegment(1f / 250f, 918f, 18f, 0f, 0f))
        assertTrue(segment.endInclusive - segment.start > 0f)
    }

    @Test
    fun `a small share on the ring draws an arc at least twice as long as it is thick`() {
        val length = 427f
        val stroke = 12f
        // 7 of 243 countries: the exact span would be shorter than the caps, i.e. a dot.
        val segment = assertNotNull(AtlasSheetMotion.fillSegment(7f / 243f, length, stroke, 1f, SEQUENCE_MS))
        assertEquals(stroke * AtlasSheetMotion.RING_MIN_BODY_STROKES, segment.endInclusive - segment.start, 1e-3f)
        // Large enough shares keep their exact length.
        val exact = assertNotNull(AtlasSheetMotion.fillSegment(0.25f, length, stroke, 1f, SEQUENCE_MS))
        assertEquals(0.25f * length - stroke, exact.endInclusive - exact.start, 1e-3f)
        // The minimum still grows with the colouring sequence.
        val growing = assertNotNull(AtlasSheetMotion.fillSegment(7f / 243f, length, stroke, 1f, 590f))
        assertEquals(stroke * AtlasSheetMotion.RING_MIN_BODY_STROKES * 0.5f, growing.endInclusive - growing.start, 1e-3f)
    }

    @Test
    fun `no fill while the line has emptied and the ring has not started`() {
        assertNull(AtlasSheetMotion.fillSegment(0.5f, 1000f, 18f, 0.4f, 0f))
        assertNull(AtlasSheetMotion.fillSegment(0.5f, 1000f, 18f, 1f, 300f))
    }

    @Test
    fun `stats enter in order, 70 ms apart, from 930 ms`() {
        assertEquals(0f, AtlasSheetMotion.statAlpha(0, 1f, 930f), 0f)
        assertEquals(1f, AtlasSheetMotion.statAlpha(0, 1f, 1190f), 0f)
        assertEquals(0f, AtlasSheetMotion.statAlpha(1, 1f, 1000f), 0f)
        for (q in listOf(950f, 1050f, 1150f, 1250f)) {
            val alphas = (0..3).map { AtlasSheetMotion.statAlpha(it, 1f, q) }
            assertEquals(alphas.sortedDescending(), alphas)
        }
        assertEquals(1f, AtlasSheetMotion.statAlpha(3, 1f, SEQUENCE_MS), 0f)
        assertTrue(AtlasSheetMotion.statsShown(1f, 931f))
        assertFalse(AtlasSheetMotion.statsShown(1f, 930f))
        // Pulling the sheet down to 0.7 hides them through the gate.
        assertFalse(AtlasSheetMotion.statsShown(0.7f, SEQUENCE_MS))
    }

    @Test
    fun `sequence zone resets below 0_7, holds in between and runs at 1`() {
        assertEquals(-1, AtlasSheetMotion.sequenceZone(0.69f))
        assertEquals(0, AtlasSheetMotion.sequenceZone(0.7f))
        assertEquals(0, AtlasSheetMotion.sequenceZone(0.999f))
        assertEquals(1, AtlasSheetMotion.sequenceZone(1f))
    }

    @Test
    fun `release decides by velocity above 0_35 dp per ms, else by position`() {
        assertTrue(AtlasSheetMotion.shouldOpen(0.1f, 0.36f))
        assertFalse(AtlasSheetMotion.shouldOpen(0.9f, -0.36f))
        assertTrue(AtlasSheetMotion.shouldOpen(0.51f, -0.35f))
        assertFalse(AtlasSheetMotion.shouldOpen(0.5f, 0.35f))
    }

    @Test
    fun `settle lasts 720 or 460 ms scaled by the remaining distance, at least 200`() {
        assertEquals(720, AtlasSheetMotion.settleMillis(0f, open = true))
        assertEquals(360, AtlasSheetMotion.settleMillis(0.5f, open = true))
        assertEquals(460, AtlasSheetMotion.settleMillis(1f, open = false))
        assertEquals(230, AtlasSheetMotion.settleMillis(0.5f, open = false))
        assertEquals(200, AtlasSheetMotion.settleMillis(0.9f, open = true))
    }

    @Test
    fun `ease-out after a drag, ease-in-out after a tap`() {
        assertSame(EaseOutCubicWt, AtlasSheetMotion.settleEasing(released = true))
        assertSame(EaseInOutCubicWt, AtlasSheetMotion.settleEasing(released = false))
    }
}
