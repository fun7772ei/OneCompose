package io.github.fun7772ei.onecompose.catalog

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneBadge
import io.github.fun7772ei.onecompose.control.OneCircleButton
import io.github.fun7772ei.onecompose.control.OneCircularProgressIndicator
import io.github.fun7772ei.onecompose.control.OneDestructiveButton
import io.github.fun7772ei.onecompose.control.OneDotProgressIndicator
import io.github.fun7772ei.onecompose.control.OneExtendedFab
import io.github.fun7772ei.onecompose.control.OneFab
import io.github.fun7772ei.onecompose.control.OneFabStyle
import io.github.fun7772ei.onecompose.control.OneLinearProgressIndicator
import io.github.fun7772ei.onecompose.control.OneOutlinedButton
import io.github.fun7772ei.onecompose.control.OnePrimaryButton
import io.github.fun7772ei.onecompose.control.OneTextButton
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.settings.OneSettingsCheckboxItem
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsRadioItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSliderItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSplitSwitchItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSwitchItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneSectionHeader
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlsTabScreen(
    bottomBar: @Composable () -> Unit,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
) {
    var sw1 by rememberSaveable { mutableStateOf(true) }
    var sw2 by rememberSaveable { mutableStateOf(false) }
    var splitSw by rememberSaveable { mutableStateOf(true) }
    var radioChoice by rememberSaveable { mutableIntStateOf(0) }
    var cb1 by rememberSaveable { mutableStateOf(true) }
    var cb2 by rememberSaveable { mutableStateOf(false) }
    var brightness by rememberSaveable { mutableFloatStateOf(0.65f) }
    var stepLevel by rememberSaveable { mutableFloatStateOf(3f) }
    var clickCount by rememberSaveable { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = true)
    val scope = rememberCoroutineScope()

    OneScaffold(
        title = "コントロール",
        subtitle = "スイッチ・ラジオ・正円チェック・スライダー・ボタン",
        collapsedTitle = "部品",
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(OneTheme.dimens.cardGroupSpacing),
        ) {
            // Switches
            OneSettingsGroup(title = "スイッチ（実測 34×20dp）") {
                item("sw1") {
                    OneSettingsSwitchItem(
                        title = "標準スイッチ（ON）",
                        summary = "行全体をタップして切り替えられます",
                        checked = sw1,
                        onCheckedChange = { sw1 = it },
                    )
                }
                item("sw2") {
                    OneSettingsSwitchItem(
                        title = "標準スイッチ（OFF）",
                        checked = sw2,
                        onCheckedChange = { sw2 = it },
                    )
                }
                item("split") {
                    OneSettingsSplitSwitchItem(
                        title = "分割スイッチ（詳細 + ON/OFF）",
                        summary = if (splitSw) "最適化（タップ回数: $clickCount）" else "OFF",
                        checked = splitSw,
                        onCheckedChange = { splitSw = it },
                        onClick = { clickCount++ },
                    )
                }
                item("disabled") {
                    OneSettingsSwitchItem(
                        title = "無効状態のスイッチ",
                        checked = true,
                        enabled = false,
                        onCheckedChange = {},
                    )
                }
            }

            // Sliders
            OneSettingsGroup(title = "スライダー（実測 14dp カプセルバー）") {
                item("brightness") {
                    OneSettingsSliderItem(
                        title = "明るさ（警告ゾーン付き）",
                        value = brightness,
                        valueLabel = "${(brightness * 100).roundToInt()}%",
                        warningThreshold = 0.85f,
                        onValueChange = { brightness = it },
                        leadingIcon = {
                            Icon(Icons.Outlined.WbSunny, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                    )
                }
                item("steps") {
                    OneSettingsSliderItem(
                        title = "ステップ刻み（5段階）",
                        value = stepLevel,
                        valueRange = 1f..5f,
                        steps = 3,
                        valueLabel = "レベル ${stepLevel.roundToInt()}",
                        onValueChange = { stepLevel = it },
                    )
                }
            }

            // Radio buttons
            OneSettingsGroup(
                title = "ラジオボタン（単一選択）",
                modifier = Modifier.selectableGroup(),
            ) {
                listOf("最適化（最大 120Hz）", "標準（60Hz）", "省電力モード").forEachIndexed { idx, label ->
                    item("radio_$idx") {
                        OneSettingsRadioItem(
                            title = label,
                            selected = radioChoice == idx,
                            onClick = { radioChoice = idx },
                        )
                    }
                }
            }

            // Circular checkboxes
            OneSettingsGroup(title = "正円チェックボックス（One UI 固有）") {
                item("cb1") {
                    OneSettingsCheckboxItem(
                        title = "選択済みアイテム",
                        summary = "正円アウトライン＋チェックマーク描画アニメーション",
                        checked = cb1,
                        onCheckedChange = { cb1 = it },
                    )
                }
                item("cb2") {
                    OneSettingsCheckboxItem(
                        title = "未選択アイテム",
                        checked = cb2,
                        onCheckedChange = { cb2 = it },
                    )
                }
            }

            // Buttons & Circle buttons
            Column(modifier = Modifier.fillMaxWidth()) {
                OneSectionHeader("ボタン＆押し込みアニメーション")
                OneCard(
                    modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OnePrimaryButton(text = "プライマリ", onClick = { clickCount++ })
                        OneTonalButton(text = "トーナル", onClick = { clickCount++ })
                        OneOutlinedButton(text = "アウトライン", onClick = { clickCount++ })
                        OneTextButton(text = "テキスト", onClick = { clickCount++ })
                        OneDestructiveButton(text = "削除", onClick = { clickCount++ })
                        OneDestructiveButton(text = "ソフト削除", filled = false, onClick = { clickCount++ })
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OneCircleButton(
                            onClick = { clickCount = 0 },
                            size = 86.dp,
                            containerColor = OneTheme.colors.tonalContainer,
                            contentColor = OneTheme.colors.onTonalContainer,
                        ) {
                            Text("リセット")
                        }
                        OneCircleButton(
                            onClick = { clickCount++ },
                            size = 86.dp,
                        ) {
                            Text("開始")
                        }
                    }
                }
            }

            // Progress & Badges
            Column(modifier = Modifier.fillMaxWidth()) {
                OneSectionHeader("インジケーター＆バッジ")
                OneCard(
                    modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OneDotProgressIndicator(size = 40.dp)
                        OneCircularProgressIndicator(progress = brightness, size = 40.dp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OneBadge(text = null)
                            OneBadge(text = "3")
                            OneBadge(text = "N", containerColor = OneTheme.colors.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OneLinearProgressIndicator(progress = brightness)
                }
            }

            // One UI 9 Circular FABs & Extended FAB (Notes / Voice Recorder / Interpreter)
            Column(modifier = Modifier.fillMaxWidth()) {
                OneSectionHeader("フローティングアクションボタン（実測 56dp 正円）")
                OneCard(
                    modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OneFab(
                            icon = Icons.Outlined.Edit,
                            contentDescription = "新規作成",
                            style = OneFabStyle.Surface,
                            onClick = { clickCount++ },
                        )
                        OneFab(
                            icon = OneIcons.Add,
                            contentDescription = "追加",
                            style = OneFabStyle.Primary,
                            onClick = { clickCount++ },
                        )
                        OneFab(
                            icon = Icons.Outlined.Mic,
                            contentDescription = "録音",
                            style = OneFabStyle.Destructive,
                            onClick = { clickCount++ },
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        OneExtendedFab(
                            text = "新規メモを作成",
                            icon = Icons.Outlined.Edit,
                            onClick = { clickCount++ },
                        )
                    }
                }
            }
        }
    }
}
