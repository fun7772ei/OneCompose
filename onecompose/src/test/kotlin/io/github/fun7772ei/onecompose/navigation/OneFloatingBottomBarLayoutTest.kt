package io.github.fun7772ei.onecompose.navigation

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneFloatingBottomBarLayoutTest {

    @Test
    fun labeledFourTabs_matchesGalleryMeasuredSpec() {
        val layout = calculateFloatingBottomBarLayout(
            itemCount = 4,
            showLabels = true,
        )
        assertEquals(304.dp, layout.barWidth)
        assertEquals(56.dp, layout.barHeight)
        assertEquals(80.dp, layout.pillWidth)
        assertEquals(48.dp, layout.pillHeight)
        assertEquals(72.dp, layout.pitch)
        assertEquals(64.dp, layout.slotWidth)
        assertEquals(8.dp, layout.itemGap)
        assertEquals(4.dp, layout.pillOffsetX(0))
        assertEquals(76.dp, layout.pillOffsetX(1))
        assertEquals(148.dp, layout.pillOffsetX(2))
        assertEquals(220.dp, layout.pillOffsetX(3))
        // Concentric 4.dp inset on trailing edge as well
        assertEquals(layout.barWidth - 4.dp, layout.pillOffsetX(3) + layout.pillWidth)
    }

    @Test
    fun labeledThreeTabs_matchesDialerAndRoutinesMeasuredSpec() {
        val layout = calculateFloatingBottomBarLayout(
            itemCount = 3,
            showLabels = true,
        )
        assertEquals(232.dp, layout.barWidth)
        assertEquals(80.dp, layout.pillWidth)
        assertEquals(4.dp, layout.pillOffsetX(0))
        assertEquals(layout.barWidth - 4.dp, layout.pillOffsetX(2) + layout.pillWidth)
    }

    @Test
    fun labeledTwoTabs_matchesSamsungHealthMeasuredSpec() {
        val layout = calculateFloatingBottomBarLayout(
            itemCount = 2,
            showLabels = true,
        )
        assertEquals(160.dp, layout.barWidth)
        assertEquals(80.dp, layout.pillWidth)
        assertEquals(4.dp, layout.pillOffsetX(0))
        assertEquals(layout.barWidth - 4.dp, layout.pillOffsetX(1) + layout.pillWidth)
    }

    @Test
    fun iconOnlyFourTabs_matchesClockMeasuredSpec() {
        val layout = calculateFloatingBottomBarLayout(
            itemCount = 4,
            showLabels = false,
        )
        assertEquals(240.dp, layout.barWidth)
        assertEquals(56.dp, layout.barHeight)
        assertEquals(64.dp, layout.pillWidth)
        assertEquals(48.dp, layout.pillHeight)
        assertEquals(56.dp, layout.pitch)
        assertEquals(48.dp, layout.slotWidth)
        assertEquals(4.dp, layout.pillOffsetX(0))
        assertEquals(layout.barWidth - 4.dp, layout.pillOffsetX(3) + layout.pillWidth)
    }

    @Test
    fun narrowViewportFiveTabs_clampsWidthWhilePreservingConcentricInset() {
        val maxAvailable = 340.dp
        val layout = calculateFloatingBottomBarLayout(
            itemCount = 5,
            showLabels = true,
            maxAvailableWidth = maxAvailable,
        )
        assertTrue(layout.barWidth.value <= maxAvailable.value + 0.01f)
        assertEquals(4f, layout.pillOffsetX(0).value, 0.01f)
        assertEquals(
            (layout.barWidth - 4.dp).value,
            (layout.pillOffsetX(4) + layout.pillWidth).value,
            0.01f,
        )
        // Selected pill remains centered on each tab tap slot
        for (i in 0 until 5) {
            val pillCenter = layout.pillOffsetX(i).value + layout.pillWidth.value / 2f
            val tapCenter = layout.tapRowHorizontalPadding.value + layout.pitch.value * i + layout.pitch.value / 2f
            assertEquals(pillCenter, tapCenter, 0.01f)
        }
    }

    @Test
    fun dualActionBar_equalizesAsymmetricLabelsAndRespectsMinWidth() {
        // Asymmetric labels like "キャンセル" (255px) vs "保存" (155px) with minWidth=236px (90dp @ 420dpi)
        val half = calculateDualActionHalfWidthPx(
            negativeIntrinsicWidthPx = 255,
            positiveIntrinsicWidthPx = 155,
            minButtonWidthPx = 236,
            maxHalfWidthPx = 500,
        )
        assertEquals(255, half)

        // Short English labels like "Cancel" (160px) vs "Save" (120px) both expand to minWidth (236px)
        val shortHalf = calculateDualActionHalfWidthPx(
            negativeIntrinsicWidthPx = 160,
            positiveIntrinsicWidthPx = 120,
            minButtonWidthPx = 236,
            maxHalfWidthPx = 500,
        )
        assertEquals(236, shortHalf)

        // Narrow viewport clamps symmetrically
        val clampedHalf = calculateDualActionHalfWidthPx(
            negativeIntrinsicWidthPx = 400,
            positiveIntrinsicWidthPx = 180,
            minButtonWidthPx = 236,
            maxHalfWidthPx = 300,
        )
        assertEquals(300, clampedHalf)
    }
}
