package io.github.fun7772ei.onecompose.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.github.fun7772ei.onecompose.control.OneBadge
import io.github.fun7772ei.onecompose.scaffold.OneScrollChromeState
import io.github.fun7772ei.onecompose.scaffold.OneScrollChromeVisibility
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
 * Computed geometry for [OneFloatingBottomBar], calibrated to Galaxy S25 One UI 9.0 stock apps:
 * - Icon + Label (default / majority: Gallery, Dialer, Modes & Routines, Health, Galaxy Store):
 *   `56.dp` bar height, `80×48.dp` selected pill (`4.dp` concentric inset), `72.dp` tab pitch
 *   (`64.dp` visual slot + `8.dp` gap), `barWidth = 16.dp + 72.dp * count` (3 tabs = `232.dp`, 4 tabs = `304.dp`).
 * - Icon-only (Clock utility pattern):
 *   `56.dp` bar height, `64×48.dp` selected pill (`4.dp` concentric inset), `56.dp` tab pitch
 *   (`48.dp` visual slot + `8.dp` gap), `barWidth = 16.dp + 56.dp * count` (4 tabs = `240.dp`).
 */
@Immutable
internal data class OneFloatingBottomBarLayout(
    val barWidth: Dp,
    val barHeight: Dp,
    val pillInset: Dp,
    val pillWidth: Dp,
    val pillHeight: Dp,
    val pitch: Dp,
    val slotWidth: Dp,
    val itemGap: Dp,
    val slotRowHorizontalPadding: Dp,
    val tapRowHorizontalPadding: Dp,
) {
    fun pillOffsetX(index: Int): Dp = pillInset + pitch * index
}

internal fun calculateFloatingBottomBarLayout(
    itemCount: Int,
    showLabels: Boolean,
    barHeight: Dp = 56.dp,
    pillInset: Dp = 4.dp,
    labeledPitch: Dp = 72.dp,
    iconOnlyPitch: Dp = 56.dp,
    itemGap: Dp = 8.dp,
    maxAvailableWidth: Dp = Dp.Unspecified,
): OneFloatingBottomBarLayout {
    val safeCount = itemCount.coerceAtLeast(1)
    val desiredPitch = if (showLabels) labeledPitch else iconOnlyPitch
    val pillOverlap = itemGap
    val extraWidth = pillInset * 2 + pillOverlap
    val desiredBarWidth = extraWidth + desiredPitch * safeCount

    val effectivePitch = if (maxAvailableWidth.isSpecified && desiredBarWidth > maxAvailableWidth) {
        ((maxAvailableWidth - extraWidth) / safeCount).coerceAtLeast(44.dp)
    } else {
        desiredPitch
    }
    val effectiveBarWidth = extraWidth + effectivePitch * safeCount
    val pillWidth = effectivePitch + pillOverlap
    val pillHeight = (barHeight - pillInset * 2).coerceAtLeast(32.dp)
    val slotWidth = (effectivePitch - itemGap).coerceAtLeast(36.dp)
    val slotRowHorizontalPadding = pillInset + itemGap
    val tapRowHorizontalPadding = pillInset + itemGap / 2

    return OneFloatingBottomBarLayout(
        barWidth = effectiveBarWidth,
        barHeight = barHeight,
        pillInset = pillInset,
        pillWidth = pillWidth,
        pillHeight = pillHeight,
        pitch = effectivePitch,
        slotWidth = slotWidth,
        itemGap = itemGap,
        slotRowHorizontalPadding = slotRowHorizontalPadding,
        tapRowHorizontalPadding = tapRowHorizontalPadding,
    )
}

/**
 * One UI 9 signature floating pill bottom navigation bar (`56.dp` unified height across Gallery,
 * Dialer, Modes & Routines, Samsung Health, Galaxy Store, Samsung Members, and Clock).
 *
 * Defaults to **Icon + Label** (`showLabels = true`), matching the majority of One UI 9 stock apps
 * (Gallery, Dialer, Modes & Routines, Health, Galaxy Store). Pass `showLabels = false` for minimal
 * icon-only utility apps such as Clock.
 *
 * Supports:
 * - Icon + Label primary mode (`showLabels = true`, `80×48.dp` concentric selected pill, `72.dp` pitch, `24.dp` icon, `10.sp` label with selected Bold / unselected Normal)
 * - Icon-only mode (`showLabels = false`, `64×48.dp` concentric selected pill, `56.dp` pitch, `24.dp` icon)
 * - Optional detached `56.dp` circular action button beside the pill ([trailingAction], e.g. Samsung Health scan/add button)
 * - Adaptive width clamping on narrow viewports or 5+ destinations while preserving the `4.dp` concentric pill inset
 * - Dynamic Color Light deep-accent selection (`headerTitle`) with softly tinted unselected items, or standard accent / monochrome selection
 */
