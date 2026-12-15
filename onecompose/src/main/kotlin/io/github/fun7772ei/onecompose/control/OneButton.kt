package io.github.fun7772ei.onecompose.control

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * Primary filled pill button with One UI 9 tactile press-in scale animation.
 */
@Composable
fun OnePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
    shape: Shape = OneTheme.shapes.pill,
    containerColor: Color = OneTheme.colors.primary,
    contentColor: Color = OneTheme.colors.onPrimary,
    contentPadding: PaddingValues = if (small) {
        PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    } else {
        PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    },
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    OneButtonBase(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        minHeight = if (small) OneTheme.dimens.buttonSmallHeight else OneTheme.dimens.buttonHeight,
        shape = shape,
        containerColor = if (enabled) containerColor else containerColor.copy(alpha = 0.36f),
        contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.65f),
        border = null,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Convenience overload for [OnePrimaryButton] taking a text label. */
@Composable
fun OnePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OnePrimaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        small = small,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Secondary tonal pill button matching One UI 9's About & settings footer buttons
 * (e.g. "オープンソースライセンス").
 */
@Composable
fun OneTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
    shape: Shape = OneTheme.shapes.pill,
    containerColor: Color = OneTheme.colors.tonalContainer,
    contentColor: Color = OneTheme.colors.onTonalContainer,
    contentPadding: PaddingValues = if (small) {
        PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    } else {
        PaddingValues(horizontal = 28.dp, vertical = 12.dp)
    },
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    OneButtonBase(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        minHeight = if (small) OneTheme.dimens.buttonSmallHeight else OneTheme.dimens.buttonHeight,
        shape = shape,
        containerColor = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        contentColor = if (enabled) contentColor else OneTheme.colors.textDisabled,
        border = null,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Convenience overload for [OneTonalButton] taking a text label. */
@Composable
fun OneTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OneTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        small = small,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Outlined pill button with crisp One UI border. */
@Composable
fun OneOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
    shape: Shape = OneTheme.shapes.pill,
    contentColor: Color = OneTheme.colors.primary,
    borderColor: Color = OneTheme.colors.divider,
    contentPadding: PaddingValues = if (small) {
        PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    } else {
        PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    },
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    OneButtonBase(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        minHeight = if (small) OneTheme.dimens.buttonSmallHeight else OneTheme.dimens.buttonHeight,
        shape = shape,
        containerColor = Color.Transparent,
        contentColor = if (enabled) contentColor else OneTheme.colors.textDisabled,
        border = BorderStroke(1.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.45f)),
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Convenience overload for [OneOutlinedButton] taking a text label. */
@Composable
fun OneOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    small: Boolean = false,
) {
    OneOutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled, small = small) {
        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Low-emphasis text button with pill ripple & press scale. */
@Composable
fun OneTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = OneTheme.colors.primary,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit,
) {
    OneButtonBase(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        minHeight = 40.dp,
        shape = OneTheme.shapes.pill,
        containerColor = Color.Transparent,
        contentColor = if (enabled) contentColor else OneTheme.colors.textDisabled,
        border = null,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Convenience overload for [OneTextButton] taking a text label. */
@Composable
fun OneTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = OneTheme.colors.primary,
) {
    OneTextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentColor = contentColor,
    ) {
        Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Destructive / danger action pill button. */
@Composable
fun OneDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    small: Boolean = false,
) {
    if (filled) {
        OnePrimaryButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            small = small,
            containerColor = OneTheme.colors.error,
            contentColor = OneTheme.colors.onError,
        ) {
            Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OneTonalButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            small = small,
            containerColor = OneTheme.colors.errorContainer,
            contentColor = OneTheme.colors.error,
        ) {
            Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Large circular action button inspired by One UI 9 Clock (Timer / Stopwatch Start & Reset).
 */
@Composable
fun OneCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 92.dp,
    enabled: Boolean = true,
    containerColor: Color = OneTheme.colors.primary,
    contentColor: Color = OneTheme.colors.onPrimary,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.36f),
        contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.65f),
        interactionSource = interactionSource,
        modifier = modifier
            .size(size)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.94f)
            .semantics { role = Role.Button },
    ) {
        Box(contentAlignment = Alignment.Center) {
            ProvideTextStyle(OneTheme.typography.button) {
                content()
            }
        }
    }
}

@Composable
private fun OneButtonBase(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    minHeight: Dp,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    interactionSource: MutableInteractionSource,
    content: @Composable RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = minHeight)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.96f)
            .semantics { role = Role.Button },
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(value = OneTheme.typography.button) {
                Row(
                    modifier = Modifier.padding(contentPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}
