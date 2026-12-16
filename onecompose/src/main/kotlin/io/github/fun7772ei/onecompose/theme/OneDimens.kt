package io.github.fun7772ei.onecompose.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dimensional tokens measured directly from Galaxy S25 (One UI 9.0, 420 dpi effective density).
 */
@Immutable
data class OneDimens(
    // Grouped cards & lists
    val cardHorizontalMargin: Dp = 10.dp,
    val cardCornerRadius: Dp = 26.dp,
    val cardContentHorizontalPadding: Dp = 18.dp,
    val cardGroupSpacing: Dp = 18.dp,
    val listItemMinHeight: Dp = 52.dp,
    val listItemTwoLineMinHeight: Dp = 62.dp,
    val listItemVerticalPadding: Dp = 12.dp,

    // Dividers
    val dividerThickness: Dp = 1.dp,
    val dividerHorizontalInset: Dp = 16.dp,
    val verticalDividerWidth: Dp = 1.dp,
    val switchVerticalDividerHeight: Dp = 22.dp,
    val dialogButtonDividerHeight: Dp = 16.dp,

    // Section headers & footers (outside cards)
    val sectionHeaderStartPadding: Dp = 28.dp,
    val sectionHeaderEndPadding: Dp = 28.dp,
    val sectionHeaderTopPadding: Dp = 4.dp,
    val sectionHeaderBottomPadding: Dp = 8.dp,
    val groupFooterHorizontalPadding: Dp = 28.dp,
    val groupFooterTopPadding: Dp = 8.dp,

    // Scaffold & Collapsing AppBar
    val collapsedTopBarHeight: Dp = 60.dp,
    val expandedTopBarHeight: Dp = 268.dp,
    val floatingToolbarButtonSize: Dp = 48.dp,
    val floatingToolbarHorizontalMargin: Dp = 12.dp,
    val floatingToolbarTopOffset: Dp = 6.dp,
    val topEdgeFadeHeight: Dp = 56.dp,

    // Floating Bottom Navigation & Action Bars
    val floatingBottomBarHeight: Dp = 56.dp,
    val floatingBottomBarBottomMargin: Dp = 8.dp,
    val floatingBottomBarItemSize: Dp = 48.dp,
    val floatingBottomBarHorizontalPadding: Dp = 4.dp,
    val floatingBottomBarPillInset: Dp = 4.dp,
    val floatingBottomBarIconSize: Dp = 24.dp,
    val floatingBottomBarLabeledPitch: Dp = 72.dp,
    val floatingBottomBarIconOnlyPitch: Dp = 56.dp,
    val floatingBottomBarItemGap: Dp = 8.dp,

    // Go-To-Top (^) Floating Button (measured 105px = 40.0dp diameter, 22px = 8.4dp above tab bar)
    val goToTopButtonSize: Dp = 40.dp,
    val goToTopButtonBottomSpacing: Dp = 8.dp,

    // Controls
    val switchTrackWidth: Dp = 33.dp,
    val switchTrackHeight: Dp = 20.dp,
    val switchThumbDiameter: Dp = 16.dp,
    val radioSize: Dp = 20.dp,
    val checkboxSize: Dp = 20.dp,
    val sliderTrackHeight: Dp = 14.dp,
    val sliderThumbDiameter: Dp = 19.dp,
    val buttonHeight: Dp = 46.dp,
    val buttonSmallHeight: Dp = 36.dp,
    val searchBarHeight: Dp = 52.dp,

    // Companion / Device Manager controls (measured from Galaxy S25 companion UI at 420 dpi)
    val deviceHeroGaugeSize: Dp = 50.dp,
    val deviceHeroGaugeStrokeWidth: Dp = 7.5.dp,
    val steppedModeCircleSize: Dp = 44.dp,
    val steppedModeTrackThickness: Dp = 6.dp,
    val pillGridHeight: Dp = 36.dp,
    val pillGridHorizontalGap: Dp = 18.dp,
    val pillGridVerticalGap: Dp = 10.dp,

    // Dialog & Popup
    val dialogHorizontalMargin: Dp = 10.dp,
    val dialogBottomMargin: Dp = 8.dp,
    val dialogCornerRadius: Dp = 26.dp,
    val dialogContentPadding: Dp = 24.dp,
    val popupMenuCornerRadius: Dp = 26.dp,
    val popupMenuItemHeight: Dp = 44.dp,
    val popupMenuHorizontalPadding: Dp = 24.dp,

    // Responsive max width for tablets / foldables
    val maxContentWidth: Dp = 680.dp,
)
