package io.github.fun7772ei.onecompose.surface

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.theme.LocalOneBackdrop
import io.github.fun7772ei.onecompose.theme.LocalOneBackdropController
import io.github.fun7772ei.onecompose.theme.OneBlurStyle
import io.github.fun7772ei.onecompose.theme.OneBlurredBackdropLayer
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.onePressableScale
import io.github.fun7772ei.onecompose.theme.rememberOneBlurActive
import io.github.fun7772ei.onecompose.theme.resolveBlurSurfaceColor

/**
 * One UI 9 grouped rounded card container (`26.dp` corner radius by default).
 *
 * Typically placed with `10.dp` horizontal margin from screen edges on [OneColors.background].
 */
@Composable
fun OneCard(
    modifier: Modifier = Modifier,
    shape: Shape = OneTheme.shapes.card,
    containerColor: Color = OneTheme.colors.surfaceCard,
    contentColor: Color = OneTheme.colors.textPrimary,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Clickable variant of [OneCard] with subtle One UI press-in feedback and clipped ripple.
 */
@Composable
fun OneCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = OneTheme.shapes.card,
    containerColor: Color = OneTheme.colors.surfaceCard,
    contentColor: Color = OneTheme.colors.textPrimary,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    border: BorderStroke? = null,
    pressScaleEffect: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val scaleModifier = if (pressScaleEffect) {
        Modifier.onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.985f)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(scaleModifier)
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Elevated floating container used across One UI 9 for floating back buttons,
 * floating action pills, floating bottom navigation bars, and popup menus.
 *
 * Automatically renders real-time Android 12+ `RenderEffect` backdrop blur when inside a captured
 * surface ([OneScaffold], [OneNavigationDrawer]) and [blurEnabled] is true, falling back cleanly
 * to opaque [containerColor] otherwise.
 */
@Composable
fun OneFloatingSurface(
    modifier: Modifier = Modifier,
    shape: Shape = OneTheme.shapes.pill,
    containerColor: Color = OneTheme.colors.surfaceFloating,
    contentColor: Color = OneTheme.colors.textPrimary,
    borderColor: Color = OneTheme.colors.floatingBorder,
    shadowElevation: Dp = if (OneTheme.isDark) 10.dp else 8.dp,
    blurStyle: OneBlurStyle = OneBlurStyle.FloatingChrome,
    blurEnabled: Boolean = OneTheme.blurEnabled,
    useWindowBackdropFallback: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = OneTheme.isDark
    val ambientColor = if (isDark) Color.Black.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.14f)
    val spotColor = if (isDark) Color.Black.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.18f)

    val backdropState = LocalOneBackdrop.current
        ?: if (useWindowBackdropFallback) LocalOneBackdropController.current?.activeBackdrop else null
    val blurHardwareActive = rememberOneBlurActive(blurEnabled)
    val blurActive = blurHardwareActive && backdropState != null
    val resolvedBg = resolveBlurSurfaceColor(
        baseColor = containerColor,
        blurActive = blurActive,
        isDark = isDark,
        blurStyle = blurStyle,
    )
    val borderMod = if (borderColor != Color.Transparent) {
        Modifier.border(width = 0.5.dp, color = borderColor, shape = shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                ambientColor = ambientColor,
                spotColor = spotColor,
                clip = false,
            )
            .clip(shape)
            .then(borderMod),
    ) {
        if (blurActive) {
            OneBlurredBackdropLayer(
                backdropState = backdropState,
                shape = shape,
                blurRadius = blurStyle.radius,
                enabled = true,
                modifier = Modifier.matchParentSize(),
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(resolvedBg),
        )
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * Inset horizontal divider for separating items inside a [OneCard] (`16.dp` horizontal inset).
 */
@Composable
fun OneDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = OneTheme.dimens.dividerThickness,
    startIndent: Dp = OneTheme.dimens.dividerHorizontalInset,
    endIndent: Dp = OneTheme.dimens.dividerHorizontalInset,
    color: Color = OneTheme.colors.divider,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent)
            .height(thickness)
            .background(color),
    )
}

/**
 * Vertical hairline divider used in split-switch rows (`22.dp`) and dialog button bars (`16.dp`).
 */
@Composable
fun OneVerticalDivider(
    modifier: Modifier = Modifier,
    height: Dp = OneTheme.dimens.switchVerticalDividerHeight,
    thickness: Dp = OneTheme.dimens.verticalDividerWidth,
    color: Color = OneTheme.colors.verticalDivider,
) {
    Box(
        modifier = modifier
            .width(thickness)
            .height(height)
            .background(color),
    )
}

/**
 * External section header placed above a grouped [OneCard] (`28.dp` start inset from screen edge).
 */
@Composable
fun OneSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = OneTheme.colors.textSecondary,
) {
    val dimens = OneTheme.dimens
    Text(
        text = title,
        style = OneTheme.typography.sectionHeader,
        color = color,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = dimens.sectionHeaderStartPadding,
                end = dimens.sectionHeaderEndPadding,
                top = dimens.sectionHeaderTopPadding,
                bottom = dimens.sectionHeaderBottomPadding,
            )
            .semantics { heading() },
    )
}

/**
 * External descriptive footer text placed beneath a grouped [OneCard].
 */
@Composable
fun OneGroupFooter(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = OneTheme.colors.textTertiary,
) {
    val dimens = OneTheme.dimens
    Text(
        text = text,
        style = OneTheme.typography.footer,
        color = color,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = dimens.groupFooterHorizontalPadding,
                end = dimens.groupFooterHorizontalPadding,
                top = dimens.groupFooterTopPadding,
            ),
    )
}
