package io.github.fun7772ei.onecompose.catalog

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetBitmapPreview
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetCanvas
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetDpSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetPreviewPresets
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetProvider
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetTemplates
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetUpdater
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetWallpaperFrame
import io.github.fun7772ei.onecompose.navigation.OneFloatingDualActionBar
import io.github.fun7772ei.onecompose.settings.OneSettingsGroup
import io.github.fun7772ei.onecompose.settings.OneSettingsRadioItem
import io.github.fun7772ei.onecompose.settings.OneSettingsScreen
import io.github.fun7772ei.onecompose.theme.OneTheme

internal object CatalogLockWidgetPrefs {
    private const val PREF_NAME = "catalog_lock_widgets"
    private const val KEY_STYLE_PREFIX = "style_"

    fun getStyle(context: Context, appWidgetId: Int): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt("$KEY_STYLE_PREFIX$appWidgetId", 0)

    fun setStyle(context: Context, appWidgetId: Int, style: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("$KEY_STYLE_PREFIX$appWidgetId", style)
            .apply()
    }
}

private fun createOpenCatalogLockDemoIntent(context: Context, appWidgetId: Int): Intent =
    Intent(context, MainActivity::class.java).apply {
        action = "io.github.fun7772ei.onecompose.catalog.OPEN_LOCK_WIDGET"
        data = Uri.parse("onecompose://catalog/lockwidget/$appWidgetId")
        putExtra("screen", "lockwidget")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

/**
 * 1x1 (tiny) Samsung One UI Lock Screen Complication widget provided by the catalog app.
 */
class CatalogLockSquareWidgetProvider : OneLockWidgetProvider() {

    override val widgetSize: OneLockWidgetSize = OneLockWidgetSize.Tiny1x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        val pendingIntent = createActivityPendingIntent(
            context = context,
            requestCode = 81000 + appWidgetId,
            intent = createOpenCatalogLockDemoIntent(context, appWidgetId),
        )
        return when (CatalogLockWidgetPrefs.getStyle(context, appWidgetId)) {
            1 -> OneLockWidgetTemplates.squareMetric(
                context = context,
                value = "78%",
                label = "SYNC",
                countdownBaseElapsedRealtimeMs = SystemClock.elapsedRealtime() + 45L * 60L * 1000L,
                contentDescription = "同期進捗 78%",
                onClick = pendingIntent,
            )

            2 -> OneLockWidgetTemplates.squareIconMetric(
                context = context,
                iconRes = R.drawable.ic_catalog_lock_bolt,
                value = "92%",
                label = "SCORE",
                contentDescription = "デバイススコア 92%",
                onClick = pendingIntent,
            )

            else -> {
                val bitmap = OneLockWidgetCanvas.renderCircularGaugeBitmap(
                    context = context,
                    sizeDp = sizeDp,
                    progress = 0.78f,
                    secondaryProgress = 0.90f,
                    valueText = "78%",
                    label = "SYNC",
                )
                OneLockWidgetTemplates.graphic(
                    context = context,
                    bitmap = bitmap,
                    contentDescription = "同期ゲージ 78%",
                    onClick = pendingIntent,
                )
            }
        }
    }
}

/**
 * 2x1 (small) Samsung One UI Lock Screen Complication widget provided by the catalog app.
 */
class CatalogLockWideWidgetProvider : OneLockWidgetProvider() {

