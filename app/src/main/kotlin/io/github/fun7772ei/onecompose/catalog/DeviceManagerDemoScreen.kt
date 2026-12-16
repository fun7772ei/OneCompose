package io.github.fun7772ei.onecompose.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.BluetoothSearching
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BluetoothDisabled
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.NoiseControlOff
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.NoiseControlOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.fun7772ei.onecompose.control.OneBandSliderItem
import io.github.fun7772ei.onecompose.control.OnePillGridOption
import io.github.fun7772ei.onecompose.control.OnePillGridSelector
import io.github.fun7772ei.onecompose.control.OnePrimaryButton
import io.github.fun7772ei.onecompose.control.OneSearchBar
import io.github.fun7772ei.onecompose.control.OneSteppedModeOption
import io.github.fun7772ei.onecompose.control.OneSteppedModeSelector
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.control.OneVerticalBandSliders
import io.github.fun7772ei.onecompose.dialog.OneBottomSheet
import io.github.fun7772ei.onecompose.dialog.OneChoice
import io.github.fun7772ei.onecompose.dialog.OneChoiceDialog
import io.github.fun7772ei.onecompose.dialog.OneDialog
import io.github.fun7772ei.onecompose.dialog.OneDialogAction
import io.github.fun7772ei.onecompose.dialog.OnePopupMenu
import io.github.fun7772ei.onecompose.dialog.OnePopupMenuItem
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneBottomAction
import io.github.fun7772ei.onecompose.navigation.OneFloatingActionBar
import io.github.fun7772ei.onecompose.navigation.OnePredictiveBackHost
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneTopBarAction
import io.github.fun7772ei.onecompose.scaffold.OneTopBarStyle
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsItem
import io.github.fun7772ei.onecompose.settings.OneSettingsScreen
import io.github.fun7772ei.onecompose.settings.OneSettingsSliderItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSplitSwitchItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSwitchItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.surface.OneDeviceGaugeItem
import io.github.fun7772ei.onecompose.surface.OneDeviceHeroSection
import io.github.fun7772ei.onecompose.surface.OneDivider
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneMotion
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class DeviceRoute {
    Home,
    AutoSwitch,
    SoundEffects,
    Equalizer,
    Accessibility,
    AboutDevice,
}

@Immutable
private data class EqPresetSpec(
    val id: String,
    val label: String,
    val description: String,
    val bands: List<Float>,
)

private val EqPresets = listOf(
    EqPresetSpec(
        id = "balanced",
        label = "バランス重視",
        description = "低音から高音までフラットで自然なバランスです。",
        bands = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
    ),
    EqPresetSpec(
        id = "bass",
        label = "低音ブースト",
        description = "迫力のある重低音を強調します。",
        bands = listOf(6f, 5f, 4f, 1f, 0f, 0f, 0f, 0f, 0f),
    ),
    EqPresetSpec(
        id = "smooth",
        label = "スムーズ",
        description = "角の取れた聴き疲れしにくいサウンドです。",
        bands = listOf(1f, 2f, 1f, 0f, 0f, -1f, -2f, -2f, -3f),
    ),
    EqPresetSpec(
        id = "dynamic",
        label = "ダイナミック",
        description = "エキサイティングでエネルギッシュです。",
        bands = listOf(2f, 3f, 3f, 0f, -1f, 1f, 3f, 5f, 5f),
    ),
    EqPresetSpec(
        id = "clear",
        label = "クリア",
        description = "ボーカルや中高音の輪郭をくっきりさせます。",
        bands = listOf(-2f, -1f, 0f, 2f, 3f, 4f, 3f, 2f, 1f),
    ),
    EqPresetSpec(
        id = "treble",
        label = "高音ブースト",
        description = "繊細で伸びやかな高音域を引き立てます。",
        bands = listOf(0f, 0f, 0f, 0f, 1f, 2f, 4f, 5f, 6f),
    ),
    EqPresetSpec(
        id = "custom",
        label = "カスタム",
        description = "お好みに合わせて周波数帯域を個別に調整できます。",
        bands = listOf(1f, 2f, 1f, 0f, 0f, 1f, 2f, 3f, 2f),
    ),
)

