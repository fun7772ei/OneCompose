package io.github.fun7772ei.onecompose.scaffold

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneGoToTopButton
import io.github.fun7772ei.onecompose.surface.OneFloatingSurface
import io.github.fun7772ei.onecompose.theme.LocalOneBackdrop
import io.github.fun7772ei.onecompose.theme.LocalOneBackdropController
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import io.github.fun7772ei.onecompose.theme.oneBlurBackdropCapture
import io.github.fun7772ei.onecompose.theme.onePressableScale
import io.github.fun7772ei.onecompose.theme.rememberOneBackdropState
import io.github.fun7772ei.onecompose.theme.rememberOneBlurActive
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Controls how the top app bar behaves once the user scrolls into page content.
 */
enum class OneTopBarStyle {
    /**
     * Authentic One UI 9 behavior: when scrolling down into content, the top bar chrome dissolves
     * with a soft top-edge gradient fade while the back icon floats inside a `48.dp` circle and
     * action icons float inside a `48.dp` capsule pill.
     */
    FloatingOnScroll,

    /**
     * Classic pinned compact top bar: keeps the compact title bar solid at the top after collapse.
     */
    Pinned,
}

/**
 * State holder for [OneScaffold]'s One UI 9 collapsing large header and scroll-driven floating toolbar.
 */