    override val widgetSize: OneLockWidgetSize = OneLockWidgetSize.Small2x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        val pendingIntent = createActivityPendingIntent(
            context = context,
            requestCode = 82000 + appWidgetId,
            intent = createOpenCatalogLockDemoIntent(context, appWidgetId),
        )
        return when (CatalogLockWidgetPrefs.getStyle(context, appWidgetId)) {
            1 -> {
                val bitmap = OneLockWidgetCanvas.renderCapsuleBarBitmap(
                    context = context,
                    sizeDp = sizeDp,
                    title = "デイリー目標",
                    valueText = "78%",
                    progress = 0.78f,
                    subtitle = "残り 22%・18:00 まで",
                )
                OneLockWidgetTemplates.graphic(
                    context = context,
                    bitmap = bitmap,
                    contentDescription = "デイリー目標 78%",
                    onClick = pendingIntent,
                )
            }

            2 -> OneLockWidgetTemplates.wideProgress(
                context = context,
                title = "進捗",
                valueText = "78%",
                progress = 0.78f,
                subtitle = "次のマイルストーンまで",
                contentDescription = "進捗 78%",
                onClick = pendingIntent,
            )

            3 -> OneLockWidgetTemplates.wideMetric(
                context = context,
                title = "OneCompose",
                value = "正常稼働中",
                subtitle = "One UI 9 ロック画面対応",
                contentDescription = "OneCompose 正常稼働中",
                onClick = pendingIntent,
            )

            else -> {
                val bitmap = OneLockWidgetCanvas.renderDualDialBitmap(
                    context = context,
                    sizeDp = sizeDp,
                    leftProgress = 0.64f,
                    leftValue = "64%",
                    leftLabel = "CPU",
                    rightProgress = 0.82f,
                    rightValue = "82%",
                    rightLabel = "MEM",
                )
                OneLockWidgetTemplates.graphic(
                    context = context,
                    bitmap = bitmap,
                    contentDescription = "CPU 64%, メモリ 82%",
                    onClick = pendingIntent,
                )
            }
        }
    }
}

/**
 * One UI 9 styled `APPWIDGET_CONFIGURE` activity for configuring the catalog lock screen widgets.
 */
class CatalogLockWidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val appWidgetManager = AppWidgetManager.getInstance(this)
        val providerInfo = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetManager.getAppWidgetInfo(appWidgetId)
        } else {
            null
        }
        val isWide = providerInfo?.provider?.className == CatalogLockWideWidgetProvider::class.java.name ||
            intent?.getBooleanExtra("wide", false) == true

        val initialStyle = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            CatalogLockWidgetPrefs.getStyle(this, appWidgetId)
        } else {
            0
        }

        setContent {
            val darkTheme = isSystemInDarkTheme()
            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            var selectedStyle by rememberSaveable { mutableIntStateOf(initialStyle) }
            val context = LocalContext.current
            val previewPreset = OneLockWidgetPreviewPresets.DeepNight

            val options = if (isWide) {
                listOf(
                    "デュアルダイヤル（Canvas）" to "2 指標のリングを 2×1 に並列描画",
                    "カプセル進捗バー（Canvas）" to "タイトル・現在値・進捗バーを一体描画",
                    "プログレスバー（RemoteViews）" to "標準 ProgressBar + モノトーン Drawable",
                    "テキストステータス（RemoteViews）" to "タイトル・主値・補助テキストの 3 段構成",
                )
            } else {
                listOf(
                    "円形ゲージ（Canvas）" to "トラック＋サブ弧＋主弧の 1×1 リング描画",
                    "数値＋カウントダウン（RemoteViews）" to "Chronometer で常時カウントダウン対応",
                    "アイコン＋数値（RemoteViews）" to "単色アイコン＋主値＋小ラベル",
                )
            }

            OneTheme(darkTheme = darkTheme) {
                OneSettingsScreen(
                    title = if (isWide) "2×1 ウィジェット設定" else "1×1 ウィジェット設定",
                    expandable = false,
                    onNavigateBack = { finish() },
                    bottomBar = {
                        OneFloatingDualActionBar(
                            negativeLabel = "キャンセル",
                            positiveLabel = "適用",
                            onNegativeClick = { finish() },
                            onPositiveClick = {
                                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                                    CatalogLockWidgetPrefs.setStyle(this, appWidgetId, selectedStyle)
                                    val providerClass = if (isWide) {
                                        CatalogLockWideWidgetProvider::class.java
                                    } else {
                                        CatalogLockSquareWidgetProvider::class.java
                                    }
                                    OneLockWidgetUpdater.requestUpdate(this, providerClass)
                                    setResult(
                                        RESULT_OK,
                                        Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                                    )
                                }
                                finish()
                            },
                        )
                    },
                ) {
                    OneLockWidgetWallpaperFrame(
                        style = previewPreset,
                        modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin),
                    ) {
                        if (isWide) {
                            when (selectedStyle) {
                                0 -> {
                                    val bmp = remember(context) {
                                        OneLockWidgetCanvas.renderDualDialBitmap(
                                            context = context,
                                            leftProgress = 0.64f,
                                            leftValue = "64%",
                                            leftLabel = "CPU",
                                            rightProgress = 0.82f,
                                            rightValue = "82%",
                                            rightLabel = "MEM",
                                        )
                                    }
                                    OneLockWidgetBitmapPreview(
                                        bitmap = bmp,
                                        size = OneLockWidgetSize.Small2x1,
                                        tintColor = previewPreset.clockTint,
                                        containerColor = previewPreset.containerColor,
                                        borderColor = previewPreset.containerBorder,
                                    )
                                }

                                1 -> {
                                    val bmp = remember(context) {
                                        OneLockWidgetCanvas.renderCapsuleBarBitmap(
                                            context = context,
                                            title = "デイリー目標",
                                            valueText = "78%",
                                            progress = 0.78f,
                                            subtitle = "残り 22%・18:00 まで",
                                        )
                                    }
                                    OneLockWidgetBitmapPreview(
                                        bitmap = bmp,
                                        size = OneLockWidgetSize.Small2x1,
                                        tintColor = previewPreset.clockTint,
                                        containerColor = previewPreset.containerColor,
                                        borderColor = previewPreset.containerBorder,
                                    )
                                }

                                2 -> LockWidgetNativeMetricPreview(
                                    size = OneLockWidgetSize.Small2x1,
                                    style = previewPreset,
                                    title = "進捗",
                                    value = "78%",
                                    progress = 0.78f,
                                    subtitle = "次のマイルストーンまで",
                                )

                                else -> LockWidgetNativeMetricPreview(
                                    size = OneLockWidgetSize.Small2x1,
                                    style = previewPreset,
                                    title = "OneCompose",
                                    value = "正常稼働中",
                                    subtitle = "One UI 9 ロック画面対応",
                                )
                            }
                        } else {
                            when (selectedStyle) {
                                0 -> {
                                    val bmp = remember(context) {
                                        OneLockWidgetCanvas.renderCircularGaugeBitmap(
                                            context = context,
                                            progress = 0.78f,
                                            secondaryProgress = 0.90f,
                                            valueText = "78%",
                                            label = "SYNC",
                                        )
                                    }
                                    OneLockWidgetBitmapPreview(
                                        bitmap = bmp,
                                        size = OneLockWidgetSize.Tiny1x1,
                                        tintColor = previewPreset.clockTint,
                                        containerColor = previewPreset.containerColor,
                                        borderColor = previewPreset.containerBorder,
                                    )
                                }

                                1 -> LockWidgetNativeMetricPreview(
                                    size = OneLockWidgetSize.Tiny1x1,
                                    style = previewPreset,
                                    title = "SYNC",
                                    value = "78%",
                                    subtitle = "45:00",
                                )

                                else -> LockWidgetNativeMetricPreview(
                                    size = OneLockWidgetSize.Tiny1x1,
                                    style = previewPreset,
                                    title = "SCORE",
                                    value = "92%",
                                    showIcon = true,
                                )
                            }
                        }
                    }

                    OneSettingsGroup(
                        title = "表示スタイル",
                        footer = "ロック画面の時計色と壁紙に合わせて One UI が自動でモノトーン着色します。",
                    ) {
                        options.forEachIndexed { idx, (label, summary) ->
                            item("style_$idx") {
                                OneSettingsRadioItem(
                                    title = label,
                                    summary = summary,
                                    selected = selectedStyle == idx,
                                    onClick = { selectedStyle = idx },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