private val EqBandLabels = listOf("63", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

@Composable
fun DeviceManagerDemoScreen(
    onNavigateBack: () -> Unit,
) {
    val backStack = remember { mutableStateListOf(DeviceRoute.Home) }

    // Shared device companion state (hoisted across sub-screens)
    var selectedMode by rememberSaveable { mutableIntStateOf(0) }
    var modeIntensity by rememberSaveable { mutableFloatStateOf(3f) }
    var mediaControls by rememberSaveable { mutableStateOf(true) }
    var leftHoldEnabled by rememberSaveable { mutableStateOf(true) }
    var rightHoldEnabled by rememberSaveable { mutableStateOf(true) }
    var leftHoldAction by rememberSaveable { mutableStateOf("ノイズコントロールを切り替え") }
    var rightHoldAction by rememberSaveable { mutableStateOf("ノイズコントロールを切り替え") }
    var answerCall by rememberSaveable { mutableStateOf(true) }
    var declineCall by rememberSaveable { mutableStateOf(true) }

    // Auto-switch settings
    var voiceDetect by rememberSaveable { mutableStateOf(false) }
    var sirenDetect by rememberSaveable { mutableStateOf(true) }
    var ambientOnCall by rememberSaveable { mutableStateOf(true) }

    // Sound effects & EQ
    var spatialAudio by rememberSaveable { mutableStateOf(false) }
    var selectedEqPreset by rememberSaveable { mutableIntStateOf(3) } // Dynamic
    var eqBands by remember {
        mutableStateOf(EqPresets[3].bands)
    }
    var normalizeVolume by rememberSaveable { mutableStateOf(false) }
    var adaptiveSoundQuality by rememberSaveable { mutableStateOf(true) }

    // Accessibility
    var soundBalance by rememberSaveable { mutableFloatStateOf(0f) }
    var singleUnitAnc by rememberSaveable { mutableStateOf(true) }
    var hearingAid by rememberSaveable { mutableStateOf(false) }
    var personalProfile by rememberSaveable { mutableStateOf(true) }

    // Device info
    var deviceName by rememberSaveable { mutableStateOf("AuraPods Pro") }

    val pop: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            onNavigateBack()
        }
    }

    OnePredictiveBackHost(
        backStack = backStack.toList(),
        onBack = pop,
    ) { route ->
        when (route) {
            DeviceRoute.Home -> DeviceManagerHomeContent(
                deviceName = deviceName,
                selectedMode = selectedMode,
                onSelectMode = { selectedMode = it },
                modeIntensity = modeIntensity,
                onModeIntensityChange = { modeIntensity = it },
                mediaControls = mediaControls,
                onMediaControlsChange = { mediaControls = it },
                leftHoldEnabled = leftHoldEnabled,
                onLeftHoldEnabledChange = { leftHoldEnabled = it },
                leftHoldAction = leftHoldAction,
                onLeftHoldActionChange = { leftHoldAction = it },
                rightHoldEnabled = rightHoldEnabled,
                onRightHoldEnabledChange = { rightHoldEnabled = it },
                rightHoldAction = rightHoldAction,
                onRightHoldActionChange = { rightHoldAction = it },
                answerCall = answerCall,
                onAnswerCallChange = { answerCall = it },
                declineCall = declineCall,
                onDeclineCallChange = { declineCall = it },
                sirenDetect = sirenDetect,
                ambientOnCall = ambientOnCall,
                onNavigateBack = onNavigateBack,
                onOpenRoute = { backStack.add(it) },
            )

            DeviceRoute.AutoSwitch -> AutoSwitchSettingsContent(
                voiceDetect = voiceDetect,
                onVoiceDetectChange = { voiceDetect = it },
                sirenDetect = sirenDetect,
                onSirenDetectChange = { sirenDetect = it },
                ambientOnCall = ambientOnCall,
                onAmbientOnCallChange = { ambientOnCall = it },
                onNavigateBack = pop,
            )

            DeviceRoute.SoundEffects -> SoundEffectsContent(
                spatialAudio = spatialAudio,
                onSpatialAudioChange = { spatialAudio = it },
                eqSummary = EqPresets[selectedEqPreset].label,
                normalizeVolume = normalizeVolume,
                onNormalizeVolumeChange = { normalizeVolume = it },
                adaptiveSoundQuality = adaptiveSoundQuality,
                onAdaptiveSoundQualityChange = { adaptiveSoundQuality = it },
                onOpenEqualizer = { backStack.add(DeviceRoute.Equalizer) },
                onNavigateBack = pop,
            )

            DeviceRoute.Equalizer -> EqualizerContent(
                selectedPresetIndex = selectedEqPreset,
                bandValues = eqBands,
                onPresetSelect = { idx ->
                    selectedEqPreset = idx
                    if (idx != EqPresets.lastIndex) {
                        eqBands = EqPresets[idx].bands
                    }
                },
                onBandChange = { bandIdx, value ->
                    val updated = eqBands.toMutableList()
                    updated[bandIdx] = value
                    eqBands = updated
                    selectedEqPreset = EqPresets.lastIndex // Custom
                },
                onNavigateBack = pop,
            )

            DeviceRoute.Accessibility -> AccessibilityContent(
                deviceName = deviceName,
                balance = soundBalance,
                onBalanceChange = { soundBalance = it },
                singleUnitAnc = singleUnitAnc,
                onSingleUnitAncChange = { singleUnitAnc = it },
                hearingAid = hearingAid,
                onHearingAidChange = { hearingAid = it },
                personalProfile = personalProfile,
                onPersonalProfileChange = { personalProfile = it },
                onNavigateBack = pop,
            )

            DeviceRoute.AboutDevice -> AboutDeviceContent(
                deviceName = deviceName,
                onRenameDevice = { deviceName = it },
                onNavigateBack = pop,
            )
        }
    }
}

