package io.github.fun7772ei.onecompose.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import io.github.fun7772ei.onecompose.theme.OneMotion
import kotlin.math.roundToInt

/**
 * Calibrated One UI 9 transition presets for Jetpack Compose `AnimatedContent` and
 * Navigation Compose `NavHost` (`enterTransition`, `exitTransition`, `popEnterTransition`,
 * `popExitTransition`).
 *
 * Timings and parallax ratios are measured directly from Galaxy S25 (One UI 9.0 @ 120fps):
 * - Sub-screen push: incoming `100% -> 0%`, outgoing `0% -> -28%` parallax (`350ms`, [OneMotion.EaseOut])
 * - Sub-screen pop / Predictive Back: incoming `-28% -> 0%`, outgoing `0% -> 100%` (`320ms`, [OneMotion.EaseOut])
 */
object OneTransitions {

    fun subScreenEnter(): EnterTransition = slideInHorizontally(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPushMs, easing = OneMotion.EaseOut),
        initialOffsetX = { fullWidth -> fullWidth },
    )

    fun subScreenExit(): ExitTransition = slideOutHorizontally(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPushMs, easing = OneMotion.EaseOut),
        targetOffsetX = { fullWidth -> -(fullWidth * OneMotion.SubScreenParallaxFraction).roundToInt() },
    ) + fadeOut(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPushMs, easing = OneMotion.EaseOut),
        targetAlpha = 0.78f,
    )

    fun subScreenPopEnter(): EnterTransition = slideInHorizontally(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPopMs, easing = OneMotion.EaseOut),
        initialOffsetX = { fullWidth -> -(fullWidth * OneMotion.SubScreenParallaxFraction).roundToInt() },
    ) + fadeIn(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPopMs, easing = OneMotion.EaseOut),
        initialAlpha = 0.78f,
    )

    fun subScreenPopExit(): ExitTransition = slideOutHorizontally(
        animationSpec = tween(durationMillis = OneMotion.SubScreenPopMs, easing = OneMotion.EaseOut),
        targetOffsetX = { fullWidth -> fullWidth },
    )

    /** Full [ContentTransform] for pushing a sub-screen inside `AnimatedContent`. */
    fun subScreenPushTransform(): ContentTransform = subScreenEnter() togetherWith subScreenExit()

    /** Full [ContentTransform] for popping a sub-screen inside `AnimatedContent`. */
    fun subScreenPopTransform(): ContentTransform = subScreenPopEnter() togetherWith subScreenPopExit()

    /** Smooth crossfade for bottom-bar tab switches and search screen transitions. */
    fun tabCrossfade(durationMillis: Int = 180): ContentTransform =
        fadeIn(tween(durationMillis = durationMillis, easing = OneMotion.EaseOut)) togetherWith
            fadeOut(tween(durationMillis = (durationMillis * 0.8f).roundToInt(), easing = OneMotion.EaseOut))
}
