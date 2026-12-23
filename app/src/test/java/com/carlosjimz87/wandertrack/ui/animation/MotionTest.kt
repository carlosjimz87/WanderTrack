package com.carlosjimz87.wandertrack.ui.animation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {

    @Test
    fun `smooth is clamped smoothstep`() {
        assertEquals(0f, smooth(-1f), 0f)
        assertEquals(0f, smooth(0f), 0f)
        assertEquals(0.5f, smooth(0.5f), 1e-6f)
        assertEquals(0.15625f, smooth(0.25f), 1e-6f)
        assertEquals(1f, smooth(1f), 0f)
        assertEquals(1f, smooth(2f), 0f)
    }

    @Test
    fun `mix interpolates without clamping`() {
        assertEquals(196f, mix(196f, 560f, 0f), 0f)
        assertEquals(560f, mix(196f, 560f, 1f), 0f)
        assertEquals(378f, mix(196f, 560f, 0.5f), 1e-4f)
        assertEquals(742f, mix(196f, 560f, 1.5f), 1e-4f)
    }

    @Test
    fun `easings match the prototype curves`() {
        // Prototype: t < .5 ? 4t³ : 1 - (-2t + 2)³ / 2
        assertEquals(0f, EaseInOutCubicWt.transform(0f), 1e-6f)
        assertEquals(0.0625f, EaseInOutCubicWt.transform(0.25f), 1e-6f)
        assertEquals(0.5f, EaseInOutCubicWt.transform(0.5f), 1e-6f)
        assertEquals(0.9375f, EaseInOutCubicWt.transform(0.75f), 1e-6f)
        assertEquals(1f, EaseInOutCubicWt.transform(1f), 1e-6f)
        // Prototype: 1 - (1 - t)³
        assertEquals(0f, EaseOutCubicWt.transform(0f), 1e-6f)
        assertEquals(0.875f, EaseOutCubicWt.transform(0.5f), 1e-6f)
        assertEquals(1f, EaseOutCubicWt.transform(1f), 1e-6f)
    }

    @Test
    fun `only a zero animator scale reduces motion`() {
        assertTrue(isReducedMotion(0f))
        assertFalse(isReducedMotion(0.5f))
        assertFalse(isReducedMotion(1f))
    }
}
