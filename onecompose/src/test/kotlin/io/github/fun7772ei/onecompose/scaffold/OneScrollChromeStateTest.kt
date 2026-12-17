package io.github.fun7772ei.onecompose.scaffold

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OneScrollChromeStateTest {

    private val density = 2.625f // One UI 9.0 420 dpi

    private fun newState(
        scope: CoroutineScope,
        clock: () -> Long,
        behavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
        autoHideMs: Long = 80L,
        releaseRevealMs: Long = 20L,
        idleGraceMs: Long = 60L,
    ): OneScrollChromeState = OneScrollChromeState(
        density = density,
        scope = scope,
        behavior = behavior,
        goToTopAutoHideDelayMs = autoHideMs,
        releaseRevealDelayMs = releaseRevealMs,
        scrollIdleGraceMs = idleGraceMs,
        clockNanos = clock,
    )

    @Test
    fun slowDownScrollKeepsBottomBarVisibleAndShowsGoToTopAfterThreshold() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs })

            state.onPointerDownChanged(true)
            // Simulate 300 dp/s downward scroll over 1 second (100 steps x 10ms, 3dp/step = 300dp)
            repeat(100) {
                nowNs += 10_000_000L
                state.nestedScrollConnection.onPostScroll(
                    consumed = Offset(0f, -3f * density),
                    available = Offset.Zero,
                    source = NestedScrollSource.UserInput,
                )
            }

            assertFalse("Slow downward scroll must keep bottom bar visible", state.isBottomBarHidden)
            assertTrue("Go-To-Top button should appear after scrolling >150dp", state.isGoToTopVisible)

            // Slow release velocity (~280 dp/s < 450 dp/s threshold)
            state.onPointerDownChanged(false)
            state.nestedScrollConnection.onPreFling(Velocity(0f, -280f * density))
            assertFalse("Slow downward fling must keep bottom bar visible", state.isBottomBarHidden)
            state.nestedScrollConnection.onPostFling(Velocity.Zero, Velocity.Zero)
            assertFalse(state.isBottomBarHidden)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun fastDownFlingHidesBottomBarAndNaturalStopRevealsImmediately() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs }, autoHideMs = 500L)

            state.onPointerDownChanged(true)
            // Scroll down 200dp slowly first so Go-To-Top is visible
            repeat(40) {
                nowNs += 20_000_000L
                state.nestedScrollConnection.onPostScroll(
                    consumed = Offset(0f, -5f * density),
                    available = Offset.Zero,
                    source = NestedScrollSource.UserInput,
                )
            }
            assertTrue(state.isGoToTopVisible)
            assertFalse(state.isBottomBarHidden)

            // Fast downward fling (-1600 dp/s)
            state.onPointerDownChanged(false)
            nowNs += 10_000_000L
            state.nestedScrollConnection.onPreFling(Velocity(0f, -1600f * density))
            state.nestedScrollConnection.onPostScroll(
                consumed = Offset(0f, -30f * density),
                available = Offset.Zero,
                source = NestedScrollSource.SideEffect,
            )

            assertTrue("Fast downward fling must hide bottom bar", state.isBottomBarHidden)
            assertFalse("Go-To-Top must hide alongside bottom bar", state.isGoToTopVisible)

            // Natural fling stop -> immediate reveal
            state.nestedScrollConnection.onPostFling(Velocity(0f, -1600f * density), Velocity.Zero)
            assertFalse("Natural stop must immediately reveal bottom bar", state.isBottomBarHidden)
            assertTrue("Go-To-Top must reveal alongside bottom bar", state.isGoToTopVisible)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun fastDownFlingTouchStopStaysHiddenWhileHeldAndRevealsOnRelease() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs }, autoHideMs = 500L, releaseRevealMs = 20L)

            // Trigger fast downward fling
            state.onPointerDownChanged(true)
            nowNs += 10_000_000L
            state.nestedScrollConnection.onPostScroll(
                consumed = Offset(0f, -200f * density),
                available = Offset.Zero,
                source = NestedScrollSource.UserInput,
            )
            state.onPointerDownChanged(false)
            nowNs += 10_000_000L
            state.nestedScrollConnection.onPreFling(Velocity(0f, -2000f * density))
            assertTrue(state.isBottomBarHidden)

            // User touches down mid-fling to catch/stop scroll -> fling cancels -> onPostFling fires
            state.onPointerDownChanged(true)
            state.nestedScrollConnection.onPostFling(Velocity.Zero, Velocity.Zero)

            // While finger remains held on screen, chrome stays hidden (matching One UI 9 Gallery)
            delay(40L)
            assertTrue("Chrome must stay hidden while touch-stop finger is still held", state.isBottomBarHidden)

            // Finger lifted -> reveals immediately
            state.onPointerDownChanged(false)
            delay(50L)
            assertFalse("Chrome must reveal immediately upon lifting touch-stop finger", state.isBottomBarHidden)
            assertTrue(state.isGoToTopVisible)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun fastDownDragWithoutFlingHidesAndRevealsOnRelease() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs }, releaseRevealMs = 20L)

            state.onPointerDownChanged(true)
            // Fast downward drag: 15dp per 10ms = 1500 dp/s over 80ms = 120dp
            repeat(8) {
                nowNs += 10_000_000L
                state.nestedScrollConnection.onPostScroll(
                    consumed = Offset(0f, -15f * density),
                    available = Offset.Zero,
                    source = NestedScrollSource.UserInput,
                )
            }
            assertTrue("Fast downward drag must hide chrome even without fling", state.isBottomBarHidden)

            // Finger held still before lifting -> remains hidden
            delay(40L)
            assertTrue(state.isBottomBarHidden)

            // Finger lifted with zero fling velocity -> reveals immediately
            state.onPointerDownChanged(false)
            delay(50L)
            assertFalse("Lifting finger after fast drag stop must immediately reveal chrome", state.isBottomBarHidden)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun fastUpScrollAndUpFlingNeverHideAndImmediatelyReveal() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs })

            // Hide via fast down fling first
            state.onPointerDownChanged(true)
            nowNs += 10_000_000L
            state.nestedScrollConnection.onPostScroll(
                consumed = Offset(0f, -250f * density),
                available = Offset.Zero,
                source = NestedScrollSource.UserInput,
            )
            state.onPointerDownChanged(false)
            state.nestedScrollConnection.onPreFling(Velocity(0f, -2000f * density))
            assertTrue(state.isBottomBarHidden)

            // Fast upward scroll (+3000 dp/s) -> immediately reveals and never hides
            state.onPointerDownChanged(true)
            nowNs += 10_000_000L
            state.nestedScrollConnection.onPostScroll(
                consumed = Offset(0f, 30f * density),
                available = Offset.Zero,
                source = NestedScrollSource.UserInput,
            )
            assertFalse("Upward scroll must immediately reveal chrome", state.isBottomBarHidden)

            state.onPointerDownChanged(false)
            state.nestedScrollConnection.onPreFling(Velocity(0f, 3500f * density))
            assertFalse("Fast upward fling must never hide chrome", state.isBottomBarHidden)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun goToTopAutoHidesAfterIdleDelayAndResetsOnTrigger() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs }, autoHideMs = 70L)

            state.onPointerDownChanged(true)
            repeat(20) {
                nowNs += 20_000_000L
                state.nestedScrollConnection.onPostScroll(
                    consumed = Offset(0f, -10f * density),
                    available = Offset.Zero,
                    source = NestedScrollSource.UserInput,
                )
            }
            assertTrue(state.isGoToTopVisible)

            // Release -> auto-hides after idle delay
            state.onPointerDownChanged(false)
            delay(130L)
            assertFalse("Go-To-Top must auto-hide after idle timeout", state.isGoToTopVisible)

            // Scroll again -> reappears, then tap Go-To-Top -> hides immediately
            state.onPointerDownChanged(true)
            nowNs += 20_000_000L
            state.nestedScrollConnection.onPostScroll(
                consumed = Offset(0f, -10f * density),
                available = Offset.Zero,
                source = NestedScrollSource.UserInput,
            )
            assertTrue(state.isGoToTopVisible)

            state.onGoToTopTriggered()
            assertFalse(state.isGoToTopVisible)
            assertFalse(state.isBottomBarHidden)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun alwaysVisibleBehaviorNeverHidesBottomBar() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            var nowNs = 1_000_000_000L
            val state = newState(scope, clock = { nowNs }, behavior = OneBottomBarBehavior.AlwaysVisible)

            state.onPointerDownChanged(true)
            repeat(10) {
                nowNs += 10_000_000L
                state.nestedScrollConnection.onPostScroll(
                    consumed = Offset(0f, -20f * density),
                    available = Offset.Zero,
                    source = NestedScrollSource.UserInput,
                )
            }
            state.onPointerDownChanged(false)
            state.nestedScrollConnection.onPreFling(Velocity(0f, -3000f * density))

            assertFalse(state.isBottomBarHidden)
        } finally {
            scope.cancel()
        }
    }
}
