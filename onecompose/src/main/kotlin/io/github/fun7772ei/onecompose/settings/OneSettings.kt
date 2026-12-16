package io.github.fun7772ei.onecompose.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneBadge
import io.github.fun7772ei.onecompose.control.OneCheckbox
import io.github.fun7772ei.onecompose.control.OneRadioButton
import io.github.fun7772ei.onecompose.control.OneSlider
import io.github.fun7772ei.onecompose.control.OneSwitch
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneCollapsingTopBarState
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneScrollChromeState
import io.github.fun7772ei.onecompose.scaffold.OneTopBarStyle
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import io.github.fun7772ei.onecompose.scaffold.rememberOneScrollChromeState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneDivider
import io.github.fun7772ei.onecompose.surface.OneGroupFooter
import io.github.fun7772ei.onecompose.surface.OneSectionHeader
import io.github.fun7772ei.onecompose.surface.OneVerticalDivider
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * One UI 9 Settings screen preset built on [OneScaffold].
 *
 * State-hoisted: owns no persistence or navigation. Centers content within [maxContentWidth]
 * on tablets/foldables while preserving Galaxy S25's exact `10.dp` card side margins on phones.
 */
@Composable
fun OneSettingsScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    expandable: Boolean = false,
    topBarStyle: OneTopBarStyle = OneTopBarStyle.FloatingOnScroll,
    topBarState: OneCollapsingTopBarState = rememberOneCollapsingTopBarState(expandable = expandable),
    scrollState: ScrollState = rememberScrollState(),
    onNavigateBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
    scrollChromeState: OneScrollChromeState = rememberOneScrollChromeState(behavior = bottomBarBehavior),
    showGoToTop: Boolean = true,
    maxContentWidth: Dp = OneTheme.dimens.maxContentWidth,
    groupSpacing: Dp = OneTheme.dimens.cardGroupSpacing,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    OneScaffold(
        title = title,
        subtitle = subtitle,
        expandable = expandable,
        topBarStyle = topBarStyle,
        topBarState = topBarState,
        onNavigateBack = onNavigateBack,
        actions = actions,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        bottomBarBehavior = bottomBarBehavior,
        scrollChromeState = scrollChromeState,
        onGoToTop = if (showGoToTop) {
            {
                scope.launch {
                    scrollState.animateScrollTo(0)
                    topBarState.animateTo(collapsed = false)
                }
            }
        } else {
            null
        },
        modifier = modifier,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(groupSpacing),
                content = content,
            )
        }
    }
}

/**
 * DSL scope for [OneSettingsGroup] so dividers are automatically inserted between visible items.
 */
class OneSettingsGroupScope internal constructor() {
    internal data class Entry(
        val key: Any,
        val content: @Composable () -> Unit,
    )

    internal val entries = mutableListOf<Entry>()

    /** Adds an item to this grouped card. Omit conditionally to hide an item cleanly. */
    fun item(
        key: Any,
        content: @Composable () -> Unit,
    ) {
        entries.add(Entry(key, content))
    }
}

/**
 * One UI 9 grouped settings card (`10.dp` horizontal margin, `26.dp` corner radius)
 * with optional external [title] header, automatic `16.dp`-inset [OneDivider] between items,
 * and optional external [footer] note.
 */
@Composable
fun OneSettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    containerColor: Color = OneTheme.colors.surfaceCard,
    dividerStartIndent: Dp = OneTheme.dimens.dividerHorizontalInset,
    dividerEndIndent: Dp = OneTheme.dimens.dividerHorizontalInset,
    content: OneSettingsGroupScope.() -> Unit,
) {
    val scope = OneSettingsGroupScope().apply(content)
    if (scope.entries.isEmpty()) return
    val dimens = OneTheme.dimens

    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrEmpty()) {
            OneSectionHeader(title = title)
        }
        OneCard(
            modifier = Modifier.padding(horizontal = dimens.cardHorizontalMargin),
            containerColor = containerColor,
        ) {
            scope.entries.forEachIndexed { index, entry ->
                if (index > 0) {
                    OneDivider(
                        startIndent = dividerStartIndent,
                        endIndent = dividerEndIndent,
                    )
                }
                key(entry.key) {
                    entry.content()
                }
            }
        }
        if (!footer.isNullOrEmpty()) {
            OneGroupFooter(text = footer)
        }
    }
}

/**
 * Standard One UI 9 settings action / navigation row.
 *
 * @param summaryHighlight When true (default for current-value summaries such as "最適化" / "鮮やか"),
 *   renders [summary] in [OneColors.primary] accent color, matching One UI 9 Settings.
 */
