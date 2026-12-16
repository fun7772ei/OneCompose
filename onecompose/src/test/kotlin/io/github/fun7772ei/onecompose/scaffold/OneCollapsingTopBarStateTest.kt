package io.github.fun7772ei.onecompose.scaffold

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OneCollapsingTopBarStateTest {

    @Test
    fun preScrollCollapsesHeaderBeforeInnerListScrolls() {
        val state = OneCollapsingTopBarState(
            maxOffsetPx = 500f,
            scope = CoroutineScope(Dispatchers.Unconfined),
        )
        assertEquals(0f, state.collapsedFraction, 0.001f)
        assertFalse(state.isFloatingActive)

        val consumed = state.nestedScrollConnection.onPreScroll(
            available = Offset(0f, -250f),
            source = NestedScrollSource.UserInput,
        )
        assertEquals(-250f, consumed.y, 0.001f)
        assertEquals(0.5f, state.collapsedFraction, 0.001f)
        assertFalse(state.isFloatingActive)

        // Finish collapse
        state.nestedScrollConnection.onPreScroll(
            available = Offset(0f, -400f),
            source = NestedScrollSource.UserInput,
        )
        assertEquals(1f, state.collapsedFraction, 0.001f)

        // Simulate inner list scrolling down -> activates One UI 9 floating toolbar
        state.nestedScrollConnection.onPostScroll(
            consumed = Offset(0f, -60f),
            available = Offset.Zero,
            source = NestedScrollSource.UserInput,
        )
        assertTrue(state.isFloatingActive)

        state.reset(collapsed = false)
        assertEquals(0f, state.collapsedFraction, 0.001f)
        assertFalse(state.isFloatingActive)
    }

    @Test
    fun nonExpandableHeaderStartsCollapsedAndFloatsOnScroll() {
        val state = OneCollapsingTopBarState(
            maxOffsetPx = 0f,
            scope = CoroutineScope(Dispatchers.Unconfined),
            initialCollapsed = true,
        )
        assertEquals(1f, state.collapsedFraction, 0.001f)
        assertFalse(state.isFloatingActive)

        state.nestedScrollConnection.onPostScroll(
            consumed = Offset(0f, -40f),
            available = Offset.Zero,
            source = NestedScrollSource.UserInput,
        )
        assertTrue(state.isFloatingActive)
    }

    @Test
    fun moderateUpwardFlingFromExpandedAbsorbsVelocityToStopAtCollapsedHeader() = runBlocking {
        val density = 2.625f
        val state = OneCollapsingTopBarState(
            maxOffsetPx = 546f,
            scope = CoroutineScope(Dispatchers.Unconfined),
            density = density,
        )
        // Drag 30% then release with brisk upward flick (-1200 dp/s)
        state.nestedScrollConnection.onPreScroll(Offset(0f, -160f), NestedScrollSource.UserInput)
        val fling = Velocity(0f, -1200f * density)
        val consumed = state.nestedScrollConnection.onPreFling(fling)
        assertEquals(fling.y, consumed.y, 0.01f)
    }

    @Test
    fun veryFastUpwardFlingLeavesResidualVelocityForInnerList() = runBlocking {
        val density = 2.625f
        val state = OneCollapsingTopBarState(
            maxOffsetPx = 546f,
            scope = CoroutineScope(Dispatchers.Unconfined),
            density = density,
        )
        val fastFling = Velocity(0f, -3500f * density)
        val consumed = state.nestedScrollConnection.onPreFling(fastFling)
        assertTrue("Fast fling should consume collapse budget", consumed.y < 0f)
        assertTrue("Fast fling should leave residual velocity for list", consumed.y > fastFling.y)
    }

    @Test
    fun collapsedHeaderPassesFlingThroughToInnerList() = runBlocking {
        val density = 2.625f
        val state = OneCollapsingTopBarState(
            maxOffsetPx = 546f,
            scope = CoroutineScope(Dispatchers.Unconfined),
            initialCollapsed = true,
            density = density,
        )
        val consumed = state.nestedScrollConnection.onPreFling(Velocity(0f, -1500f * density))
        assertEquals(0f, consumed.y, 0.01f)
    }
}