@Stable
class OneCollapsingTopBarState internal constructor(
    internal val maxOffsetPx: Float,
    private val scope: CoroutineScope,
    initialCollapsed: Boolean = false,
    internal val density: Float = 1f,
) {
    /** Current vertical collapse offset in `[-maxOffsetPx, 0f]`. `0f` = fully expanded. */
    var heightOffset: Float by mutableFloatStateOf(if (initialCollapsed) -maxOffsetPx else 0f)
        internal set

    /** Accumulated downward scroll offset of the inner scrollable content (in px). */
    var contentScrollOffset: Float by mutableFloatStateOf(0f)
        internal set

    /** `0f` when fully expanded, `1f` when fully collapsed. Always `1f` if non-expandable. */
    val collapsedFraction: Float
        get() = if (maxOffsetPx <= 0.5f) 1f else (-heightOffset / maxOffsetPx).coerceIn(0f, 1f)

    /** True once the header is collapsed and content has scrolled beneath the top bar. */
    val isFloatingActive: Boolean
        get() = collapsedFraction >= 0.99f && contentScrollOffset > 18f

    private var snapJob: Job? = null

    private fun cancelSnap() {
        snapJob?.cancel()
        snapJob = null
    }

    /** Smoothly animates to expanded (`0f`) or collapsed (`-maxOffsetPx`). */
    suspend fun animateTo(collapsed: Boolean) {
        cancelSnap()
        if (!collapsed) {
            contentScrollOffset = 0f
        }
        val target = if (collapsed) -maxOffsetPx else 0f
        if (abs(heightOffset - target) < 0.5f) {
            heightOffset = target
            return
        }
        val anim = Animatable(heightOffset)
        anim.animateTo(
            targetValue = target,
            animationSpec = OneMotion.smoothSpring(),
        ) {
            heightOffset = value
        }
    }

    private fun launchSnap(collapsed: Boolean) {
        cancelSnap()
        if (!collapsed) {
            contentScrollOffset = 0f
        }
        val target = if (collapsed) -maxOffsetPx else 0f
        if (abs(heightOffset - target) < 0.5f) {
            heightOffset = target
            return
        }
        snapJob = scope.launch {
            val anim = Animatable(heightOffset)
            anim.animateTo(
                targetValue = target,
                animationSpec = OneMotion.smoothSpring(),
            ) {
                heightOffset = value
            }
        }
    }

    /** Resets scroll & collapse state (e.g. when switching tabs). */
    fun reset(collapsed: Boolean = false) {
        cancelSnap()
        heightOffset = if (collapsed) -maxOffsetPx else 0f
        contentScrollOffset = 0f
    }

    private var lastFlingVelocityY: Float = 0f

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput && available.y != 0f) {
                cancelSnap()
            }
            // Collapse header first on downward swipe (negative y delta)
            if (available.y < 0f && maxOffsetPx > 0f && heightOffset > -maxOffsetPx) {
                val prev = heightOffset
                val next = (prev + available.y).coerceIn(-maxOffsetPx, 0f)
                heightOffset = next
                contentScrollOffset = 0f
                return Offset(0f, next - prev)
            }
            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (maxOffsetPx > 0f && heightOffset > -maxOffsetPx + 0.5f) {
                contentScrollOffset = 0f
            } else if (consumed.y != 0f) {
                // Track inner content scroll offset accurately from what the child actually consumed
                contentScrollOffset = (contentScrollOffset - consumed.y).coerceAtLeast(0f)
            }
            // When child reached the top and still has upward pull (positive available.y), expand header
            if (available.y > 0f) {
                contentScrollOffset = 0f
                if (maxOffsetPx > 0f && heightOffset < 0f) {
                    if (source == NestedScrollSource.UserInput) {
                        cancelSnap()
                    }
                    val prev = heightOffset
                    val next = (prev + available.y).coerceIn(-maxOffsetPx, 0f)
                    heightOffset = next
                    return Offset(0f, next - prev)
                }
            }
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            cancelSnap()
            lastFlingVelocityY = available.y
            if (maxOffsetPx <= 0.5f) return Velocity.Zero

            val safeDensity = density.coerceAtLeast(0.5f)
            val vyDpPerSec = available.y / safeDensity
            val canCollapse = heightOffset > -maxOffsetPx + 0.5f
            val isMidHeader = heightOffset < -0.5f && heightOffset > -maxOffsetPx + 0.5f

            if (canCollapse && available.y < 0f) {
                // Match One UI 9 SeslAppBarLayout: moderate flicks from expanded/mid-collapse
                // snap cleanly to the collapsed header without blasting past the top cards.
                if (abs(vyDpPerSec) <= AbsorbCollapseMaxVelocityDpPerSec) {
                    val shouldCollapse = vyDpPerSec <= -SnapVelocityDpPerSec || collapsedFraction >= 0.5f
                    launchSnap(collapsed = shouldCollapse)
                    return Velocity(0f, available.y)
                }
                // Only very fast flings carry residual velocity into the inner list.
                val remainingFraction = (1f - collapsedFraction).coerceIn(0f, 1f)
                val collapseBudgetY = -(AbsorbCollapsePortionDpPerSec * safeDensity * remainingFraction)
                return Velocity(0f, collapseBudgetY.coerceAtLeast(available.y))
            }

            if (isMidHeader && available.y >= 0f) {
                val shouldCollapse = if (vyDpPerSec >= SnapVelocityDpPerSec) {
                    false
                } else {
                    collapsedFraction >= 0.5f
                }
                launchSnap(collapsed = shouldCollapse)
                return Velocity(0f, available.y)
            }

            return Velocity.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // Snap cleanly if header stopped mid-collapse (e.g. after scrolling back to top)
            if (snapJob?.isActive != true &&
                maxOffsetPx > 0f &&
                heightOffset < -0.5f &&
                heightOffset > -maxOffsetPx + 0.5f
            ) {
                val safeDensity = density.coerceAtLeast(0.5f)
                val vy = if (abs(lastFlingVelocityY) > 10f) lastFlingVelocityY else available.y
                val vyDpPerSec = vy / safeDensity
                val shouldCollapse = when {
                    vyDpPerSec <= -SnapVelocityDpPerSec -> true
                    vyDpPerSec >= SnapVelocityDpPerSec -> false
                    else -> collapsedFraction >= 0.5f
                }
                launchSnap(collapsed = shouldCollapse)
            }
            lastFlingVelocityY = 0f
            return Velocity.Zero
        }
    }

    internal companion object {
        const val SnapVelocityDpPerSec: Float = 350f
        const val AbsorbCollapseMaxVelocityDpPerSec: Float = 2200f
        const val AbsorbCollapsePortionDpPerSec: Float = 1800f

        fun saver(
            maxOffsetPx: Float,
            scope: CoroutineScope,
            density: Float,
        ) = listSaver<OneCollapsingTopBarState, Float>(
            save = { listOf(it.heightOffset, it.contentScrollOffset) },
            restore = { saved ->
                OneCollapsingTopBarState(
                    maxOffsetPx = maxOffsetPx,
                    scope = scope,
                    initialCollapsed = false,
                    density = density,
                ).apply {
                    heightOffset = (saved.getOrElse(0) { 0f }).coerceIn(-maxOffsetPx, 0f)
                    contentScrollOffset = (saved.getOrElse(1) { 0f }).coerceAtLeast(0f)
                }
            },
        )
    }
}

