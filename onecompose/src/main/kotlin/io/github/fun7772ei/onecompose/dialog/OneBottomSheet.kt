package io.github.fun7772ei.onecompose.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * One UI 9 bottom sheet (measured directly from Samsung Find & One UI 9 modal sheets).
 *
 * Features:
 * - `10.dp` floating side margins (when [floating] is true, matching Samsung Find) or edge-to-edge top rounded
 * - `26.dp` corner radius and centered `36.dp × 4.dp` pill drag handle
 * - Optional title + trailing header actions row
 */
@Composable
fun OneBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    floating: Boolean = true,
    showDragHandle: Boolean = true,
    headerActions: (@Composable RowScope.() -> Unit)? = null,
    containerColor: Color = if (OneTheme.isDark) OneTheme.colors.surfacePopup else OneTheme.colors.surfaceCard,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OneTheme.colors
    val dimens = OneTheme.dimens
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val shape = if (floating) {
        RoundedCornerShape(dimens.dialogCornerRadius)
    } else {
        RoundedCornerShape(topStart = dimens.dialogCornerRadius, topEnd = dimens.dialogCornerRadius)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .let { base ->
                    if (floating) {
                        base.navigationBarsPadding().padding(
                            start = dimens.dialogHorizontalMargin,
                            end = dimens.dialogHorizontalMargin,
                            bottom = dimens.dialogBottomMargin,
                            top = 48.dp,
                        )
                    } else {
                        base.padding(top = 48.dp)
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(180)) + slideInVertically(tween(240, easing = OneMotion.EaseOut)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 },
            ) {
                Surface(
                    modifier = modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = shape,
                    color = containerColor,
                    contentColor = colors.textPrimary,
                    shadowElevation = if (OneTheme.isDark) 0.dp else 14.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { if (!floating) it.navigationBarsPadding() else it }
                            .padding(bottom = 18.dp),
                    ) {
                        if (showDragHandle) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp, bottom = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 36.dp, height = 4.dp)
                                        .clip(CircleShape)
                                        .background(colors.textSecondary.copy(alpha = 0.45f)),
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        if (!title.isNullOrEmpty() || headerActions != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 22.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (!title.isNullOrEmpty()) {
                                    Text(
                                        text = title,
                                        style = OneTheme.typography.topBarTitle,
                                        color = colors.textPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                if (headerActions != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        content = headerActions,
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            content = content,
                        )
                    }
                }
            }
        }
    }
}
