package io.github.fun7772ei.onecompose.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.fun7772ei.onecompose.control.OneRadioButton
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.surface.OneVerticalDivider
import io.github.fun7772ei.onecompose.theme.ApplyOneDialogWindowBlurFallback
import io.github.fun7772ei.onecompose.theme.OneBlurStyle
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Action descriptor for [OneDialog]'s bottom button bar.
 */
@Immutable
data class OneDialogAction(
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
    val emphasized: Boolean = false,
)

/**
 * One UI 9 signature bottom-anchored AlertDialog.
 *
 * Measured directly from Galaxy S25 One UI 9.0:
 * - Anchored at the bottom of the screen for one-handed reachability (`10.dp` horizontal margin,
 *   `8.dp` bottom margin above navigation bar).
 * - `26.dp` corner radius on [OneColors.surfaceDialog] (`#393939` Dark / `#F5F5F7` Light).
 * - Horizontal button row separated by crisp `1.dp × 16.dp` vertical dividers (up to 3 actions),
 *   or vertical stacking when [stackButtonsVertically] is true.
 */
@Composable
fun OneDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    message: String? = null,
    actions: List<OneDialogAction> = emptyList(),
    stackButtonsVertically: Boolean = false,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val shapes = OneTheme.shapes

    val scope = rememberCoroutineScope()
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    var visible by remember { mutableStateOf(false) }
    var isDismissing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    fun animateDismiss() {
        if (isDismissing) return
        isDismissing = true
        visible = false
        scope.launch {
            delay(OneMotion.DialogExitMs.toLong())
            currentOnDismiss()
        }
    }

    Dialog(
        onDismissRequest = { if (dismissOnBackPress) animateDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false, // handled by custom full-screen scrim for bottom anchor
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ApplyOneDialogWindowBlurFallback(blurRadius = OneBlurStyle.Dialog.radius)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(
                    enabled = dismissOnClickOutside && !isDismissing,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() },
                )
                .navigationBarsPadding()
                .padding(
                    start = dimens.dialogHorizontalMargin,
                    end = dimens.dialogHorizontalMargin,
                    bottom = dimens.dialogBottomMargin,
                    top = 48.dp,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(180, easing = OneMotion.EaseOut)) +
                    slideInVertically(tween(OneMotion.DialogEnterMs, easing = OneMotion.EaseOut)) { it / 6 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(OneMotion.DialogExitMs)) { it / 8 },
            ) {
                OneFloatingSurface(
                    modifier = modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}, // consume clicks inside dialog card
                        ),
                    shape = shapes.dialog,
                    containerColor = colors.surfaceDialog,
                    contentColor = colors.textPrimary,
                    borderColor = Color.Transparent,
                    shadowElevation = if (OneTheme.isDark) 0.dp else 12.dp,
                    blurStyle = OneBlurStyle.Dialog,
                    useWindowBackdropFallback = true,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = dimens.dialogContentPadding,
                                bottom = if (actions.isNotEmpty()) 14.dp else dimens.dialogContentPadding,
                            ),
                    ) {
                        if (!title.isNullOrEmpty()) {
                            Text(
                                text = title,
                                style = typography.dialogTitle,
                                color = colors.textPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dimens.dialogContentPadding),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        if (!message.isNullOrEmpty()) {
                            Text(
                                text = message,
                                style = typography.body,
                                color = colors.textPrimary.copy(alpha = if (title != null) 0.86f else 1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dimens.dialogContentPadding),
                            )
                            if (content != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }

                        if (content != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = dimens.dialogContentPadding),
                                content = content,
                            )
                        }

                        if (actions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            if (stackButtonsVertically || actions.size > 3) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    actions.forEach { action ->
                                        OneDialogButtonItem(
                                            action = action,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    actions.forEachIndexed { index, action ->
                                        if (index > 0) {
                                            OneVerticalDivider(
                                                height = dimens.dialogButtonDividerHeight,
                                            )
                                        }
                                        OneDialogButtonItem(
                                            action = action,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Convenience overload for the most common 1- or 2-button confirmation [OneDialog].
 */
@Composable
fun OneDialog(
    onDismissRequest: () -> Unit,
    title: String? = null,
    message: String? = null,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = onDismissRequest,
    confirmDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val actionList = buildList {
        if (!dismissLabel.isNullOrEmpty() && onDismiss != null) {
            add(OneDialogAction(label = dismissLabel, onClick = onDismiss))
        }
        add(
            OneDialogAction(
                label = confirmLabel,
                onClick = onConfirm,
                enabled = confirmEnabled,
                destructive = confirmDestructive,
                emphasized = !confirmDestructive,
            ),
        )
    }
    OneDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        message = message,
        actions = actionList,
        content = content,
    )
}

@Composable
private fun OneDialogButtonItem(
    action: OneDialogAction,
    modifier: Modifier = Modifier,
) {
    val colors = OneTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val textColor = when {
        !action.enabled -> colors.textDisabled
        action.destructive -> colors.error
        action.emphasized -> colors.textPrimary
        else -> colors.textPrimary
    }

    Box(
        modifier = modifier
            .height(42.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = action.enabled, pressedScale = 0.95f)
            .clip(CircleShape)
            .clickable(
                enabled = action.enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                role = Role.Button,
                onClick = action.onClick,
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = action.label,
            style = OneTheme.typography.button.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Choice descriptor for [OneChoiceDialog].
 */
@Immutable
data class OneChoice<T>(
    val value: T,
    val label: String,
    val description: String? = null,
)

/**
 * One UI 9 bottom-anchored single-choice radio dialog.
 *
 * State-hoisted: pass your current/draft [selectedValue] and handle selection changes in [onSelect].
 * For immediate selection without a Confirm button, omit [confirmLabel] / [onConfirm].
 */
@Composable
fun <T> OneChoiceDialog(
    title: String,
    choices: List<OneChoice<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = "Cancel",
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val actions = buildList {
        add(OneDialogAction(label = dismissLabel, onClick = onDismissRequest))
        if (!confirmLabel.isNullOrEmpty() && onConfirm != null) {
            add(OneDialogAction(label = confirmLabel, onClick = onConfirm, emphasized = true))
        }
    }

    OneDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        actions = actions,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .verticalScroll(rememberScrollState()),
        ) {
            choices.forEach { choice ->
                val isSelected = choice.value == selectedValue
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(OneTheme.shapes.small)
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(choice.value) },
                        )
                        .padding(vertical = 10.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OneRadioButton(
                        selected = isSelected,
                        onClick = null,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = choice.label,
                            style = typography.itemTitle,
                            color = colors.textPrimary,
                        )
                        if (!choice.description.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = choice.description,
                                style = typography.itemSummary,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