/**
 * Creates and remembers a [OneCollapsingTopBarState] synchronized to One UI 9 header heights.
 */
@Composable
fun rememberOneCollapsingTopBarState(
    expandable: Boolean = true,
    expandedHeight: Dp = OneTheme.dimens.expandedTopBarHeight,
    collapsedHeight: Dp = OneTheme.dimens.collapsedTopBarHeight,
    initialCollapsed: Boolean = false,
): OneCollapsingTopBarState {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val maxOffsetPx = remember(expandable, expandedHeight, collapsedHeight, density) {
        if (!expandable) 0f
        else with(density) { (expandedHeight - collapsedHeight).coerceAtLeast(0.dp).toPx() }
    }
    return rememberSaveable(
        maxOffsetPx,
        density.density,
        saver = OneCollapsingTopBarState.saver(
            maxOffsetPx = maxOffsetPx,
            scope = scope,
            density = density.density,
        ),
    ) {
        OneCollapsingTopBarState(
            maxOffsetPx = maxOffsetPx,
            scope = scope,
            initialCollapsed = initialCollapsed || !expandable,
            density = density.density,
        )
    }
}

/**
 * One UI 9 signature circular `48.dp` floating icon button (used for Back / single top actions).
 */
@Composable
fun OneFloatingIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    floating: Boolean = true,
    enabled: Boolean = true,
    contentDescription: String? = null,
    contentColor: Color = OneTheme.colors.iconPrimary,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    icon: @Composable () -> Unit,
) {
    val size = OneTheme.dimens.floatingToolbarButtonSize
    val pressMod = Modifier
        .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.92f)
        .clip(CircleShape)
        .clickable(
            enabled = enabled,
            role = Role.Button,
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            onClick = onClick,
        )

    if (floating) {
        OneFloatingSurface(
            modifier = modifier.size(size),
            shape = CircleShape,
            contentColor = contentColor,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(pressMod),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }
    } else {
        Box(
            modifier = modifier
                .size(size)
                .then(pressMod),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                icon()
            }
        }
    }
}

/**
 * One UI 9 capsule floating action pill (`48.dp` height) grouping 1 or more top bar action icons.
 */
@Composable
fun OneFloatingActionPill(
    modifier: Modifier = Modifier,
    floating: Boolean = true,
    contentColor: Color = OneTheme.colors.iconPrimary,
    content: @Composable RowScope.() -> Unit,
) {
    val height = OneTheme.dimens.floatingToolbarButtonSize
    if (floating) {
        OneFloatingSurface(
            modifier = modifier.height(height),
            shape = CircleShape,
            contentColor = contentColor,
        ) {
            Row(
                modifier = Modifier
                    .height(height)
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                content = content,
            )
        }
    } else {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                modifier = modifier
                    .height(height)
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                content = content,
            )
        }
    }
}

/**
 * Standard icon button designed to sit inside [OneScaffold]'s `actions` or [OneFloatingActionPill].
 */
@Composable
fun OneTopBarAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    icon: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .onePressableScale(interactionSource = interactionSource, enabled = enabled, pressedScale = 0.90f)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

