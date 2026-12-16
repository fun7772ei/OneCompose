package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 radio button (`20.dp` visual diameter, crisp outer ring + spring inner dot).
 */
@Composable
fun OneRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedColor: Color = OneTheme.colors.primary,
    unselectedColor: Color = OneTheme.colors.controlOutline,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val dimens = OneTheme.dimens
    val targetRingColor = if (selected) selectedColor else unselectedColor
    val ringColor by animateColorAsState(
        targetValue = if (enabled) targetRingColor else targetRingColor.copy(alpha = 0.38f),
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
        label = "oneRadioRingColor",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = OneMotion.bouncySpring(),
        label = "oneRadioDotScale",
    )
    val strokeWidthDp by animateFloatAsState(
        targetValue = if (selected) 2.1f else 1.7f,
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
        label = "oneRadioStroke",
    )

    val clickableModifier = if (onClick != null) {
        Modifier
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.90f)
            .selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = interactionSource,
            indication = ripple(bounded = false, radius = 20.dp),
            onClick = onClick,
        )
    } else {
        Modifier
    }

    val containerSize = if (onClick != null) 40.dp else dimens.radioSize

    Box(
        modifier = modifier
            .size(containerSize)
            .then(clickableModifier),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(dimens.radioSize)) {
            val strokePx = strokeWidthDp.dp.toPx()
            val outerRadius = (size.minDimension - strokePx) / 2f
            drawCircle(
                color = ringColor,
                radius = outerRadius,
                style = Stroke(width = strokePx),
            )
            if (dotScale > 0.01f) {
                val maxDotRadius = size.minDimension * 0.27f
                drawCircle(
                    color = ringColor,
                    radius = maxDotRadius * dotScale,
                )
            }
        }
    }
}
