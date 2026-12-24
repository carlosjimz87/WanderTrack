package com.carlosjimz87.wandertrack.ui.composables.map

import androidx.compose.runtime.MonotonicFrameClock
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

/**
 * 60 Hz frames on the test dispatcher's virtual time. Frame time comes from the scheduler, so
 * several animations sharing the clock see the same time.
 */
private class SheetTestFrameClock(private val now: () -> Long) : MonotonicFrameClock {
    override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
        delay(16 - now() % 16)
        return onFrame(now() * 1_000_000L)
    }
}

/** The country sheet's expansion: the same gesture and timing as the atlas sheet. */
@OptIn(ExperimentalCoroutinesApi::class)
class SheetExpansionStateTest {

    private fun TestScope.sheet(
        reducedMotion: Boolean = false,
        expanded: Boolean = false,
        onChange: (Float) -> Unit = {},
    ) = SheetExpansionState(CoroutineScope(coroutineContext + SheetTestFrameClock { testScheduler.currentTime }), { reducedMotion }, expanded, onChange)

    @Test
    fun `tap opens over 720 ms and the handle closes over 460 ms`() = runTest {
        val state = sheet()

        state.expand()
        assertTrue(state.isExpanded)
        advanceTimeBy(400)
        assertTrue(state.expansion in 0.01f..0.99f)
        advanceTimeBy(400)
        assertEquals(1f, state.expansion, 0f)

        state.toggle()
        assertFalse(state.isExpanded)
        advanceTimeBy(300)
        assertTrue(state.expansion in 0.01f..0.99f)
        advanceTimeBy(300)
        assertEquals(0f, state.expansion, 0f)
    }

    @Test
    fun `drag reverses midway without jumps and settles from the release point`() = runTest {
        val state = sheet()

        state.onDragStart()
        val seen = mutableListOf(state.expansion)
        listOf(0.25f, 0.25f, 0.1f, -0.1f, -0.2f).forEach {
            state.onDrag(it)
            seen += state.expansion
        }
        seen.zipWithNext().forEach { (a, b) -> assertTrue("step ${a}→$b", abs(b - a) <= 0.25f + 1e-6f) }
        assertEquals(0.3f, state.expansion, 1e-6f)

        state.onDragStop(velocityDpPerMs = 0f)
        assertFalse(state.isExpanded)
        advanceTimeBy(40)
        assertTrue(state.expansion in 0.15f..0.3f)
        advanceUntilIdle()
        assertEquals(0f, state.expansion, 0f)
    }

    @Test
    fun `past halfway it opens, a fling overrides the position`() = runTest {
        val state = sheet()
        state.onDragStart()
        state.onDrag(0.6f)
        state.onDragStop(velocityDpPerMs = 0f)
        advanceUntilIdle()
        assertEquals(1f, state.expansion, 0f)

        state.onDragStart()
        state.onDrag(-0.1f)
        state.onDragStop(velocityDpPerMs = -0.5f)
        advanceUntilIdle()
        assertEquals("a downward fling closes from high up", 0f, state.expansion, 0f)
    }

    @Test
    fun `reversing a running settle continues from the current value`() = runTest {
        val state = sheet()
        state.expand()
        advanceTimeBy(300)
        val midway = state.expansion

        state.collapse()
        advanceTimeBy(16)
        assertTrue("no jump on reversal", state.expansion <= midway && midway - state.expansion < 0.1f)
        advanceUntilIdle()
        assertEquals(0f, state.expansion, 0f)
    }

    @Test
    fun `reduced motion reaches the final state without animating`() = runTest {
        val state = sheet(reducedMotion = true)

        state.expand()
        assertEquals(1f, state.expansion, 0f)
        state.collapse()
        assertEquals(0f, state.expansion, 0f)
    }

    @Test
    fun `follows exactly the same trajectory as the atlas sheet`() = runTest {
        val country = sheet()
        val atlas = AtlasSheetState(CoroutineScope(coroutineContext + SheetTestFrameClock { testScheduler.currentTime }), { false })
        val gestures: List<(SheetExpansionState) -> Unit> = listOf(
            { it.expand() },
            { it.onDragStart(); it.onDrag(-0.3f); it.onDragStop(0f) },
            { it.toggle() },
        )
        gestures.forEach { gesture ->
            gesture(country)
            gesture(atlas.sheet)
            repeat(60) {
                advanceTimeBy(16)
                assertEquals(atlas.expansion, country.expansion, 0f)
            }
        }
    }

    @Test
    fun `every new expansion is reported and snapping collapses at once`() = runTest {
        val reported = mutableListOf<Float>()
        val state = sheet(expanded = true, onChange = { reported += it })

        state.snapCollapsed()

        assertEquals(listOf(0f), reported)
        assertEquals(0f, state.expansion, 0f)
        assertFalse(state.isExpanded)
    }
}
