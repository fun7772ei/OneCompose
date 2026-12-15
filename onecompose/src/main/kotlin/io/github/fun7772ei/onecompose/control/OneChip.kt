package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 pill suggestion / quick-action chip
 * (measured from Settings Search "最近使用した設定", Samsung Members "トピックス / 特典 / 診断", and Bixby prompts).
 */
@Composable
fun OneSuggestionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    leadingIcon: ImageVector? = null,
    containerColor: Color = OneTheme.colors.surfaceCard,
    contentColor: Color = OneTheme.colors.textPrimary,
    borderColor: Color = OneTheme.colors.primary.copy(alpha = 0.45f),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val borderMod = if (outlined) {
        Modifier.border(BorderStroke(1.dp, borderColor), CircleShape)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.96f)
            .clip(CircleShape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.5f))
            .then(borderMod)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (enabled) OneTheme.colors.iconPrimary else OneTheme.colors.textDisabled,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = OneTheme.typography.body.copy(fontWeight = FontWeight.Medium),
            color = if (enabled) contentColor else OneTheme.colors.textDisabled,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * One UI 9 selectable filter chip (measured from Galaxy Store sub-filters & Settings filters).
 */
@Composable
fun OneFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showCheckmark: Boolean = false,
    leadingIcon: ImageVector? = null,
    selectedContainerColor: Color = OneTheme.colors.primaryContainer,
    unselectedContainerColor: Color = OneTheme.colors.tonalContainer.copy(alpha = 0.65f),
    selectedContentColor: Color = OneTheme.colors.primary,
    unselectedContentColor: Color = OneTheme.colors.textSecondary,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else unselectedContainerColor,
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs, easing = OneMotion.EaseOut),
        label = "oneFilterChipBg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else unselectedContentColor,
        animationSpec = tween(durationMillis = OneMotion.DurationShortMs),
        label = "oneFilterChipFg",
    )

    Row(
        modifier = modifier
            .height(38.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.96f)
            .clip(CircleShape)
            .background(if (enabled) bgColor else bgColor.copy(alpha = 0.45f))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Checkbox,
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected && showCheckmark) {
            Icon(
                imageVector = OneIcons.Check,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = OneTheme.typography.tab.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (enabled) fgColor else OneTheme.colors.textDisabled,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * One UI 9 removable input / recent-search chip with circular `×` dismiss icon
 * (measured directly from Settings Search "最近の検索" chips).
 */
@Composable
fun OneInputChip(
    label: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    removeContentDescription: String = "Remove",
    containerColor: Color = OneTheme.colors.tonalContainer,
    contentColor: Color = OneTheme.colors.onTonalContainer,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .height(36.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.96f)
            .clip(CircleShape)
            .background(if (enabled) containerColor else containerColor.copy(alpha = 0.45f))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = OneTheme.typography.itemSummary.copy(fontWeight = FontWeight.Medium),
            color = if (enabled) contentColor else OneTheme.colors.textDisabled,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    if (OneTheme.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                )
                .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = OneIcons.Close,
                contentDescription = removeContentDescription,
                tint = if (enabled) contentColor.copy(alpha = 0.85f) else OneTheme.colors.textDisabled,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

/**
 * Horizontally scrollable chip strip with One UI standard padding and spacing.
 */
@Composable
fun OneChipRow(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
