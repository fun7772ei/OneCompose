package io.github.fun7772ei.onecompose.lockwidget

import org.junit.Assert.assertEquals
import org.junit.Test

class OneLockWidgetSpecTest {

    @Test
    fun flagsMatchSamsungOneUiSpecifications() {
        assertEquals(0x2000, OneLockWidgetFlags.WIDGET_CATEGORY_COMPLICATION)
        assertEquals(8192, OneLockWidgetFlags.WIDGET_CATEGORY_COMPLICATION)
        assertEquals(0x1, OneLockWidgetFlags.HOST_HOME)
        assertEquals(0x2, OneLockWidgetFlags.HOST_LOCK_AND_AOD)
        assertEquals(0x4, OneLockWidgetFlags.HOST_COVER)
        assertEquals(0x6, OneLockWidgetFlags.HOST_LOCK_AOD_AND_COVER)
        assertEquals(0x1, OneLockWidgetFlags.SIZE_TINY)
        assertEquals(0x2, OneLockWidgetFlags.SIZE_SMALL)
        assertEquals(0x2, OneLockWidgetFlags.STYLE_MONOTONE)
        assertEquals("samsung.appwidget.monotone.info", OneLockWidgetFlags.META_DATA_MONOTONE_INFO)
    }

    @Test
    fun selectGrantedDpSizePicksSquareCandidateForTiny1x1() {
        val resolved = OneLockWidgetFlags.selectGrantedDpSize(
            candidates = listOf(137f to 61f, 61.4f to 60.8f, 200f to 100f),
            minWidthDp = 56,
            minHeightDp = 56,
            widgetSize = OneLockWidgetSize.Tiny1x1,
        )
        assertEquals(OneLockWidgetDpSize(61, 61), resolved)
    }

    @Test
    fun selectGrantedDpSizePicksWidestCandidateForSmall2x1() {
        val resolved = OneLockWidgetFlags.selectGrantedDpSize(
            candidates = listOf(61f to 61f, 137.2f to 60.9f, 110f to 60f),
            minWidthDp = 124,
            minHeightDp = 56,
            widgetSize = OneLockWidgetSize.Small2x1,
        )
        assertEquals(OneLockWidgetDpSize(137, 61), resolved)
    }

    @Test
    fun selectGrantedDpSizeFallsBackToMinDimensionsAndDefaults() {
        val minFallback = OneLockWidgetFlags.selectGrantedDpSize(
            candidates = listOf(0f to 60f, -10f to 50f),
            minWidthDp = 128,
            minHeightDp = 58,
            widgetSize = OneLockWidgetSize.Small2x1,
        )
        assertEquals(OneLockWidgetDpSize(128, 58), minFallback)

        val defaultTiny = OneLockWidgetFlags.selectGrantedDpSize(
            candidates = emptyList(),
            minWidthDp = 0,
            minHeightDp = 0,
            widgetSize = OneLockWidgetSize.Tiny1x1,
        )
        assertEquals(OneLockWidgetDpSize(61, 61), defaultTiny)

        val defaultWide = OneLockWidgetFlags.selectGrantedDpSize(
            candidates = emptyList(),
            minWidthDp = -1,
            minHeightDp = 0,
            widgetSize = OneLockWidgetSize.Small2x1,
        )
        assertEquals(OneLockWidgetDpSize(137, 61), defaultWide)
    }

    @Test
    fun monotoneToneAlphaConstantsAreOrdered() {
        assertEquals(255, OneLockWidgetTone.PRIMARY_ALPHA)
        assertEquals(200, OneLockWidgetTone.SECONDARY_ALPHA)
        assertEquals(140, OneLockWidgetTone.SUBTLE_ALPHA)
        assertEquals(51, OneLockWidgetTone.TRACK_ALPHA)
    }
}
