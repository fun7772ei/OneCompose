package io.github.fun7772ei.onecompose.theme

import android.content.Context
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowManager
import java.util.concurrent.atomic.AtomicBoolean
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Calibration parameters for One UI 9 real-time frosted backdrop blur.
 *
 * Calibrated from Galaxy S25 (`SM-S931Q`, One UI 9.0) pixel sampling and `SurfaceFlinger` dumps:
 * - Floating chrome (bottom bar, floating back circle, action pills, search pill): ~`26.dp` blur radius,
 *   ~`0.82f` dark / `0.85f` light tint alpha so underlying colors & text softly bleed through.
 * - Popup menus & bottom dialogs: ~`32.dp` blur radius, ~`0.86f` dark / `0.88f` light tint alpha.
 * - Floating navigation drawer: ~`36.dp` blur radius, ~`0.82f` dark / `0.86f` light tint alpha.
 */
@Immutable
data class OneBlurStyle(
    val radius: Dp = 26.dp,
    val darkTintAlpha: Float = 0.82f,
    val lightTintAlpha: Float = 0.85f,
) {
    companion object {
        val FloatingChrome = OneBlurStyle(
            radius = 26.dp,
            darkTintAlpha = 0.82f,
            lightTintAlpha = 0.85f,
        )
        val Popup = OneBlurStyle(
            radius = 32.dp,
            darkTintAlpha = 0.86f,
            lightTintAlpha = 0.84f,
        )
        val Dialog = OneBlurStyle(
            radius = 32.dp,
            darkTintAlpha = 0.86f,
            lightTintAlpha = 0.84f,
        )
        val Drawer = OneBlurStyle(
            radius = 36.dp,
            darkTintAlpha = 0.82f,
            lightTintAlpha = 0.86f,
        )
    }
}

/**
 * Holds a recorded [GraphicsLayer] of the background content layer and its screen-space origin
 * so floating surfaces (including `Popup` / `Dialog` windows) can render real-time `RenderEffect` blur
 * of whatever lies behind them without self-referential draw cycles.
 */
@Stable
class OneBackdropState internal constructor(
    internal val graphicsLayer: GraphicsLayer,
) {
    internal var originOnScreen by mutableStateOf(Offset.Zero)
    internal var contentSize by mutableStateOf(IntSize.Zero)
    internal var drawGeneration by mutableLongStateOf(0L)
        private set

    @Volatile
    internal var isRecording: Boolean = false

    val isReady: Boolean
        get() = contentSize.width > 0 && contentSize.height > 0 && !isRecording

    internal fun bumpGeneration() {
        drawGeneration++
    }
}

/**
 * Coordinates the active screen-level [OneBackdropState] across [OneTheme] so modal windows
 * (`OneDialog`, `OneBottomSheet`) can sample the underlying [OneScaffold] content layer even when
 * hoisted above `OneScaffold`.
 */
@Stable
class OneBackdropController internal constructor() {
    internal var activeBackdrop by mutableStateOf<OneBackdropState?>(null)
        private set

    internal fun register(state: OneBackdropState) {
        activeBackdrop = state
    }

    internal fun unregister(state: OneBackdropState) {
        if (activeBackdrop === state) {
            activeBackdrop = null
        }
    }
}

val LocalOneBlurEnabled = staticCompositionLocalOf { true }
val LocalOneBackdrop = staticCompositionLocalOf<OneBackdropState?> { null }
val LocalOneBackdropController = staticCompositionLocalOf<OneBackdropController?> { null }

@Composable
internal fun rememberOneBackdropState(): OneBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { OneBackdropState(layer) }
}

/**
 * Evaluates whether real-time blur should be active on this device right now.
 * Returns false (triggering crisp opaque fallback surfaces) when [blurEnabled] is false,
 * Android version is below 12, Battery Saver is active, or system blur / reduce-transparency
 * accessibility flags disable window blurs.
 */
