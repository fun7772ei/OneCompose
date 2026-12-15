package io.github.fun7772ei.onecompose.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneBadge
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.surface.OneVerticalDivider
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * Navigation destination item for [OneFloatingBottomBar].
 */
@Immutable
data class OneNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val badgeText: String? = null,
    val showBadgeDot: Boolean = false,
)

/**
 * One UI 9 signature floating pill bottom navigation bar (`56.dp` unified height across Clock,
 * Dialer, Gallery, Modes & Routines, Samsung Health, Galaxy Store, and Samsung Members).
 *
 * Supports:
 * - Icon-only mode (`showLabels = false`, e.g. Clock) and labeled mode (`showLabels = true`, e.g. Gallery / Health / Store)
 * - Optional detached `56.dp` circular action button beside the pill ([trailingAction], e.g. Samsung Health scan/add button)
 * - Accent-tinted selection (Clock / Dialer) or crisp monochrome selection (`useAccentSelection = false`, Gallery / Health / Store)
 */
@Composable
fun OneFloatingBottomBar(
    items: List<OneNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = false,
    useAccentSelection: Boolean = true,
    containerColor: Color = OneTheme.colors.surfaceFloating,
    selectedPillColor: Color = OneTheme.colors.selectedPill,
    selectedContentColor: Color = if (useAccentSelection) OneTheme.colors.primary else OneTheme.colors.textPrimary,
    unselectedContentColor: Color = if (showLabels) OneTheme.colors.textSecondary else OneTheme.colors.iconPrimary,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val dimens = OneTheme.dimens
    // Measured unified 56.dp height across all One UI 9 stock apps regardless of labels
    val barHeight: Dp = dimens.floatingBottomBarHeight
    val itemWidth: Dp = when {
        showLabels && items.size <= 2 -> 96.dp
        showLabels && items.size == 3 -> 74.dp
        showLabels -> 70.dp
        else -> 58.dp
    }
    val itemSpacing: Dp = if (showLabels) 2.dp else 4.dp
    val horizontalPad: Dp = dimens.floatingBottomBarHorizontalPadding
    val verticalPad: Dp = 4.dp
    val pillHeight: Dp = barHeight - verticalPad * 2

    val indicatorOffsetX by animateDpAsState(
        targetValue = (itemWidth + itemSpacing) * safeIndex,
        animationSpec = OneMotion.snappySpring(),
        label = "oneBottomNavIndicatorX",
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OneFloatingSurface(
            modifier = Modifier.height(barHeight),
            shape = CircleShape,
            containerColor = containerColor,
            shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
        ) {
            Box(
                modifier = Modifier
                    .height(barHeight)
                    .padding(horizontal = horizontalPad, vertical = verticalPad),
            ) {
                // Sliding selection pill
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .size(width = itemWidth, height = pillHeight)
                        .clip(CircleShape)
                        .background(selectedPillColor),
                )

                // Tab slots
                Row(
                    modifier = Modifier.fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == safeIndex
                        val interactionSource = remember { MutableInteractionSource() }
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
                            animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
                            label = "oneBottomNavTint",
                        )

                        Box(
                            modifier = Modifier
                                .size(width = itemWidth, height = pillHeight)
                                .onePressableScale(interactionSource = interactionSource, pressedScale = 0.92f)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelect(index) },
                                )
                                .semantics {
                                    selected = isSelected
                                    contentDescription = item.label
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(if (showLabels) 20.dp else 23.dp),
                                    )
                                    if (item.badgeText != null) {
                                        OneBadge(
                                            text = item.badgeText,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 8.dp, y = (-5).dp),
                                        )
                                    } else if (item.showBadgeDot) {
                                        OneBadge(
                                            text = null,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 3.dp, y = (-2).dp),
                                        )
                                    }
                                }
                                if (showLabels) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = item.label,
                                        style = OneTheme.typography.bottomBarLabel,
                                        color = tint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached 56.dp circular floating action beside nav pill (e.g. Samsung Health)
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

/**
 * Action item for [OneFloatingActionBar] (contextual multi-select bottom bar).
 */
@Immutable
data class OneBottomAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
)

/**
 * One UI 9 contextual multi-select floating bottom bar (icon + label row inside floating pill,
 * as seen in Clock's Alarm selection mode).
 */
@Composable
fun OneFloatingActionBar(
    actions: List<OneBottomAction>,
    onActionClick: (OneBottomAction) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = OneTheme.colors.surfaceFloating,
) {
    if (actions.isEmpty()) return
    val colors = OneTheme.colors

    OneFloatingSurface(
        modifier = modifier.height(64.dp),
        shape = CircleShape,
        containerColor = containerColor,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            actions.forEach { action ->
                val interactionSource = remember { MutableInteractionSource() }
                val tint = when {
                    !action.enabled -> colors.textDisabled
                    action.destructive -> colors.error
                    else -> colors.primary
                }
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .fillMaxHeight()
                        .padding(vertical = 4.dp)
                        .onePressableScale(interactionSource = interactionSource, enabled = action.enabled, pressedScale = 0.92f)
                        .clip(CircleShape)
                        .clickable(
                            enabled = action.enabled,
                            interactionSource = interactionSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            role = Role.Button,
                            onClick = { onActionClick(action) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = action.label,
                        style = OneTheme.typography.bottomBarLabel,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * One UI 9 floating dual-action bottom pill (`Cancel | Save` with center vertical divider,
 * as seen in Clock's Add Alarm screen).
 */
@Composable
fun OneFloatingDualActionBar(
    negativeLabel: String,
    onNegativeClick: () -> Unit,
    positiveLabel: String,
    onPositiveClick: () -> Unit,
    modifier: Modifier = Modifier,
    positiveEnabled: Boolean = true,
    negativeEnabled: Boolean = true,
    containerColor: Color = OneTheme.colors.surfaceFloating,
) {
    val colors = OneTheme.colors
    val negSource = remember { MutableInteractionSource() }
    val posSource = remember { MutableInteractionSource() }

    OneFloatingSurface(
        modifier = modifier.height(54.dp),
        shape = CircleShape,
        containerColor = containerColor,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .onePressableScale(negSource, enabled = negativeEnabled, pressedScale = 0.95f)
                    .clip(CircleShape)
                    .clickable(
                        enabled = negativeEnabled,
                        interactionSource = negSource,
                        indication = androidx.compose.foundation.LocalIndication.current,
                        role = Role.Button,
                        onClick = onNegativeClick,
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = negativeLabel,
                    style = OneTheme.typography.button,
                    color = if (negativeEnabled) colors.textPrimary else colors.textDisabled,
                    maxLines = 1,
                )
            }

            OneVerticalDivider(height = 18.dp)

            Box(
                modifier = Modifier
                    .height(44.dp)
                    .onePressableScale(posSource, enabled = positiveEnabled, pressedScale = 0.95f)
                    .clip(CircleShape)
                    .clickable(
                        enabled = positiveEnabled,
                        interactionSource = posSource,
                        indication = androidx.compose.foundation.LocalIndication.current,
                        role = Role.Button,
                        onClick = onPositiveClick,
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = positiveLabel,
                    style = OneTheme.typography.button,
                    color = if (positiveEnabled) colors.textPrimary else colors.textDisabled,
                    maxLines = 1,
                )
            }
        }
    }
}