@Composable
fun OneSettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryHighlight: Boolean = true,
    enabled: Boolean = true,
    badgeText: String? = null,
    showBadgeDot: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens

    val minHeight = if (summary.isNullOrEmpty()) dimens.listItemMinHeight else dimens.listItemTwoLineMinHeight
    val clickMod = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = remember { MutableInteractionSource() },
            indication = androidx.compose.foundation.LocalIndication.current,
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .then(clickMod)
            .padding(
                horizontal = dimens.cardContentHorizontalPadding,
                vertical = dimens.listItemVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) colors.iconPrimary else colors.textDisabled,
            ) {
                leadingContent()
            }
            Spacer(modifier = Modifier.width(16.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.itemTitle,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = typography.itemSummary,
                    color = when {
                        !enabled -> colors.textDisabled
                        summaryHighlight -> colors.primary
                        else -> colors.textSecondary
                    },
                )
            }
        }

        if (badgeText != null) {
            Spacer(modifier = Modifier.width(12.dp))
            OneBadge(text = badgeText)
        } else if (showBadgeDot) {
            Spacer(modifier = Modifier.width(10.dp))
            OneBadge(text = null)
        }

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(14.dp))
            trailingContent()
        }
    }
}

/**
 * Settings row where tapping anywhere on the row toggles [OneSwitch].
 */
@Composable
fun OneSettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryHighlight: Boolean = false,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val haptics = OneTheme.haptics
    val minHeight = if (summary.isNullOrEmpty()) dimens.listItemMinHeight else dimens.listItemTwoLineMinHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.foundation.LocalIndication.current,
                onValueChange = { next ->
                    haptics.toggle(next)
                    onCheckedChange(next)
                },
            )
            .padding(
                horizontal = dimens.cardContentHorizontalPadding,
                vertical = dimens.listItemVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) colors.iconPrimary else colors.textDisabled,
            ) {
                leadingContent()
            }
            Spacer(modifier = Modifier.width(16.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.itemTitle,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = typography.itemSummary,
                    color = when {
                        !enabled -> colors.textDisabled
                        summaryHighlight -> colors.primary
                        else -> colors.textSecondary
                    },
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))
        OneSwitch(
            checked = checked,
            onCheckedChange = null, // row handles toggle for accessibility
            enabled = enabled,
        )
    }
}

/**
 * One UI 9 signature **Split Switch** settings row (as seen in "目の保護モード" & "エッジパネル"):
 * - Left area navigates to a detail screen ([onClick]).
 * - Separated by a crisp `1.dp × 22.dp` [OneVerticalDivider].
 * - Right area independently toggles [checked] via [onCheckedChange].
 */
@Composable
fun OneSettingsSplitSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    summaryHighlight: Boolean = true,
    enabled: Boolean = true,
    switchEnabled: Boolean = enabled,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val haptics = OneTheme.haptics
    val minHeight = if (summary.isNullOrEmpty()) dimens.listItemMinHeight else dimens.listItemTwoLineMinHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left navigable area
        Row(
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = minHeight)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(
                    start = dimens.cardContentHorizontalPadding,
                    end = 12.dp,
                    top = dimens.listItemVerticalPadding,
                    bottom = dimens.listItemVerticalPadding,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                CompositionLocalProvider(
                    LocalContentColor provides if (enabled) colors.iconPrimary else colors.textDisabled,
                ) {
                    leadingContent()
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typography.itemTitle,
                    color = if (enabled) colors.textPrimary else colors.textDisabled,
                )
                if (!summary.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = summary,
                        style = typography.itemSummary,
                        color = when {
                            !enabled -> colors.textDisabled
                            summaryHighlight -> colors.primary
                            else -> colors.textSecondary
                        },
                    )
                }
            }
        }

        // Signature One UI vertical hairline divider (22dp)
        OneVerticalDivider(height = dimens.switchVerticalDividerHeight)

        // Independent switch tap zone aligned to exact same trailing edge as OneSettingsSwitchItem
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = minHeight)
                .toggleable(
                    value = checked,
                    enabled = switchEnabled,
                    role = Role.Switch,
                    onValueChange = { next ->
                        haptics.toggle(next)
                        onCheckedChange(next)
                    },
                )
                .padding(start = 13.dp, end = dimens.cardContentHorizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            OneSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = switchEnabled,
            )
        }
    }
}

/** Settings row with leading [OneRadioButton]. Wrap siblings with `Modifier.selectableGroup()`. */
@Composable
fun OneSettingsRadioItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val minHeight = if (summary.isNullOrEmpty()) dimens.listItemMinHeight else dimens.listItemTwoLineMinHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(
                horizontal = dimens.cardContentHorizontalPadding,
                vertical = dimens.listItemVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OneRadioButton(selected = selected, onClick = null, enabled = enabled)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.itemTitle,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = typography.itemSummary,
                    color = if (enabled) colors.textSecondary else colors.textDisabled,
                )
            }
        }
    }
}

