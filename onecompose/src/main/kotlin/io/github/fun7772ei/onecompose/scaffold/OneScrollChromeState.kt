package io.github.fun7772ei.onecompose.scaffold

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import io.github.fun7772ei.onecompose.theme.OneMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Scroll visibility behavior for the floating bottom bar inside [OneScaffold].
 */
enum class OneBottomBarBehavior {
    /** Keeps the bottom bar permanently visible regardless of scroll speed. */
    AlwaysVisible,

    /**
     * Authentic One UI 9 Gallery (`com.sec.android.gallery3d`) behavior measured on Galaxy S25:
     * - Slow downward scrolling keeps the floating bottom bar visible.
     * - Fast downward swipe/drag or fast downward fling fades the bottom bar (and Go-To-Top `^`)
     *   out in place.
     * - Upward scrolling/flinging never hides the bottom bar and immediately restores it.
     * - Stopping scroll (natural fling end or touch-stop release) immediately fades it back in.
     */
    HideOnFastDownScroll,
}

/**
 * State holder coordinating One UI 9 scroll-reactive floating chrome visibility
 * (bottom bar auto-hide on fast downward scroll + immediate reveal on stop) and
 * the Go-To-Top (`^`) button lifecycle (show after scrolling down, hide alongside the bottom bar,
 * and auto-fade after idle timeout).
 *
 * All thresholds are calibrated directly from Galaxy S25 (One UI 9.0, 420 dpi) frame analysis of
 * `com.sec.android.gallery3d`.
 */
