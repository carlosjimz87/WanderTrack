package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import com.carlosjimz87.wandertrack.ui.composables.bottomsheet.CityHeaderMotion as M
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CityHeaderMotionTest {

    @Test
    fun `collapsed sheet shows the See N cities button`() {
        val p = 0f
        assertEquals(20f, M.sideMarginDp(p), 0f)
        assertEquals(12f, M.topMarginDp(p), 0f)
        assertEquals(16f, M.paddingDp(p), 0f)
        assertEquals(14f, M.cornerDp(p), 0f)
        assertEquals("See keeps its natural width", 1f, M.seeWidth(p), 0f)
        assertEquals(1f, M.seeAlpha(p), 0f)
        assertEquals(1f, M.chevronAlpha(p), 0f)
        assertEquals(0f, M.chevronRotation(p), 0f)
        assertEquals("ring track empty", 0f, M.trackSweep(p), 0f)
        assertEquals(0f, M.countAlpha(p), 0f)
        (0..12).forEach { assertEquals("row $it hidden", 0f, M.rowAlpha(it, p), 0f) }
    }

    @Test
    fun `open sheet shows the list header`() {
        val p = 1f
        assertEquals(0f, M.sideMarginDp(p), 0f)
        assertEquals(16f, M.topMarginDp(p), 0f)
        assertEquals(24f, M.paddingDp(p), 0f)
        assertEquals(0f, M.cornerDp(p), 0f)
        assertEquals("See folded away", 0f, M.seeWidth(p), 0f)
        assertEquals(0f, M.seeAlpha(p), 0f)
        assertEquals(0f, M.chevronAlpha(p), 0f)
        assertEquals(180f, M.chevronRotation(p), 0f)
        assertEquals("ring track closed", 1f, M.trackSweep(p), 0f)
        assertEquals(1f, M.countAlpha(p), 0f)
        (0..12).forEach { assertEquals("row $it shown", 1f, M.rowAlpha(it, p), 0f) }
        assertEquals(48, M.HEIGHT_DP)
    }

    @Test
    fun `the bar reaches its shape at p 085 and each part follows its own window`() {
        assertEquals(0f, M.sideMarginDp(0.85f), 0f)
        assertEquals(0f, M.cornerDp(0.85f), 0f)
        assertEquals(0f, M.seeAlpha(0.3f), 0f)
        assertEquals(0f, M.seeWidth(0.5f), 0f)
        assertEquals(180f, M.chevronRotation(0.5f), 0f)
        assertEquals(1f, M.chevronAlpha(0.1f), 0f)
        assertEquals(0f, M.chevronAlpha(0.45f), 1e-6f)
        assertEquals(0f, M.trackSweep(0.3f), 0f)
        assertEquals(1f, M.trackSweep(0.9f), 1e-6f)
        assertEquals(0f, M.countAlpha(0.5f), 0f)
        assertEquals(1f, M.countAlpha(0.9f), 1e-6f)
        // Halfway every value is strictly between its ends: a continuous transformation.
        val mid = 0.45f
        assertTrue(M.sideMarginDp(mid) in 0.01f..19.99f)
        assertTrue(M.cornerDp(mid) in 0.01f..13.99f)
    }

    @Test
    fun `rows enter staggered by 60 ms worth of p, capped at the eighth`() {
        val p = 0.45f
        assertTrue(M.rowAlpha(0, p) > M.rowAlpha(1, p))
        assertTrue(M.rowAlpha(1, p) > M.rowAlpha(2, p))
        assertEquals(M.rowAlpha(7, p), M.rowAlpha(30, p), 0f)
        assertEquals(0f, M.rowAlpha(0, 0.2f), 0f)
        assertEquals(1f, M.rowAlpha(0, 0.58f), 1e-6f)
        assertEquals(18, M.ROW_RISE_DP)
    }

    @Test
    fun `the arc shows the visited fraction only once the sheet is open`() {
        assertEquals(0.2f, M.arcTarget(1f, visited = 2, total = 10), 1e-6f)
        assertEquals(0.3f, M.arcTarget(0.98f, visited = 3, total = 10), 1e-6f)
        assertEquals(0f, M.arcTarget(0.97f, visited = 3, total = 10), 0f)
        assertEquals(0f, M.arcTarget(1f, visited = 0, total = 0), 0f)
        assertTrue(M.arcVisible(0.61f, 0.2f))
        assertFalse(M.arcVisible(0.6f, 0.2f))
        assertFalse(M.arcVisible(1f, 0f))
    }

    @Test
    fun `completing the list shows the disc and All visited`() {
        assertTrue(M.complete(1f, visited = 10, total = 10))
        assertFalse("not while the sheet is still opening", M.complete(0.9f, visited = 10, total = 10))
        assertFalse(M.complete(1f, visited = 9, total = 10))
        assertFalse(M.complete(1f, visited = 0, total = 0))
        assertTrue(M.allVisited(10, 10))
        assertFalse(M.allVisited(9, 10))
        assertFalse(M.allVisited(0, 0))
    }

    @Test
    fun `disc scales from 04 to 1 with a slight bounce and the check draws out`() {
        assertEquals(0.4f, M.discScale(0f), 1e-6f)
        assertEquals(1f, M.discScale(1f), 1e-6f)
        val peak = (0..100).maxOf { M.discScale(it / 100f) }
        assertTrue("overshoots past full size", peak > 1f)
        assertTrue("only slightly", peak < 1.15f)
        assertEquals(0f, M.discAlpha(0f), 0f)
        assertEquals(1f, M.discAlpha(M.DISC_FADE_MS.toFloat() / M.DISC_MS), 1e-6f)
        assertEquals(0f, M.tickDrawn(0f), 0f)
        assertEquals(1f, M.tickDrawn(1f), 1e-6f)
        assertEquals(380, M.DISC_DELAY_MS)
        assertEquals(260, M.DISC_MS)
        assertEquals(520, M.TICK_DELAY_MS)
        assertEquals(220, M.TICK_MS)
        assertEquals(420, M.ARC_MS)
    }

    @Test
    fun `ring geometry and sheet heights follow the guide`() {
        assertEquals(26, M.RING_SIZE_DP)
        assertEquals(11, M.RING_RADIUS_DP)
        assertEquals(3, M.RING_STROKE_DP)
        assertEquals(264, M.PEEK_DP)
        assertEquals(204, M.PEEK_NO_LIST_DP)
        assertEquals(560, M.OPEN_DP)
    }
}
