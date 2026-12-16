package io.github.fun7772ei.onecompose.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.about.OneAboutAction
import io.github.fun7772ei.onecompose.about.OneAboutInfo
import io.github.fun7772ei.onecompose.about.OneAboutScreen
import io.github.fun7772ei.onecompose.about.OneAboutUpdateState
import io.github.fun7772ei.onecompose.control.OneCheckbox
import io.github.fun7772ei.onecompose.control.OneChipRow
import io.github.fun7772ei.onecompose.control.OneFilterChip
import io.github.fun7772ei.onecompose.control.OneFloatingSearchPill
import io.github.fun7772ei.onecompose.control.OneIndexScrollBar
import io.github.fun7772ei.onecompose.control.OneInputChip
import io.github.fun7772ei.onecompose.control.OneRadioButton
import io.github.fun7772ei.onecompose.control.OneSearchBar
import io.github.fun7772ei.onecompose.control.OneSuggestionChip
import io.github.fun7772ei.onecompose.control.OneSwitch
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.surface.OneEmptyState
import io.github.fun7772ei.onecompose.surface.OneSectionHeaderAction
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneBottomAction
import io.github.fun7772ei.onecompose.navigation.OneFloatingActionBar
import io.github.fun7772ei.onecompose.navigation.OneFloatingDualActionBar
import io.github.fun7772ei.onecompose.navigation.OneSubTabs
import io.github.fun7772ei.onecompose.navigation.OneTransitions
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneTopBarStyle
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.settings.OneRelatedLink
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsItem
import io.github.fun7772ei.onecompose.settings.OneSettingsMasterSwitch
import io.github.fun7772ei.onecompose.settings.OneSettingsRelatedCard
import io.github.fun7772ei.onecompose.settings.OneSettingsScreen
import io.github.fun7772ei.onecompose.settings.OneSettingsSliderItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSplitSwitchItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSwitchItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneDivider
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme

/**
 * Mirrors Galaxy S25 One UI 9 Display Settings so we can inspect pixel-level visual parity
 * directly side-by-side on real hardware.
 */