@Composable
private fun DeviceManagerHomeContent(
    deviceName: String,
    selectedMode: Int,
    onSelectMode: (Int) -> Unit,
    modeIntensity: Float,
    onModeIntensityChange: (Float) -> Unit,
    mediaControls: Boolean,
    onMediaControlsChange: (Boolean) -> Unit,
    leftHoldEnabled: Boolean,
    onLeftHoldEnabledChange: (Boolean) -> Unit,
    leftHoldAction: String,
    onLeftHoldActionChange: (String) -> Unit,
    rightHoldEnabled: Boolean,
    onRightHoldEnabledChange: (Boolean) -> Unit,
    rightHoldAction: String,
    onRightHoldActionChange: (String) -> Unit,
    answerCall: Boolean,
    onAnswerCallChange: (Boolean) -> Unit,
    declineCall: Boolean,
    onDeclineCallChange: (Boolean) -> Unit,
    sirenDetect: Boolean,
    ambientOnCall: Boolean,
    onNavigateBack: () -> Unit,
    onOpenRoute: (DeviceRoute) -> Unit,
) {
    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = false)
    val scope = rememberCoroutineScope()
    var menuExpanded by remember { mutableStateOf(false) }
    var editingSide by remember { mutableStateOf<String?>(null) }
    var showFindSheet by rememberSaveable { mutableStateOf(false) }
    var showSearchSheet by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showUnpairDialog by rememberSaveable { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }

    val modes = remember {
        listOf(
            OneSteppedModeOption("off", "OFF", Icons.Outlined.NoiseControlOff, Icons.Rounded.NoiseControlOff),
            OneSteppedModeOption("ambient", "周囲の音", Icons.Outlined.Hearing, Icons.Rounded.Hearing),
            OneSteppedModeOption("adaptive", "最適化", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
            OneSteppedModeOption("anc", "アクティブノイズキャンセリング", Icons.Outlined.GraphicEq, Icons.Rounded.GraphicEq),
        )
    }

    val gauges = remember {
        listOf(
            OneDeviceGaugeItem("buds", "左・右", "100%", 1.0f, Icons.Outlined.Headphones),
            OneDeviceGaugeItem("case", "ケース", "92%", 0.92f, Icons.Outlined.BatteryChargingFull),
        )
    }

    val autoSwitchSummary = when {
        sirenDetect && ambientOnCall -> "サイレンが検出されたときと通話中"
        sirenDetect -> "サイレンが検出されたとき"
        ambientOnCall -> "通話中のみ"
        else -> "OFF"
    }

    OneScaffold(
        title = deviceName,
        expandable = false,
        topBarStyle = OneTopBarStyle.FloatingOnScroll,
        topBarState = topBarState,
        headerContainerColor = Color.Transparent,
        onNavigateBack = onNavigateBack,
        onGoToTop = {
            scope.launch { scrollState.animateScrollTo(0) }
        },
        actions = {
            OneTopBarAction(onClick = { showSearchSheet = true }) {
                Icon(
                    imageVector = OneIcons.Search,
                    contentDescription = "設定を検索",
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
                        text = "音質とエフェクト",
                        onClick = {
                            menuExpanded = false
                            onOpenRoute(DeviceRoute.SoundEffects)
                        },
                    )
                    OnePopupMenuItem(
                        text = "デバイスについて",
                        onClick = {
                            menuExpanded = false
                            onOpenRoute(DeviceRoute.AboutDevice)
                        },
                    )
                }
            }
        },
        bottomBar = {
            OneFloatingActionBar(
                actions = listOf(
                    OneBottomAction("rename", "名前変更", Icons.Outlined.Edit),
                    OneBottomAction("disconnect", "切断", Icons.Outlined.BluetoothDisabled),
                    OneBottomAction("unpair", "登録解除", Icons.Outlined.LinkOff),
                ),
                onActionClick = { action ->
                    when (action.id) {
                        "rename" -> onOpenRoute(DeviceRoute.AboutDevice)
                        "disconnect" -> toast = "$deviceName の接続を一時切断しました（デモ）"
                        "unpair" -> showUnpairDialog = true
                    }
                },
            )
        },
        snackbarHost = {
            toast?.let { msg ->
                OneToastBanner(message = msg, actionLabel = "閉じる", onActionClick = { toast = null })
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(OneTheme.dimens.cardGroupSpacing),
        ) {
            OneDeviceHeroSection(
                topContentPadding = innerPadding.calculateTopPadding(),
                gauges = gauges,
                onGaugeClick = { gauge ->
                    toast = "${gauge.label}: ${gauge.valueText}"
                },
            ) {
                DeviceIllustrationGraphic()
            }

            // Noise control card (Connected mode selector + optional level slider + auto-switch row)
            OneCard(
                modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
            ) {
                OneSteppedModeSelector(
                    options = modes,
                    selectedIndex = selectedMode,
                    onSelect = onSelectMode,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 18.dp),
                )

                AnimatedVisibility(
                    visible = selectedMode == 1 || selectedMode == 3,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column {
                        OneDivider()
                        OneSettingsSliderItem(
                            title = if (selectedMode == 1) "周囲の音量" else "ノイズキャンセリングレベル",
                            value = modeIntensity,
                            valueRange = 1f..5f,
                            steps = 3,
                            valueLabel = "レベル ${modeIntensity.roundToInt()}",
                            onValueChange = onModeIntensityChange,
                        )
                    }
                }

                OneDivider()

                OneSettingsItem(
                    title = "周囲の音に自動切り替え",
                    summary = autoSwitchSummary,
                    onClick = { onOpenRoute(DeviceRoute.AutoSwitch) },
                )
            }

            // Media controls card
            OneSettingsGroup {
                item("media") {
                    OneSettingsSplitSwitchItem(
                        title = "メディアコントロール",
                        summary = "ピンチ・上下にスワイプ",
                        summaryHighlight = false,
                        checked = mediaControls,
                        onCheckedChange = onMediaControlsChange,
                        onClick = { toast = "ピンチで再生/一時停止、上下スワイプで音量調整" },
                    )
                }
            }

            // Pinch & hold group
            OneSettingsGroup(title = "ピンチして長押しによる操作") {
                item("left_hold") {
                    OneSettingsSplitSwitchItem(
                        title = "左",
                        summary = leftHoldAction,
                        checked = leftHoldEnabled,
                        onCheckedChange = onLeftHoldEnabledChange,
                        onClick = { editingSide = "左" },
                    )
                }
                item("right_hold") {
                    OneSettingsSplitSwitchItem(
                        title = "右",
                        summary = rightHoldAction,
                        checked = rightHoldEnabled,
                        onCheckedChange = onRightHoldEnabledChange,
                        onClick = { editingSide = "右" },
                    )
                }
            }

            // Call controls group
            OneSettingsGroup(title = "通話の操作") {
                item("answer") {
                    OneSettingsSwitchItem(
                        title = "通話の応答/終了",
                        summary = "ピンチ",
                        checked = answerCall,
                        onCheckedChange = onAnswerCallChange,
                    )
                }
                item("decline") {
                    OneSettingsSwitchItem(
                        title = "着信拒否",
                        summary = "ピンチして長押し",
                        checked = declineCall,
                        onCheckedChange = onDeclineCallChange,
                    )
                }
            }

            // Sound quality & Effects
            OneSettingsGroup(dividerStartIndent = 56.dp) {
                item("sound_effects") {
                    OneSettingsItem(
                        title = "音質とエフェクト",
                        leadingContent = {
                            Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenRoute(DeviceRoute.SoundEffects) },
                    )
                }
            }

            // Accessibility
            OneSettingsGroup(dividerStartIndent = 56.dp) {
                item("accessibility") {
                    OneSettingsItem(
                        title = "ユーザー補助",
                        leadingContent = {
                            Icon(Icons.Outlined.AccessibilityNew, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenRoute(DeviceRoute.Accessibility) },
                    )
                }
            }

            // Diagnostics / Find / About
            OneSettingsGroup(dividerStartIndent = 56.dp) {
                item("find") {
                    OneSettingsItem(
                        title = "リモート追跡・音を鳴らす",
                        leadingContent = {
                            Icon(Icons.AutoMirrored.Outlined.BluetoothSearching, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { showFindSheet = true },
                    )
                }
                item("about") {
                    OneSettingsItem(
                        title = "デバイスについて",
                        leadingContent = {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(22.dp))
                        },
                        onClick = { onOpenRoute(DeviceRoute.AboutDevice) },
                    )
                }
            }
        }
    }

    if (editingSide != null) {
        val currentAction = if (editingSide == "左") leftHoldAction else rightHoldAction
        OneChoiceDialog(
            title = "${editingSide}のピンチ長押し",
            choices = listOf(
                OneChoice("ノイズコントロールを切り替え", "ノイズコントロールを切り替え"),
                OneChoice("音声アシスタントを起動", "音声アシスタントを起動"),
                OneChoice("音量を調整", "音量を調整"),
                OneChoice("Spotify を再生", "Spotify を再生"),
            ),
            selectedValue = currentAction,
            onSelect = { chosen ->
                if (editingSide == "左") onLeftHoldActionChange(chosen) else onRightHoldActionChange(chosen)
                editingSide = null
            },
            onDismissRequest = { editingSide = null },
            dismissLabel = "キャンセル",
        )
    }

    if (showFindSheet) {
        OneBottomSheet(
            onDismissRequest = { showFindSheet = false },
            floating = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = OneTheme.colors.primary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "$deviceName を探す",
                    style = OneTheme.typography.dialogTitle,
                    color = OneTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Bluetooth 接続範囲内にあるデバイスから徐々に大きくなる音を鳴らします。",
                    style = OneTheme.typography.body,
                    color = OneTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OneTonalButton(
                        text = "閉じる",
                        onClick = { showFindSheet = false },
                        modifier = Modifier.weight(1f),
                    )
                    OnePrimaryButton(
                        text = "音を鳴らす",
                        onClick = {
                            showFindSheet = false
                            toast = "デバイスから確認音を鳴らしています"
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showSearchSheet) {
        val quickTargets = listOf(
            "周囲の音に自動切り替え" to DeviceRoute.AutoSwitch,
            "音質とエフェクト" to DeviceRoute.SoundEffects,
            "イコライザー" to DeviceRoute.Equalizer,
            "ユーザー補助" to DeviceRoute.Accessibility,
            "デバイスについて" to DeviceRoute.AboutDevice,
        ).filter { searchQuery.isBlank() || it.first.contains(searchQuery, ignoreCase = true) }

        OneBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            floating = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                OneSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "$deviceName の設定を検索",
                )
                Spacer(modifier = Modifier.height(12.dp))
                quickTargets.forEach { (label, route) ->
                    OneSettingsItem(
                        title = label,
                        onClick = {
                            showSearchSheet = false
                            onOpenRoute(route)
                        },
                    )
                }
            }
        }
    }

    if (showUnpairDialog) {
        OneDialog(
            onDismissRequest = { showUnpairDialog = false },
            title = "ペアリングを解除しますか？",
            message = "$deviceName との接続情報をこの端末から削除します（デモ表示）。",
            actions = listOf(
                OneDialogAction("キャンセル", onClick = { showUnpairDialog = false }),
                OneDialogAction(
                    label = "解除",
                    destructive = true,
                    onClick = {
                        showUnpairDialog = false
                        toast = "$deviceName のペアリングを解除しました（デモ）"
                    },
                ),
            ),
        )
    }
}

/** Minimal stylized generic wireless audio silhouette rendered purely via Compose Canvas (no external assets). */
@Composable
private fun DeviceIllustrationGraphic() {
    val colors = OneTheme.colors
    val bodyColor = if (colors.isDark) Color(0xFF424745) else Color(0xFF393E3C)
    val stemHighlight = if (colors.isDark) Color(0xFF9EA5A2) else Color(0xFF8C9390)
    val tipColor = if (colors.isDark) Color(0xFF1D201F) else Color(0xFF232625)

    Canvas(modifier = Modifier.size(width = 140.dp, height = 96.dp)) {
        val w = size.width
        val h = size.height

        fun drawUnit(centerX: Float, mirror: Boolean) {
            val dir = if (mirror) -1f else 1f
            // Eartip
            drawCircle(
                color = tipColor,
                radius = 15.dp.toPx(),
                center = Offset(centerX - dir * 10.dp.toPx(), h * 0.30f),
            )
            // Acoustic head
            drawCircle(
                color = bodyColor,
                radius = 18.dp.toPx(),
                center = Offset(centerX + dir * 2.dp.toPx(), h * 0.28f),
            )
            // Metallic blade stem
            val stemWidth = 11.dp.toPx()
            val stemHeight = 52.dp.toPx()
            val stemLeft = centerX + dir * 2.dp.toPx() - stemWidth / 2f
            val stemTop = h * 0.26f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(stemHighlight, bodyColor, stemHighlight.copy(alpha = 0.85f)),
                    startX = stemLeft,
                    endX = stemLeft + stemWidth,
                ),
                topLeft = Offset(stemLeft, stemTop),
                size = Size(stemWidth, stemHeight),
                cornerRadius = CornerRadius(stemWidth / 2f, stemWidth / 2f),
            )
        }

        drawUnit(centerX = w * 0.31f, mirror = false)
        drawUnit(centerX = w * 0.69f, mirror = true)
    }
}

