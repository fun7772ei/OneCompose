package io.github.fun7772ei.onecompose.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Motion and tactile interaction tokens inspired by One UI 9's smooth deceleration & spring feel.
 */
object OneMotion {
    /** One UI signature smooth decelerate curve (SineInOut90-like feel). */
    val EaseOut: Easing = CubicBezierEasing(0.22f, 0.25f, 0.0f, 1.0f)

    /** Balanced ease-in-out for tab indicators and surface transitions. */
    val EaseInOut: Easing = CubicBezierEasing(0.33f, 0.0f, 0.20f, 1.0f)

    const val DurationShortMs: Int = 150
    const val DurationMediumMs: Int = 250
    const val DurationLongMs: Int = 350

    // Galaxy S25 One UI 9.0 (120fps frame-measured) transition timings
    const val SubScreenPushMs: Int = 350
    const val SubScreenPopMs: Int = 320
    const val SubScreenParallaxFraction: Float = 0.28f
    const val PopupEnterMs: Int = 220
    const val PopupExitMs: Int = 140
    const val DrawerEnterMs: Int = 260
    const val DrawerExitMs: Int = 200
    const val DialogEnterMs: Int = 220
    const val DialogExitMs: Int = 150
    const val SheetEnterMs: Int = 260
    const val SheetExitMs: Int = 180
    const val MultiSelectEnterMs: Int = 190

    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 550f,
    )

    fun <T> smoothSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f,
    )

    fun <T> bouncySpring() = spring<T>(
        dampingRatio = 0.66f,
        stiffness = 460f,
    )

    fun <T> standardTween(durationMillis: Int = DurationMediumMs) = tween<T>(
        durationMillis = durationMillis,
        easing = EaseOut,
    )
}

/**
 * Subtle tactile press-in scale animation characteristic of One UI buttons, pills, and tiles.
 */
fun Modifier.onePressableScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = if (pressed) {
            tween(durationMillis = 100, easing = OneMotion.EaseOut)
        } else {
            OneMotion.snappySpring()
        },
        label = "onePressableScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