@Composable
fun DisplaySettingsDemoScreen(
    onNavigateBack: (() -> Unit)?,
    themeMode: CatalogThemeMode,
    onThemeModeChange: (CatalogThemeMode) -> Unit,
    bottomBar: (@Composable () -> Unit)? = null,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
) {
    var brightness by rememberSaveable { mutableFloatStateOf(0.58f) }
    var adaptiveBrightness by rememberSaveable { mutableStateOf(true) }
    var eyeComfort by rememberSaveable { mutableStateOf(false) }
    var adaptiveColorTone by rememberSaveable { mutableStateOf(true) }
    var edgePanels by rememberSaveable { mutableStateOf(true) }
    var accidentalTouch by rememberSaveable { mutableStateOf(true) }
    var touchSensitivity by rememberSaveable { mutableStateOf(true) }
    var showChargingInfo by rememberSaveable { mutableStateOf(true) }
    var toast by remember { mutableStateOf<String?>(null) }

    val isDarkSelected = OneTheme.isDark

    OneSettingsScreen(
        title = "ディスプレイ",
        expandable = false,
        topBarStyle = OneTopBarStyle.FloatingOnScroll,
        onNavigateBack = onNavigateBack,
        bottomBar = bottomBar,
        bottomBarBehavior = bottomBarBehavior,
        snackbarHost = {
            toast?.let {
                OneToastBanner(message = it, actionLabel = "OK", onActionClick = { toast = null })
            }
        },
    ) {
        // Card 1: Light / Dark preview selector + Schedule
        OneCard(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 14.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ThemePreviewTile(
                    label = "ライト",
                    previewDark = false,
                    selected = !isDarkSelected,
                    onClick = { onThemeModeChange(CatalogThemeMode.Light) },
                )
                ThemePreviewTile(
                    label = "ダーク",
                    previewDark = true,
                    selected = isDarkSelected,
                    onClick = { onThemeModeChange(CatalogThemeMode.Dark) },
                )
            }
            OneDivider()
            OneSettingsItem(
                title = "[ダークモード]のスケジュール",
                onClick = { toast = "スケジュール設定を開きます" },
            )
        }

        // Card 2: Brightness slider + Adaptive brightness switch
        OneSettingsGroup {
            item("brightness") {
                OneSettingsSliderItem(
                    title = "明るさ",
                    value = brightness,
                    warningThreshold = 0.84f,
                    onValueChange = { brightness = it },
                    leadingIcon = {
                        Icon(Icons.Outlined.WbSunny, contentDescription = null, modifier = Modifier.size(22.dp))
                    },
                )
            }
            item("adaptive") {
                OneSettingsSwitchItem(
                    title = "明るさ自動調整",
                    checked = adaptiveBrightness,
                    onCheckedChange = { adaptiveBrightness = it },
                )
            }
        }

        // Card 3: Motion smoothness / Eye comfort split switch / Screen mode
        OneSettingsGroup {
            item("motion") {
                OneSettingsItem(
                    title = "動きの滑らかさ",
                    summary = "最適化",
                    onClick = { toast = "動きの滑らかさ：最適化（120Hz）" },
                )
            }
            item("eye") {
                OneSettingsSplitSwitchItem(
                    title = "目の保護モード",
                    checked = eyeComfort,
                    onCheckedChange = { eyeComfort = it },
                    onClick = { toast = "目の保護モードの詳細設定" },
                )
            }
            item("screen_mode") {
                OneSettingsItem(
                    title = "画面モード",
                    summary = "鮮やか",
                    onClick = { toast = "画面モード：鮮やか" },
                )
            }
        }

        // Card 4: Adaptive color tone with external footer
        OneSettingsGroup(
            footer = "周囲の明るさに応じて色とホワイトバランスを調整します。",
        ) {
            item("tone") {
                OneSettingsSwitchItem(
                    title = "色調を最適化",
                    checked = adaptiveColorTone,
                    onCheckedChange = { adaptiveColorTone = it },
                )
            }
        }

        // Card 5: Font / Zoom / Camera cutout
        OneSettingsGroup {
            item("font") { OneSettingsItem(title = "文字サイズとフォントスタイル", onClick = {}) }
            item("zoom") { OneSettingsItem(title = "画面のズーム", onClick = {}) }
            item("cutout") { OneSettingsItem(title = "カメラ領域", onClick = {}) }
        }

        // Card 6: Screen timeout
        OneSettingsGroup {
            item("timeout") {
                OneSettingsItem(title = "画面のタイムアウト", summary = "1分", onClick = {})
            }
        }

        // Card 7: Easy mode / Edge panels split switch / Navigation bar
        OneSettingsGroup {
            item("easy") { OneSettingsItem(title = "かんたんモード", onClick = {}) }
            item("edge") {
                OneSettingsSplitSwitchItem(
                    title = "エッジパネル",
                    checked = edgePanels,
                    onCheckedChange = { edgePanels = it },
                    onClick = { toast = "エッジパネル詳細" },
                )
            }
            item("navbar") { OneSettingsItem(title = "ナビゲーションバー", onClick = {}) }
        }

        // Card 8: Accidental touch with footer
        OneSettingsGroup(
            footer = "ポケットやバッグの中など、暗い場所でのタッチをブロックします。",
        ) {
            item("accidental") {
                OneSettingsSwitchItem(
                    title = "誤操作を防止",
                    checked = accidentalTouch,
                    onCheckedChange = { accidentalTouch = it },
                )
            }
        }

        // Card 9: Touch sensitivity & Charging info
        OneSettingsGroup(title = "詳細設定") {
            item("sensitivity") {
                OneSettingsSwitchItem(
                    title = "高感度タッチ操作",
                    checked = touchSensitivity,
                    onCheckedChange = { touchSensitivity = it },
                )
            }
            item("charging") {
                OneSettingsSwitchItem(
                    title = "充電情報を表示",
                    checked = showChargingInfo,
                    onCheckedChange = { showChargingInfo = it },
                )
            }
            item("screensaver") { OneSettingsItem(title = "スクリーンセーバー", onClick = {}) }
        }

        // Bottom related links card
        OneSettingsRelatedCard(
            title = "他の機能をお探しですか？",
            links = listOf(
                OneRelatedLink("side_btn", "サイドボタン"),
                OneRelatedLink("language", "言語"),
                OneRelatedLink("accessibility", "視認性向上"),
            ),
            onLinkClick = { toast = "${it.label} を開きます" },
        )
    }
}

