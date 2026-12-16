package io.github.fun7772ei.onecompose.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.dialog.OneChoice
import io.github.fun7772ei.onecompose.dialog.OneChoiceDialog
import io.github.fun7772ei.onecompose.dialog.OnePopupMenu
import io.github.fun7772ei.onecompose.dialog.OnePopupMenuItem
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneSegmentedTabs
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneTopBarAction
import io.github.fun7772ei.onecompose.scaffold.OneTopBarStyle
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSwitchItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneTheme

@Composable
fun HomeTabScreen(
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
    showNavLabels: Boolean,
    onShowNavLabelsChange: (Boolean) -> Unit,
    hideBottomBarOnFastScroll: Boolean,
    onHideBottomBarOnFastScrollChange: (Boolean) -> Unit,
    bottomBarBehavior: OneBottomBarBehavior,
    onOpenSubScreen: (CatalogSubScreen) -> Unit,
    bottomBar: @Composable () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showFontDialog by rememberSaveable { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var pinnedMode by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = true)
    val scope = rememberCoroutineScope()

    val themeIndex = when (themeMode) {
        CatalogThemeMode.Light -> 0
        CatalogThemeMode.System -> 1
        CatalogThemeMode.Dark -> 2
    }

    OneScaffold(
        title = "OneCompose",
        subtitle = "One UI 9 Jetpack Compose カタログ",
        collapsedTitle = "ホーム",
        expandable = true,
        topBarStyle = if (pinnedMode) OneTopBarStyle.Pinned else OneTopBarStyle.FloatingOnScroll,
        topBarState = topBarState,
        bottomBarBehavior = bottomBarBehavior,
        onGoToTop = {
            scope.launch {
                scrollState.animateScrollTo(0)
                topBarState.animateTo(collapsed = false)
            }
        },
        actions = {
            OneTopBarAction(onClick = { toastMessage = "新規アクションをタップしました" }) {
                Icon(
                    imageVector = OneIcons.Add,
                    contentDescription = "追加",
                    modifier = Modifier.size(24.dp),
                )
            }
            Box {
                OneTopBarAction(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = OneIcons.MoreVert,
                        contentDescription = "他のオプション",
                        modifier = Modifier.size(24.dp),
                    )
                }
                OnePopupMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    OnePopupMenuItem(
                        text = "ライトモード",
                        selected = themeMode == CatalogThemeMode.Light,
                        onClick = {
                            onThemeModeChange(CatalogThemeMode.Light)
                            menuExpanded = false
                        },
                    )
                    OnePopupMenuItem(
                        text = "ダークモード",
                        selected = themeMode == CatalogThemeMode.Dark,
                        onClick = {
                            onThemeModeChange(CatalogThemeMode.Dark)
                            menuExpanded = false
                        },
                    )
                    OnePopupMenuItem(
                        text = "システム設定に従う",
                        selected = themeMode == CatalogThemeMode.System,
                        onClick = {
                            onThemeModeChange(CatalogThemeMode.System)
                            menuExpanded = false
                        },
                    )
                    OnePopupMenuItem(
                        text = "About 画面を見る",
                        onClick = {
                            menuExpanded = false
                            onOpenSubScreen(CatalogSubScreen.AboutDemo)
                        },
                    )
                }
            }
        },
        bottomBar = bottomBar,
        snackbarHost = {
            toastMessage?.let { msg ->
                OneToastBanner(
                    message = msg,
                    actionLabel = "閉じる",
                    onActionClick = { toastMessage = null },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(OneTheme.dimens.cardGroupSpacing),
        ) {
            // Theme quick switcher card
            OneCard(
                modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                contentPadding = PaddingValues(16.dp),
            ) {
                Text(
                    text = "外観テーマ",
                    style = OneTheme.typography.cardTitle,
                    color = OneTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OneSegmentedTabs(
                    options = listOf("ライト", "自動", "ダーク"),
                    selectedIndex = themeIndex,
                    onSelect = { idx ->
                        onThemeModeChange(
                            when (idx) {
                                0 -> CatalogThemeMode.Light
                                2 -> CatalogThemeMode.Dark
                                else -> CatalogThemeMode.System
                            },
                        )
                    },
                )
            }

            // Theme & appearance toggles
            OneSettingsGroup(
                title = "テーマと挙動",
                footer = "Dynamic Color を OFF にすると One UI 定番のブルー＆モノクロ配色になります。",
            ) {
                item("dynamic") {
                    OneSettingsSwitchItem(
                        title = "Dynamic Color（壁紙連動）",
                        summary = if (dynamicColor) "端末のカラーパレットを反映中" else "標準ブルー配色を使用中",
                        checked = dynamicColor,
                        onCheckedChange = onDynamicColorChange,
                    )
                }
                item("font") {
                    OneSettingsItem(
                        title = "カスタムフォント差し替え",
                        summary = when (fontMode) {
                            CatalogFontMode.System -> "端末 One UI / システム標準（同梱なし）"
                            CatalogFontMode.SerifTitles -> "見出しのみ Serif"
                            CatalogFontMode.Monospace -> "全体 Monospace"
                        },
                        onClick = { showFontDialog = true },
                    )
                }
                item("blur") {
                    OneSettingsSwitchItem(
                        title = "リアルタイム背景ぼかし（Blur）",
                        summary = if (blurEnabled) "Android 12+ RenderEffect ぼかし有効" else "不透明フォールバック配色で表示中",
                        checked = blurEnabled,
                        onCheckedChange = onBlurEnabledChange,
                    )
                }
                item("haptics") {
                    OneSettingsSwitchItem(
                        title = "ハプティクスフィードバック（バイブ）",
                        summary = if (hapticsEnabled) "スイッチ・スライダー端/刻み・インデックス連動" else "バイブ無効",
                        checked = hapticsEnabled,
                        onCheckedChange = onHapticsEnabledChange,
                    )
                }
                item("nav_labels") {
                    OneSettingsSwitchItem(
                        title = "下部バーにラベルを表示",
                        summary = "ON（標準）でギャラリー・電話型（アイコン＋ラベル）、OFF で時計型（アイコン専用）",
                        checked = showNavLabels,
                        onCheckedChange = onShowNavLabelsChange,
                    )
                }
                item("topbar_style") {
                    OneSettingsSwitchItem(
                        title = "トップバーを固定表示（Pinned）",
                        summary = "OFF でスクロール時に 48dp フローティングピルへ変化",
                        checked = pinnedMode,
                        onCheckedChange = { pinnedMode = it },
                    )
                }
                item("bottombar_autohide") {
                    OneSettingsSwitchItem(
                        title = "速い下スクロールで下部バーを隠す",
                        summary = "ゆっくりスクロール時は残し、停止で即復帰（ギャラリー実測準拠）",
                        checked = hideBottomBarOnFastScroll,
                        onCheckedChange = onHideBottomBarOnFastScrollChange,
                    )
                }
            }

            // Full-screen template demos (with One UI 9 leading-icon inset dividers!)
            OneSettingsGroup(
                title = "画面テンプレート検証",
                dividerStartIndent = 56.dp,
            ) {
                item("device_manager") {
                    OneSettingsItem(
                        title = "コンパニオン／デバイス管理デモ",
                        summary = "円弧ゲージヒーロー・連結モード切替・9バンドEQ・左右バランス・多段予測型戻る",
                        summaryHighlight = false,
                        badgeText = "NEW",
                        leadingContent = {
                            Icon(Icons.Outlined.Headphones, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.DeviceManagerDemo) },
                    )
                }
                item("gallery") {
                    OneSettingsItem(
                        title = "ギャラリー風スクロール＆^ボタン検証",
                        summary = "速い下フリックで自動非表示・停止で即復帰・40dp Go-To-Top (^)",
                        summaryHighlight = false,
                        badgeText = "NEW",
                        leadingContent = {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.GalleryScrollDemo) },
                    )
                }
                item("lockwidget") {
                    OneSettingsItem(
                        title = "ロック画面ウィジェット（One UI 9）",
                        summary = "1×1 / 2×1 Complication・モノトーン Canvas 描画・実機登録デモ",
                        summaryHighlight = false,
                        badgeText = "NEW",
                        leadingContent = {
                            Icon(Icons.Outlined.LockClock, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.LockWidgetDemo) },
                    )
                }
                item("dashboard") {
                    OneSettingsItem(
                        title = "ダッシュボード＆フローティングドロワー",
                        summary = "デバイスケア・Health・Reminder・マイファイル・ドロワー統合",
                        summaryHighlight = false,
                        leadingContent = {
                            Icon(Icons.Outlined.Dashboard, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.DashboardDemo) },
                    )
                }
                item("display") {
                    OneSettingsItem(
                        title = "ディスプレイ設定サンプル",
                        summary = "スクロール連動フローティング戻る・分割スイッチ・明るさバー",
                        summaryHighlight = false,
                        leadingContent = {
                            Icon(Icons.Outlined.Smartphone, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.DisplaySettingsDemo) },
                    )
                }
                item("selection") {
                    OneSettingsItem(
                        title = "アラーム風リスト＆選択モード",
                        summary = "大見出し折りたたみ・正円チェックボックス・下部アクションバー",
                        summaryHighlight = false,
                        leadingContent = {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.SelectionModeDemo) },
                    )
                }
                item("search") {
                    OneSettingsItem(
                        title = "検索バー＆タブ（SubTabs / MainTabs）",
                        summary = "フローティング検索バー・単位換算風ピルサブタブ",
                        summaryHighlight = false,
                        leadingContent = {
                            Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.SearchAndTabsDemo) },
                    )
                }
                item("about") {
                    OneSettingsItem(
                        title = "OneCompose について（About 画面）",
                        summary = "4ドット回転インジケーター・バージョン・下部 Tonal ボタン",
                        summaryHighlight = false,
                        leadingContent = {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenSubScreen(CatalogSubScreen.AboutDemo) },
                    )
                }
            }
        }
    }

    if (showFontDialog) {
        OneChoiceDialog(
            title = "フォントロールの差し替え",
            choices = listOf(
                OneChoice(CatalogFontMode.System, "端末 / システム標準", "One UI デバイスフォント＋自動フォールバック（独自フォント非同梱）"),
                OneChoice(CatalogFontMode.SerifTitles, "見出しのみ Serif", "display / title のみ差し替え"),
                OneChoice(CatalogFontMode.Monospace, "全体 Monospace", "display / title / body すべて差し替え"),
            ),
            selectedValue = fontMode,
            onSelect = {
                onFontModeChange(it)
                showFontDialog = false
            },
            onDismissRequest = { showFontDialog = false },
            dismissLabel = "キャンセル",
        )
    }
}
