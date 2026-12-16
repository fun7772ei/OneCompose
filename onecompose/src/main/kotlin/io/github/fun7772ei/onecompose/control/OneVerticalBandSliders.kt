package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.roundToInt

/**
 * State descriptor for a single vertical band in [OneVerticalBandSliders].
 */
@Immutable
data class OneBandSliderItem(
    val id: String,
    val label: String,
    val value: Float,
    val valueText: String? = null,
)

internal fun resolveBandFraction(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): Float {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    return ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

internal fun resolveVerticalBandValue(
    pointerY: Float,
    totalHeightPx: Float,
    verticalPadPx: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    val usable = (totalHeightPx - verticalPadPx * 2f).coerceAtLeast(1f)
    // Top of track = 1f (max), bottom of track = 0f (min)
    val rawFraction = (1f - (pointerY - verticalPadPx) / usable).coerceIn(0f, 1f)
    val snapped = resolveSliderSnappedFraction(rawFraction = rawFraction, steps = steps)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    return valueRange.start + snapped * span
}

/**
 * One UI 9 multi-band vertical step slider array with horizontal reference gridlines,
 * top numeric readouts, bottom axis labels, `3.dp` capsule tracks, and `13.dp` hollow ring thumbs
 * (measured directly from Galaxy S25 companion 9-band equalizer).
 *
 * Suitable for audio equalizers, channel mixers, multi-zone level controllers, and tone curves.
 */
@Composable
fun OneVerticalBandSliders(
    bands: List<OneBandSliderItem>,
    onBandValueChange: (index: Int, value: Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = -10f..10f,
    steps: Int = 19,
    gridLineCount: Int = 11,
    sliderHeight: Dp = 248.dp,
    enabled: Boolean = true,
    onBandValueChangeFinished: ((index: Int) -> Unit)? = null,
    valueFormatter: (Float) -> String = { v ->
        val rounded = v.roundToInt()
        if (rounded > 0) "+$rounded" else "$rounded"
    },
    activeTrackColor: Color = OneTheme.colors.primary,
    inactiveTrackColor: Color = OneTheme.colors.primary.copy(alpha = 0.22f),
    thumbInnerColor: Color = OneTheme.colors.surfaceCard,
    gridLineColor: Color = OneTheme.colors.divider.copy(alpha = 0.7f),
) {
    if (bands.isEmpty()) return
    val colors = OneTheme.colors
    val haptics = OneTheme.haptics
    val currentOnBandValueChange by rememberUpdatedState(onBandValueChange)
    val currentOnFinished by rememberUpdatedState(onBandValueChangeFinished)
    val currentEnabled by rememberUpdatedState(enabled)

    val trackWidthDp = 3.dp
    val thumbDiameterDp = 13.dp
    val thumbStrokeDp = 2.2.dp
    val labelFontSize = if (bands.size > 10) 10.sp else 12.sp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        // Top value readouts
        Row(modifier = Modifier.fillMaxWidth()) {
            bands.forEach { band ->
                key(band.id) {
                    val text = band.valueText ?: valueFormatter(band.value)
                    Text(
                        text = text,
                        style = OneTheme.typography.itemSummary.copy(
                            fontSize = labelFontSize,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = if (enabled) colors.textSecondary else colors.textDisabled,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Grid + Vertical sliders
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(sliderHeight),
        ) {
            // Horizontal reference gridlines
            if (gridLineCount >= 2) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val verticalPad = thumbDiameterDp.toPx() / 2f
                    val usableHeight = (size.height - verticalPad * 2f).coerceAtLeast(1f)
                    val zeroFraction = if (0f in valueRange) {
                        resolveBandFraction(0f, valueRange)
                    } else {
                        null
                    }
                    val strokePx = 0.75.dp.toPx()
                    for (i in 0 until gridLineCount) {
                        val f = i / (gridLineCount - 1).toFloat()
                        val y = verticalPad + usableHeight * (1f - f)
                        val isZeroLine = zeroFraction != null && kotlin.math.abs(f - zeroFraction) < 0.02f
                        drawLine(
                            color = if (isZeroLine) gridLineColor.copy(alpha = (gridLineColor.alpha * 1.4f).coerceAtMost(1f)) else gridLineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = if (isZeroLine) strokePx * 1.3f else strokePx,
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                val zeroFraction = if (0f in valueRange) resolveBandFraction(0f, valueRange) else null
                bands.forEachIndexed { index, band ->
                    key(band.id) {
                        val targetFraction = resolveBandFraction(band.value, valueRange)
                        val currentTargetFraction by rememberUpdatedState(targetFraction)
                        var isDragging by remember { mutableStateOf(false) }
                        var heightPx by remember { mutableFloatStateOf(0f) }
                        var lastSnappedStep by remember { mutableStateOf<Int?>(null) }
                        var lastDetentState by remember { mutableIntStateOf(0) }

                        fun resolveDetentState(f: Float): Int = when {
                            f <= 0.001f -> -1
                            f >= 0.999f -> 1
                            zeroFraction != null && kotlin.math.abs(f - zeroFraction) <= 0.015f -> 2
                            else -> 0
                        }

                        val animatedFraction by animateFloatAsState(
                            targetValue = targetFraction,
                            animationSpec = OneMotion.snappySpring(),
                            label = "oneVerticalBandFraction_$index",
                        )
                        val displayFraction = if (isDragging) targetFraction else animatedFraction

                        fun handlePointerY(pointerY: Float, verticalPadPx: Float) {
                            val nextValue = resolveVerticalBandValue(
                                pointerY = pointerY,
                                totalHeightPx = heightPx,
                                verticalPadPx = verticalPadPx,
                                valueRange = valueRange,
                                steps = steps,
                            )
                            val nextFraction = resolveBandFraction(nextValue, valueRange)
                            if (steps > 0) {
                                val stepIdx = (nextFraction * (steps + 1)).roundToInt()
                                if (lastSnappedStep != null && lastSnappedStep != stepIdx) {
                                    haptics.segmentTick()
                                }
                                lastSnappedStep = stepIdx
                            } else {
                                val detent = resolveDetentState(nextFraction)
                                if (detent != 0 && lastDetentState != detent) {
                                    haptics.segmentTick()
                                }
                                lastDetentState = detent
                            }
                            currentOnBandValueChange(index, nextValue)
                        }

                        val resolvedActive = if (enabled) activeTrackColor else activeTrackColor.copy(alpha = 0.4f)
                        val resolvedInactive = if (enabled) inactiveTrackColor else inactiveTrackColor.copy(alpha = 0.4f)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .onSizeChanged { heightPx = it.height.toFloat() }
                                .semantics(mergeDescendants = true) {
                                    contentDescription = band.label
                                    progressBarRangeInfo = ProgressBarRangeInfo(band.value, valueRange, steps)
                                    if (enabled) {
                                        setProgress { target ->
                                            currentOnBandValueChange(index, target.coerceIn(valueRange))
                                            currentOnFinished?.invoke(index)
                                            true
                                        }
                                    }
                                }
                                .pointerInput(index, valueRange, steps) {
                                    detectTapGestures { offset ->
                                        if (!currentEnabled || heightPx <= 0f) return@detectTapGestures
                                        val latestFraction = currentTargetFraction
                                        lastSnappedStep = if (steps > 0) (latestFraction * (steps + 1)).roundToInt() else null
                                        lastDetentState = resolveDetentState(latestFraction)
                                        handlePointerY(offset.y, thumbDiameterDp.toPx() / 2f)
                                        currentOnFinished?.invoke(index)
                                    }
                                }
                                .pointerInput(index, valueRange, steps) {
                                    detectVerticalDragGestures(
                                        onDragStart = { offset ->
                                            if (!currentEnabled || heightPx <= 0f) return@detectVerticalDragGestures
                                            isDragging = true
                                            val latestFraction = currentTargetFraction
                                            lastSnappedStep = if (steps > 0) (latestFraction * (steps + 1)).roundToInt() else null
                                            lastDetentState = resolveDetentState(latestFraction)
                                            handlePointerY(offset.y, thumbDiameterDp.toPx() / 2f)
                                        },
                                        onVerticalDrag = { change, _ ->
                                            if (!currentEnabled || heightPx <= 0f) return@detectVerticalDragGestures
                                            change.consume()
                                            handlePointerY(change.position.y, thumbDiameterDp.toPx() / 2f)
                                        },
                                        onDragEnd = {
                                            isDragging = false
                                            currentOnFinished?.invoke(index)
                                        },
                                        onDragCancel = {
                                            isDragging = false
                                            currentOnFinished?.invoke(index)
                                        },
                                    )
                                },
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val trackW = trackWidthDp.toPx()
                                val thumbOuterRadius = thumbDiameterDp.toPx() / 2f
                                val thumbStroke = thumbStrokeDp.toPx()
                                val ringRadius = (thumbOuterRadius * if (isDragging) 1.12f else 1f) - thumbStroke / 2f
                                val verticalPad = thumbOuterRadius
                                val usableHeight = (size.height - verticalPad * 2f).coerceAtLeast(1f)
                                val cx = size.width / 2f
                                val trackLeft = cx - trackW / 2f
                                val thumbY = verticalPad + usableHeight * (1f - displayFraction)
                                val trackCorner = CornerRadius(trackW / 2f, trackW / 2f)

                                // Full vertical inactive track
                                drawRoundRect(
                                    color = resolvedInactive,
                                    topLeft = Offset(trackLeft, verticalPad),
                                    size = Size(trackW, usableHeight),
                                    cornerRadius = trackCorner,
                                )

                                // Active bottom-up fill
                                val activeTop = thumbY
                                val activeHeight = (verticalPad + usableHeight - activeTop).coerceAtLeast(0f)
                                if (activeHeight > 0.5f) {
                                    drawRoundRect(
                                        color = resolvedActive,
                                        topLeft = Offset(trackLeft, activeTop),
                                        size = Size(trackW, activeHeight),
                                        cornerRadius = trackCorner,
                                    )
                                }

                                // Hollow ring thumb
                                drawCircle(
                                    color = thumbInnerColor,
                                    radius = ringRadius,
                                    center = Offset(cx, thumbY),
                                )
                                drawCircle(
                                    color = resolvedActive,
                                    radius = ringRadius,
                                    center = Offset(cx, thumbY),
                                    style = Stroke(width = thumbStroke),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom axis labels
        Row(modifier = Modifier.fillMaxWidth()) {
            bands.forEach { band ->
                key(band.id) {
                    Text(
                        text = band.label,
                        style = OneTheme.typography.itemSummary.copy(fontSize = labelFontSize),
                        color = if (enabled) colors.textSecondary else colors.textDisabled,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