@Composable
private fun ThemePreviewTile(
    label: String,
    previewDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val frameBg = if (previewDark) Color(0xFF282B30) else Color(0xFFEAECEF)
    val miniCardBg = if (previewDark) Color(0xFF454952) else Color(0xFFFCFCFC)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        // Miniature phone mockup matching Galaxy Display Settings
        Column(
            modifier = Modifier
                .size(width = 76.dp, height = 148.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(frameBg)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(miniCardBg),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(miniCardBg)
                    .padding(6.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF357CFF)))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF357CFF)))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(miniCardBg)
                    .padding(6.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF2CC5B4)))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF7B61FF)))
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFEB5722)))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(miniCardBg)
                    .padding(6.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF7CD13B)))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = label,
            style = OneTheme.typography.body.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) OneTheme.colors.primary else OneTheme.colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        OneRadioButton(selected = selected, onClick = null)
    }
}

/**
 * Alarm-style list + multi-selection mode demonstrating Collapsing Header, Circular Checkbox,
 * Floating Action Bar, and Dual Action Bar.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SelectionModeDemoScreen(
    onNavigateBack: () -> Unit,
) {
    val alarms = remember {
        mutableStateListOf(
            "06:00" to false,
            "06:30" to false,
            "06:45" to false,
            "07:00" to true,
            "07:10" to false,
            "07:15" to false,
            "07:30" to false,
            "07:45" to true,
            "07:55" to false,
            "08:15" to false,
            "08:30" to false,
            "09:00" to false,
        )
    }
    var selectMode by rememberSaveable { mutableStateOf(false) }
    val selectedIndices = remember { mutableStateListOf(0) }
    var masterEnabled by rememberSaveable { mutableStateOf(true) }
    var toast by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = true)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = selectMode) {
        selectMode = false
    }

    val activeCount = alarms.count { it.second }
    val headerTitle = when {
        selectMode -> "${selectedIndices.size}件選択"
        activeCount == 0 -> "全てのアラームがOFF"
        else -> "${activeCount}件のアラームがON"
    }

    OneScaffold(
        title = headerTitle,
        collapsedTitle = if (selectMode) "${selectedIndices.size}件選択" else "アラーム",
        expandable = true,
        topBarState = topBarState,
        onNavigateBack = onNavigateBack,
        onGoToTop = {
            scope.launch {
                scrollState.animateScrollTo(0)
                topBarState.animateTo(collapsed = false)
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { selectMode = !selectMode }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = if (selectMode) "完了" else "選択",
                    style = OneTheme.typography.button,
                    color = OneTheme.colors.primary,
                )
            }
        },
        bottomBar = {
            AnimatedContent(
                targetState = selectMode,
                transitionSpec = { OneTransitions.tabCrossfade(OneMotion.MultiSelectEnterMs) },
                label = "selectionBottomBar",
            ) { inSelectMode ->
                if (inSelectMode) {
                    OneFloatingActionBar(
                        actions = listOf(
                            OneBottomAction("on", "ON", Icons.Outlined.PowerSettingsNew),
                            OneBottomAction("copy", "コピー", Icons.Outlined.ContentCopy),
                            OneBottomAction("delete", "削除", Icons.Outlined.Delete, destructive = true),
                            OneBottomAction("move", "移動", Icons.AutoMirrored.Outlined.DriveFileMove),
                        ),
                        onActionClick = { act ->
                            toast = "${selectedIndices.size}件に対して「${act.label}」を実行"
                        },
                    )
                } else {
                    OneFloatingDualActionBar(
                        negativeLabel = "キャンセル",
                        onNegativeClick = onNavigateBack,
                        positiveLabel = "保存",
                        onPositiveClick = { toast = "アラーム設定を保存しました" },
                    )
                }
            }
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
            OneSettingsMasterSwitch(
                checked = masterEnabled,
                onCheckedChange = { masterEnabled = it },
                checkedLabel = "アラーム有効",
                uncheckedLabel = "すべてミュート",
            )

            OneCard(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
                alarms.forEachIndexed { index, (time, enabled) ->
                    if (index > 0) OneDivider()
                    val isChecked = selectedIndices.contains(index)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    if (selectMode) {
                                        if (isChecked) selectedIndices.remove(index) else selectedIndices.add(index)
                                    } else {
                                        alarms[index] = time to !enabled
                                    }
                                },
                                onLongClick = {
                                    // combinedClickable fires LocalHapticFeedback(LongPress), routed through OneTheme -> OneHaptics.longPress()
                                    if (!selectMode) {
                                        selectMode = true
                                        if (!selectedIndices.contains(index)) selectedIndices.add(index)
                                    }
                                },
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedVisibility(
                            visible = selectMode,
                            enter = fadeIn(tween(OneMotion.MultiSelectEnterMs, easing = OneMotion.EaseOut)) +
                                expandHorizontally(tween(OneMotion.MultiSelectEnterMs, easing = OneMotion.EaseOut)),
                            exit = fadeOut(tween(140, easing = OneMotion.EaseOut)) +
                                shrinkHorizontally(tween(140, easing = OneMotion.EaseOut)),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OneCheckbox(
                                    checked = isChecked,
                                    onCheckedChange = null,
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = time,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Light,
                                color = if (enabled && masterEnabled) {
                                    OneTheme.colors.textPrimary
                                } else {
                                    OneTheme.colors.textSecondary
                                },
                            )
                            Text(
                                text = "12月16日(水)",
                                style = OneTheme.typography.itemSummary,
                                color = OneTheme.colors.textSecondary,
                            )
                        }
                        if (!selectMode) {
                            OneSwitch(
                                checked = enabled,
                                enabled = masterEnabled,
                                onCheckedChange = { alarms[index] = time to it },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * SearchBar + SubTabs showcase with bottom-docked One UI 9 search bar option.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchAndTabsDemoScreen(
    onNavigateBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var dockBottom by rememberSaveable { mutableStateOf(true) }
    var selectedRegion by rememberSaveable { mutableStateOf("すべて") }
    var searchActive by rememberSaveable { mutableStateOf(false) }
    val recentSearches = remember { mutableStateListOf("ディスプレイ", "リフレッシュレート", "バッテリー", "音声入力") }

    val categories = listOf("すべて", "アジア", "ヨーロッパ", "北米", "オセアニア")
    val sampleCities = listOf(
        Triple("東京", "GMT+9", "アジア"),
        Triple("大阪", "GMT+9", "アジア"),
        Triple("札幌", "GMT+9", "アジア"),
        Triple("福岡", "GMT+9", "アジア"),
        Triple("ソウル", "GMT+9", "アジア"),
        Triple("台北", "GMT+8", "アジア"),
        Triple("シンガポール", "GMT+8", "アジア"),
        Triple("バンコク", "GMT+7", "アジア"),
        Triple("ロンドン", "GMT+0", "ヨーロッパ"),
        Triple("パリ", "GMT+1", "ヨーロッパ"),
        Triple("ベルリン", "GMT+1", "ヨーロッパ"),
        Triple("チューリッヒ", "GMT+1", "ヨーロッパ"),
        Triple("マドリード", "GMT+1", "ヨーロッパ"),
        Triple("ローマ", "GMT+1", "ヨーロッパ"),
        Triple("ニューヨーク", "GMT-5", "北米"),
        Triple("トロント", "GMT-5", "北米"),
        Triple("シカゴ", "GMT-6", "北米"),
        Triple("サンフランシスコ", "GMT-8", "北米"),
        Triple("シドニー", "GMT+11", "オセアニア"),
        Triple("オークランド", "GMT+13", "オセアニア"),
    ).filter { (city, _, region) ->
        (selectedRegion == "すべて" || region == selectedRegion) &&
            (query.isBlank() || city.contains(query, ignoreCase = true))
    }

    val indexLetters = remember { listOf("あ", "か", "さ", "た", "な", "は", "ま", "ら", "A", "L", "N", "T") }
    var selectedIdx by rememberSaveable { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = false)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = searchActive) {
        searchActive = false
    }

    OneScaffold(
        title = "検索・チップ・タブ",
        expandable = false,
        topBarState = topBarState,
        onNavigateBack = onNavigateBack,
        bottomBarBehavior = if (searchActive) {
            OneBottomBarBehavior.AlwaysVisible
        } else {
            OneBottomBarBehavior.HideOnFastDownScroll
        },
        onGoToTop = {
            scope.launch {
                scrollState.animateScrollTo(0)
                topBarState.animateTo(collapsed = false)
            }
        },
        bottomBar = if (dockBottom) {
            {
                AnimatedContent(
                    targetState = searchActive,
                    transitionSpec = { OneTransitions.tabCrossfade(180) },
                    label = "searchBottomBar",
                ) { active ->
                    if (active) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .imePadding()
                                .padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                        ) {
                            OneSearchBar(
                                query = query,
                                onQueryChange = { query = it },
                                placeholder = "何をお探しですか？",
                                trailingContent = {
                                    IconButton(onClick = { query = "東京" }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Outlined.Mic, contentDescription = "音声検索", modifier = Modifier.size(20.dp))
                                    }
                                },
                            )
                        }
                    } else {
                        OneFloatingSearchPill(
                            placeholder = "検索",
                            onClick = { searchActive = true },
                            trailingAction = {
                                IconButton(onClick = { searchActive = true; query = "東京" }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Outlined.Mic, contentDescription = "音声検索", modifier = Modifier.size(20.dp))
                                }
                            },
                        )
                    }
                }
            }
        } else null,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!dockBottom) {
                    Box(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
                        OneSearchBar(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = "都市を検索",
                        )
                    }
                }

                OneSubTabs(
                    tabs = categories,
                    selectedIndex = tabIndex,
                    onSelect = {
                        tabIndex = it
                        selectedRegion = categories[it]
                    },
                )

                // Filter chips (Galaxy Store / Settings style)
                OneChipRow {
                    categories.forEachIndexed { idx, label ->
                        OneFilterChip(
                            label = label,
                            selected = selectedRegion == label,
                            showCheckmark = true,
                            onClick = {
                                selectedRegion = label
                                tabIndex = idx
                            },
                        )
                    }
                }

                // Suggestion chips (Settings Search "最近使用した設定" style)
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "最近使用した項目（サジェストチップ）",
                        style = OneTheme.typography.sectionHeader,
                        color = OneTheme.colors.primary,
                        modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("東京", "ロンドン", "ニューヨーク", "存在しない都市").forEach { item ->
                            OneSuggestionChip(
                                label = item,
                                onClick = {
                                    query = item
                                    searchActive = true
                                },
                            )
                        }
                    }
                }

                // Removable recent search chips inside card (Settings Search "最近の検索" style)
                if (recentSearches.isNotEmpty()) {
                    OneCard(
                        modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                        contentPadding = PaddingValues(bottom = 16.dp, top = 6.dp),
                    ) {
                        OneSectionHeaderAction(
                            title = "最近の検索",
                            actionLabel = "全て消去",
                            onActionClick = { recentSearches.clear() },
                        )
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            recentSearches.toList().forEach { term ->
                                OneInputChip(
                                    label = term,
                                    onClick = { query = term; searchActive = true },
                                    onRemove = { recentSearches.remove(term) },
                                )
                            }
                        }
                    }
                }

                OneSettingsGroup {
                    item("dock") {
                        OneSettingsSwitchItem(
                            title = "検索ピルを下部にフロート配置（One UI 9 式）",
                            checked = dockBottom,
                            onCheckedChange = { dockBottom = it },
                        )
                    }
                }

                if (sampleCities.isEmpty()) {
                    OneCard(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
                        OneEmptyState(
                            icon = OneIcons.Search,
                            title = "検索結果がありません",
                            message = "「$query」に一致する項目は見つかりませんでした。",
                            actionLabel = "検索条件をクリア",
                            onActionClick = {
                                query = ""
                                selectedRegion = "すべて"
                                tabIndex = 0
                            },
                        )
                    }
                } else {
                    OneSettingsGroup(title = "検索結果（${sampleCities.size}件）") {
                        sampleCities.forEach { (city, tz, region) ->
                            item(city) {
                                OneSettingsItem(
                                    title = city,
                                    summary = "$tz ・ $region",
                                    summaryHighlight = false,
                                    onClick = { query = city },
                                )
                            }
                        }
                    }
                }
            }

            // Right-edge One UI vertical index scrollbar
            OneIndexScrollBar(
                sections = indexLetters,
                selectedIndex = selectedIdx,
                onSelectIndex = { idx, _ -> selectedIdx = idx },
                modifier = Modifier.padding(top = 120.dp, bottom = 100.dp),
            )
        }
    }
}

/**
 * Mirrors Galaxy S25 One UI 9 Clock About screen, with interactive state switcher to test
 * Checking (4-dot loader), UpToDate, and UpdateAvailable states.
 */
