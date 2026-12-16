package io.github.fun7772ei.onecompose.control

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.scaffold.OneScrollChromeState
import io.github.fun7772ei.onecompose.scaffold.OneScrollChromeVisibility
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale

/**
 * One UI 9 floating pill search bar (`52.dp` height, elevated rounded surface).
 *
 * Works both pinned at the top of a screen and docked above the keyboard at the bottom
 * (as seen in One UI 9 Settings Search, World Clock, and Bixby).
 */
@Composable
fun OneSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    onSearch: ((String) -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = {
        Icon(
            imageVector = OneIcons.Search,
            contentDescription = null,
            tint = OneTheme.colors.iconSecondary,
            modifier = Modifier.size(22.dp),
        )
    },
    trailingContent: (@Composable () -> Unit)? = null,
    scrollChromeState: OneScrollChromeState? = null,
) {
    if (scrollChromeState != null) {
        OneScrollChromeVisibility(state = scrollChromeState, modifier = modifier) {
            OneSearchBar(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = placeholder,
                enabled = enabled,
                onSearch = onSearch,
                leadingContent = leadingContent,
                trailingContent = trailingContent,
                scrollChromeState = null,
            )
        }
        return
    }
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens

    OneFloatingSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(dimens.searchBarHeight),
        shape = OneTheme.shapes.pill,
        containerColor = colors.surfaceFloating,
        shadowElevation = if (OneTheme.isDark) 8.dp else 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.searchBarHeight)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(10.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = typography.itemTitle,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    enabled = enabled,
                    singleLine = true,
                    textStyle = typography.itemTitle.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke(query) }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            AnimatedVisibility(
                visible = query.isNotEmpty() && enabled,
                enter = fadeIn() + scaleIn(initialScale = 0.8f),
                exit = fadeOut() + scaleOut(targetScale = 0.8f),
            ) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = OneIcons.Close,
                        contentDescription = "Clear",
                        tint = colors.iconSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * One UI 9 signature centered floating bottom search / quick-add pill
 * (measured directly at `244.dp × 54.dp` across Settings Top, My Files, Reminder, and Calendar).
 *
 * Ideal as the `bottomBar` slot in [OneScaffold] for screens that use a floating bottom trigger
 * instead of a tab navigation bar.
 */
@Composable
fun OneFloatingSearchPill(
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 244.dp,
    height: Dp = 54.dp,
    leadingIcon: (@Composable () -> Unit)? = {
        Icon(
            imageVector = OneIcons.Search,
            contentDescription = null,
            tint = OneTheme.colors.iconSecondary,
            modifier = Modifier.size(22.dp),
        )
    },
    trailingAction: (@Composable () -> Unit)? = null,
    scrollChromeState: OneScrollChromeState? = null,
) {
    if (scrollChromeState != null) {
        OneScrollChromeVisibility(state = scrollChromeState, modifier = modifier) {
            OneFloatingSearchPill(
                placeholder = placeholder,
                onClick = onClick,
                width = width,
                height = height,
                leadingIcon = leadingIcon,
                trailingAction = trailingAction,
                scrollChromeState = null,
            )
        }
        return
    }
    val colors = OneTheme.colors
    val interactionSource = remember { MutableInteractionSource() }

    OneFloatingSurface(
        modifier = modifier
            .width(width)
            .height(height)
            .onePressableScale(interactionSource = interactionSource, pressedScale = 0.96f),
        shape = CircleShape,
        containerColor = colors.surfaceFloating,
        shadowElevation = if (OneTheme.isDark) 12.dp else 10.dp,
    ) {
        Row(
            modifier = Modifier
                .width(width)
                .height(height)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(start = 18.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = placeholder,
                style = OneTheme.typography.itemTitle,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (trailingAction != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailingAction()
            }
        }
    }
}

/**
 * One UI classic underline text field (as seen in Clock's Alarm Name & Settings forms).
 */
@Composable
fun OneTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    var isFocused by remember { mutableStateOf(false) }

    val lineColor = when {
        isError -> colors.error
        isFocused -> colors.primary
        else -> colors.divider
    }
    val lineThickness = if (isFocused || isError) 1.8.dp else 1.dp

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrEmpty()) {
            Text(
                text = label,
                style = typography.sectionHeader,
                color = when {
                    isError -> colors.error
                    isFocused -> colors.primary
                    else -> colors.textSecondary
                },
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = typography.itemTitle,
                        color = colors.textTertiary,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle = typography.itemTitle.copy(
                        color = if (enabled) colors.textPrimary else colors.textDisabled,
                    ),
                    cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                )
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(lineThickness)
                .background(lineColor),
        )

        if (!supportingText.isNullOrEmpty()) {
            Text(
                text = supportingText,
                style = typography.itemSummary,
                color = if (isError) colors.error else colors.textSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