@Stable
class OneScrollChromeState internal constructor(
    internal val density: Float,
    private val scope: CoroutineScope,
    behavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
    val fastFlingHideVelocityDpPerSec: Float = DefaultFastFlingHideVelocityDpPerSec,
    val fastDragHideVelocityDpPerSec: Float = DefaultFastDragHideVelocityDpPerSec,
    val fastDragMinDistanceDp: Float = DefaultFastDragMinDistanceDp,
    val goToTopShowThresholdDp: Float = DefaultGoToTopShowThresholdDp,
    val goToTopAutoHideDelayMs: Long = DefaultGoToTopAutoHideDelayMs,
    internal val releaseRevealDelayMs: Long = DefaultReleaseRevealDelayMs,
    internal val scrollIdleGraceMs: Long = DefaultScrollIdleGraceMs,
    internal val goToTopSuppressMs: Long = DefaultGoToTopSuppressMs,
    private val clockNanos: () -> Long = { System.nanoTime() },
) {
    /** Current bottom bar scroll-hiding policy. Can be toggled dynamically without losing scroll offset. */
    var behavior: OneBottomBarBehavior by mutableStateOf(behavior)
        internal set

    /** True while fast downward scrolling/flinging has faded out the floating chrome. */
    var isBottomBarHidden: Boolean by mutableStateOf(false)
        internal set

    /** Accumulated downward content scroll offset in pixels. */
    var contentScrollOffsetPx: Float by mutableFloatStateOf(0f)
        internal set

    /** Accumulated downward content scroll offset in dp. */
    val contentScrollOffsetDp: Float
        get() = if (density > 0f) contentScrollOffsetPx / density else 0f

    /** True when the user has scrolled past [goToTopShowThresholdDp] and the auto-hide timer has not elapsed. */
    var isGoToTopRequested: Boolean by mutableStateOf(false)
        internal set

    /**
     * Effective visibility for `OneGoToTopButton`:
     * fades out simultaneously whenever [isBottomBarHidden] is true (matching One UI 9 Gallery).
     */
    val isGoToTopVisible: Boolean
        get() = isGoToTopRequested && !isBottomBarHidden

    internal var isPointerDown: Boolean = false
        private set
    internal var isFlinging: Boolean = false
        private set

    private var smoothedDownDragVelocityDpPerSec: Float = 0f
    private var continuousDownDragDistanceDp: Float = 0f
    private var lastScrollEventNanos: Long = 0L
    private var lastConsumedDownAtNanos: Long = 0L
    private var pendingFastDownFling: Boolean = false
    private var suppressGoToTopUntilNanos: Long = 0L

    private var releaseRevealJob: Job? = null
    private var idleFallbackJob: Job? = null
    private var goToTopAutoHideJob: Job? = null

    /** Updates [behavior] dynamically (e.g. from a user preference toggle). */
    fun updateBehavior(newBehavior: OneBottomBarBehavior) {
        behavior = newBehavior
        if (newBehavior == OneBottomBarBehavior.AlwaysVisible && isBottomBarHidden) {
            revealChromeImmediately()
        }
    }

    /**
     * Notifies whether any pointer is currently touching the scrollable surface.
     * Wired automatically by [OneScaffold] via a non-consuming `PointerEventPass.Initial` observer.
     */
    fun onPointerDownChanged(down: Boolean) {
        if (isPointerDown == down) return
        isPointerDown = down
        if (down) {
            // Cancel any pending release-reveal or auto-hide timer while finger is on screen.
            releaseRevealJob?.cancel()
            releaseRevealJob = null
            idleFallbackJob?.cancel()
            idleFallbackJob = null
            goToTopAutoHideJob?.cancel()
            goToTopAutoHideJob = null
            smoothedDownDragVelocityDpPerSec = 0f
            continuousDownDragDistanceDp = 0f
            lastScrollEventNanos = 0L
        } else {
            // Finger lifted: if no fling takes over within a couple frames, reveal chrome immediately.
            if (!isFlinging) {
                scheduleReleaseReveal()
                scheduleGoToTopAutoHideIfNeeded()
            }
        }
    }

    /**
     * Call when the user taps the Go-To-Top (`^`) button so the button hides immediately and
     * programmatic scroll-to-top motion does not re-trigger it.
     */
    fun onGoToTopTriggered() {
        val now = clockNanos()
        suppressGoToTopUntilNanos = now + goToTopSuppressMs * 1_000_000L
        contentScrollOffsetPx = 0f
        isGoToTopRequested = false
        goToTopAutoHideJob?.cancel()
        goToTopAutoHideJob = null
        revealChromeImmediately()
    }

    /** Resets all scroll and chrome visibility state (e.g. when switching tabs or datasets). */
    fun reset() {
        releaseRevealJob?.cancel()
        idleFallbackJob?.cancel()
        goToTopAutoHideJob?.cancel()
        releaseRevealJob = null
        idleFallbackJob = null
        goToTopAutoHideJob = null
        isPointerDown = false
        isFlinging = false
        pendingFastDownFling = false
        smoothedDownDragVelocityDpPerSec = 0f
        continuousDownDragDistanceDp = 0f
        lastScrollEventNanos = 0L
        lastConsumedDownAtNanos = 0L
        suppressGoToTopUntilNanos = 0L
        contentScrollOffsetPx = 0f
        isGoToTopRequested = false
        isBottomBarHidden = false
    }

    private fun revealChromeImmediately() {
        releaseRevealJob?.cancel()
        releaseRevealJob = null
        if (isBottomBarHidden) {
            isBottomBarHidden = false
        }
        scheduleGoToTopAutoHideIfNeeded()
    }

    private fun scheduleReleaseReveal() {
        releaseRevealJob?.cancel()
        if (!isBottomBarHidden) return
        if (releaseRevealDelayMs <= 0L) {
            if (!isPointerDown && !isFlinging) {
                isBottomBarHidden = false
                scheduleGoToTopAutoHideIfNeeded()
            }
            return
        }
        releaseRevealJob = scope.launch {
            delay(releaseRevealDelayMs)
            if (!isPointerDown && !isFlinging) {
                isBottomBarHidden = false
                scheduleGoToTopAutoHideIfNeeded()
            }
        }
    }

    private fun scheduleIdleFallback() {
        idleFallbackJob?.cancel()
        if (scrollIdleGraceMs <= 0L) return
        idleFallbackJob = scope.launch {
            delay(scrollIdleGraceMs)
            if (!isPointerDown && !isFlinging) {
                if (isBottomBarHidden) {
                    isBottomBarHidden = false
                }
                scheduleGoToTopAutoHideIfNeeded()
            }
        }
    }

    private fun scheduleGoToTopAutoHideIfNeeded() {
        goToTopAutoHideJob?.cancel()
        goToTopAutoHideJob = null
        if (!isGoToTopRequested || isBottomBarHidden || isPointerDown || isFlinging) return
        if (goToTopAutoHideDelayMs <= 0L) return
        goToTopAutoHideJob = scope.launch {
            delay(goToTopAutoHideDelayMs)
            if (!isPointerDown && !isFlinging && !isBottomBarHidden) {
                isGoToTopRequested = false
            }
        }
    }

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            val now = clockNanos()
            val dy = consumed.y

            if (dy != 0f) {
                contentScrollOffsetPx = (contentScrollOffsetPx - dy).coerceAtLeast(0f)
            }
            // Reached the top edge and user continues pulling downward -> snap offset to 0
            if (available.y > 0f) {
                contentScrollOffsetPx = 0f
                isGoToTopRequested = false
                goToTopAutoHideJob?.cancel()
                goToTopAutoHideJob = null
            }

            // Update Go-To-Top requested state on real scroll motion
            if (dy != 0f) {
                if (contentScrollOffsetDp < TopResetThresholdDp) {
                    isGoToTopRequested = false
                    goToTopAutoHideJob?.cancel()
                    goToTopAutoHideJob = null
                } else if (now >= suppressGoToTopUntilNanos && contentScrollOffsetDp >= goToTopShowThresholdDp) {
                    isGoToTopRequested = true
                    goToTopAutoHideJob?.cancel()
                    goToTopAutoHideJob = null
                }
            }

            if (dy > 0f) {
                // Upward scroll (content moving down toward top): NEVER hide, immediately reveal.
                smoothedDownDragVelocityDpPerSec = 0f
                continuousDownDragDistanceDp = 0f
                pendingFastDownFling = false
                if (isBottomBarHidden) {
                    isBottomBarHidden = false
                }
            } else if (dy < 0f) {
                // Downward scroll (content moving up, progressing further down the list)
                lastConsumedDownAtNanos = now
                val stepDp = abs(dy) / density.coerceAtLeast(0.5f)
                if (source == NestedScrollSource.UserInput) {
                    continuousDownDragDistanceDp += stepDp
                    val dtSec = if (lastScrollEventNanos > 0L) {
                        ((now - lastScrollEventNanos) / 1_000_000_000f).coerceIn(0.004f, 0.2f)
                    } else {
                        0.016f
                    }
                    val instVelDpPerSec = stepDp / dtSec
                    smoothedDownDragVelocityDpPerSec = if (smoothedDownDragVelocityDpPerSec <= 0f) {
                        instVelDpPerSec
                    } else {
                        smoothedDownDragVelocityDpPerSec * 0.55f + instVelDpPerSec * 0.45f
                    }
                    if (behavior == OneBottomBarBehavior.HideOnFastDownScroll &&
                        continuousDownDragDistanceDp >= fastDragMinDistanceDp &&
                        smoothedDownDragVelocityDpPerSec >= fastDragHideVelocityDpPerSec
                    ) {
                        releaseRevealJob?.cancel()
                        isBottomBarHidden = true
                    }
                } else if (source == NestedScrollSource.SideEffect) {
                    // Fling inertia consuming downward scroll
                    if (behavior == OneBottomBarBehavior.HideOnFastDownScroll && pendingFastDownFling) {
                        releaseRevealJob?.cancel()
                        isBottomBarHidden = true
                    }
                }
            }

            if (dy != 0f) {
                lastScrollEventNanos = now
                if (!isPointerDown && !isFlinging) {
                    scheduleIdleFallback()
                }
            }

            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            val now = clockNanos()
            val vyDpPerSec = available.y / density.coerceAtLeast(0.5f)
            releaseRevealJob?.cancel()
            releaseRevealJob = null
            idleFallbackJob?.cancel()
            idleFallbackJob = null
            goToTopAutoHideJob?.cancel()
            goToTopAutoHideJob = null

            val significantFling = abs(vyDpPerSec) >= MinActiveFlingVelocityDpPerSec
            isFlinging = significantFling

            when {
                vyDpPerSec > 0f -> {
                    // Upward fling: never hide; reveal immediately if hidden
                    pendingFastDownFling = false
                    if (isBottomBarHidden) {
                        isBottomBarHidden = false
                    }
                }

                vyDpPerSec <= -fastFlingHideVelocityDpPerSec &&
                    behavior == OneBottomBarBehavior.HideOnFastDownScroll -> {
                    // Fast downward fling: mark pending and hide immediately if we were just scrolling down
                    pendingFastDownFling = true
                    val recentlyScrolledDown = (now - lastConsumedDownAtNanos) <= 180_000_000L
                    if (recentlyScrolledDown) {
                        isBottomBarHidden = true
                    }
                }

                else -> {
                    // Slow downward release: do NOT hide; if already hidden from a fast drag that slowed down
                    // to a stop before release, let onPostFling / release reveal restore it.
                    pendingFastDownFling = false
                    if (!significantFling && !isPointerDown) {
                        revealChromeImmediately()
                    }
                }
            }
            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            isFlinging = false
            pendingFastDownFling = false
            smoothedDownDragVelocityDpPerSec = 0f
            continuousDownDragDistanceDp = 0f
            // Natural stop (pointer already up): immediately reveal chrome and start Go-To-Top timer.
            // Touch-stop (pointer currently down): stay hidden until pointer is released (matching One UI 9).
            if (!isPointerDown) {
                revealChromeImmediately()
            }
            return Velocity.Zero
        }
    }

    companion object {
        const val DefaultFastFlingHideVelocityDpPerSec: Float = 450f
        const val DefaultFastDragHideVelocityDpPerSec: Float = 850f
        const val DefaultFastDragMinDistanceDp: Float = 48f
        const val DefaultGoToTopShowThresholdDp: Float = 150f
        const val DefaultGoToTopAutoHideDelayMs: Long = 1500L
        internal const val DefaultReleaseRevealDelayMs: Long = 32L
        internal const val DefaultScrollIdleGraceMs: Long = 140L
        internal const val DefaultGoToTopSuppressMs: Long = 400L
        private const val MinActiveFlingVelocityDpPerSec: Float = 80f
        private const val TopResetThresholdDp: Float = 24f
    }
}