@Composable
fun AboutDemoScreen(
    onNavigateBack: () -> Unit,
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = UpToDate, 1 = Checking, 2 = UpdateAvailable
    var infoClicked by rememberSaveable { mutableStateOf(false) }

    val updateState = when (mode) {
        1 -> OneAboutUpdateState.Checking()
        2 -> OneAboutUpdateState.UpdateAvailable(
            message = "新しいバージョン（1.1.0）が利用可能です。",
            actionLabel = "更新",
            onUpdateClick = { mode = 1 },
        )
        else -> OneAboutUpdateState.UpToDate("最新バージョンは既にインストールされています。")
    }

    OneAboutScreen(
        info = OneAboutInfo(
            appName = "OneCompose",
            versionText = "バージョン 1.0.0",
            subtitle = if (infoClicked) "アプリ情報アイコン (i) がタップされました" else null,
        ),
        updateState = updateState,
        onNavigateBack = onNavigateBack,
        onAppInfoClick = { infoClicked = !infoClicked },
        actions = listOf(
            OneAboutAction(
                id = "licenses",
                label = "オープンソースライセンス",
                onClick = { mode = (mode + 1) % 3 },
            ),
        ),
        extraContent = {
            Spacer(modifier = Modifier.height(12.dp))
            OneTonalButton(
                text = when (mode) {
                    0 -> "状態切替：更新確認中（4ドット）"
                    1 -> "状態切替：アップデートあり"
                    else -> "状態切替：最新バージョン"
                },
                small = true,
                onClick = { mode = (mode + 1) % 3 },
            )
        },
    )
}
