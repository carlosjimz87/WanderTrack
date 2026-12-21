@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.carlosjimz87.wandertrack.ui.composables.map

import com.google.android.gms.maps.GoogleMap
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class InitialMapViewportTest {
    @Test
    fun `opening stays pending through initial render and camera move until final render`() = runTest {
        val renders = listOf(CompletableDeferred<Unit>(), CompletableDeferred())
        val events = mutableListOf<String>()
        var renderIndex = 0
        val result = async {
            prepareInitialMapViewport(
                awaitRendered = { val index = renderIndex++; events += "wait-$index"; renders[index].await() },
                positionCamera = { events += "move" },
            )
        }
        runCurrent()
        assertFalse(result.isCompleted)
        assertEquals(listOf("wait-0"), events)
        renders[0].complete(Unit)
        runCurrent()
        assertEquals(listOf("wait-0", "move", "wait-1"), events)
        assertFalse("Moving the camera is not proof of rendering", result.isCompleted)
        renders[1].complete(Unit)
        runCurrent()
        assertTrue(result.await())
        assertEquals(2, renderIndex)
    }

    @Test
    fun `final render is not requested until camera positioning has finished`() = runTest {
        val cameraIdle = CompletableDeferred<Unit>()
        var renders = 0
        val result = async { prepareInitialMapViewport({ renders++ }, { cameraIdle.await() }) }
        runCurrent()
        assertEquals(1, renders)
        assertFalse(result.isCompleted)
        cameraIdle.complete(Unit)
        assertTrue(result.await())
        assertEquals(2, renders)
    }

    @Test
    fun `no relocation needs only the initial valid viewport render`() = runTest {
        val render = CompletableDeferred<Unit>()
        var requests = 0
        val result = async { prepareInitialMapViewport({ requests++; render.await() }, null) }
        runCurrent()
        assertFalse(result.isCompleted)
        render.complete(Unit)
        assertTrue(result.await())
        assertEquals(1, requests)
    }

    @Test
    fun `missing initial callback ends opening at the deadline with the camera still framed`() = runTest {
        var moves = 0
        val result = async { prepareInitialMapViewport({ CompletableDeferred<Unit>().await() }, { moves++ }, 1000) }
        advanceTimeBy(999)
        runCurrent()
        assertFalse("Opening must wait until the deadline", result.isCompleted)
        assertEquals(0, moves)
        advanceTimeBy(1)
        runCurrent()
        assertFalse("Render was not confirmed", result.await())
        assertEquals("Revealed map must already be framed, never relocated later", 1, moves)
    }

    @Test
    fun `missing final callback ends opening without moving the camera twice`() = runTest {
        var requests = 0
        var moves = 0
        val result = async {
            prepareInitialMapViewport(
                { if (++requests == 2) CompletableDeferred<Unit>().await() },
                { moves++ }, 1000,
            )
        }
        advanceTimeBy(1000)
        runCurrent()
        assertFalse(result.await())
        assertEquals(1, moves)
    }

    @Test
    fun `timeout without relocation ends opening without camera work`() = runTest {
        assertFalse(prepareInitialMapViewport({ CompletableDeferred<Unit>().await() }, null, 1000))
    }

    @Test
    fun `fallback framing that never settles cannot block the opening`() = runTest {
        val result = async {
            prepareInitialMapViewport(
                { CompletableDeferred<Unit>().await() }, { CompletableDeferred<Unit>().await() },
                timeoutMillis = 1000, fallbackPositionTimeoutMillis = 500,
            )
        }
        advanceTimeBy(1500)
        runCurrent()
        assertFalse(result.await())
    }

    @Test
    fun `fallback framing on a map without layout does not crash the opening`() = runTest {
        assertFalse(prepareInitialMapViewport({ CompletableDeferred<Unit>().await() },
            { throw IllegalStateException("Map size can't be 0") }, 1000))
    }

    @Test
    fun `leaving composition cancels the wait and prevents a later camera move`() = runTest {
        val render = CompletableDeferred<Unit>()
        var moved = false
        val result = async { prepareInitialMapViewport({ render.await() }, { moved = true }) }
        runCurrent()
        result.cancelAndJoin()
        render.complete(Unit)
        runCurrent()
        assertTrue(result.isCancelled)
        assertFalse(moved)
    }

    @Test
    fun `SDK listener is registered again for final render and cleared after each wait`() = runTest {
        val map = mockk<GoogleMap>()
        val listeners = mutableListOf<GoogleMap.OnMapLoadedCallback>()
        every { map.setOnMapLoadedCallback(any()) } answers {
            firstArg<GoogleMap.OnMapLoadedCallback?>()?.let(listeners::add)
        }
        var moved = false
        val result = async { prepareInitialMapViewport({ map.awaitRendered() }, { moved = true }) }
        runCurrent()
        listeners[0].onMapLoaded()
        runCurrent()
        assertTrue(moved)
        assertEquals(2, listeners.size)
        // A queued callback from the previous registration cannot release the final wait.
        listeners[0].onMapLoaded()
        runCurrent()
        assertFalse(result.isCompleted)
        listeners[1].onMapLoaded()
        assertTrue(result.await())
        verify(exactly = 2) { map.setOnMapLoadedCallback(null) }
    }

    @Test
    fun `SDK listener is cleared on cancellation and stale callback is harmless`() = runTest {
        val map = mockk<GoogleMap>()
        var listener: GoogleMap.OnMapLoadedCallback? = null
        every { map.setOnMapLoadedCallback(any()) } answers {
            firstArg<GoogleMap.OnMapLoadedCallback?>()?.let { listener = it }
        }
        val result = async { map.awaitRendered() }
        runCurrent()
        result.cancelAndJoin()
        requireNotNull(listener).onMapLoaded()
        verify(exactly = 1) { map.setOnMapLoadedCallback(null) }
        assertTrue(result.isCancelled)
    }

    @Test
    fun `already rendered SDK invokes callback inline without hanging`() = runTest {
        val map = mockk<GoogleMap>()
        every { map.setOnMapLoadedCallback(any()) } answers {
            firstArg<GoogleMap.OnMapLoadedCallback?>()?.onMapLoaded()
        }
        assertTrue(prepareInitialMapViewport({ map.awaitRendered() }, {}))
        verify(exactly = 2) { map.setOnMapLoadedCallback(null) }
    }
}