/**
 * One UI 9 root screen scaffold featuring:
 * - Optional One UI collapsing large header with reachability-friendly action row & 50% snap
 * - One UI 9 scroll-reactive floating back circle (`48.dp`) and floating action pill
 * - Smooth top-edge gradient fade when scrolling content under the status bar
 * - Floating bottom bar & snackbar/toast slots
 *
 * Pass the provided [PaddingValues] to your scrollable container (`LazyColumn(contentPadding = it)`
 * or `Column(Modifier.verticalScroll(...).padding(it))`) so content starts cleanly below the header
 * and clears any floating bottom bar.
 */
@Composable
fun OneScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    collapsedTitle: String = title,
    expandable: Boolean = true,
    topBarStyle: OneTopBarStyle = OneTopBarStyle.FloatingOnScroll,
    topBarState: OneCollapsingTopBarState = rememberOneCollapsingTopBarState(expandable = expandable),
    onNavigateBack: (() -> Unit)? = null,
    navigationBackContentDescription: String = "Navigate up",
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    containerColor: Color = OneTheme.colors.background,
    headerTitleColor: Color = OneTheme.colors.headerTitle,
    headerContainerColor: Color = containerColor,
    enableEdgeFade: Boolean = true,
    bottomBarReservedHeight: Dp = if (bottomBar != null) 76.dp else 0.dp,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
    scrollChromeState: OneScrollChromeState = rememberOneScrollChromeState(behavior = bottomBarBehavior),
    hideTopBarOnFastDownScroll: Boolean = false,
    onGoToTop: (() -> Unit)? = null,
    goToTopContentDescription: String = "先頭へ戻る",
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = OneTheme.colors
    val typography = OneTheme.typography
    val dimens = OneTheme.dimens
    val density = LocalDensity.current

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val collapsedBarHeight = dimens.collapsedTopBarHeight
    val expandedBarHeight = if (expandable) dimens.expandedTopBarHeight else collapsedBarHeight
    val currentHeaderHeightDp = with(density) {
        (expandedBarHeight.toPx() + topBarState.heightOffset).coerceAtLeast(collapsedBarHeight.toPx()).toDp()
    }

    val collapseFraction = topBarState.collapsedFraction
    val floatStartPx = with(density) { 2.dp.toPx() }
    val titleFadeEndPx = with(density) { 16.dp.toPx() }
    val floatFullPx = with(density) { 26.dp.toPx() }
    val scrollTitleFade = if (topBarStyle == OneTopBarStyle.FloatingOnScroll && collapseFraction >= 0.99f) {
        ((topBarState.contentScrollOffset - floatStartPx) / (titleFadeEndPx - floatStartPx)).coerceIn(0f, 1f)
    } else {
        0f
    }
    val floatingProgress = if (topBarStyle == OneTopBarStyle.FloatingOnScroll && collapseFraction >= 0.99f) {
        ((topBarState.contentScrollOffset - floatStartPx) / (floatFullPx - floatStartPx)).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Large title fades out between 0%..55% collapse; compact title fades in 50%..100%
    // and dissolves immediately with scroll (2..16dp) before scrolled cards reach the top bar.
    val largeTitleAlpha = (1f - (collapseFraction / 0.55f)).coerceIn(0f, 1f)
    val compactTitleBaseAlpha = if (!expandable) 1f else ((collapseFraction - 0.50f) / 0.50f).coerceIn(0f, 1f)
    val compactTitleAlpha = compactTitleBaseAlpha * (1f - scrollTitleFade)
    val compactTitleTranslationY = -with(density) { 8.dp.toPx() } * scrollTitleFade

    val topPaddingForContent = statusBarTop + currentHeaderHeightDp
    val bottomPaddingForContent = navBarBottom + bottomBarReservedHeight + 16.dp
    var measuredBottomBarHeightPx by remember { mutableIntStateOf(0) }
    val isChromeHidden = scrollChromeState.isBottomBarHidden
    val topChromeVisible = !(
        hideTopBarOnFastDownScroll &&
            topBarStyle == OneTopBarStyle.FloatingOnScroll &&
            isChromeHidden
        )
    val topChromeAlpha by animateFloatAsState(
        targetValue = if (topChromeVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (topChromeVisible) 220 else 140,
            easing = OneMotion.EaseOut,
        ),
        label = "oneTopChromeAlpha",
    )

    val backdropState = rememberOneBackdropState()
    val backdropController = LocalOneBackdropController.current
    val blurActive = rememberOneBlurActive()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .nestedScroll(topBarState.nestedScrollConnection)
            .oneObserveScrollChrome(scrollChromeState),
    ) {
        // Main scrollable content layer (captured for real-time backdrop blur on floating chrome)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .oneBlurBackdropCapture(
                    state = backdropState,
                    enabled = blurActive,
                    registerOnController = backdropController,
                ),
        ) {
            CompositionLocalProvider(LocalOneBackdrop provides null) {
                content(
                    PaddingValues(
                        top = topPaddingForContent,
                        bottom = bottomPaddingForContent,
                    ),
                )
            }
        }

        CompositionLocalProvider(
            LocalOneBackdrop provides (if (blurActive) backdropState else null),
        ) {
        // Top edge gradient fade (One UI 9 signature dissolve under status bar when scrolled)
        if (enableEdgeFade && topBarStyle == OneTopBarStyle.FloatingOnScroll) {
            val fadeAlpha = (
                if (expandable) {
                    (collapseFraction * 0.4f + floatingProgress * 0.6f).coerceIn(0f, 1f)
                } else {
                    floatingProgress
                }
                ) * topChromeAlpha
            if (fadeAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(statusBarTop + dimens.topEdgeFadeHeight + 24.dp)
                        .align(Alignment.TopCenter)
                        .graphicsLayer { alpha = fadeAlpha }
                        .background(
                            Brush.verticalGradient(
                                0.0f to containerColor,
                                0.42f to containerColor.copy(alpha = 0.92f),
                                0.74f to containerColor.copy(alpha = 0.42f),
                                1.0f to Color.Transparent,
                            ),
                        ),
                )
            }
        }

        // Solid background behind top bar when not floating (or Pinned style)
        val solidHeaderAlpha = if (topBarStyle == OneTopBarStyle.Pinned) 1f else (1f - floatingProgress)
        if (solidHeaderAlpha > 0.01f && headerContainerColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarTop + currentHeaderHeightDp)
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = solidHeaderAlpha }
                    .background(headerContainerColor),
            )
        }

        // Expanded large title area (centered, upper ~35% of screen for one-handed reachability)
        if (expandable && largeTitleAlpha > 0.01f) {
            val largeAreaHeight = (currentHeaderHeightDp - collapsedBarHeight).coerceAtLeast(0.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop)
                    .height(largeAreaHeight)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        alpha = largeTitleAlpha
                        val scale = 1f - 0.06f * (1f - largeTitleAlpha)
                        scaleX = scale
                        scaleY = scale
                        translationY = -12.dp.toPx() * (1f - largeTitleAlpha)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        style = typography.displayTitle,
                        color = headerTitleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (!subtitle.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            style = typography.displaySubtitle,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Compact / Floating Toolbar Row (sits at bottom of collapsing header, pins under status bar)
        val toolbarTopOffset = statusBarTop + (currentHeaderHeightDp - collapsedBarHeight).coerceAtLeast(0.dp)
        val hasBack = onNavigateBack != null || navigationIcon != null
        val isFloatingNow = floatingProgress > 0.35f

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = toolbarTopOffset)
                .height(collapsedBarHeight)
                .padding(horizontal = dimens.floatingToolbarHorizontalMargin)
                .align(Alignment.TopCenter)
                .graphicsLayer { alpha = topChromeAlpha },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Back button or custom navigation icon (transforms into 48dp floating circle on scroll)
            if (hasBack) {
                val navContent: @Composable () -> Unit = navigationIcon ?: {
                    Icon(
                        imageVector = OneIcons.Back,
                        contentDescription = navigationBackContentDescription,
                        modifier = Modifier.size(24.dp),
                    )
                }
                if (onNavigateBack != null) {
                    OneFloatingIconButton(
                        onClick = onNavigateBack,
                        floating = isFloatingNow,
                        contentColor = headerTitleColor,
                        icon = navContent,
                    )
                } else {
                    if (isFloatingNow) {
                        OneFloatingSurface(
                            modifier = Modifier.size(dimens.floatingToolbarButtonSize),
                            shape = CircleShape,
                            contentColor = headerTitleColor,
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                navContent()
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(dimens.floatingToolbarButtonSize),
                            contentAlignment = Alignment.Center,
                        ) {
                            CompositionLocalProvider(LocalContentColor provides headerTitleColor) {
                                navContent()
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Center-Left: Compact title (visible when collapsed & not dissolved into floating mode)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        alpha = compactTitleAlpha
                        translationY = compactTitleTranslationY
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                if (compactTitleAlpha > 0.01f) {
                    Column {
                        Text(
                            text = collapsedTitle,
                            style = typography.topBarTitle,
                            color = headerTitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                        if (!expandable && !subtitle.isNullOrEmpty()) {
                            Text(
                                text = subtitle,
                                style = typography.itemSummary,
                                color = colors.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Right: Action icons (transform into 48dp floating capsule pill on scroll)
            if (actions != null) {
                Spacer(modifier = Modifier.width(6.dp))
                OneFloatingActionPill(
                    floating = isFloatingNow,
                    contentColor = headerTitleColor,
                    content = actions,
                )
            }
        }

        // Floating Action Button slot (above bottom bar)
        if (floatingActionButton != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 16.dp,
                        bottom = navBarBottom + bottomBarReservedHeight + 16.dp,
                    ),
            ) {
                floatingActionButton()
            }
        }

        // Snackbar / Toast slot
        if (snackbarHost != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        horizontal = 20.dp,
                        vertical = navBarBottom + bottomBarReservedHeight + 16.dp,
                    ),
            ) {
                snackbarHost()
            }
        }

        // Bottom Bar slot (tab bar, floating search pill, action bar, etc.) with soft bottom edge fade
        if (bottomBar != null) {
            if (enableEdgeFade) {
                OneScrollChromeVisibility(
                    state = scrollChromeState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(navBarBottom + bottomBarReservedHeight + 20.dp)
                            .background(
                                if (blurActive) {
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.55f to containerColor.copy(alpha = 0.36f),
                                        1.0f to containerColor.copy(alpha = 0.72f),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.50f to containerColor.copy(alpha = 0.65f),
                                        0.85f to containerColor.copy(alpha = 0.94f),
                                        1.0f to containerColor,
                                    )
                                },
                            ),
                    )
                }
            }
            OneScrollChromeVisibility(
                state = scrollChromeState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = navBarBottom + dimens.floatingBottomBarBottomMargin),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            if (size.height > 0) measuredBottomBarHeightPx = size.height
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    bottomBar()
                }
            }
        }

        // Go-To-Top (^) Floating Button (centered 8dp directly above the measured floating bottom bar/search pill)
        if (onGoToTop != null) {
            val activeBottomBarHeight = if (measuredBottomBarHeightPx > 0) {
                with(density) { measuredBottomBarHeightPx.toDp() }
            } else {
                dimens.floatingBottomBarHeight
            }
            val goToTopBottomPadding = if (bottomBar != null) {
                navBarBottom +
                    dimens.floatingBottomBarBottomMargin +
                    activeBottomBarHeight +
                    dimens.goToTopButtonBottomSpacing
            } else {
                navBarBottom + 16.dp
            }
            OneGoToTopButton(
                visible = scrollChromeState.isGoToTopVisible,
                onClick = {
                    scrollChromeState.onGoToTopTriggered()
                    onGoToTop()
                },
                contentDescription = goToTopContentDescription,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = goToTopBottomPadding),
            )
        }
        }
    }
}
