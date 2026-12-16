package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 signature **circular** checkbox (`20.dp` visual diameter).
 *
 * Unlike Material's square checkbox, One UI uses a circular outline when unchecked
 * and a solid accent circle with a crisp high-contrast checkmark when checked.
 */
@Composable
fun OneCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedColor: Color = OneTheme.colors.primary,
    uncheckedColor: Color = OneTheme.colors.controlOutline,
    checkmarkColor: Color = if (OneTheme.isDark) Color(0xFF010101) else Color(0xFFFCFCFC),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val dimens = OneTheme.dimens
    val fillScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = OneMotion.snappySpring(),
        label = "oneCheckboxFill",
    )
    val checkProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = OneMotion.EaseOut),
        label = "oneCheckboxMark",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> uncheckedColor.copy(alpha = 0.35f)
            checked -> checkedColor
            else -> uncheckedColor
        },
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
        label = "oneCheckboxBorder",
    )

    val resolvedFillColor = if (enabled) checkedColor else checkedColor.copy(alpha = 0.38f)
    val resolvedCheckColor = if (enabled) checkmarkColor else checkmarkColor.copy(alpha = 0.7f)

    val toggleModifier = if (onCheckedChange != null) {
        Modifier
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.90f)
            .triStateToggleable(
            state = ToggleableState(checked),
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = interactionSource,
            indication = ripple(bounded = false, radius = 20.dp),
            onClick = { onCheckedChange(!checked) },
        )
    } else {
        Modifier
    }

    val containerSize = if (onCheckedChange != null) 40.dp else dimens.checkboxSize

    Box(
        modifier = modifier
            .size(containerSize)
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(dimens.checkboxSize)) {
            val strokePx = 1.7.dp.toPx()
            val radius = (size.minDimension - strokePx) / 2f

            // Unchecked circular border
            drawCircle(
                color = borderColor,
                radius = radius,
                style = Stroke(width = strokePx),
            )

            // Filled accent circle
            if (fillScale > 0.01f) {
                drawCircle(
                    color = resolvedFillColor,
                    radius = (size.minDimension / 2f) * fillScale.coerceAtMost(1f),
                )
            }

            // Animated checkmark path
            if (checkProgress > 0.01f) {
                val w = size.width
                val h = size.height
                val fullPath = Path().apply {
                    moveTo(w * 0.27f, h * 0.51f)
                    lineTo(w * 0.43f, h * 0.67f)
                    lineTo(w * 0.74f, h * 0.34f)
                }
                val measure = PathMeasure()
                measure.setPath(fullPath, false)
                val segment = Path()
                measure.getSegment(0f, measure.length * checkProgress.coerceIn(0f, 1f), segment, true)
                drawPath(
                    path = segment,
                    color = resolvedCheckColor,
                    style = Stroke(
                        width = 2.1.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
