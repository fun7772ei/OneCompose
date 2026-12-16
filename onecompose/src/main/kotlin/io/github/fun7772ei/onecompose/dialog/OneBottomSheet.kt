package io.github.fun7772ei.onecompose.dialog

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.ApplyOneDialogWindowBlurFallback
import io.github.fun7772ei.onecompose.theme.OneBlurStyle
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One UI 9 bottom sheet (measured directly from Samsung Find & One UI 9 modal sheets).
 *
 * Features:
 * - `10.dp` floating side margins (when [floating] is true, matching Samsung Find) or edge-to-edge top rounded
 * - `26.dp` corner radius and centered `36.dp × 4.dp` pill drag handle
 * - Real-time backdrop blur when [OneTheme.blurEnabled] is true
 * - Interactive vertical swipe-to-dismiss and Android Predictive Back gesture tracking
 * - Optional title + trailing header actions row
 */
@Composable
fun OneBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    floating: Boolean = true,
    showDragHandle: Boolean = true,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    headerActions: (@Composable RowScope.() -> Unit)? = null,
    containerColor: Color = if (OneTheme.isDark) OneTheme.colors.surfacePopup else OneTheme.colors.surfaceCard,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OneTheme.colors
    val dimens = OneTheme.dimens
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)

    var sheetHeightPx by remember { mutableIntStateOf(600) }
    var isDismissing by remember { mutableStateOf(false) }

    // 0f = visible resting position, 1f = completely off-screen bottom
    val dismissProgress = remember { Animatable(1f) }
    val predictiveBackProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        dismissProgress.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = OneMotion.SheetEnterMs, easing = OneMotion.EaseOut),
        )
    }

    fun animateDismiss() {
        if (isDismissing) return
        isDismissing = true
        scope.launch {
            dismissProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = OneMotion.SheetExitMs, easing = OneMotion.EaseOut),
            )
            currentOnDismiss()
        }
    }

    val shape = if (floating) {
        RoundedCornerShape(dimens.dialogCornerRadius)
    } else {
        RoundedCornerShape(topStart = dimens.dialogCornerRadius, topEnd = dimens.dialogCornerRadius)
    }

    Dialog(
        onDismissRequest = { animateDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ApplyOneDialogWindowBlurFallback(blurRadius = OneBlurStyle.Dialog.radius)
        PredictiveBackHandler(enabled = dismissOnBackPress) { progressFlow ->
            if (isDismissing) return@PredictiveBackHandler
            try {
                progressFlow.collect { event ->
                    predictiveBackProgress.snapTo(event.progress.coerceIn(0f, 1f))
                }
                // Committed back gesture: finish sliding down from current progress
                isDismissing = true
                withContext(NonCancellable) {
                    val startFraction = (predictiveBackProgress.value * 0.35f).coerceIn(0f, 0.9f)
                    dismissProgress.snapTo(startFraction)
                    predictiveBackProgress.snapTo(0f)
                    dismissProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = OneMotion.SheetExitMs, easing = OneMotion.EaseOut),
                    )
                    currentOnDismiss()
                }
            } catch (_: CancellationException) {
                if (!isDismissing) {
                    withContext(NonCancellable) {
                        predictiveBackProgress.animateTo(
                            targetValue = 0f,
                            animationSpec = OneMotion.snappySpring(),
                        )
                    }
                }
            }
        }

        val currentBackProgress = predictiveBackProgress.value
        val effectiveProgress = (dismissProgress.value + currentBackProgress * 0.35f).coerceIn(0f, 1f)
        val scrimAlpha = (1f - effectiveProgress).coerceIn(0f, 1f)
        val dragDismissThresholdPx = with(density) { 96.dp.toPx() }
        var accumDragPx by remember { mutableFloatStateOf(0f) }
        var dragDeltaVelocityPx by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim.copy(alpha = colors.scrim.alpha * scrimAlpha))
                .clickable(
                    enabled = dismissOnClickOutside && !isDismissing,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() },
                )
                .let { base ->
                    if (floating) {
                        base.navigationBarsPadding().padding(
                            start = dimens.dialogHorizontalMargin,
                            end = dimens.dialogHorizontalMargin,
                            bottom = dimens.dialogBottomMargin,
                            top = 48.dp,
                        )
                    } else {
                        base.padding(top = 48.dp)
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            OneFloatingSurface(
                modifier = modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .onSizeChanged { if (it.height > 0) sheetHeightPx = it.height }
                    .graphicsLayer {
                        val height = sheetHeightPx.coerceAtLeast(1).toFloat()
                        translationY = height * effectiveProgress
                        val scale = 1f - 0.03f * currentBackProgress
                        scaleX = scale
                        scaleY = scale
                        alpha = (1f - dismissProgress.value * 0.35f).coerceIn(0f, 1f)
                    }
                    .pointerInput(isDismissing) {
                        if (isDismissing) return@pointerInput
                        detectVerticalDragGestures(
                            onDragStart = {
                                accumDragPx = dismissProgress.value * sheetHeightPx.coerceAtLeast(1)
                                dragDeltaVelocityPx = 0f
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                dragDeltaVelocityPx = dragAmount
                                accumDragPx = (accumDragPx + dragAmount).coerceAtLeast(0f)
                                val h = sheetHeightPx.coerceAtLeast(1).toFloat()
                                scope.launch {
                                    dismissProgress.snapTo((accumDragPx / h).coerceIn(0f, 1f))
                                }
                            },
                            onDragEnd = {
                                val shouldDismiss = accumDragPx >= dragDismissThresholdPx ||
                                    dragDeltaVelocityPx > with(density) { 12.dp.toPx() }
                                if (shouldDismiss) {
                                    animateDismiss()
                                } else {
                                    scope.launch {
                                        dismissProgress.animateTo(0f, animationSpec = OneMotion.snappySpring())
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dismissProgress.animateTo(0f, animationSpec = OneMotion.snappySpring())
                                }
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = shape,
                containerColor = containerColor,
                contentColor = colors.textPrimary,
                borderColor = Color.Transparent,
                shadowElevation = if (OneTheme.isDark) 0.dp else 14.dp,
                blurStyle = OneBlurStyle.Dialog,
                useWindowBackdropFallback = true,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (!floating) it.navigationBarsPadding() else it }
                        .padding(bottom = 18.dp),
                ) {
                    if (showDragHandle) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 4.dp)
                                    .clip(CircleShape)
                                    .background(colors.textSecondary.copy(alpha = 0.45f)),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    if (!title.isNullOrEmpty() || headerActions != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (!title.isNullOrEmpty()) {
                                Text(
                                    text = title,
                                    style = OneTheme.typography.topBarTitle,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            if (headerActions != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    content = headerActions,
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        content = content,
                    )
                }
            }
        }
    }
}