@Composable
private fun AutoSwitchSettingsContent(
    voiceDetect: Boolean,
    onVoiceDetectChange: (Boolean) -> Unit,
    sirenDetect: Boolean,
    onSirenDetectChange: (Boolean) -> Unit,
    ambientOnCall: Boolean,
    onAmbientOnCallChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
) {
    OneSettingsScreen(
        title = "周囲の音に自動切り替え",
        expandable = false,
        onNavigateBack = onNavigateBack,
    ) {
        Text(
            text = "[周囲の音]を自動的に開始するタイミングを選択してください。",
            style = OneTheme.typography.body,
            color = OneTheme.colors.textPrimary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
        )

        OneSettingsGroup(title = "周囲の音の検出") {
            item("voice") {
                OneSettingsSwitchItem(
                    title = "音声の検出",
                    summary = "5秒後、またはユニットをピンチすると終了します。",
                    checked = voiceDetect,
                    onCheckedChange = onVoiceDetectChange,
                )
            }
            item("siren") {
                OneSettingsSwitchItem(
                    title = "サイレンの検出",
                    checked = sirenDetect,
                    onCheckedChange = onSirenDetectChange,
                )
            }
        }

        OneSettingsGroup {
            item("call") {
                OneSettingsSwitchItem(
                    title = "通話中に[周囲の音]を使用",
                    checked = ambientOnCall,
                    onCheckedChange = onAmbientOnCallChange,
                )
            }
        }
    }
}

