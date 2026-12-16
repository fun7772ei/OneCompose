package io.github.fun7772ei.onecompose.catalog

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.control.OneTonalButton
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetBitmapPreview
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetCanvas
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetPreviewPresets
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetPreviewStyle
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetPreviewTile
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetUpdater
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetWallpaperFrame
import io.github.fun7772ei.onecompose.navigation.OneSegmentedTabs
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import kotlinx.coroutines.launch
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsItem
import io.github.fun7772ei.onecompose.settings.OneSettingsSliderItem
import io.github.fun7772ei.onecompose.surface.OneCard
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlin.math.roundToInt

@Composable
fun LockWidgetDemoScreen(
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    var presetIndex by rememberSaveable { mutableIntStateOf(0) }
    var gaugeProgress by rememberSaveable { mutableFloatStateOf(0.78f) }
    var secondaryProgress by rememberSaveable { mutableFloatStateOf(0.64f) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val presets = OneLockWidgetPreviewPresets.All
    val activeStyle = presets[presetIndex.coerceIn(presets.indices)]

    val gaugePercent = (gaugeProgress * 100f).roundToInt()
    val secondaryPercent = (secondaryProgress * 100f).roundToInt()

    val circularBitmap = remember(context, gaugePercent) {
        OneLockWidgetCanvas.renderCircularGaugeBitmap(
            context = context,
            progress = gaugePercent / 100f,
            secondaryProgress = ((gaugePercent + 12).coerceAtMost(100)) / 100f,
            valueText = "$gaugePercent%",
            label = "SYNC",
        )
    }

    val dualDialBitmap = remember(context, secondaryPercent, gaugePercent) {
        OneLockWidgetCanvas.renderDualDialBitmap(
            context = context,
            leftProgress = secondaryPercent / 100f,
            leftValue = "$secondaryPercent%",
            leftLabel = "CPU",
            rightProgress = gaugePercent / 100f,
            rightValue = "$gaugePercent%",
            rightLabel = "MEM",
        )
    }

    val capsuleBarBitmap = remember(context, gaugePercent) {
        OneLockWidgetCanvas.renderCapsuleBarBitmap(
            context = context,
            title = "デイリー目標",
            valueText = "$gaugePercent%",
            progress = gaugePercent / 100f,
            subtitle = "残り ${100 - gaugePercent}%・18:00 まで",
        )
    }

    val squareInstalled = remember(context, toastMessage) {
        OneLockWidgetUpdater.getInstalledWidgetIds(context, CatalogLockSquareWidgetProvider::class.java).size
    }
    val wideInstalled = remember(context, toastMessage) {
        OneLockWidgetUpdater.getInstalledWidgetIds(context, CatalogLockWideWidgetProvider::class.java).size
    }

    val scrollState = rememberScrollState()
    val topBarState = rememberOneCollapsingTopBarState(expandable = false)
    val scope = rememberCoroutineScope()

    OneScaffold(
        title = "ロック画面ウィジェット",
        subtitle = "One UI 9 Complication / Monotone",
        expandable = false,
        topBarState = topBarState,
        onNavigateBack = onNavigateBack,
        onGoToTop = {
            scope.launch {
                scrollState.animateScrollTo(0)
                topBarState.animateTo(collapsed = false)
            }
        },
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
            // Live lock screen preview with SRC_IN monotone simulation
            OneLockWidgetWallpaperFrame(
                style = activeStyle,
                modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
            ) {
                OneLockWidgetBitmapPreview(
                    bitmap = circularBitmap,
                    size = OneLockWidgetSize.Tiny1x1,
                    tintColor = activeStyle.clockTint,
                    containerColor = activeStyle.containerColor,
                    borderColor = activeStyle.containerBorder,
                    contentDescription = "1x1 円形ゲージプレビュー",
                )
                OneLockWidgetBitmapPreview(
                    bitmap = dualDialBitmap,
                    size = OneLockWidgetSize.Small2x1,
                    tintColor = activeStyle.clockTint,
                    containerColor = activeStyle.containerColor,
                    borderColor = activeStyle.containerBorder,
                    contentDescription = "2x1 デュアルダイヤルプレビュー",
                )
                LockWidgetNativeMetricPreview(
                    size = OneLockWidgetSize.Tiny1x1,
                    style = activeStyle,
                    title = "SCORE",
                    value = "92%",
                    showIcon = true,
                )
            }

            // Clock color & wallpaper simulator selector
            OneCard(
                modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                contentPadding = PaddingValues(16.dp),
            ) {
                Text(
                    text = "壁紙・時計カラーシミュレーション",
                    style = OneTheme.typography.cardTitle,
                    color = OneTheme.colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "One UI の ComplicationWidgetHostView と同じ SRC_IN モノトーンカラーフィルタを適用しています。",
                    style = OneTheme.typography.itemSummary,
                    color = OneTheme.colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OneSegmentedTabs(
                    options = presets.map { it.label },
                    selectedIndex = presetIndex,
                    onSelect = { presetIndex = it },
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(activeStyle.wallpaperTop, activeStyle.wallpaperBottom),
                            ),
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OneLockWidgetBitmapPreview(
                        bitmap = capsuleBarBitmap,
                        size = OneLockWidgetSize.Small2x1,
                        tintColor = activeStyle.clockTint,
                        containerColor = activeStyle.containerColor,
                        borderColor = activeStyle.containerBorder,
                        contentDescription = "2x1 カプセル進捗バー",
                    )
                    LockWidgetNativeMetricPreview(
                        size = OneLockWidgetSize.Small2x1,
                        style = activeStyle,
                        title = "OneCompose",
                        value = "正常稼働中",
                        subtitle = "0x2000 Complication",
                    )
                }
            }

            // Live parameter sliders
            OneSettingsGroup(
                title = "モノトーン Canvas 描画調整",
                footer = "単色＋アルファ差（100% / 78% / 55% / 20%）で描画するため、壁紙が変わっても視認性が崩れません。",
            ) {
                item("primary_slider") {
                    OneSettingsSliderItem(
                        title = "メイン指標（$gaugePercent%）",
                        value = gaugeProgress,
                        onValueChange = { gaugeProgress = it },
                    )
                }
                item("secondary_slider") {
                    OneSettingsSliderItem(
                        title = "サブダイヤル（$secondaryPercent%）",
                        value = secondaryProgress,
                        onValueChange = { secondaryProgress = it },
                    )
                }
            }

            // Installed widget status & live update / config preview
            OneSettingsGroup(
                title = "実機ロック画面ウィジェット",
                footer = "ロック画面を長押し → ウィジェットを追加 →「OneCompose」から 1×1 / 2×1 を配置できます。",
            ) {
                item("status_1x1") {
                    OneSettingsItem(
                        title = "OneCompose ゲージ (1×1 / tiny)",
                        summary = "配置済み: ${squareInstalled}件（targetHost=lock_and_aod, widgetSize=tiny）",
                        onClick = {
                            context.startActivity(
                                Intent(context, CatalogLockWidgetConfigActivity::class.java).putExtra("wide", false),
                            )
                        },
                    )
                }
                item("status_2x1") {
                    OneSettingsItem(
                        title = "OneCompose ステータス (2×1 / small)",
                        summary = "配置済み: ${wideInstalled}件（targetHost=0x2, widgetSize=0x2）",
                        onClick = {
                            context.startActivity(
                                Intent(context, CatalogLockWidgetConfigActivity::class.java).putExtra("wide", true),
                            )
                        },
                    )
                }
                item("refresh_action") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                    ) {
                        OneTonalButton(
                            text = "配置済みウィジェットを再描画",
                            onClick = {
                                val updatedSquare = OneLockWidgetUpdater.requestUpdate(
                                    context,
                                    CatalogLockSquareWidgetProvider::class.java,
                                )
                                val updatedWide = OneLockWidgetUpdater.requestUpdate(
                                    context,
                                    CatalogLockWideWidgetProvider::class.java,
                                )
                                toastMessage = if (updatedSquare || updatedWide) {
                                    "配置済みロック画面ウィジェットへ更新を送信しました"
                                } else {
                                    "ロック画面に未配置です（ロック画面長押しから追加できます）"
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LockWidgetNativeMetricPreview(
    size: OneLockWidgetSize,
    style: OneLockWidgetPreviewStyle,
    title: String,
    value: String,
    subtitle: String? = null,
    progress: Float? = null,
    showIcon: Boolean = false,
) {
    OneLockWidgetPreviewTile(
        size = size,
        tintColor = style.clockTint,
        containerColor = style.containerColor,
        borderColor = style.containerBorder,
    ) {
        if (size == OneLockWidgetSize.Tiny1x1) {
            Column(
                modifier = Modifier.padding(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (showIcon) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = style.clockTint,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Text(
                        text = title,
                        color = style.clockTint.copy(alpha = 0.78f),
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = value,
                    color = style.clockTint,
                    fontSize = if (showIcon) 12.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                if (showIcon) {
                    Text(
                        text = title,
                        color = style.clockTint.copy(alpha = 0.78f),
                        fontSize = 7.5.sp,
                        maxLines = 1,
                    )
                } else if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = style.clockTint.copy(alpha = 0.78f),
                        fontSize = 7.5.sp,
                        maxLines = 1,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        color = style.clockTint.copy(alpha = 0.78f),
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (progress != null) {
                        Text(
                            text = value,
                            color = style.clockTint,
                            fontSize = 11.5.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
                if (progress != null) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(style.clockTint.copy(alpha = 0.24f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(style.clockTint),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = value,
                        color = style.clockTint,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = style.clockTint.copy(alpha = 0.72f),
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
