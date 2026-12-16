package io.github.fun7772ei.onecompose.navigation

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.LocalOneBackdrop
import io.github.fun7772ei.onecompose.theme.OneBlurStyle
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.oneBlurBackdropCapture
import io.github.fun7772ei.onecompose.theme.rememberOneBackdropState
import io.github.fun7772ei.onecompose.theme.rememberOneBlurActive
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One UI 9 signature **floating** modal navigation drawer
 * (measured directly from Galaxy S25 Calendar & Notes: `300.dp` width, `10.dp` start margin,
 * `26.dp` corner radius on all four corners, real-time backdrop blur, soft shadow, optional
 * top-right settings icon, bottom pill action button, and Predictive Back / swipe-to-close).
 *
 * State-hoisted: host controls [isOpen] and [onDismiss].
 */
@Composable
fun OneNavigationDrawer(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    drawerWidth: Dp = 300.dp,
    headerContent: (@Composable RowScopeSpacer.() -> Unit)? = null,
    headerAction: (@Composable () -> Unit)? = null,
    footerContent: (@Composable () -> Unit)? = null,
    drawerContent: @Composable ColumnScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = OneTheme.colors
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val blurActive = rememberOneBlurActive()
    val drawerBackdropState = rememberOneBackdropState()

    val openFraction = remember { Animatable(if (isOpen) 1f else 0f) }
    var lastSwipeDeltaPx by remember { mutableFloatStateOf(0f) }

    val drawerTravelPx = with(density) { (drawerWidth + OneTheme.dimens.cardHorizontalMargin + 40.dp).toPx() }

    LaunchedEffect(isOpen) {
        openFraction.animateTo(
            targetValue = if (isOpen) 1f else 0f,
            animationSpec = if (isOpen) {
                tween(durationMillis = OneMotion.DrawerEnterMs, easing = OneMotion.EaseOut)
            } else {
                tween(durationMillis = OneMotion.DrawerExitMs, easing = OneMotion.EaseInOut)
            },
        )
    }

    PredictiveBackHandler(enabled = isOpen) { progressFlow ->
        try {
            progressFlow.collect { event ->
                val target = (1f - event.progress.coerceIn(0f, 1f) * 0.55f).coerceIn(0f, 1f)
                openFraction.snapTo(target)
            }
            onDismiss()
        } catch (_: CancellationException) {
            withContext(NonCancellable) {
                openFraction.animateTo(
                    targetValue = 1f,
                    animationSpec = OneMotion.snappySpring(),
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .oneBlurBackdropCapture(state = drawerBackdropState, enabled = blurActive),
        ) {
            CompositionLocalProvider(LocalOneBackdrop provides null) {
                content()
            }
        }

        val currentFraction = openFraction.value
        if (isOpen || currentFraction > 0.005f) {
            // Dimmed backdrop scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = currentFraction }
                    .background(colors.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )

            // Floating 4-corner rounded drawer card (left 10dp inset, 300dp wide, real-time blur)
            CompositionLocalProvider(
                LocalOneBackdrop provides (if (blurActive) drawerBackdropState else null),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(
                            start = OneTheme.dimens.cardHorizontalMargin,
                            top = statusTop + 6.dp,
                            bottom = navBottom + 12.dp,
                        )
                        .graphicsLayer {
                            translationX = -(1f - currentFraction) * drawerTravelPx
                            alpha = (currentFraction * 1.4f).coerceIn(0f, 1f)
                        }
                        .pointerInput(isOpen, drawerTravelPx) {
                            if (!isOpen) return@pointerInput
                            detectHorizontalDragGestures(
                                onDragStart = { lastSwipeDeltaPx = 0f },
                                onHorizontalDrag = { change, dragAmount ->
                                    if (dragAmount < 0f || openFraction.value < 1f) {
                                        change.consume()
                                        lastSwipeDeltaPx = dragAmount
                                        val next = (openFraction.value + dragAmount / drawerTravelPx).coerceIn(0f, 1f)
                                        scope.launch { openFraction.snapTo(next) }
                                    }
                                },
                                onDragEnd = {
                                    val shouldClose = openFraction.value < 0.72f || lastSwipeDeltaPx < -with(density) { 8.dp.toPx() }
                                    if (shouldClose) {
                                        onDismiss()
                                    } else {
                                        scope.launch { openFraction.animateTo(1f, animationSpec = OneMotion.snappySpring()) }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { openFraction.animateTo(1f, animationSpec = OneMotion.snappySpring()) }
                                },
                            )
                        },
                ) {
                    OneFloatingSurface(
                        modifier = Modifier
                            .width(drawerWidth)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}, // consume clicks inside drawer
                            ),
                        shape = OneTheme.shapes.card,
                        containerColor = if (OneTheme.isDark) colors.surfacePopup else colors.surfaceCard,
                        borderColor = Color.Transparent,
                        shadowElevation = if (OneTheme.isDark) 16.dp else 14.dp,
                        blurStyle = OneBlurStyle.Drawer,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 12.dp),
                        ) {
                            if (headerContent != null || headerAction != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        headerContent?.invoke(RowScopeSpacer)
                                    }
                                    if (headerAction != null) {
                                        headerAction()
                                    }
                                }
                                OneDrawerDottedDivider()
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                content = drawerContent,
                            )

                            if (footerContent != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    footerContent()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

object RowScopeSpacer

/**
 * Selectable navigation row inside [OneNavigationDrawer] (`14.dp` rounded pill highlight when selected,
 * matching Calendar & Notes drawer rows).
 */
@Composable
fun OneDrawerItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedIcon: ImageVector = icon ?: OneIcons.Check,
    trailingCount: String? = null,
    subtitle: String? = null,
) {
    val colors = OneTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val bgColor = if (selected) {
        if (OneTheme.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.07f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = if (selected) selectedIcon else icon,
                contentDescription = null,
                tint = if (selected) colors.textPrimary else colors.iconPrimary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = OneTheme.typography.body.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = OneTheme.typography.itemSummary,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!trailingCount.isNullOrEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingCount,
                style = OneTheme.typography.itemSummary,
                color = colors.textSecondary,
            )
        }
    }
}

/**
 * Signature One UI 9 subtle dotted section separator inside [OneNavigationDrawer]
 * (measured directly from Galaxy S25 Calendar drawer).
 */
@Composable
fun OneDrawerDottedDivider(
    modifier: Modifier = Modifier,
    color: Color = OneTheme.colors.divider,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .height(1.5.dp),
    ) {
        val dash = 2.dp.toPx()
        val gap = 4.dp.toPx()
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f),
        )
    }
}

/**
 * Collapsible accordion section inside [OneNavigationDrawer] (rotating `∨` chevron).
 */
@Composable
fun OneDrawerExpandableSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(200, easing = OneMotion.EaseOut),
        label = "oneDrawerExpandChevron",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = OneTheme.typography.body,
                    color = OneTheme.colors.textPrimary,
                )
                if (!subtitle.isNullOrEmpty()) {
                    Text(
                        text = subtitle,
                        style = OneTheme.typography.itemSummary,
                        color = OneTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = OneIcons.ChevronDown,
                contentDescription = null,
                tint = OneTheme.colors.iconSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = rotation },
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
                content = content,
            )
        }
    }
}
