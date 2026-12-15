package io.github.fun7772ei.onecompose.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.platform.LocalDensity
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.roundToInt

/**
 * One UI 9 elevated popup / overflow menu (`26.dp` corner radius, floating shadow & hairline border).
 *
 * Measured directly from Galaxy S25 One UI 9.0 Clock overflow and dropdown menus.
 */
@Composable
fun OnePopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 6.dp),
    alignEnd: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val density = LocalDensity.current
    val positionProvider = remember(offset, alignEnd, density) {
        val marginPx = with(density) { 12.dp.roundToPx() }
        val offsetX = with(density) { offset.x.roundToPx() }
        val offsetY = with(density) { offset.y.roundToPx() }
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val rawX = if (alignEnd) {
                    anchorBounds.right - popupContentSize.width + offsetX
                } else {
                    anchorBounds.left + offsetX
                }
                val x = rawX.coerceIn(marginPx, (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx))
                val belowY = anchorBounds.bottom + offsetY
                val aboveY = anchorBounds.top - popupContentSize.height - offsetY
                val y = if (belowY + popupContentSize.height + marginPx <= windowSize.height) {
                    belowY
                } else {
                    aboveY.coerceAtLeast(marginPx)
                }
                return IntOffset(x, y)
            }
        }
    }

    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(140, easing = OneMotion.EaseOut)) + scaleIn(
                initialScale = 0.90f,
                transformOrigin = TransformOrigin(if (alignEnd) 0.9f else 0.1f, 0f),
                animationSpec = tween(160, easing = OneMotion.EaseOut),
            ),
            exit = fadeOut(tween(100)) + scaleOut(targetScale = 0.94f),
        ) {
            OneFloatingSurface(
                modifier = modifier.widthIn(min = 168.dp, max = 280.dp),
                shape = OneTheme.shapes.popup,
                containerColor = OneTheme.colors.surfacePopup,
                shadowElevation = if (OneTheme.isDark) 14.dp else 12.dp,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    content = content,
                )
            }
        }
    }
}

/**
 * Single row inside [OnePopupMenu]. Supports optional [selected] checkmark (`✓`) & accent tint
 * matching One UI 9's spinner / sort popup menus.
 */
@Composable
fun OnePopupMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    destructive: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val colors = OneTheme.colors
    val dimens = OneTheme.dimens
    val textColor = when {
        !enabled -> colors.textDisabled
        destructive -> colors.error
        selected -> colors.primary
        else -> colors.textPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.popupMenuItemHeight)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = dimens.popupMenuHorizontalPadding, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f, fill = false),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = OneTheme.typography.itemTitle.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                imageVector = OneIcons.Check,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * One UI 9 pill toast / snackbar banner (measured from Samsung Calculator clipboard banner).
 */
@Composable
fun OneToastBanner(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val containerColor = if (OneTheme.isDark) Color(0xFF343438) else Color(0xE6424546)
    val textColor = Color(0xFFFAFAFA)

    Row(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = message,
            style = OneTheme.typography.body,
            color = textColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (!actionLabel.isNullOrEmpty() && onActionClick != null) {
            Text(
                text = actionLabel,
                style = OneTheme.typography.button,
                color = OneTheme.colors.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}
