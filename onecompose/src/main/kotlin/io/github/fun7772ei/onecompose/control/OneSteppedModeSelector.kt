package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * State descriptor for an option in [OneSteppedModeSelector].
 */
@Immutable
data class OneSteppedModeOption(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val enabled: Boolean = true,
    val contentDescription: String = label,
)

/**
 * One UI 9 connected stepped mode selector bar with circular icon nodes joined by a horizontal
 * track and multi-line centered labels beneath each node (measured directly from Galaxy S25
 * companion mode switcher: `44.dp` circles, `6.dp` connecting track).
 *
 * Ideal for discrete operating modes (e.g., audio modes, fan speeds, lighting scenes, drive modes).
 */
@Composable
fun OneSteppedModeSelector(
    options: List<OneSteppedModeOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    circleSize: Dp = OneTheme.dimens.steppedModeCircleSize,
    trackThickness: Dp = OneTheme.dimens.steppedModeTrackThickness,
    activeColor: Color = OneTheme.colors.primary,
    onActiveColor: Color = OneTheme.colors.onPrimary,
    inactiveCircleColor: Color = OneTheme.colors.tonalContainer,
    inactiveIconColor: Color = OneTheme.colors.iconSecondary,
    trackColor: Color = OneTheme.colors.tonalContainer.copy(alpha = 0.85f),
) {
    if (options.isEmpty()) return
    val colors = OneTheme.colors
    val haptics = OneTheme.haptics
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
    ) {
        val count = options.size

        // Horizontal track connecting adjacent circle edges (avoids bleeding behind translucent disabled circles)
        if (count > 1) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(circleSize),
            ) {
                val slotWidth = size.width / count
                val insetRadius = (circleSize.toPx() / 2f) * 0.92f
                val cy = size.height / 2f
                val resolvedTrackColor = if (enabled) trackColor else trackColor.copy(alpha = 0.45f)
                for (i in 0 until count - 1) {
                    val c1 = slotWidth * (i + 0.5f)
                    val c2 = slotWidth * (i + 1.5f)
                    val startX = c1 + insetRadius
                    val endX = c2 - insetRadius
                    if (endX > startX) {
                        drawLine(
                            color = resolvedTrackColor,
                            start = Offset(startX, cy),
                            end = Offset(endX, cy),
                            strokeWidth = trackThickness.toPx(),
                            cap = StrokeCap.Butt,
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                key(option.id) {
                    val isSelected = index == safeIndex
                    val itemEnabled = enabled && option.enabled
                    val interactionSource = remember { MutableInteractionSource() }

                    val circleBg by animateColorAsState(
                        targetValue = when {
                            !itemEnabled && isSelected -> activeColor.copy(alpha = 0.45f)
                            !itemEnabled -> inactiveCircleColor.copy(alpha = 0.45f)
                            isSelected -> activeColor
                            else -> inactiveCircleColor
                        },
                        animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
                        label = "oneSteppedModeCircleBg",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = when {
                            !itemEnabled -> inactiveIconColor.copy(alpha = 0.45f)
                            isSelected -> onActiveColor
                            else -> inactiveIconColor
                        },
                        animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
                        label = "oneSteppedModeIconTint",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = when {
                            !itemEnabled -> colors.textDisabled
                            isSelected -> activeColor
                            else -> colors.textPrimary
                        },
                        animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                        label = "oneSteppedModeLabelColor",
                    )
                    val nodeScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = OneMotion.snappySpring(),
                        label = "oneSteppedModeScale",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .onePressableScale(interactionSource = interactionSource, enabled = itemEnabled, pressedScale = 0.92f)
                            .clip(OneTheme.shapes.small)
                            .clickable(
                                enabled = itemEnabled,
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.RadioButton,
                                onClick = {
                                    if (index != safeIndex) {
                                        haptics.segmentTick()
                                        onSelect(index)
                                    }
                                },
                            )
                            .semantics {
                                selected = isSelected
                                contentDescription = option.contentDescription
                            }
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(circleSize)
                                .graphicsLayer {
                                    scaleX = nodeScale
                                    scaleY = nodeScale
                                }
                                .clip(CircleShape)
                                .background(circleBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isSelected) option.selectedIcon else option.icon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size((circleSize * 0.50f).coerceAtLeast(18.dp)),
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = option.label,
                            style = OneTheme.typography.itemSummary.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