@Composable
private fun SoundEffectsContent(
    spatialAudio: Boolean,
    onSpatialAudioChange: (Boolean) -> Unit,
    eqSummary: String,
    normalizeVolume: Boolean,
    onNormalizeVolumeChange: (Boolean) -> Unit,
    adaptiveSoundQuality: Boolean,
    onAdaptiveSoundQualityChange: (Boolean) -> Unit,
    onOpenEqualizer: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    var toast by remember { mutableStateOf<String?>(null) }

    OneSettingsScreen(
        title = "音質とエフェクト",
        expandable = false,
        onNavigateBack = onNavigateBack,
        snackbarHost = {
            toast?.let { OneToastBanner(message = it, onActionClick = { toast = null }) }
        },
    ) {
        OneSettingsGroup {
            item("spatial") {
                OneSettingsSplitSwitchItem(
                    title = "360オーディオ",
                    checked = spatialAudio,
                    onCheckedChange = onSpatialAudioChange,
                    onClick = { toast = "臨場感のある立体音響を再生します" },
                )
            }
            item("eq") {
                OneSettingsItem(
                    title = "イコライザー",
                    summary = eqSummary,
                    onClick = onOpenEqualizer,
                )
            }
            item("normalize") {
                OneSettingsSwitchItem(
                    title = "音量を均一化",
                    summary = "メディアを再生中に突然音が大きくなったり、小さくなったりしないようにします。",
                    checked = normalizeVolume,
                    onCheckedChange = onNormalizeVolumeChange,
                )
            }
            item("app_sound") {
                OneSettingsItem(
                    title = "アプリのサウンド設定",
                    onClick = { toast = "アプリ別の出力先設定を開きます" },
                )
            }
        }

        OneSettingsGroup {
            item("adaptive_hq") {
                OneSettingsSwitchItem(
                    title = "音質を最適に調整",
                    summary = "装着状態に応じて音響特性を自動で最適化します。",
                    checked = adaptiveSoundQuality,
                    onCheckedChange = onAdaptiveSoundQualityChange,
                )
            }
        }
    }
}