@Composable
fun OneFloatingBottomBar(
    items: List<OneNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    useAccentSelection: Boolean = true,
    containerColor: Color = OneTheme.colors.surfaceFloating,
    selectedPillColor: Color = OneTheme.colors.selectedPill,
    selectedContentColor: Color = run {
        val colors = OneTheme.colors
        val isDynamicLight = !OneTheme.isDark && colors.headerTitle != colors.textPrimary
        when {
            isDynamicLight -> colors.headerTitle
            useAccentSelection -> colors.primary
            else -> colors.headerTitle
        }
    },
    unselectedContentColor: Color = run {
        val colors = OneTheme.colors
        val isDynamicLight = !OneTheme.isDark && colors.headerTitle != colors.textPrimary
        when {
            !showLabels -> colors.iconPrimary
            isDynamicLight -> lerp(colors.textSecondary, colors.headerTitle, 0.45f)
            else -> colors.textSecondary
        }
    },
    trailingAction: (@Composable () -> Unit)? = null,
    scrollChromeState: OneScrollChromeState? = null,
) {
    if (items.isEmpty()) return
    if (scrollChromeState != null) {
        OneScrollChromeVisibility(state = scrollChromeState, modifier = modifier) {
            OneFloatingBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                showLabels = showLabels,
                useAccentSelection = useAccentSelection,
                containerColor = containerColor,
                selectedPillColor = selectedPillColor,
                selectedContentColor = selectedContentColor,
                unselectedContentColor = unselectedContentColor,
                trailingAction = trailingAction,
                scrollChromeState = null,
            )
        }
        return
    }
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val dimens = OneTheme.dimens
    val barHeight: Dp = dimens.floatingBottomBarHeight
    val trailingGap = 8.dp

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val reservedForTrailing = if (trailingAction != null) barHeight + trailingGap else 0.dp
        val maxBarWidth = if (constraints.hasBoundedWidth) {
            (maxWidth - dimens.cardHorizontalMargin * 2 - reservedForTrailing).coerceAtLeast(0.dp)
        } else {
            Dp.Unspecified
        }
        val layout = calculateFloatingBottomBarLayout(
            itemCount = items.size,
            showLabels = showLabels,
            barHeight = barHeight,
            pillInset = dimens.floatingBottomBarPillInset,
            labeledPitch = dimens.floatingBottomBarLabeledPitch,
            iconOnlyPitch = dimens.floatingBottomBarIconOnlyPitch,
            itemGap = dimens.floatingBottomBarItemGap,
            maxAvailableWidth = maxBarWidth,
        )

        val indicatorOffsetX by animateDpAsState(
            targetValue = layout.pillOffsetX(safeIndex),
            animationSpec = OneMotion.snappySpring(),
            label = "oneBottomNavIndicatorX",
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(trailingGap),
        ) {
            OneFloatingSurface(
                modifier = Modifier.size(width = layout.barWidth, height = layout.barHeight),
                shape = CircleShape,
                containerColor = containerColor,
                shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
            ) {
                Box(
                    modifier = Modifier.size(width = layout.barWidth, height = layout.barHeight),
                ) {
                    // Sliding concentric selection pill (4.dp inset on top/bottom/start/end)
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = indicatorOffsetX)
                            .size(width = layout.pillWidth, height = layout.pillHeight)
                            .clip(CircleShape)
                            .background(selectedPillColor),
                    )

                    // Tab slots centered identically with the sliding selection pill
                    Row(
                        modifier = Modifier
                            .size(width = layout.barWidth, height = layout.barHeight)
                            .padding(horizontal = layout.tapRowHorizontalPadding),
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
                                    .size(width = layout.pitch, height = layout.pillHeight)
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
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Box {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(dimens.floatingBottomBarIconSize),
                                        )
                                        if (item.badgeText != null) {
                                            OneBadge(
                                                text = item.badgeText,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(
                                                        x = 8.dp,
                                                        y = if (showLabels) (-3).dp else (-5).dp,
                                                    ),
                                            )
                                        } else if (item.showBadgeDot) {
                                            OneBadge(
                                                text = null,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(
                                                        x = 3.dp,
                                                        y = if (showLabels) (-1).dp else (-2).dp,
                                                    ),
                                            )
                                        }
                                    }
                                    if (showLabels) {
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Text(
                                            text = item.label,
                                            style = OneTheme.typography.bottomBarLabel.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            ),
                                            color = tint,
                                            maxLines = 1,
                                            softWrap = false,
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
    scrollChromeState: OneScrollChromeState? = null,
) {
    if (actions.isEmpty()) return
    if (scrollChromeState != null) {
        OneScrollChromeVisibility(state = scrollChromeState, modifier = modifier) {
            OneFloatingActionBar(
                actions = actions,
                onActionClick = onActionClick,
                containerColor = containerColor,
                scrollChromeState = null,
            )
        }
        return
    }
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
                        style = OneTheme.typography.bottomBarLabel.copy(fontWeight = FontWeight.Medium),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun calculateDualActionHalfWidthPx(
    negativeIntrinsicWidthPx: Int,
    positiveIntrinsicWidthPx: Int,
    minButtonWidthPx: Int,
    maxHalfWidthPx: Int,
): Int {
    val desired = maxOf(negativeIntrinsicWidthPx, positiveIntrinsicWidthPx, minButtonWidthPx)
    return if (maxHalfWidthPx > 0) desired.coerceAtMost(maxHalfWidthPx) else desired
}

/**
 * One UI 9 floating dual-action bottom pill (`Cancel | Save` with center vertical divider,
 * calibrated to Galaxy S25 Clock & Contacts `cancel_and_done_layout`: `52.dp` pill height,
 * `16.dp` divider, `90.dp` minimum button width, and equalized halves so the divider sits at
 * exact horizontal center even for asymmetric labels such as `"キャンセル" | "保存"`).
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
    scrollChromeState: OneScrollChromeState? = null,
) {
    if (scrollChromeState != null) {
        OneScrollChromeVisibility(state = scrollChromeState, modifier = modifier) {
            OneFloatingDualActionBar(
                negativeLabel = negativeLabel,
                onNegativeClick = onNegativeClick,
                positiveLabel = positiveLabel,
                onPositiveClick = onPositiveClick,
                positiveEnabled = positiveEnabled,
                negativeEnabled = negativeEnabled,
                containerColor = containerColor,
                scrollChromeState = null,
            )
        }
        return
    }
    val colors = OneTheme.colors
    val negSource = remember { MutableInteractionSource() }
    val posSource = remember { MutableInteractionSource() }

    OneFloatingSurface(
        modifier = modifier.height(52.dp),
        shape = CircleShape,
        containerColor = containerColor,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Layout(
            modifier = Modifier.height(52.dp),
            content = {
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .onePressableScale(negSource, enabled = negativeEnabled, pressedScale = 0.95f)
                        .clip(CircleShape)
                        .clickable(
                            enabled = negativeEnabled,
                            interactionSource = negSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            role = Role.Button,
                            onClick = onNegativeClick,
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = negativeLabel,
                        style = OneTheme.typography.button,
                        color = if (negativeEnabled) colors.textPrimary else colors.textDisabled,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OneVerticalDivider(height = 16.dp)

                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .onePressableScale(posSource, enabled = positiveEnabled, pressedScale = 0.95f)
                        .clip(CircleShape)
                        .clickable(
                            enabled = positiveEnabled,
                            interactionSource = posSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            role = Role.Button,
                            onClick = onPositiveClick,
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = positiveLabel,
                        style = OneTheme.typography.button,
                        color = if (positiveEnabled) colors.textPrimary else colors.textDisabled,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
        ) { measurables, constraints ->
            val outerPadPx = 6.dp.roundToPx()
            val minHalfPx = 90.dp.roundToPx()
            val pillHeightPx = if (constraints.hasFixedHeight) constraints.maxHeight else 52.dp.roundToPx()
            val buttonHeightPx = 42.dp.roundToPx().coerceAtMost(pillHeightPx)

            val looseConstraints = Constraints(
                minWidth = 0,
                maxWidth = Constraints.Infinity,
                minHeight = 0,
                maxHeight = pillHeightPx,
            )
            val dividerPlaceable = measurables[1].measure(looseConstraints)
            val dividerWidthPx = dividerPlaceable.width

            val maxHalfPx = if (constraints.hasBoundedWidth) {
                ((constraints.maxWidth - outerPadPx * 2 - dividerWidthPx) / 2).coerceAtLeast(0)
            } else {
                0
            }

            val negIntrinsic = measurables[0].maxIntrinsicWidth(buttonHeightPx)
            val posIntrinsic = measurables[2].maxIntrinsicWidth(buttonHeightPx)
            val halfWidthPx = calculateDualActionHalfWidthPx(
                negativeIntrinsicWidthPx = negIntrinsic,
                positiveIntrinsicWidthPx = posIntrinsic,
                minButtonWidthPx = minHalfPx,
                maxHalfWidthPx = maxHalfPx,
            )

            val buttonConstraints = Constraints.fixed(width = halfWidthPx, height = buttonHeightPx)
            val negPlaceable = measurables[0].measure(buttonConstraints)
            val posPlaceable = measurables[2].measure(buttonConstraints)

            val totalWidth = (outerPadPx * 2 + halfWidthPx * 2 + dividerWidthPx)
                .coerceIn(constraints.minWidth, constraints.maxWidth)

            layout(totalWidth, pillHeightPx) {
                val buttonY = (pillHeightPx - buttonHeightPx) / 2
                val dividerY = (pillHeightPx - dividerPlaceable.height) / 2
                val negX = outerPadPx
                val dividerX = negX + halfWidthPx
                val posX = dividerX + dividerWidthPx

                negPlaceable.placeRelative(negX, buttonY)
                dividerPlaceable.placeRelative(dividerX, dividerY)
                posPlaceable.placeRelative(posX, buttonY)
            }
        }
    }
}
