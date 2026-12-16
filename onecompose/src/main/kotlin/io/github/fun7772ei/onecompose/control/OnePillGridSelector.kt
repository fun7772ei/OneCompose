package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * State descriptor for an option in [OnePillGridSelector].
 */
@Immutable
data class OnePillGridOption(
    val id: String,
    val label: String,
    val enabled: Boolean = true,
)

/**
 * One UI 9 multi-column capsule pill preset selector grid (measured directly from Galaxy S25
 * companion equalizer presets: 2 columns, `36.dp` pill height, `18.dp` horizontal gap, `10.dp` vertical gap).
 */
@Composable
fun OnePillGridSelector(
    options: List<OnePillGridOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    itemHeight: Dp = OneTheme.dimens.pillGridHeight,
    horizontalGap: Dp = OneTheme.dimens.pillGridHorizontalGap,
    verticalGap: Dp = OneTheme.dimens.pillGridVerticalGap,
    enabled: Boolean = true,
    selectedContainerColor: Color = OneTheme.colors.primary,
    selectedContentColor: Color = OneTheme.colors.onPrimary,
    unselectedContainerColor: Color = OneTheme.colors.tonalContainer,
    unselectedContentColor: Color = OneTheme.colors.textPrimary,
) {
    if (options.isEmpty()) return
    val colors = OneTheme.colors
    val haptics = OneTheme.haptics
    val colCount = columns.coerceIn(1, 4)
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val indexedRows = options.withIndex().chunked(colCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(verticalGap),
    ) {
        indexedRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalGap),
            ) {
                rowItems.forEach { (index, option) ->
                    key(option.id) {
                        val isSelected = index == safeIndex
                        val itemEnabled = enabled && option.enabled
                        val interactionSource = remember { MutableInteractionSource() }

                        val bg by animateColorAsState(
                            targetValue = when {
                                !itemEnabled && isSelected -> selectedContainerColor.copy(alpha = 0.45f)
                                !itemEnabled -> unselectedContainerColor.copy(alpha = 0.45f)
                                isSelected -> selectedContainerColor
                                else -> unselectedContainerColor
                            },
                            animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
                            label = "onePillGridBg",
                        )
                        val fg by animateColorAsState(
                            targetValue = when {
                                !itemEnabled -> colors.textDisabled
                                isSelected -> selectedContentColor
                                else -> unselectedContentColor
                            },
                            animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                            label = "onePillGridFg",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(itemHeight)
                                .onePressableScale(interactionSource = interactionSource, enabled = itemEnabled, pressedScale = 0.96f)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable(
                                    enabled = itemEnabled,
                                    interactionSource = interactionSource,
                                    indication = androidx.compose.foundation.LocalIndication.current,
                                    role = Role.RadioButton,
                                    onClick = {
                                        if (index != safeIndex) {
                                            haptics.tick()
                                            onSelect(index)
                                        }
                                    },
                                )
                                .semantics { selected = isSelected }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = option.label,
                                style = OneTheme.typography.button.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                ),
                                color = fg,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                repeat(colCount - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