/**
 * Creates and remembers a [OneScrollChromeState] calibrated to Galaxy S25 One UI 9 scroll behavior.
 */
@Composable
fun rememberOneScrollChromeState(
    behavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
    fastFlingHideVelocityDpPerSec: Float = OneScrollChromeState.DefaultFastFlingHideVelocityDpPerSec,
    fastDragHideVelocityDpPerSec: Float = OneScrollChromeState.DefaultFastDragHideVelocityDpPerSec,
    fastDragMinDistanceDp: Float = OneScrollChromeState.DefaultFastDragMinDistanceDp,
    goToTopShowThresholdDp: Float = OneScrollChromeState.DefaultGoToTopShowThresholdDp,
    goToTopAutoHideDelayMs: Long = OneScrollChromeState.DefaultGoToTopAutoHideDelayMs,
): OneScrollChromeState {
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val state = remember(
        density,
        fastFlingHideVelocityDpPerSec,
        fastDragHideVelocityDpPerSec,
        fastDragMinDistanceDp,
        goToTopShowThresholdDp,
        goToTopAutoHideDelayMs,
    ) {
        OneScrollChromeState(
            density = density,
            scope = scope,
            behavior = behavior,
            fastFlingHideVelocityDpPerSec = fastFlingHideVelocityDpPerSec,
            fastDragHideVelocityDpPerSec = fastDragHideVelocityDpPerSec,
            fastDragMinDistanceDp = fastDragMinDistanceDp,
            goToTopShowThresholdDp = goToTopShowThresholdDp,
            goToTopAutoHideDelayMs = goToTopAutoHideDelayMs,
        )
    }
    state.updateBehavior(behavior)
    return state
}

