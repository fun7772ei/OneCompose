package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * One UI 9 slim pill switch (`34.dp × 20.dp` track, `16.dp` inset white thumb).
 *
 * Measured directly from Galaxy S25 One UI 9.0 Settings (`85×53 px` @ 420 dpi).
 * Preserves an accessible touch target when [onCheckedChange] is provided.
 */
@Composable
fun OneSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedTrackColor: Color = OneTheme.colors.primary,
    uncheckedTrackColor: Color = OneTheme.colors.switchTrackOff,
    thumbColor: Color = OneTheme.colors.switchThumb,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val dimens = OneTheme.dimens
    val haptics = OneTheme.haptics
    val pressed by interactionSource.collectIsPressedAsState()

    val targetTrackColor = if (checked) checkedTrackColor else uncheckedTrackColor
    val trackColor by animateColorAsState(
        targetValue = if (enabled) targetTrackColor else targetTrackColor.copy(alpha = 0.40f),
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
        label = "oneSwitchTrackColor",
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = OneMotion.snappySpring(),
        label = "oneSwitchThumbProgress",
    )
    val stretchFactor by animateFloatAsState(
        targetValue = if (pressed && enabled && onCheckedChange != null) 1.14f else 1f,
        animationSpec = tween(durationMillis = 100, easing = OneMotion.EaseOut),
        label = "oneSwitchStretch",
    )

    val resolvedThumbColor = if (enabled) thumbColor else thumbColor.copy(alpha = 0.72f)
    val toggleModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = interactionSource,
            indication = null,
            onValueChange = { next ->
                haptics.toggle(next)
                onCheckedChange(next)
            },
        )
    } else {
        Modifier
    }

    val touchWidth: Dp = if (onCheckedChange != null) 48.dp else dimens.switchTrackWidth
    val touchHeight: Dp = if (onCheckedChange != null) 40.dp else dimens.switchTrackHeight

    Box(
        modifier = modifier
            .size(width = touchWidth, height = touchHeight)
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier.size(
                width = dimens.switchTrackWidth,
                height = dimens.switchTrackHeight,
            ),
        ) {
            val trackRadius = size.height / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = CornerRadius(trackRadius, trackRadius),
            )

            val thumbHeightPx = dimens.switchThumbDiameter.toPx()
            val insetPx = (size.height - thumbHeightPx) / 2f
            val thumbWidthPx = (thumbHeightPx * stretchFactor).coerceAtMost(size.width - insetPx * 2f)
            val travelPx = (size.width - insetPx * 2f - thumbWidthPx).coerceAtLeast(0f)
            val thumbLeft = insetPx + travelPx * thumbProgress
            val thumbCorner = thumbHeightPx / 2f

            // Subtle thumb shadow for depth on light track
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.07f),
                topLeft = Offset(thumbLeft, insetPx + 0.5.dp.toPx()),
                size = Size(thumbWidthPx, thumbHeightPx),
                cornerRadius = CornerRadius(thumbCorner, thumbCorner),
            )
            drawRoundRect(
                color = resolvedThumbColor,
                topLeft = Offset(thumbLeft, insetPx),
                size = Size(thumbWidthPx, thumbHeightPx),
                cornerRadius = CornerRadius(thumbCorner, thumbCorner),
            )
        }
    }
}
