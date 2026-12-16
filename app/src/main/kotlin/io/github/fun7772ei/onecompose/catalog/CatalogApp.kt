package io.github.fun7772ei.onecompose.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.fun7772ei.onecompose.navigation.OneFloatingBottomBar
import io.github.fun7772ei.onecompose.navigation.OneNavItem
import io.github.fun7772ei.onecompose.navigation.OnePredictiveBackHost
import io.github.fun7772ei.onecompose.navigation.OneTransitions
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior

enum class CatalogSubScreen {
    None,
    DeviceManagerDemo,
    DisplaySettingsDemo,
    SelectionModeDemo,
    SearchAndTabsDemo,
    DashboardDemo,
    DrawerDemo,
    LockWidgetDemo,
    GalleryScrollDemo,
    AboutDemo,
}

@Composable
fun CatalogApp(
    initialScreen: String,
    themeMode: CatalogThemeMode,
    onThemeModeChange: (CatalogThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    fontMode: CatalogFontMode,
    onFontModeChange: (CatalogFontMode) -> Unit,
    blurEnabled: Boolean,
    onBlurEnabledChange: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsEnabledChange: (Boolean) -> Unit,
) {
    val startTab = when (initialScreen) {
        "controls" -> 1
        "dialogs" -> 2
        "settings" -> 3
        else -> 0
    }
    val startSub = when (initialScreen) {
        "devicemanager", "device" -> CatalogSubScreen.DeviceManagerDemo
        "display" -> CatalogSubScreen.DisplaySettingsDemo
        "selection" -> CatalogSubScreen.SelectionModeDemo
        "search" -> CatalogSubScreen.SearchAndTabsDemo
        "dashboard" -> CatalogSubScreen.DashboardDemo
        "drawer" -> CatalogSubScreen.DrawerDemo
        "lockwidget" -> CatalogSubScreen.LockWidgetDemo
        "gallery" -> CatalogSubScreen.GalleryScrollDemo
        "about" -> CatalogSubScreen.AboutDemo
        else -> CatalogSubScreen.None
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(startTab) }
    var subScreen by rememberSaveable { mutableStateOf(startSub) }
    var showNavLabels by rememberSaveable { mutableStateOf(true) }
    var hideBottomBarOnFastScroll by rememberSaveable { mutableStateOf(true) }
    val bottomBarBehavior = if (hideBottomBarOnFastScroll) {
        OneBottomBarBehavior.HideOnFastDownScroll
    } else {
        OneBottomBarBehavior.AlwaysVisible
    }

    val navItems = remember {
        listOf(
            OneNavItem("home", "ホーム", Icons.Outlined.Home, Icons.Rounded.Home),
            OneNavItem("controls", "部品", Icons.Outlined.Tune, Icons.Rounded.Tune, showBadgeDot = true),
            OneNavItem("dialogs", "ダイアログ", Icons.Outlined.Layers, Icons.Rounded.Layers),
            OneNavItem("settings", "設定", Icons.Outlined.Settings, Icons.Rounded.Settings, badgeText = "9"),
        )
    }

    val bottomBar: @Composable () -> Unit = {
        OneFloatingBottomBar(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            showLabels = showNavLabels,
        )
    }

    OnePredictiveBackHost(
        current = subScreen,
        root = CatalogSubScreen.None,
        onBack = { subScreen = CatalogSubScreen.None },
    ) { activeSub ->
        when (activeSub) {
            CatalogSubScreen.DeviceManagerDemo -> DeviceManagerDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.DisplaySettingsDemo -> DisplaySettingsDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
            )

            CatalogSubScreen.SelectionModeDemo -> SelectionModeDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.SearchAndTabsDemo -> SearchAndTabsDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.DashboardDemo -> DashboardDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
                initialDrawerOpen = false,
            )

            CatalogSubScreen.DrawerDemo -> DashboardDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
                initialDrawerOpen = true,
            )

            CatalogSubScreen.LockWidgetDemo -> LockWidgetDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.GalleryScrollDemo -> GalleryScrollDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.AboutDemo -> AboutDemoScreen(
                onNavigateBack = { subScreen = CatalogSubScreen.None },
            )

            CatalogSubScreen.None -> AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { OneTransitions.tabCrossfade() },
                label = "catalogTab",
            ) { tab ->
                when (tab) {
                    0 -> HomeTabScreen(
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        dynamicColor = dynamicColor,
                        onDynamicColorChange = onDynamicColorChange,
                        fontMode = fontMode,
                        onFontModeChange = onFontModeChange,
                        blurEnabled = blurEnabled,
                        onBlurEnabledChange = onBlurEnabledChange,
                        hapticsEnabled = hapticsEnabled,
                        onHapticsEnabledChange = onHapticsEnabledChange,
                        showNavLabels = showNavLabels,
                        onShowNavLabelsChange = { showNavLabels = it },
                        hideBottomBarOnFastScroll = hideBottomBarOnFastScroll,
                        onHideBottomBarOnFastScrollChange = { hideBottomBarOnFastScroll = it },
                        bottomBarBehavior = bottomBarBehavior,
                        onOpenSubScreen = { subScreen = it },
                        bottomBar = bottomBar,
                    )

                    1 -> ControlsTabScreen(
                        bottomBar = bottomBar,
                        bottomBarBehavior = bottomBarBehavior,
                    )

                    2 -> DialogsTabScreen(
                        bottomBar = bottomBar,
                        bottomBarBehavior = bottomBarBehavior,
                    )

                    else -> DisplaySettingsDemoScreen(
                        onNavigateBack = null,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        bottomBar = bottomBar,
                        bottomBarBehavior = bottomBarBehavior,
                    )
                }
            }
        }
    }
}
