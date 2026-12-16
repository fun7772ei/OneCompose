package io.github.fun7772ei.onecompose.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * State-hoisted One UI 9 sub-screen container with real-time finger-tracking Predictive Back
 * and horizontal parallax push/pop transitions (measured from Galaxy S25 Settings).
 *
 * Requires zero Navigation library dependencies. Preserves saved UI state (such as scroll position)
 * across push/pop via [rememberSaveableStateHolder].
 *
 * @param backStack Ordered navigation stack; the last item is the currently active screen.
 * @param onBack Callback invoked to pop the top entry when a back gesture or pop completes.
 */
@Composable
fun <T> OnePredictiveBackHost(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    key: (T) -> Any = { it as Any },
    content: @Composable (T) -> Unit,
) {
    if (backStack.isEmpty()) return

    val currentOnBack by rememberUpdatedState(onBack)
    val stateHolder = rememberSaveableStateHolder()

    var widthPx by remember { mutableIntStateOf(1080) }

    // Animation state between two layers: underlying screen and top screen.
    var prevTopStack by remember { mutableStateOf(backStack) }
    var exitingTop by remember { mutableStateOf<T?>(null) }
    var isPushTransition by remember { mutableStateOf(false) }

    // 0f = resting (top screen fully covering), 1f = top screen completely off right edge
    val popOffsetProgress = remember { Animatable(0f) }
    var predictiveGestureProgress by remember { mutableFloatStateOf(0f) }
    var isCompletingGesture by remember { mutableStateOf(false) }

    val activeKey = key(backStack.last())
    val prevKey = prevTopStack.lastOrNull()?.let(key)

    LaunchedEffect(backStack.size, activeKey) {
        val oldSize = prevTopStack.size
        val newSize = backStack.size
        val oldTop = prevTopStack.lastOrNull()
        val oldTopKey = oldTop?.let(key)

        when {
            isCompletingGesture -> {
                // Gesture already animated the top screen off-screen and invoked onBack().
                isCompletingGesture = false
                exitingTop = null
                isPushTransition = false
                popOffsetProgress.snapTo(0f)
            }

            newSize > oldSize -> {
                // Push: new screen slides in from right (1f -> 0f), previous shifts with -28% parallax.
                val startOffset = if (exitingTop != null && !isPushTransition) popOffsetProgress.value else 1f
                exitingTop = oldTop
                isPushTransition = true
                popOffsetProgress.snapTo(startOffset)
                prevTopStack = backStack
                popOffsetProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = OneMotion.SubScreenPushMs, easing = OneMotion.EaseOut),
                )
                exitingTop = null
                isPushTransition = false
            }

            newSize < oldSize && oldTop != null && oldTopKey != activeKey -> {
                // Programmatic pop (e.g. top-bar back icon tap): animate old top off right edge.
                val startOffset = if (exitingTop != null && isPushTransition) popOffsetProgress.value else 0f
                exitingTop = oldTop
                isPushTransition = false
                popOffsetProgress.snapTo(startOffset)
                prevTopStack = backStack
                popOffsetProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = OneMotion.SubScreenPopMs, easing = OneMotion.EaseOut),
                )
                exitingTop = null
                popOffsetProgress.snapTo(0f)
            }

            oldTopKey != activeKey -> {
                // Root replacement
                exitingTop = null
                isPushTransition = false
                popOffsetProgress.snapTo(0f)
                prevTopStack = backStack
            }
        }
        prevTopStack = backStack
    }

    LaunchedEffect(isCompletingGesture) {
        if (isCompletingGesture) {
            delay(400L)
            if (isCompletingGesture) {
                isCompletingGesture = false
                popOffsetProgress.animateTo(0f, animationSpec = OneMotion.snappySpring())
            }
        }
    }

    PredictiveBackHandler(enabled = backStack.size > 1 && exitingTop == null) { progressFlow ->
        if (isCompletingGesture) return@PredictiveBackHandler
        try {
            progressFlow.collect { event ->
                predictiveGestureProgress = event.progress.coerceIn(0f, 1f)
                // Match Galaxy S25 One UI 9 predictive back: top screen tracks ~45% width during drag
                popOffsetProgress.snapTo(predictiveGestureProgress * 0.45f)
            }
            // Committed: finish sliding top screen off right edge smoothly, then pop state
            isCompletingGesture = true
            predictiveGestureProgress = 0f
            withContext(NonCancellable) {
                popOffsetProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = OneMotion.EaseOut),
                )
                currentOnBack()
            }
        } catch (_: CancellationException) {
            if (!isCompletingGesture) {
                predictiveGestureProgress = 0f
                withContext(NonCancellable) {
                    popOffsetProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = OneMotion.snappySpring(),
                    )
                }
            }
        }
    }

    val currentTop = backStack.last()
    val underScreen: T?
    val overScreen: T?
    val offsetFraction: Float

    val pendingPush = exitingTop == null &&
        !isCompletingGesture &&
        backStack.size > prevTopStack.size &&
        prevTopStack.isNotEmpty()
    val pendingPop = exitingTop == null &&
        !isCompletingGesture &&
        backStack.size < prevTopStack.size &&
        prevTopStack.lastOrNull()?.let(key) != activeKey

    if (exitingTop != null && !isPushTransition) {
        // Programmatic pop: currentTop is already the popped-to screen; exitingTop slides off.
        underScreen = currentTop
        overScreen = exitingTop
        offsetFraction = popOffsetProgress.value.coerceIn(0f, 1f)
    } else if (exitingTop != null && isPushTransition) {
        // Push: exitingTop is the previous screen underneath; currentTop slides in.
        underScreen = exitingTop
        overScreen = currentTop
        offsetFraction = popOffsetProgress.value.coerceIn(0f, 1f)
    } else if (pendingPush) {
        // First frame before LaunchedEffect runs for a push: keep previous top mounted underneath.
        underScreen = prevTopStack.last()
        overScreen = currentTop
        offsetFraction = 1f
    } else if (pendingPop) {
        // First frame before LaunchedEffect runs for a programmatic pop: keep popped screen on top.
        underScreen = currentTop
        overScreen = prevTopStack.last()
        offsetFraction = 0f
    } else if (backStack.size > 1 && popOffsetProgress.value > 0.001f) {
        // Interactive predictive back drag/settle: previous screen sits underneath.
        underScreen = backStack[backStack.lastIndex - 1]
        overScreen = currentTop
        offsetFraction = popOffsetProgress.value.coerceIn(0f, 1f)
    } else {
        underScreen = null
        overScreen = currentTop
        offsetFraction = 0f
    }

    val underKey = underScreen?.let(key)
    val overKey = overScreen?.let(key)
    val layers = buildList {
        if (underScreen != null && underKey != overKey) {
            add(underScreen to true)
        }
        if (overScreen != null) {
            add(overScreen to false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { if (it.width > 0) widthPx = it.width },
    ) {
        layers.forEach { (screen, isUnder) ->
            val screenKey = key(screen)
            androidx.compose.runtime.key(screenKey) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = if (isUnder) {
                                -widthPx * OneMotion.SubScreenParallaxFraction * (1f - offsetFraction)
                            } else {
                                widthPx * offsetFraction
                            }
                        },
                ) {
                    stateHolder.SaveableStateProvider(screenKey) {
                        content(screen)
                    }
                    if (isUnder) {
                        val scrimAlpha = (0.22f * (1f - offsetFraction)).coerceIn(0f, 0.22f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    if (scrimAlpha > 0.005f) Color.Black.copy(alpha = scrimAlpha) else Color.Transparent,
                                )
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                },
                        )
                    } else if (offsetFraction > 0.005f) {
                        // Subtle left-edge depth shadow during push/pop/predictive back
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(12.dp)
                                .graphicsLayer { translationX = -12.dp.toPx() }
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.16f * (1f - offsetFraction * 0.5f)),
                                    ),
                                ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Convenience single-subscreen overload of [OnePredictiveBackHost] for hosts managing a root
 * destination and an optional active subscreen.
 */
@Composable
fun <T> OnePredictiveBackHost(
    current: T,
    root: T,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    key: (T) -> Any = { it as Any },
    content: @Composable (T) -> Unit,
) {
    val backStack = remember(current, root) {
        if (key(current) == key(root)) listOf(root) else listOf(root, current)
    }
    OnePredictiveBackHost(
        backStack = backStack,
        onBack = onBack,
        modifier = modifier,
        key = key,
        content = content,
    )
}
