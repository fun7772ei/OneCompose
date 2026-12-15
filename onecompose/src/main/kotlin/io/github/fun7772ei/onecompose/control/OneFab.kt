package io.github.fun7772ei.onecompose.control

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * Visual variants of One UI 9's circular Floating Action Button ([OneFab]).
 */
enum class OneFabStyle {
    /** Floating elevated surface with accent icon (Samsung Notes, Samsung Health, Interpreter). */
    Surface,

    /** High-emphasis accent filled circle with white icon. */
    Primary,

    /** Recording / destructive red circular FAB (Voice Recorder). */
    Destructive,
}

/**
 * One UI 9 signature circular Floating Action Button (`56.dp` diameter, `CircleShape`).
 *
 * Measured directly at `56.0 × 56.0 dp` across Samsung Notes, Voice Recorder, Samsung Health
 * (detached action button beside floating bottom bar), and Interpreter.
 */
@Composable
fun OneFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OneFabStyle = OneFabStyle.Surface,
    size: Dp = 56.dp,
    enabled: Boolean = true,
    containerColor: Color = when (style) {
        OneFabStyle.Surface -> OneTheme.colors.surfaceFloating
        OneFabStyle.Primary -> OneTheme.colors.primary
        OneFabStyle.Destructive -> OneTheme.colors.error
    },
    contentColor: Color = when (style) {
        OneFabStyle.Surface -> OneTheme.colors.primary
        OneFabStyle.Primary -> OneTheme.colors.onPrimary
        OneFabStyle.Destructive -> OneTheme.colors.onError
    },
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    icon: @Composable () -> Unit,
) {
    val resolvedBg = if (enabled) containerColor else containerColor.copy(alpha = 0.45f)
    val resolvedFg = if (enabled) contentColor else contentColor.copy(alpha = 0.55f)

    OneFloatingSurface(
        modifier = modifier
            .size(size)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.92f),
        shape = CircleShape,
        containerColor = resolvedBg,
        contentColor = resolvedFg,
        borderColor = if (style == OneFabStyle.Surface) OneTheme.colors.floatingBorder else Color.Transparent,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedFg) {
                icon()
            }
        }
    }
}

/** Convenience overload for [OneFab] taking an [ImageVector]. */
@Composable
fun OneFab(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OneFabStyle = OneFabStyle.Surface,
    size: Dp = 56.dp,
    enabled: Boolean = true,
) {
    OneFab(
        onClick = onClick,
        modifier = modifier,
        style = style,
        size = size,
        enabled = enabled,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * Extended pill-shaped FAB (`52.dp` height) with icon and label.
 */
@Composable
fun OneExtendedFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OneFabStyle = OneFabStyle.Surface,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val containerColor = when (style) {
        OneFabStyle.Surface -> OneTheme.colors.surfaceFloating
        OneFabStyle.Primary -> OneTheme.colors.primary
        OneFabStyle.Destructive -> OneTheme.colors.error
    }
    val contentColor = when (style) {
        OneFabStyle.Surface -> OneTheme.colors.textPrimary
        OneFabStyle.Primary -> OneTheme.colors.onPrimary
        OneFabStyle.Destructive -> OneTheme.colors.onError
    }
    val iconColor = if (style == OneFabStyle.Surface) OneTheme.colors.primary else contentColor

    OneFloatingSurface(
        modifier = modifier
            .height(52.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.95f),
        shape = CircleShape,
        containerColor = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        contentColor = contentColor,
        borderColor = if (style == OneFabStyle.Surface) OneTheme.colors.floatingBorder else Color.Transparent,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier
                .height(52.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) iconColor else iconColor.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = text,
                style = OneTheme.typography.button,
                color = if (enabled) contentColor else OneTheme.colors.textDisabled,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