/** Settings row with leading circular [OneCheckbox]. */
@Composable
fun OneSettingsCheckboxItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val minHeight = if (summary.isNullOrEmpty()) dimens.listItemMinHeight else dimens.listItemTwoLineMinHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(
                horizontal = dimens.cardContentHorizontalPadding,
                vertical = dimens.listItemVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OneCheckbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = typography.itemTitle,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = typography.itemSummary,
                    color = if (enabled) colors.textSecondary else colors.textDisabled,
                )
            }
        }
    }
}

/**
 * Settings row containing a title, optional value readout, optional leading icon,
 * and a One UI 9 [OneSlider] (matching Display Brightness / Volume / L-R Balance cards).
 */
@Composable
fun OneSettingsSliderItem(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueLabel: String? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    warningThreshold: Float? = null,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    centerValue: Float? = null,
    fillTrack: Boolean = true,
    fillFromCenter: Boolean = centerValue != null,
    showEndpointTicks: Boolean = centerValue != null,
    startLabel: String? = null,
    endLabel: String? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimens.cardContentHorizontalPadding,
                vertical = 14.dp,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = typography.itemTitle,
                color = if (enabled) colors.textPrimary else colors.textDisabled,
            )
            if (!valueLabel.isNullOrEmpty()) {
                Text(
                    text = valueLabel,
                    style = typography.itemSummary,
                    color = if (enabled) colors.primary else colors.textDisabled,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                CompositionLocalProvider(
                    LocalContentColor provides if (enabled) colors.iconSecondary else colors.textDisabled,
                ) {
                    Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        leadingIcon()
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            OneSlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                warningThreshold = warningThreshold,
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                centerValue = centerValue,
                fillTrack = fillTrack,
                fillFromCenter = fillFromCenter,
                showEndpointTicks = showEndpointTicks,
                modifier = Modifier.weight(1f),
            )
        }
        if (!startLabel.isNullOrEmpty() || !endLabel.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = startLabel.orEmpty(),
                    style = typography.itemSummary,
                    color = if (enabled) colors.primary else colors.textDisabled,
                )
                Text(
                    text = endLabel.orEmpty(),
                    style = typography.itemSummary,
                    color = if (enabled) colors.primary else colors.textDisabled,
                )
            }
        }
    }
}

/**
 * One UI top-of-screen Master Switch banner card (high-emphasis ON/OFF switch for a sub-feature).
 */
@Composable
fun OneSettingsMasterSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkedLabel: String = "ON",
    uncheckedLabel: String = "OFF",
    enabled: Boolean = true,
) {
    val colors = OneTheme.colors
    val dimens = OneTheme.dimens
    val haptics = OneTheme.haptics
    val containerColor = if (checked) colors.primaryContainer else colors.surfaceCard
    val labelColor = if (checked) colors.primary else colors.textPrimary

    OneCard(
        modifier = modifier.padding(horizontal = dimens.cardHorizontalMargin),
        containerColor = containerColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = { next ->
                        haptics.toggle(next)
                        onCheckedChange(next)
                    },
                )
                .padding(horizontal = dimens.cardContentHorizontalPadding, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (checked) checkedLabel else uncheckedLabel,
                style = OneTheme.typography.dialogTitle.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) labelColor else colors.textDisabled,
            )
            OneSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        }
    }
}

/**
 * Related link descriptor for [OneSettingsRelatedCard].
 */
data class OneRelatedLink(
    val id: String,
    val label: String,
)

/**
 * Bottom-of-settings "Looking for something else?" related links card
 * (measured directly from One UI 9 Display & Sound Settings bottom cards).
 */
@Composable
fun OneSettingsRelatedCard(
    title: String,
    links: List<OneRelatedLink>,
    onLinkClick: (OneRelatedLink) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (links.isEmpty()) return
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens

    OneCard(
        modifier = modifier.padding(horizontal = dimens.cardHorizontalMargin),
        contentPadding = PaddingValues(
            horizontal = dimens.cardContentHorizontalPadding,
            vertical = 18.dp,
        ),
    ) {
        Text(
            text = title,
            style = typography.cardTitle,
            color = colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        links.forEach { link ->
            Text(
                text = link.label,
                style = typography.body.copy(fontWeight = FontWeight.Medium),
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(OneTheme.shapes.small)
                    .clickable(role = Role.Button, onClick = { onLinkClick(link) })
                    .padding(vertical = 8.dp),
            )
        }
    }
}
