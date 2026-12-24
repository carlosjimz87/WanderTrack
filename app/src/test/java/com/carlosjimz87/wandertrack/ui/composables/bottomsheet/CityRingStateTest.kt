package com.carlosjimz87.wandertrack.ui.composables.bottomsheet

import androidx.compose.runtime.MonotonicFrameClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 60 Hz frames on the test dispatcher's virtual time. Frame time comes from the scheduler, so
 * several animations sharing the clock see the same time.
 */
private class RingTestFrameClock(private val now: () -> Long) : MonotonicFrameClock {
    override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
        delay(16 - now() % 16)
        return onFrame(now() * 1_000_000L)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CityRingStateTest {

    private fun TestScope.ring(reducedMotion: Boolean = false, arc: Float = 0f, complete: Boolean = false) =
        CityRingState(CoroutineScope(coroutineContext + RingTestFrameClock { testScheduler.currentTime }), { reducedMotion }, arc, complete)

    /** What the header feeds the ring with the sheet open. */
    private fun CityRingState.open(visited: Int, total: Int) =
        update(CityHeaderMotion.arcTarget(1f, visited, total), CityHeaderMotion.complete(1f, visited, total))

    @Test
    fun `the arc advances with each city over 420 ms`() = runTest {
        val state = ring(arc = 0.2f)

        state.open(visited = 3, total = 10)
        advanceTimeBy(200)
        assertTrue("moving", state.arc in 0.21f..0.299f)
        advanceTimeBy(300)
        assertEquals(0.3f, state.arc, 1e-6f)

        state.open(visited = 4, total = 10)
        advanceUntilIdle()
        assertEquals(0.4f, state.arc, 1e-6f)
        assertEquals("no disc before the list is complete", 0f, state.disc, 0f)
        assertEquals(0f, state.tick, 0f)
    }

    @Test
    fun `completing closes the arc, then the disc at 380 ms and the check at 520 ms`() = runTest {
        val state = ring(arc = 0.9f)

        state.open(visited = 10, total = 10)
        advanceTimeBy(340)
        assertEquals("disc waits its delay", 0f, state.disc, 0f)
        assertTrue(state.arc in 0.9f..1f)

        advanceTimeBy(160) // ~500 ms
        assertTrue("disc growing", state.disc in 0.01f..0.99f)
        assertEquals("check waits its delay", 0f, state.tick, 0f)

        advanceTimeBy(140) // ~640 ms
        assertTrue("check drawing", state.tick in 0.01f..0.99f)

        advanceUntilIdle()
        assertEquals(1f, state.arc, 1e-6f)
        assertEquals(1f, state.disc, 0f)
        assertEquals(1f, state.tick, 0f)
        assertTrue(CityHeaderMotion.allVisited(10, 10))
    }

    @Test
    fun `unmarking a city undoes the check at once and shrinks the arc`() = runTest {
        val state = ring(arc = 1f, complete = true)

        state.open(visited = 9, total = 10)
        advanceTimeBy(100)
        assertTrue("no delay on the way back", state.tick < 1f && state.disc < 1f)
        assertTrue(state.arc in 0.9f..0.999f)

        advanceUntilIdle()
        assertEquals(0.9f, state.arc, 1e-6f)
        assertEquals(0f, state.disc, 0f)
        assertEquals(0f, state.tick, 0f)
    }

    @Test
    fun `re-marking midway resumes from the current disc instead of restarting`() = runTest {
        val state = ring(arc = 1f, complete = true)

        state.open(visited = 9, total = 10)
        advanceTimeBy(100)
        val discMidway = state.disc
        state.open(visited = 10, total = 10)
        advanceTimeBy(16)
        assertTrue("held during the delay, no jump to 0", state.disc >= discMidway - 0.01f)

        advanceUntilIdle()
        assertEquals(1f, state.disc, 0f)
        assertEquals(1f, state.tick, 0f)
    }

    @Test
    fun `collapsing the sheet empties the arc and hides the disc`() = runTest {
        val state = ring(arc = 1f, complete = true)

        state.update(CityHeaderMotion.arcTarget(0.5f, 10, 10), CityHeaderMotion.complete(0.5f, 10, 10))
        advanceUntilIdle()

        assertEquals(0f, state.arc, 0f)
        assertEquals(0f, state.disc, 0f)
        assertEquals(0f, state.tick, 0f)
    }

    @Test
    fun `reduced motion jumps to the final state without animating`() = runTest {
        val state = ring(reducedMotion = true)

        state.open(visited = 10, total = 10)
        assertEquals(1f, state.arc, 0f)
        assertEquals(1f, state.disc, 0f)
        assertEquals(1f, state.tick, 0f)

        state.open(visited = 3, total = 10)
        assertEquals(0.3f, state.arc, 1e-6f)
        assertEquals(0f, state.disc, 0f)
        assertEquals(0f, state.tick, 0f)
    }
}
