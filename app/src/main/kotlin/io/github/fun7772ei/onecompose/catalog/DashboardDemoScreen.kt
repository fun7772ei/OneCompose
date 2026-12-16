package io.github.fun7772ei.onecompose.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsBike
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneFab
import io.github.fun7772ei.onecompose.control.OneFabStyle
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneDrawerDottedDivider
import io.github.fun7772ei.onecompose.navigation.OneDrawerExpandableSection
import io.github.fun7772ei.onecompose.navigation.OneDrawerItem
import io.github.fun7772ei.onecompose.navigation.OneFloatingBottomBar
import io.github.fun7772ei.onecompose.navigation.OneNavItem
import io.github.fun7772ei.onecompose.navigation.OneNavigationDrawer
import io.github.fun7772ei.onecompose.scaffold.OneFloatingIconButton
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneTopBarAction
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneDismissibleBanner
import io.github.fun7772ei.onecompose.surface.OneDivider
import io.github.fun7772ei.onecompose.surface.OneMetricRow
import io.github.fun7772ei.onecompose.surface.OnePageIndicator
import io.github.fun7772ei.onecompose.surface.OneQuickActionGridCard
import io.github.fun7772ei.onecompose.surface.OneQuickActionItem
import io.github.fun7772ei.onecompose.surface.OneSectionHeaderAction
import io.github.fun7772ei.onecompose.surface.OneStatTileData
import io.github.fun7772ei.onecompose.surface.OneStatTileGrid
import io.github.fun7772ei.onecompose.surface.OneStatusHeroCard
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * Showcases cross-app One UI 9 dashboard patterns audited from Device Care, My Files,
 * Reminder, Calendar (Floating Drawer), Samsung Health (Split Bottom Bar + Detached FAB),
 * SmartThings, and Samsung Members.
 */
