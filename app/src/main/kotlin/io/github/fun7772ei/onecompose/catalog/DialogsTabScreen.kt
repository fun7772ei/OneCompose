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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneSearchBar
import io.github.fun7772ei.onecompose.control.OneTextField
import io.github.fun7772ei.onecompose.dialog.OneBottomSheet
import io.github.fun7772ei.onecompose.dialog.OneChoice
import io.github.fun7772ei.onecompose.dialog.OneChoiceDialog
import io.github.fun7772ei.onecompose.dialog.OneDialog
import io.github.fun7772ei.onecompose.dialog.OneDialogAction
import io.github.fun7772ei.onecompose.dialog.OnePopupMenu
import io.github.fun7772ei.onecompose.dialog.OnePopupMenuItem
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneMainTabs
import io.github.fun7772ei.onecompose.navigation.OneSubTabs
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneSectionHeader
import io.github.fun7772ei.onecompose.theme.OneTheme

@Composable
fun DialogsTabScreen(
    bottomBar: @Composable () -> Unit,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
) {
    var showThreeButtonDialog by rememberSaveable { mutableStateOf(false) }
    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var showInputDialog by rememberSaveable { mutableStateOf(false) }
    var showChoiceDialog by rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var sortOption by rememberSaveable { mutableStateOf("アラーム時刻") }
    var timeoutChoice by rememberSaveable { mutableStateOf("1分") }
    var inputText by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var subTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var mainTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var toastText by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = true)
    val scope = rememberCoroutineScope()

    OneScaffold(
        title = "ダイアログ＆タブ",
        subtitle = "下寄せダイアログ・ポップアップ・検索バー・タブ",
        collapsedTitle = "ダイアログ",
        expandable = true,
        topBarState = topBarState,
        bottomBarBehavior = bottomBarBehavior,
        onGoToTop = {
            scope.launch {
                scrollState.animateScrollTo(0)
                topBarState.animateTo(collapsed = false)
            }
        },
        bottomBar = bottomBar,
        snackbarHost = {
            toastText?.let { msg ->
                OneToastBanner(
                    message = msg,
                    actionLabel = "OK",
                    onActionClick = { toastText = null },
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
            // Search bar preview
            Box(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
                OneSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "検索",
                )
            }

            // Dialog triggers
            OneSettingsGroup(title = "下寄せダイアログ（OneDialog）") {
                item("3btn") {
                    OneSettingsItem(
                        title = "3ボタン下寄せダイアログ",
                        summary = "キャンセル | 破棄 | 保存（縦区切り線付き）",
                        summaryHighlight = false,
                        onClick = { showThreeButtonDialog = true },
                    )
                }
                item("2btn") {
                    OneSettingsItem(
                        title = "破壊的確認ダイアログ",
                        summary = "キャンセル | 削除（赤アクセント）",
                        summaryHighlight = false,
                        onClick = { showConfirmDialog = true },
                    )
                }
                item("choice") {
                    OneSettingsItem(
                        title = "単一選択ダイアログ（画面のタイムアウト）",
                        summary = timeoutChoice,
                        onClick = { showChoiceDialog = true },
                    )
                }
                item("input") {
                    OneSettingsItem(
                        title = "テキスト入力ダイアログ",
                        summary = inputText.ifEmpty { "未入力" },
                        onClick = { showInputDialog = true },
                    )
                }
                item("sheet") {
                    OneSettingsItem(
                        title = "ボトムシート（Samsung Find 風）",
                        summary = "ドラッグハンドル・左右 10dp マージン・26dp 角丸",
                        summaryHighlight = false,
                        onClick = { showBottomSheet = true },
                    )
                }
            }

            // Popup menu & toast
            OneSettingsGroup(title = "ポップアップメニュー＆トースト") {
                item("popup") {
                    Box {
                        OneSettingsItem(
                            title = "並べ替えメニュー（選択チェック付き）",
                            summary = sortOption,
                            onClick = { showSortMenu = true },
                        )
                        OnePopupMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            alignEnd = true,
                        ) {
                            listOf("アラーム時刻", "作成日", "カスタム").forEach { option ->
                                OnePopupMenuItem(
                                    text = option,
                                    selected = sortOption == option,
                                    onClick = {
                                        sortOption = option
                                        showSortMenu = false
                                    },
                                )
                            }
                        }
                    }
                }
                item("toast") {
                    OneSettingsItem(
                        title = "OneToastBanner を表示",
                        summary = "電卓のクリップボード通知風ピルバナー",
                        summaryHighlight = false,
                        onClick = { toastText = "設定をクリップボードにコピーしました。" },
                    )
                }
            }

            // SubTabs & MainTabs preview
            Column(modifier = Modifier.fillMaxWidth()) {
                OneSectionHeader("タブ（OneSubTabs / OneMainTabs）")
                OneCard(
                    modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    OneSubTabs(
                        tabs = listOf("質量", "データ", "速度", "時間", "チップ", "長さ", "面積"),
                        selectedIndex = subTabIndex,
                        onSelect = { subTabIndex = it },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OneMainTabs(
                        tabs = listOf("すべて", "お気に入り", "最近"),
                        selectedIndex = mainTabIndex,
                        onSelect = { mainTabIndex = it },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "サブタブ: #$subTabIndex / メインタブ: #$mainTabIndex",
                        style = OneTheme.typography.itemSummary,
                        color = OneTheme.colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }

    if (showThreeButtonDialog) {
        OneDialog(
            onDismissRequest = { showThreeButtonDialog = false },
            message = "変更を保存または破棄しますか？",
            actions = listOf(
                OneDialogAction("キャンセル", onClick = { showThreeButtonDialog = false }),
                OneDialogAction("破棄", onClick = {
                    showThreeButtonDialog = false
                    toastText = "変更を破棄しました"
                }),
                OneDialogAction("保存", emphasized = true, onClick = {
                    showThreeButtonDialog = false
                    toastText = "変更を保存しました"
                }),
            ),
        )
    }

    if (showConfirmDialog) {
        OneDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = "選択した項目を削除しますか？",
            message = "この操作は取り消せません。データは端末から完全に削除されます。",
            dismissLabel = "キャンセル",
            confirmLabel = "削除",
            confirmDestructive = true,
            onConfirm = {
                showConfirmDialog = false
                toastText = "削除しました"
            },
        )
    }

    if (showChoiceDialog) {
        OneChoiceDialog(
            title = "画面のタイムアウト",
            choices = listOf(
                OneChoice("15秒", "15秒"),
                OneChoice("30秒", "30秒"),
                OneChoice("1分", "1分", "バッテリー消費と利便性のバランス"),
                OneChoice("2分", "2分"),
                OneChoice("5分", "5分"),
            ),
            selectedValue = timeoutChoice,
            onSelect = {
                timeoutChoice = it
                showChoiceDialog = false
            },
            onDismissRequest = { showChoiceDialog = false },
            dismissLabel = "キャンセル",
        )
    }

    if (showInputDialog) {
        var draft by remember(showInputDialog) { mutableStateOf(inputText) }
        OneDialog(
            onDismissRequest = { showInputDialog = false },
            title = "アラーム名を入力",
            dismissLabel = "キャンセル",
            confirmLabel = "保存",
            onConfirm = {
                inputText = draft
                showInputDialog = false
            },
        ) {
            OneTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = "アラーム名",
                supportingText = "One UI 標準のアンダーライン入力",
            )
        }
    }

    if (showBottomSheet) {
        OneBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            title = "デバイス",
        ) {
            OneSettingsGroup {
                item("this_phone") {
                    OneSettingsItem(
                        title = "この端末",
                        summary = "オンライン・現在地更新済み",
                        onClick = { showBottomSheet = false },
                    )
                }
                item("buds") {
                    OneSettingsItem(
                        title = "Galaxy Buds",
                        summary = "バッテリー 92%",
                        summaryHighlight = false,
                        onClick = { showBottomSheet = false },
                    )
                }
            }
        }
    }
}
