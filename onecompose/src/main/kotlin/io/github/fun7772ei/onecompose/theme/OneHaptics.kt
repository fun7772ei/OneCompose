package io.github.fun7772ei.onecompose.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView

/**
 * Semantic haptic feedback dispatcher calibrated from Galaxy S25 (One UI 9.0) `vibrator_manager` logs.
 *
 * Uses only public Android [HapticFeedbackConstants] (API 34+ primitives with clean API 31–33 fallbacks)
 * and zero proprietary Samsung APIs. Respects [OneTheme.hapticsEnabled] and the system haptic setting.
 */
@Immutable
class OneHaptics internal constructor(
    private val view: View?,
    val enabled: Boolean,
) {
    /** Crisp switch/toggle ON click (maps to `TOGGLE_ON` on API 34+, `CONTEXT_CLICK` on API 31–33). */
    fun toggleOn() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.TOGGLE_ON
        } else {
            HapticFeedbackConstants.CONTEXT_CLICK
        }
        perform(code)
    }

    /** Subtle switch/toggle OFF click (maps to `TOGGLE_OFF` on API 34+, `CLOCK_TICK` on API 31–33). */
    fun toggleOff() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.TOGGLE_OFF
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code)
    }

    /** Convenience helper dispatching [toggleOn] or [toggleOff] based on [checked]. */
    fun toggle(checked: Boolean) {
        if (checked) toggleOn() else toggleOff()
    }

    /** Light discrete tick for step sliders, slider endpoints, and index scrubbers. */
    fun segmentTick() {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        perform(code)
    }

    /** Standard clock tick feedback. */
    fun tick() {
        perform(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Light click feedback for explicit interactive triggers. */
    fun click() {
        perform(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    /** Long-press selection / drag start feedback (verified `constant=0` on One UI 9 Clock). */
    fun longPress() {
        perform(HapticFeedbackConstants.LONG_PRESS)
    }

    /** Positive confirmation feedback. */
    fun confirm() {
        perform(HapticFeedbackConstants.CONFIRM)
    }

    /** Rejection / boundary warning feedback. */
    fun reject() {
        perform(HapticFeedbackConstants.REJECT)
    }

    private fun perform(constant: Int) {
        if (!enabled || view == null) return
        view.performHapticFeedback(constant)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OneHaptics) return false
        return view === other.view && enabled == other.enabled
    }

    override fun hashCode(): Int = 31 * (view?.hashCode() ?: 0) + enabled.hashCode()
}

val LocalOneHapticsEnabled = staticCompositionLocalOf { true }
val LocalOneHaptics = staticCompositionLocalOf { OneHaptics(view = null, enabled = false) }

@Composable
internal fun rememberOneHaptics(enabled: Boolean): OneHaptics {
    val view = LocalView.current
    return remember(view, enabled) { OneHaptics(view = view, enabled = enabled) }
}