@Composable
fun DashboardDemoScreen(
    onNavigateBack: () -> Unit,
    initialDrawerOpen: Boolean = false,
) {
    var drawerOpen by rememberSaveable { mutableStateOf(initialDrawerOpen) }
    var drawerSelection by rememberSaveable { mutableStateOf("month") }
    var drawerAccountExpanded by rememberSaveable { mutableStateOf(true) }
    var bannerVisible by rememberSaveable { mutableStateOf(true) }
    var bottomTab by rememberSaveable { mutableIntStateOf(0) }
    var optimized by rememberSaveable { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }

    val colors = OneTheme.colors
    val iconCircleBg = if (OneTheme.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    OneNavigationDrawer(
        isOpen = drawerOpen,
        onDismiss = { drawerOpen = false },
        headerContent = {
            Text(
                text = "OneCompose",
                style = OneTheme.typography.cardTitle,
                color = colors.textPrimary,
            )
        },
        headerAction = {
            OneTopBarAction(onClick = {
                drawerOpen = false
                toast = "ドロワー設定を開きます"
            }) {
                Icon(Icons.Outlined.Settings, contentDescription = "設定", modifier = Modifier.size(22.dp))
            }
        },
        footerContent = {
            OneTonalButton(
                text = "カテゴリを管理",
                small = true,
                onClick = {
                    drawerOpen = false
                    toast = "カテゴリ管理"
                },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        drawerContent = {
            OneDrawerItem(
                label = "年",
                selected = drawerSelection == "year",
                icon = Icons.Outlined.CalendarMonth,
                onClick = { drawerSelection = "year"; drawerOpen = false },
            )
            OneDrawerItem(
                label = "月",
                selected = drawerSelection == "month",
                icon = Icons.Outlined.CalendarMonth,
                onClick = { drawerSelection = "month"; drawerOpen = false },
            )
            OneDrawerItem(
                label = "予定",
                selected = drawerSelection == "agenda",
                icon = Icons.AutoMirrored.Outlined.EventNote,
                trailingCount = "9",
                onClick = { drawerSelection = "agenda"; drawerOpen = false },
            )
            OneDrawerDottedDivider()
            OneDrawerExpandableSection(
                title = "マイデバイス",
                expanded = drawerAccountExpanded,
                onToggle = { drawerAccountExpanded = !drawerAccountExpanded },
                subtitle = "ローカルデータ同期",
            ) {
                OneDrawerItem(
                    label = "標準グループ",
                    selected = drawerSelection == "local",
                    onClick = { drawerSelection = "local"; drawerOpen = false },
                )
                OneDrawerItem(
                    label = "ワークスペース",
                    selected = drawerSelection == "work",
                    onClick = { drawerSelection = "work"; drawerOpen = false },
                )
            }
            OneDrawerDottedDivider()
            OneDrawerItem(
                label = "カタログへ戻る",
                selected = false,
                icon = OneIcons.Back,
                onClick = {
                    drawerOpen = false
                    onNavigateBack()
                },
            )
        },
    ) {
        val scrollState = rememberScrollState()
        val topBarState = rememberOneCollapsingTopBarState(expandable = false)
        val scope = rememberCoroutineScope()

        OneScaffold(
            title = "ダッシュボード",
            subtitle = "デバイスケア・Health・Reminder 統合デモ",
            expandable = false,
            topBarState = topBarState,
            onGoToTop = {
                scope.launch {
                    scrollState.animateScrollTo(0)
                    topBarState.animateTo(collapsed = false)
                }
            },
            navigationIcon = {
                OneFloatingIconButton(
                    onClick = { drawerOpen = true },
                    floating = false,
                    contentColor = colors.headerTitle,
                ) {
                    Icon(OneIcons.Menu, contentDescription = "ドロワーを開く", modifier = Modifier.size(24.dp))
                }
            },
            actions = {
                OneTopBarAction(onClick = onNavigateBack) {
                    Icon(OneIcons.Close, contentDescription = "閉じる", modifier = Modifier.size(22.dp))
                }
            },
            bottomBar = {
                OneFloatingBottomBar(
                    items = listOf(
                        OneNavItem("home", "ホーム", Icons.Outlined.Home, Icons.Rounded.Home),
                        OneNavItem("fit", "フィットネス", Icons.Outlined.FitnessCenter, Icons.Rounded.FitnessCenter),
                    ),
                    selectedIndex = bottomTab,
                    onSelect = { bottomTab = it },
                    showLabels = true,
                    useAccentSelection = false,
                    trailingAction = {
                        OneFab(
                            icon = Icons.Outlined.QrCodeScanner,
                            contentDescription = "クイックスキャン",
                            style = OneFabStyle.Surface,
                            onClick = { toast = "分離フローティング円ボタンをタップ" },
                        )
                    },
                )
            },
            snackbarHost = {
                toast?.let {
                    OneToastBanner(message = it, actionLabel = "OK", onActionClick = { toast = null })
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
                // 1. Device Care Hero Status Card
                OneStatusHeroCard(
                    statusTitle = if (optimized) "最高" else "良い",
                    description = if (optimized) {
                        "システムは最適な状態です。"
                    } else {
                        "[今すぐ最適化]でメモリの空き容量を確保できます。"
                    },
                    statusColor = colors.primary,
                    actionLabel = if (optimized) "再チェック" else "今すぐ最適化",
                    onActionClick = { optimized = !optimized },
                )

                // 2. Dismissible Banner Card (SmartThings / Samsung Members style)
                if (bannerVisible) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OneDismissibleBanner(
                            title = "お知らせ",
                            message = "右上の × ボタンで閉じられる One UI 9 共通の案内バナーカードです。",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Campaign,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(26.dp),
                                )
                            },
                            onDismiss = { bannerVisible = false },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OnePageIndicator(pageCount = 3, currentPage = bottomTab)
                    }
                }

                // 3. Reminder 3-Column Stat Tile Grid
                OneStatTileGrid(
                    columns = 3,
                    tiles = listOf(
                        OneStatTileData("today", "今日", "0", Icons.Outlined.CalendarMonth, Color(0xFFFF6B6B)),
                        OneStatTileData("sched", "期限設定済み", "2", Icons.Outlined.Schedule, Color(0xFF4D96FF)),
                        OneStatTileData("star", "重要", "1", Icons.Outlined.Star, Color(0xFFFFC93C)),
                        OneStatTileData("place", "場所", "0", Icons.Outlined.LocationOn, Color(0xFF2CC5B4)),
                        OneStatTileData("no_alert", "通知なし", "4", Icons.Outlined.NotificationsOff, Color(0xFF8B6BFF)),
                        OneStatTileData("done", "完了済み", "9", Icons.Outlined.CheckCircle, Color(0xFF8E8E93)),
                    ),
                    onTileClick = { toast = "${it.label}: ${it.count}件" },
                )

                // 4. Device Care Metrics Card (12dp thick capsule progress bars)
                OneCard(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
                    OneMetricRow(
                        label = "バッテリー",
                        primaryValue = "84%",
                        detailValue = "残り1日と1時間",
                        progress = 0.84f,
                        icon = Icons.Outlined.BatteryStd,
                    )
                    OneDivider()
                    OneMetricRow(
                        label = "ストレージ",
                        primaryValue = "82%使用",
                        detailValue = "421.3GB / 512GB",
                        progress = 0.82f,
                        icon = Icons.Outlined.Storage,
                    )
                    OneDivider()
                    OneMetricRow(
                        label = "メモリ",
                        primaryValue = if (optimized) "44%使用" else "55%使用",
                        detailValue = if (optimized) "5.3GB / 12GB" else "6.7GB / 12GB",
                        progress = if (optimized) 0.44f else 0.55f,
                        icon = Icons.Outlined.Memory,
                    )
                }

                // 5. My Files 2-Column Category Grid Card
                Column {
                    OneSectionHeaderAction(
                        title = "カテゴリ（マイファイル風）",
                        showChevron = true,
                        showBadgeDot = true,
                        onActionClick = { toast = "カテゴリ一覧" },
                    )
                    OneQuickActionGridCard(
                        columns = 2,
                        items = listOf(
                            OneQuickActionItem("dl", "ダウンロード", Icons.Outlined.Download, Color(0xFF1DB985), iconCircleBg),
                            OneQuickActionItem("doc", "ドキュメント", Icons.Outlined.Description, Color(0xFFE0B462), iconCircleBg),
                            OneQuickActionItem("img", "画像", Icons.Outlined.Image, Color(0xFFE45787), iconCircleBg),
                            OneQuickActionItem("aud", "オーディオ", Icons.Outlined.AudioFile, Color(0xFF7B8BFF), iconCircleBg),
                            OneQuickActionItem("vid", "動画", Icons.Outlined.VideoLibrary, Color(0xFF9C5CFF), iconCircleBg),
                            OneQuickActionItem("apk", "フォルダ", Icons.Outlined.Folder, Color(0xFF3FB87F), iconCircleBg),
                        ),
                        onItemClick = { toast = "${it.label} を選択" },
                    )
                }

                // 6. Samsung Health 4-Column Quick Action Card
                OneQuickActionGridCard(
                    title = "エクササイズ（Samsung Health 風）",
                    columns = 4,
                    verticalLayout = true,
                    items = listOf(
                        OneQuickActionItem("walk", "ウォーキング", Icons.AutoMirrored.Outlined.DirectionsWalk, Color.White, Color(0xFF459A4B)),
                        OneQuickActionItem("run", "ランニング", Icons.AutoMirrored.Outlined.DirectionsRun, Color.White, Color(0xFF758B21)),
                        OneQuickActionItem("bike", "サイクリング", Icons.AutoMirrored.Outlined.DirectionsBike, Color.White, Color(0xFFD66341)),
                        OneQuickActionItem("more", "その他", OneIcons.Menu, Color.White, Color(0xFF636368)),
                    ),
                    onItemClick = { toast = "${it.label} を開始" },
                )
            }
        }
    }
}