@Composable
private fun EqualizerContent(
    selectedPresetIndex: Int,
    bandValues: List<Float>,
    onPresetSelect: (Int) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val bands = remember(bandValues) {
        EqBandLabels.mapIndexed { idx, label ->
            OneBandSliderItem(
                id = label,
                label = label,
                value = bandValues.getOrElse(idx) { 0f },
            )
        }
    }
    val presetOptions = remember {
        EqPresets.map { OnePillGridOption(it.id, it.label) }
    }
    val activePreset = EqPresets.getOrElse(selectedPresetIndex) { EqPresets.first() }

    OneSettingsScreen(
        title = "イコライザー",
        expandable = false,
        onNavigateBack = onNavigateBack,
    ) {
        OneCard(
            modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 18.dp),
        ) {
            OneVerticalBandSliders(
                bands = bands,
                onBandValueChange = onBandChange,
                valueRange = -10f..10f,
                steps = 19,
                gridLineCount = 11,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            OnePillGridSelector(
                options = presetOptions,
                selectedIndex = selectedPresetIndex,
                onSelect = onPresetSelect,
                columns = 2,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = activePreset.description,
                style = OneTheme.typography.body,
                color = OneTheme.colors.textPrimary,
            )
        }
    }
}

@Composable
private fun AccessibilityContent(
    deviceName: String,
    balance: Float,
    onBalanceChange: (Float) -> Unit,
    singleUnitAnc: Boolean,
    onSingleUnitAncChange: (Boolean) -> Unit,
    hearingAid: Boolean,
    onHearingAidChange: (Boolean) -> Unit,
    personalProfile: Boolean,
    onPersonalProfileChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
) {
    OneSettingsScreen(
        title = "ユーザー補助",
        expandable = false,
        onNavigateBack = onNavigateBack,
    ) {
        OneSettingsGroup {
            item("balance") {
                OneSettingsSliderItem(
                    title = "左右のサウンドバランス",
                    value = balance,
                    valueRange = -1f..1f,
                    centerValue = 0f,
                    fillTrack = false,
                    showEndpointTicks = true,
                    startLabel = "左",
                    endLabel = "右",
                    onValueChange = onBalanceChange,
                )
            }
        }

        OneSettingsGroup {
            item("single_anc") {
                OneSettingsSwitchItem(
                    title = "片方のユニットでノイズコントロール",
                    checked = singleUnitAnc,
                    onCheckedChange = onSingleUnitAncChange,
                )
            }
        }

        OneSettingsGroup {
            item("hearing_aid") {
                OneSettingsSwitchItem(
                    title = "[周囲の音]の聴覚補助",
                    checked = hearingAid,
                    onCheckedChange = onHearingAidChange,
                )
            }
            item("adapt") {
                OneSettingsSplitSwitchItem(
                    title = "Adapt sound",
                    summary = deviceName,
                    summaryHighlight = true,
                    checked = personalProfile,
                    onCheckedChange = onPersonalProfileChange,
                    onClick = onNavigateBack,
                )
            }
        }
    }
}