@Composable
fun rememberOneBlurActive(blurEnabled: Boolean = OneTheme.blurEnabled): Boolean {
    if (!blurEnabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hardwareActive by remember(context, blurEnabled) {
        mutableStateOf(isOneBlurHardwareActive(context))
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hardwareActive = isOneBlurHardwareActive(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return hardwareActive
}

internal fun isOneBlurHardwareActive(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    return try {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (powerManager?.isPowerSaveMode == true) return false

        val resolver = context.contentResolver
        val disableWindowBlurs = Settings.Global.getInt(resolver, "disable_window_blurs", 0)
        if (disableWindowBlurs != 0) return false

        val reduceTransparency = Settings.Global.getInt(resolver, "accessibility_reduce_transparency", 0)
        if (reduceTransparency != 0) return false

        true
    } catch (_: Throwable) {
        true
    }
}

internal fun isCrossWindowBlurAvailable(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    if (!isOneBlurHardwareActive(context)) return false
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        wm?.isCrossWindowBlurEnabled ?: false
    } catch (_: Throwable) {
        false
    }
}

/**
 * Records the decorated background content into [state] and notifies observers once per frame
 * whenever the recorded content redraws.
 */
internal fun Modifier.oneBlurBackdropCapture(
    state: OneBackdropState,
    enabled: Boolean,
    registerOnController: OneBackdropController? = null,
): Modifier = composed {
    if (!enabled) return@composed this

    val view = LocalView.current
    val pendingNotify = remember(state) { AtomicBoolean(false) }
    val notifyRunnable = remember(state) {
        Runnable {
            pendingNotify.set(false)
            state.bumpGeneration()
        }
    }

    if (registerOnController != null) {
        DisposableEffect(registerOnController, state) {
            registerOnController.register(state)
            onDispose { registerOnController.unregister(state) }
        }
    }

    this
        .onGloballyPositioned { coords ->
            if (coords.isAttached) {
                state.originOnScreen = coords.positionOnScreen()
                state.contentSize = coords.size
            }
        }
        .drawWithContent {
            state.isRecording = true
            try {
                state.graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
            } finally {
                state.isRecording = false
            }
            drawLayer(state.graphicsLayer)
            if (pendingNotify.compareAndSet(false, true)) {
                view.postOnAnimation(notifyRunnable)
            }
        }
}

/**
 * Draws the clipped, real-time `RenderEffect`-blurred slice of [backdropState] behind the composable
 * without affecting foreground content clarity.
 */
@Composable
internal fun OneBlurredBackdropLayer(
    backdropState: OneBackdropState?,
    shape: Shape,
    blurRadius: Dp,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled || backdropState == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

    val density = LocalDensity.current
    val radiusPx = with(density) { blurRadius.toPx().coerceAtLeast(1f) }
    val composeBlurEffect = remember(radiusPx) {
        RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
            .asComposeRenderEffect()
    }
    var surfaceOriginOnScreen by remember { mutableStateOf(Offset.Zero) }

    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    surfaceOriginOnScreen = coords.positionOnScreen()
                }
            }
            .graphicsLayer {
                clip = true
                this.shape = shape
                renderEffect = composeBlurEffect
            }
            .drawBehind {
                // Subscribe to draw-phase invalidations from the captured content layer (zero recomposition).
                @Suppress("UNUSED_VARIABLE")
                val gen = backdropState.drawGeneration
                if (backdropState.isReady) {
                    val dx = backdropState.originOnScreen.x - surfaceOriginOnScreen.x
                    val dy = backdropState.originOnScreen.y - surfaceOriginOnScreen.y
                    translate(left = dx, top = dy) {
                        drawLayer(backdropState.graphicsLayer)
                    }
                }
            },
    )
}

/**
 * Applies Android 12+ (`API 31+`) cross-window `blurBehindRadius` to a `Dialog`'s [android.view.Window]
 * as a fallback when no in-app [OneBackdropState] is registered (e.g. dialogs launched from screens
 * that do not wrap content in [OneScaffold]).
 */
@Composable
internal fun ApplyOneDialogWindowBlurFallback(
    blurRadius: Dp,
    enabled: Boolean = OneTheme.blurEnabled,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val hasInAppBackdrop = (LocalOneBackdrop.current ?: LocalOneBackdropController.current?.activeBackdrop) != null
    val blurHardwareActive = rememberOneBlurActive(enabled)
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val blurBehindPx = with(density) { blurRadius.roundToPx() }.coerceAtLeast(0)

    DisposableEffect(view, hasInAppBackdrop, blurHardwareActive, blurBehindPx) {
        val window = (view.parent as? DialogWindowProvider)?.window
        val shouldBlurWindow = !hasInAppBackdrop && blurHardwareActive && isCrossWindowBlurAvailable(context) && blurBehindPx > 0
        if (window != null) {
            if (shouldBlurWindow) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply {
                    blurBehindRadius = blurBehindPx
                }
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply {
                    blurBehindRadius = 0
                }
            }
        }
        onDispose {
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply {
                    blurBehindRadius = 0
                }
            }
        }
    }
}

/**
 * Helper to resolve the effective surface tint color: translucent when real-time blur is active,
 * opaque fallback color otherwise.
 */
internal fun resolveBlurSurfaceColor(
    baseColor: Color,
    blurActive: Boolean,
    isDark: Boolean,
    blurStyle: OneBlurStyle,
): Color {
    if (!blurActive) return baseColor
    val alpha = if (isDark) blurStyle.darkTintAlpha else blurStyle.lightTintAlpha
    return baseColor.copy(alpha = alpha)
}
