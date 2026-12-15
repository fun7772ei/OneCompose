package io.github.fun7772ei.onecompose.scaffold

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
}
