package io.github.fun7772ei.onecompose.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.surface.OneDivider
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 scrollable pill sub-tabs (measured from Samsung Calculator Unit Converter).
 *
 * The active tab is wrapped in a soft tonal pill container with accented bold text,
 * separated from content below by a subtle hairline divider.
 */
@Composable
fun OneSubTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showBottomDivider: Boolean = true,
    selectedPillColor: Color = OneTheme.colors.tonalContainer,
    selectedTextColor: Color = OneTheme.colors.primary,
    unselectedTextColor: Color = OneTheme.colors.textSecondary,
) {
    if (tabs.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = index == safeIndex
                val interactionSource = remember { MutableInteractionSource() }
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) selectedPillColor else Color.Transparent,
                    animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
                    label = "oneSubTabBg",
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                    label = "oneSubTabText",
                )

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .onePressableScale(interactionSource = interactionSource, pressedScale = 0.95f)
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        )
                        .semantics { selected = isSelected }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = title,
                        style = OneTheme.typography.tab.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (showBottomDivider) {
            OneDivider(startIndent = 10.dp, endIndent = 10.dp)
        }
    }
}

/**
 * One UI main tabs with a smooth sliding rounded bottom indicator bar.
 */
@Composable
fun OneMainTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    indicatorColor: Color = OneTheme.colors.primary,
    selectedTextColor: Color = OneTheme.colors.primary,
    unselectedTextColor: Color = OneTheme.colors.textSecondary,
) {
    if (tabs.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 10.dp),
        ) {
            val slotWidth = maxWidth / tabs.size
            val barWidth = (slotWidth * 0.45f).coerceIn(24.dp, 64.dp)
            val targetX = slotWidth * safeIndex + (slotWidth - barWidth) / 2
            val indicatorX by animateDpAsState(
                targetValue = targetX,
                animationSpec = OneMotion.snappySpring(),
                label = "oneMainTabIndicatorX",
            )

            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = index == safeIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                        animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                        label = "oneMainTabText",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.foundation.LocalIndication.current,
                                role = Role.Tab,
                                onClick = { onSelect(index) },
                            )
                            .semantics { selected = isSelected },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            style = OneTheme.typography.tab.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Sliding rounded bottom indicator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = indicatorX)
                    .width(barWidth)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(indicatorColor),
            )
        }
        OneDivider(startIndent = 10.dp, endIndent = 10.dp)
    }
}

/**
 * Full-width segmented pill control for quick 2–4 option switching inside cards or headers.
 */
@Composable
fun OneSegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = OneTheme.colors.tonalContainer.copy(alpha = 0.72f),
    selectedPillColor: Color = OneTheme.colors.surfaceCard,
    selectedTextColor: Color = OneTheme.colors.textPrimary,
    unselectedTextColor: Color = OneTheme.colors.textSecondary,
) {
    if (options.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(CircleShape)
            .background(containerColor)
            .padding(3.dp),
    ) {
        val slotWidth = maxWidth / options.size
        val indicatorX by animateDpAsState(
            targetValue = slotWidth * safeIndex,
            animationSpec = OneMotion.snappySpring(),
            label = "oneSegmentX",
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .width(slotWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(selectedPillColor),
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { index, title ->
                val isSelected = index == safeIndex
                val interactionSource = remember { MutableInteractionSource() }
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                    label = "oneSegmentText",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        )
                        .semantics { selected = isSelected },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = title,
                        style = OneTheme.typography.tab.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
