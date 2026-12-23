package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.runtime.MonotonicFrameClock
import com.carlosjimz87.wandertrack.ui.composables.map.AtlasSheetMotion.SEQUENCE_MS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** 60 Hz frames on the test dispatcher's virtual time. */
private class TestFrameClock : MonotonicFrameClock {
    private var frameNanos = 0L
    override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
        delay(16)
        frameNanos += 16_000_000L
        return onFrame(frameNanos)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AtlasSheetStateTest {

    private fun TestScope.sheet(reducedMotion: Boolean = false, expanded: Boolean = false) =
        AtlasSheetState(CoroutineScope(coroutineContext + TestFrameClock()), { reducedMotion }, expanded)

    @Test
    fun `reduced motion jumps to the final state without animating`() = runTest {
        val state = sheet(reducedMotion = true)

        state.expand()

        assertEquals(1f, state.expansion, 0f)
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)
        assertTrue(state.isExpanded)

        state.toggle()

        assertEquals(0f, state.expansion, 0f)
        assertEquals(0f, state.sequenceMs, 0f)
        assertFalse(state.isExpanded)
    }

    @Test
    fun `tap opens over 720 ms and only then runs the sequence`() = runTest {
        val state = sheet()

        state.expand()
        assertTrue("the handle announces the target at once", state.isExpanded)
        advanceTimeBy(400)

        assertTrue(state.expansion in 0.01f..0.99f)
        assertEquals("q does not advance before p = 1", 0f, state.sequenceMs, 0f)

        advanceTimeBy(400)
        assertEquals(1f, state.expansion, 0f)
        assertTrue(state.sequenceMs in 1f..(SEQUENCE_MS - 1))

        advanceUntilIdle()
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)
    }

    @Test
    fun `drag follows the finger and reverses midway without jumps`() = runTest {
        val state = sheet()

        state.onDragStart()
        val seen = mutableListOf(state.expansion)
        listOf(0.2f, 0.2f, 0.15f, -0.1f, -0.15f).forEach { delta ->
            state.onDrag(delta)
            seen += state.expansion
        }

        assertEquals(listOf(0f, 0.2f, 0.4f, 0.55f, 0.45f, 0.3f), seen.map { (it * 100).toInt() / 100f })

        state.onDragStop(velocityDpPerMs = 0f)
        assertFalse(state.isExpanded)
        advanceTimeBy(40)
        // The settle continues from where the finger left it (0.3) instead of jumping.
        assertTrue(state.expansion in 0.15f..0.3f)
        advanceUntilIdle()
        assertEquals(0f, state.expansion, 0f)
    }

    @Test
    fun `a fling opens even from low in the drag`() = runTest {
        val state = sheet()

        state.onDragStart()
        state.onDrag(0.1f)
        state.onDragStop(velocityDpPerMs = 0.5f)
        advanceUntilIdle()

        assertEquals(1f, state.expansion, 0f)
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)
    }

    @Test
    fun `grabbing the sheet stops the running animation where it is`() = runTest {
        val state = sheet()

        state.expand()
        advanceTimeBy(300)
        state.onDragStart()
        val grabbed = state.expansion
        advanceTimeBy(500)

        assertEquals(grabbed, state.expansion, 0f)
        assertTrue(abs(grabbed - 0.5f) < 0.5f)
    }

    @Test
    fun `q holds between 0_7 and 1, resets below 0_7 and restarts at 1`() = runTest {
        val state = sheet()
        state.expand()
        advanceUntilIdle()
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)

        state.onDragStart()
        state.onDrag(-0.2f)
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)

        state.onDrag(-0.2f)
        assertEquals(0f, state.sequenceMs, 0f)

        state.onDrag(0.4f)
        assertEquals(1f, state.expansion, 0f)
        advanceTimeBy(500)
        assertTrue(state.sequenceMs in 400f..600f)
    }

    @Test
    fun `a country taking the sheet snaps it collapsed`() = runTest {
        val state = sheet(expanded = true)
        assertEquals(SEQUENCE_MS, state.sequenceMs, 0f)

        state.snapCollapsed()

        assertEquals(0f, state.expansion, 0f)
        assertEquals(0f, state.sequenceMs, 0f)
        assertFalse(state.isExpanded)
    }

    @Test
    fun `handle toggles back down over 460 ms`() = runTest {
        val state = sheet(expanded = true)

        state.toggle()
        advanceTimeBy(300)
        assertTrue(state.expansion in 0.01f..0.99f)
        advanceTimeBy(300)

        assertEquals(0f, state.expansion, 0f)
        assertEquals(0f, state.sequenceMs, 0f)
    }
}
