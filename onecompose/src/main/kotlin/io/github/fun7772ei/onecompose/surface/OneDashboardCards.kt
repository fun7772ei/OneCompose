package io.github.fun7772ei.onecompose.surface

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.control.OneBadge
import io.github.fun7772ei.onecompose.control.OneLinearProgressIndicator
import io.github.fun7772ei.onecompose.control.OnePrimaryButton
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 section header with optional trailing `>` chevron, notification dot, or action text
 * (as seen in Samsung Cloud, My Files, Settings Search "全て消去", and Samsung Members).
 */
@Composable
fun OneSectionHeaderAction(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    showChevron: Boolean = false,
    showBadgeDot: Boolean = false,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val rowMod = if (onActionClick != null && actionLabel == null) {
        Modifier
            .clip(OneTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onActionClick)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(rowMod)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = title,
                style = OneTheme.typography.cardTitle.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .semantics { heading() },
            )
            if (showBadgeDot) {
                Spacer(modifier = Modifier.width(4.dp))
                OneBadge(
                    text = null,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        if (!actionLabel.isNullOrEmpty() && onActionClick != null) {
            Text(
                text = actionLabel,
                style = OneTheme.typography.sectionHeader,
                color = colors.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        } else if (showChevron) {
            Icon(
                imageVector = OneIcons.ChevronRight,
                contentDescription = null,
                tint = colors.iconSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * One UI 9 status hero card (measured directly from Device Care "良い / 今すぐ最適化").
 */
@Composable
fun OneStatusHeroCard(
    statusTitle: String,
    description: String,
    modifier: Modifier = Modifier,
    statusColor: Color = OneTheme.colors.primary,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionEnabled: Boolean = true,
) {
    OneCard(
        modifier = modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = statusTitle,
                style = OneTheme.typography.aboutTitle,
                color = statusColor,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = OneTheme.typography.body,
                color = OneTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrEmpty() && onActionClick != null) {
                Spacer(modifier = Modifier.height(20.dp))
                OnePrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    enabled = actionEnabled,
                )
            }
        }
    }
}

/**
 * One UI 9 dashboard metric row with small label icon, bold primary value, trailing detail,
 * and `12.dp` thick capsule progress bar (measured from Device Care & My Files Storage cards).
 */
@Composable
fun OneMetricRow(
    label: String,
    primaryValue: String,
    progress: Float,
    modifier: Modifier = Modifier,
    detailValue: String? = null,
    icon: ImageVector? = null,
    progressColor: Color = OneTheme.colors.primary,
    onClick: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val clickMod = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(clickMod)
            .padding(
                horizontal = OneTheme.dimens.cardContentHorizontalPadding,
                vertical = 15.dp,
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.iconSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = label,
                style = OneTheme.typography.itemSummary,
                color = colors.textSecondary,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = primaryValue,
                style = OneTheme.typography.dialogTitle.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            if (!detailValue.isNullOrEmpty()) {
                Text(
                    text = detailValue,
                    style = OneTheme.typography.itemSummary,
                    color = colors.textSecondary,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OneLinearProgressIndicator(
            progress = progress,
            height = 12.dp,
            color = progressColor,
        )
    }
}

/**
 * Descriptor for a compact stat / category tile in [OneStatTileGrid] (measured from Samsung Reminder).
 */
@Immutable
data class OneStatTileData(
    val id: String,
    val label: String,
    val count: String,
    val icon: ImageVector,
    val iconTint: Color,
)

/**
 * Compact rounded stat tile (`22.dp` radius, top-left icon, bottom-left label, bottom-right bold count;
 * measured directly from Samsung Reminder's 3-column dashboard grid).
 */
@Composable
fun OneStatTile(
    label: String,
    count: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)

    OneCard(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = OneTheme.typography.itemSummary,
                color = OneTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = count,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = OneTheme.colors.textPrimary,
                maxLines = 1,
            )
        }
    }
}

/**
 * 2- or 3-column grid of [OneStatTile]s with One UI 9's exact `10.dp` edge margin and `10.dp` gaps.
 */
@Composable
fun OneStatTileGrid(
    tiles: List<OneStatTileData>,
    onTileClick: (OneStatTileData) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 3,
    gap: Dp = 10.dp,
) {
    if (tiles.isEmpty()) return
    val colCount = columns.coerceIn(1, 4)
    val rows = tiles.chunked(colCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                rowItems.forEach { tile ->
                    OneStatTile(
                        label = tile.label,
                        count = tile.count,
                        icon = tile.icon,
                        iconTint = tile.iconTint,
                        onClick = { onTileClick(tile) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(colCount - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Descriptor for a circular quick-action item (My Files 2-column category grid or Samsung Health 4-column row).
 */
@Immutable
data class OneQuickActionItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconContainerColor: Color,
)

/**
 * Grouped quick-action card supporting either:
 * - 2-column horizontal icon+label rows (My Files categories)
 * - 4-column centered circular icons with labels beneath (Samsung Health Exercise card)
 */
@Composable
fun OneQuickActionGridCard(
    items: List<OneQuickActionItem>,
    onItemClick: (OneQuickActionItem) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    columns: Int = 2,
    verticalLayout: Boolean = columns >= 3,
) {
    if (items.isEmpty()) return
    val colCount = columns.coerceIn(2, 4)
    val rows = items.chunked(colCount)

    OneCard(
        modifier = modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
    ) {
        if (!title.isNullOrEmpty()) {
            Text(
                text = title,
                style = OneTheme.typography.cardTitle,
                color = OneTheme.colors.textPrimary,
                modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { item ->
                        val interactionSource = remember { MutableInteractionSource() }
                        if (verticalLayout) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .onePressableScale(interactionSource, pressedScale = 0.94f)
                                    .clip(OneTheme.shapes.small)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = androidx.compose.foundation.LocalIndication.current,
                                        role = Role.Button,
                                        onClick = { onItemClick(item) },
                                    )
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(item.iconContainerColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.label,
                                    style = OneTheme.typography.itemSummary,
                                    color = OneTheme.colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .onePressableScale(interactionSource, pressedScale = 0.96f)
                                    .clip(OneTheme.shapes.medium)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = androidx.compose.foundation.LocalIndication.current,
                                        role = Role.Button,
                                        onClick = { onItemClick(item) },
                                    )
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(item.iconContainerColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = item.label,
                                    style = OneTheme.typography.body.copy(fontWeight = FontWeight.Medium),
                                    color = OneTheme.colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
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
}

/**
 * One UI 9 dismissible tip / announcement banner card with top-right `×` close icon
 * (measured directly from SmartThings, Samsung Wallet, and Samsung Members).
 */
@Composable
fun OneDismissibleBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    dismissContentDescription: String = "Dismiss",
) {
    val colors = OneTheme.colors
    val cardModifier = modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)
    val content: @Composable () -> Unit = {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 44.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(14.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (!title.isNullOrEmpty()) {
                        Text(
                            text = title,
                            style = OneTheme.typography.cardTitle,
                            color = colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(
                        text = message,
                        style = OneTheme.typography.body,
                        color = colors.textPrimary.copy(alpha = 0.88f),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (OneTheme.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f),
                    )
                    .clickable(role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OneIcons.Close,
                    contentDescription = dismissContentDescription,
                    tint = colors.iconSecondary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }

    if (onClick != null) {
        OneCard(onClick = onClick, modifier = cardModifier) { content() }
    } else {
        OneCard(modifier = cardModifier) { content() }
    }
}

/**
 * Compact pill/dot pager indicator (as seen in Weather & Samsung Members announcement cards).
 */
@Composable
fun OnePageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = OneTheme.colors.textPrimary,
    inactiveColor: Color = OneTheme.colors.textSecondary.copy(alpha = 0.35f),
) {
    if (pageCount <= 1) return
    val safePage = currentPage.coerceIn(0, pageCount - 1)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until pageCount) {
            val isActive = i == safePage
            val width by animateDpAsState(
                targetValue = if (isActive) 8.dp else 6.dp,
                animationSpec = OneMotion.snappySpring(),
                label = "onePageDotW",
            )
            val color by animateColorAsState(
                targetValue = if (isActive) activeColor else inactiveColor,
                animationSpec = tween(OneMotion.DurationShortMs),
                label = "onePageDotC",
            )
            Box(
                modifier = Modifier
                    .size(width = width, height = 6.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