@Composable
private fun AboutDeviceContent(
    deviceName: String,
    onRenameDevice: (String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }

    OneSettingsScreen(
        title = "デバイスについて",
        expandable = false,
        onNavigateBack = onNavigateBack,
        snackbarHost = {
            toast?.let { OneToastBanner(message = it, onActionClick = { toast = null }) }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = deviceName,
                style = OneTheme.typography.aboutTitle,
                color = OneTheme.colors.headerTitle,
            )
            Spacer(modifier = Modifier.height(14.dp))
            OneTonalButton(
                text = "名前を変更",
                onClick = { showRenameDialog = true },
            )
            Spacer(modifier = Modifier.height(22.dp))
            DeviceInfoRow("製品名", "AuraPods Pro (Demo)")
            DeviceInfoRow("モデル番号", "OC-AUD40")
            DeviceInfoRow("シリアル番号", "DEMO-0192-8841")
        }

        OneSettingsGroup {
            item("legal") {
                OneSettingsItem(title = "法定情報", onClick = { toast = "オープンソースライセンス等を表示" })
            }
            item("sw") {
                OneSettingsItem(
                    title = "ソフトウェア情報",
                    summary = "ファームウェア: 1.4.2-demo\nケース: 1.2.0-demo",
                    summaryHighlight = false,
                    onClick = { toast = "最新の状態です" },
                )
            }
            item("reset") {
                OneSettingsItem(
                    title = "設定をリセット",
                    onClick = { showResetDialog = true },
                )
            }
        }
    }

    if (showRenameDialog) {
        OneChoiceDialog(
            title = "デバイス名を選択",
            choices = listOf(
                OneChoice("AuraPods Pro", "AuraPods Pro"),
                OneChoice("My Studio Audio", "My Studio Audio"),
                OneChoice("Work Headset", "Work Headset"),
            ),
            selectedValue = deviceName,
            onSelect = {
                onRenameDevice(it)
                showRenameDialog = false
            },
            onDismissRequest = { showRenameDialog = false },
            dismissLabel = "キャンセル",
        )
    }

    if (showResetDialog) {
        OneDialog(
            onDismissRequest = { showResetDialog = false },
            title = "設定をリセットしますか？",
            message = "イコライザーとタッチ操作のカスタマイズが初期状態に戻ります。",
            actions = listOf(
                OneDialogAction("キャンセル", onClick = { showResetDialog = false }),
                OneDialogAction(
                    label = "リセット",
                    destructive = true,
                    onClick = {
                        showResetDialog = false
                        toast = "デバイス設定を初期化しました"
                    },
                ),
            ),
        )
    }
}

@Composable
private fun DeviceInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = OneTheme.typography.body,
            color = OneTheme.colors.textSecondary,
        )
        Text(
            text = value,
            style = OneTheme.typography.body,
            color = OneTheme.colors.primary,
            textAlign = TextAlign.End,
        )
    }
}