/**
 * Connects a scrollable root container to [state] without consuming any pointer events,
 * enabling One UI 9 scroll-reactive chrome visibility (for bottom tab bars, floating search pills,
 * action bars, and Go-To-Top buttons) even outside [OneScaffold].
 */
fun Modifier.oneObserveScrollChrome(state: OneScrollChromeState): Modifier = this
    .pointerInput(state) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                state.onPointerDownChanged(event.changes.any { it.pressed })
            }
        }
    }
    .nestedScroll(state.nestedScrollConnection)

/**
 * In-place fade container synchronized with [OneScrollChromeState], matching Galaxy S25 One UI 9's
 * `SeslFloatingBottomLayout` behavior measured across both Gallery (floating tab bar) and
 * Settings (floating search pill):
 * - Fades out in place (`140 ms`, no slide) on fast downward scroll/flick
 * - Fades back in immediately (`220 ms`) on scroll stop or upward scroll
 * - Leaves touch events unobstructed while hidden
 */
@Composable
fun OneScrollChromeVisibility(
    state: OneScrollChromeState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = !state.isBottomBarHidden,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 220, easing = OneMotion.EaseOut)),
        exit = fadeOut(animationSpec = tween(durationMillis = 140, easing = OneMotion.EaseOut)),
    ) {
        content()
    }
}
