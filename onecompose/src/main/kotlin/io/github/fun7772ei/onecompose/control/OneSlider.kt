package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.roundToInt

/**
 * One UI 9 thick capsule slider (`14.dp` rounded bar track + `20.dp` hollow ring thumb).
 *
 * Measured directly from Galaxy S25 One UI 9.0 Display Brightness slider (`38 px = 14.5 dp`).
 * Supports optional discrete [steps] and an optional high-range [warningThreshold] (such as
 * brightness/volume warning zones).
 */
@Composable
fun OneSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    warningThreshold: Float? = null,
    activeTrackColor: Color = OneTheme.colors.primary,
    inactiveTrackColor: Color = OneTheme.colors.sliderTrackInactive,
    thumbInnerColor: Color = OneTheme.colors.sliderThumbInner,
    warningTrackColor: Color = OneTheme.colors.warning,
) {
    val dimens = OneTheme.dimens
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentEnabled by rememberUpdatedState(enabled)

    var widthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val warningFraction = warningThreshold?.let { ((it - valueRange.start) / span).coerceIn(0f, 1f) }
    val isInWarning = warningFraction != null && fraction > warningFraction

    fun snapValue(rawFraction: Float): Float {
        val clamped = rawFraction.coerceIn(0f, 1f)
        val stepped = if (steps > 0) {
            val segments = steps + 1
            (clamped * segments).roundToInt() / segments.toFloat()
        } else {
            clamped
        }
        return valueRange.start + stepped * span
    }

    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging && enabled) 1.12f else 1f,
        animationSpec = tween(durationMillis = 120, easing = OneMotion.EaseOut),
        label = "oneSliderThumbScale",
    )

    val resolvedActive = when {
        !enabled -> activeTrackColor.copy(alpha = 0.4f)
        isInWarning -> OneTheme.colors.error
        else -> activeTrackColor
    }
    val resolvedInactive = if (enabled) inactiveTrackColor else inactiveTrackColor.copy(alpha = 0.45f)
    val tickInactiveColor = OneTheme.colors.textSecondary.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { widthPx = it.width.toFloat() }
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, steps)
                if (enabled) {
                    setProgress { target ->
                        currentOnValueChange(target.coerceIn(valueRange))
                        currentOnFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(valueRange, steps) {
                detectTapGestures { offset ->
                    if (!currentEnabled || widthPx <= 0f) return@detectTapGestures
                    val pad = dimens.sliderThumbDiameter.toPx() / 2f
                    val usable = (widthPx - pad * 2f).coerceAtLeast(1f)
                    val f = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                    currentOnValueChange(snapValue(f))
                    currentOnFinished?.invoke()
                }
            }
            .pointerInput(valueRange, steps) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (!currentEnabled || widthPx <= 0f) return@detectHorizontalDragGestures
                        isDragging = true
                        val pad = dimens.sliderThumbDiameter.toPx() / 2f
                        val usable = (widthPx - pad * 2f).coerceAtLeast(1f)
                        val f = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                        currentOnValueChange(snapValue(f))
                    },
                    onHorizontalDrag = { change, _ ->
                        if (!currentEnabled || widthPx <= 0f) return@detectHorizontalDragGestures
                        change.consume()
                        val pad = dimens.sliderThumbDiameter.toPx() / 2f
                        val usable = (widthPx - pad * 2f).coerceAtLeast(1f)
                        val f = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                        currentOnValueChange(snapValue(f))
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnFinished?.invoke()
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnFinished?.invoke()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
        ) {
            val trackHeight = dimens.sliderTrackHeight.toPx()
            val trackTop = (size.height - trackHeight) / 2f
            val trackCorner = trackHeight / 2f
            val thumbBaseRadius = dimens.sliderThumbDiameter.toPx() / 2f
            val horizontalPad = thumbBaseRadius
            val usableWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
            val thumbCenterX = horizontalPad + usableWidth * fraction
            val centerY = size.height / 2f

            val trackRect = Rect(
                left = 0f,
                top = trackTop,
                right = size.width,
                bottom = trackTop + trackHeight,
            )
            val trackClip = Path().apply {
                addRoundRect(RoundRect(trackRect, CornerRadius(trackCorner, trackCorner)))
            }

            clipPath(trackClip) {
                // Full inactive track
                drawRect(
                    color = resolvedInactive,
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackHeight),
                )

                // Optional warning zone on right end
                if (warningFraction != null && enabled) {
                    val warnStartX = horizontalPad + usableWidth * warningFraction
                    drawRect(
                        color = warningTrackColor,
                        topLeft = Offset(warnStartX, trackTop),
                        size = Size((size.width - warnStartX).coerceAtLeast(0f), trackHeight),
                    )
                }

                // Active fill up to thumb center
                if (fraction > 0f) {
                    drawRect(
                        color = resolvedActive,
                        topLeft = Offset(0f, trackTop),
                        size = Size(thumbCenterX.coerceIn(0f, size.width), trackHeight),
                    )
                }

                // Discrete tick dots if steps > 0
                if (steps > 0) {
                    val segments = steps + 1
                    val dotRadius = 2.dp.toPx()
                    for (i in 1 until segments) {
                        val tf = i / segments.toFloat()
                        val tx = horizontalPad + usableWidth * tf
                        val dotColor = if (tf <= fraction) {
                            Color.White.copy(alpha = 0.65f)
                        } else {
                            tickInactiveColor
                        }
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(tx, centerY))
                    }
                }
            }

            // Hollow ring thumb matching One UI 9 brightness/volume sliders
            val ringStroke = 2.1.dp.toPx()
            val radius = (thumbBaseRadius * thumbScale) - ringStroke / 2f

            // Subtle thumb drop shadow
            drawCircle(
                color = Color.Black.copy(alpha = 0.10f),
                radius = radius + ringStroke / 2f,
                center = Offset(thumbCenterX, centerY + 0.75.dp.toPx()),
            )
            // Inner fill (white on Light, card background on Dark)
            drawCircle(
                color = thumbInnerColor,
                radius = radius,
                center = Offset(thumbCenterX, centerY),
            )
            // Accent outer ring
            drawCircle(
                color = resolvedActive,
                radius = radius,
                center = Offset(thumbCenterX, centerY),
                style = Stroke(width = ringStroke),
            )
        }
    }
}
