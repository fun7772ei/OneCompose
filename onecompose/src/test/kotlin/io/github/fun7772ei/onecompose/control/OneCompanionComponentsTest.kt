package io.github.fun7772ei.onecompose.control

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.surface.OneDeviceGaugeItem
import io.github.fun7772ei.onecompose.theme.OneDimens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OneCompanionComponentsTest {

    @Test
    fun sliderSnapping_supportsDiscreteStepsAndCenterZeroDetent() {
        // Discrete 20-interval (-10..+10) stepping
        assertEquals(0.5f, resolveSliderSnappedFraction(0.51f, steps = 19), 0.001f)
        assertEquals(0.0f, resolveSliderSnappedFraction(-0.2f, steps = 19), 0.001f)
        assertEquals(1.0f, resolveSliderSnappedFraction(1.4f, steps = 19), 0.001f)

        // Continuous center-zero detent snaps within radius 0.025f
        assertEquals(0.5f, resolveSliderSnappedFraction(0.518f, steps = 0, centerFraction = 0.5f), 0.001f)
        assertEquals(0.5f, resolveSliderSnappedFraction(0.482f, steps = 0, centerFraction = 0.5f), 0.001f)
        // Outside detent radius preserves smooth continuous position
        assertEquals(0.62f, resolveSliderSnappedFraction(0.62f, steps = 0, centerFraction = 0.5f), 0.001f)
    }

    @Test
    fun verticalBandMath_mapsTopToMaxAndBottomToMinWithClamping() {
        val range = -10f..10f
        val pad = 10f
        val height = 220f // usable = 200f

        assertEquals(1f, resolveBandFraction(10f, range), 0.001f)
        assertEquals(0.5f, resolveBandFraction(0f, range), 0.001f)
        assertEquals(0f, resolveBandFraction(-10f, range), 0.001f)
        assertEquals(1f, resolveBandFraction(25f, range), 0.001f)
        assertEquals(0f, resolveBandFraction(-25f, range), 0.001f)

        // Top pointer -> +10f
        assertEquals(10f, resolveVerticalBandValue(pointerY = 10f, totalHeightPx = height, verticalPadPx = pad, valueRange = range, steps = 19), 0.001f)
        // Center pointer -> 0f
        assertEquals(0f, resolveVerticalBandValue(pointerY = 110f, totalHeightPx = height, verticalPadPx = pad, valueRange = range, steps = 19), 0.001f)
        // Bottom pointer -> -10f
        assertEquals(-10f, resolveVerticalBandValue(pointerY = 210f, totalHeightPx = height, verticalPadPx = pad, valueRange = range, steps = 19), 0.001f)
        // Overshoot above top -> clamped to +10f
        assertEquals(10f, resolveVerticalBandValue(pointerY = -50f, totalHeightPx = height, verticalPadPx = pad, valueRange = range, steps = 19), 0.001f)
        // Undershoot below bottom -> clamped to -10f
        assertEquals(-10f, resolveVerticalBandValue(pointerY = 300f, totalHeightPx = height, verticalPadPx = pad, valueRange = range, steps = 19), 0.001f)
    }

    @Test
    fun verticalBandMath_supportsContinuousStepsZeroAndPositiveRange() {
        val positiveRange = 0f..100f
        assertEquals(0.75f, resolveBandFraction(75f, positiveRange), 0.001f)
        assertEquals(
            50f,
            resolveVerticalBandValue(pointerY = 110f, totalHeightPx = 220f, verticalPadPx = 10f, valueRange = positiveRange, steps = 0),
            0.001f,
        )
        assertEquals(
            100f,
            resolveVerticalBandValue(pointerY = 10f, totalHeightPx = 220f, verticalPadPx = 10f, valueRange = positiveRange, steps = 0),
            0.001f,
        )
    }

    @Test
    fun sliderSnapping_supportsCenterDetentInAsymmetricRange() {
        // Asymmetric range -2f..6f has center 0f at fraction 0.25f
        val centerFraction = 0.25f
        assertEquals(centerFraction, resolveSliderSnappedFraction(0.26f, steps = 0, centerFraction = centerFraction), 0.001f)
        assertEquals(0.40f, resolveSliderSnappedFraction(0.40f, steps = 0, centerFraction = centerFraction), 0.001f)
    }

    @Test
    fun companionDimensAndDescriptors_matchMeasuredDefaults() {
        val dimens = OneDimens()
        assertEquals(50.dp, dimens.deviceHeroGaugeSize)
        assertEquals(7.5.dp, dimens.deviceHeroGaugeStrokeWidth)
        assertEquals(44.dp, dimens.steppedModeCircleSize)
        assertEquals(6.dp, dimens.steppedModeTrackThickness)
        assertEquals(36.dp, dimens.pillGridHeight)
        assertEquals(18.dp, dimens.pillGridHorizontalGap)
        assertEquals(10.dp, dimens.pillGridVerticalGap)

        val gauge = OneDeviceGaugeItem("g1", "Zone A", "84%", 0.84f, Icons.Outlined.Home)
        assertEquals("Zone A", gauge.label)
        assertTrue(gauge.progress in 0f..1f)

        val mode = OneSteppedModeOption("m1", "Eco", Icons.Outlined.Home)
        assertEquals(mode.icon, mode.selectedIcon)

        val band = OneBandSliderItem("b1", "1k", 3f)
        assertEquals(3f, band.value, 0.001f)

        val pill = OnePillGridOption("p1", "Balanced")
        assertTrue(pill.enabled)
    }

    @Test
    fun sliderHapticDetents_fireOnStepAndCenterChangesWithoutSpuriousSelfRetrigger() {
        // Stepped slider: changing step fires; same step or uninitialized previous does not
        assertTrue(shouldEmitSliderStepHaptic(previousStep = 2, nextStep = 3))
        assertTrue(!shouldEmitSliderStepHaptic(previousStep = 2, nextStep = 2))
        assertTrue(!shouldEmitSliderStepHaptic(previousStep = null, nextStep = 2))

        // Center-zero detent: resolved from fraction, fires only on entering a detent state
        val center = 0.5f
        assertEquals(2, resolveSliderDetentState(0.5f, center))
        assertEquals(-1, resolveSliderDetentState(0.0f, center))
        assertEquals(1, resolveSliderDetentState(1.0f, center))
        assertEquals(0, resolveSliderDetentState(0.35f, center))

        assertTrue(shouldEmitSliderDetentHaptic(previousDetent = 0, nextDetent = 2))
        assertTrue(!shouldEmitSliderDetentHaptic(previousDetent = 2, nextDetent = 2))
        assertTrue(!shouldEmitSliderDetentHaptic(previousDetent = 2, nextDetent = 0))
    }
}
