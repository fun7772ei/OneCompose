# Samsung One UI ロック画面ウィジェット（Complication / Monotone Widget）実装ガイド

このドキュメントは、**サードパーティ製・非プラットフォーム署名の Android アプリから Samsung One UI 標準のロック画面ウィジェット（時計下の 1×1 `tiny` / 2×1 `small` Complication ウィジェット）を実装する**ための技術仕様と、OneCompose を使った最短実装手順をまとめたものです。

AI エージェントや開発者にこのガイドと OneCompose の導入座標を渡せば、新規・既存アプリへ迷わずロック画面ウィジェットを組み込めます。

---

## 0. 動作原理（なぜサードパーティアプリでも動作するのか）

Samsung One UI のロック画面（`com.android.systemui` / `com.samsung.android.app.aodservice` / `com.samsung.android.app.dressroom`）に表示される Complication ウィジェットは、システムアプリ限定のホワイトリスト制ではなく、**OS の `AppWidgetServiceImpl` と `aodservice` が以下の条件を満たす `AppWidgetProvider` を自動認識する仕組み**になっています（Galaxy S25 / Android 17 / One UI 9.0 実機検証済み）。

1. `<receiver>` に **`<meta-data android:name="samsung.appwidget.monotone.info" ... />`** が定義されており、参照先 XML のルート要素名が厳密に **`<samsung-appwidget-info>`** であること。
2. **`widgetCategory`** に **`0x2000`（`8192` = complication）** が設定されること。
   - `samsung.appwidget.monotone.info` を定義し、同一 `<receiver>` にホーム画面向け `colorful.info`（`home = 0x1`）を混在させないことで、Samsung OS 側が自動的に `widgetCategory = 8192` を設定します。
3. **`targetHost`** に **`0x2`（`lock_and_aod`）** のビットが含まれていること（Galaxy Z Flip 等のカバー画面も対象にする場合は `lock_and_aod|cover` = `0x6`）。
4. **`widgetSize`** にロック画面が受け付けるサイズ **`0x1`（`tiny`: 1×1）** または **`0x2`（`small`: 2×1）** が含まれていること。
5. **`widgetStyle`** に **`0x2`（`monotone`）** が含まれていること（`samsung.appwidget.monotone.info` を定義すれば自動で `monotone` 扱いになります）。

> [!NOTE]
> - **Samsung 非公開 API やリフレクションは一切不要**です。標準の `AppWidgetProvider` + `RemoteViews` + 宣言的 XML メタデータのみで構成されるため、非 Samsung 端末（Pixel 等）でも安全にビルド・動作します。
> - 古い One UI の `com.samsung.android.intent.action.REQUEST_SERVICEBOX_REMOTEVIEWS`（ServiceBox / FaceWidget）は現在のロック画面時計下のウィジェット枠では使用されません。

---

## 1. OneCompose が同梱しているリソースと API

OneCompose（`:onecompose`）には以下があらかじめ同梱されているため、利用側アプリは **`attrs.xml` の手書きも、モノトーン用 `RemoteViews` レイアウトの作成も、`SizeF` 解決コードも不要** です（OneCompose 自身の `AndroidManifest.xml` には `<receiver>` を登録していないため、使わないアプリに余計なウィジェットが出ることもありません）。

| 種別 | 名前 | 役割 |
| :--- | :--- | :--- |
| **XML 属性** | `one_lockwidget_attrs.xml` | `targetHost`, `widgetSize`, `widgetStyle`, `allowMultipleSizes`, `initialLayout*`, `previewLayout*`, `monotoneInitialLayout*`, `monotonePreviewLayout*` を自動提供（名前指定 `lock_and_aod` / `tiny`・16 進指定 `0x2` / `0x1` の両対応） |
| **RemoteViews レイアウト** | `@layout/one_lock_widget_square_metric` | 1×1 数値＋任意ラベル＋任意 `Chronometer` カウントダウン |
| | `@layout/one_lock_widget_square_icon_metric` | 1×1 単色アイコン＋主数値＋任意ラベル |
| | `@layout/one_lock_widget_wide_metric` | 2×1 タイトル＋強調値＋補助テキスト／カウントダウン |
| | `@layout/one_lock_widget_wide_progress` | 2×1 タイトル＋値＋モノトーンカプセル `ProgressBar` |
| | `@layout/one_lock_widget_graphic` | 1×1 / 2×1 共用 `Canvas` Bitmap 描画コンテナ |
| **Drawable** | `@drawable/one_lock_widget_progress_bar` | `#48FFFFFF` トラック / `#FFFFFFFF` 進捗の角丸カプセル |
| **Kotlin API** (`io.github.fun7772ei.onecompose.lockwidget`) | `OneLockWidgetProvider` | `onUpdate` / `onAppWidgetOptionsChanged` 統合＋`OPTION_APPWIDGET_SIZES` (`SizeF`) 解決済みベースクラス |
| | `OneLockWidgetTemplates` | 上記 5 レイアウト向けの型安全な `RemoteViews` ビルダー |
| | `OneLockWidgetCanvas` | 透過 `ARGB_8888`＋dp スケール `Canvas` と組み込み描画（円形ゲージ・デュアルダイヤル・カプセルバー） |
| | `OneLockWidgetUpdater` | 配置済みウィジェット ID 取得＆即時再描画トリガー |
| | `OneLockWidgetPreviewTile` / `OneLockWidgetBitmapPreview` / `OneLockWidgetWallpaperFrame` | `APPWIDGET_CONFIGURE` 設定画面やアプリ内プレビューで One UI の `SRC_IN` モノトーン着色を再現する Compose UI |

---

## 2. 最短実装手順（3 ステップ）

> [!IMPORTANT]
> **ホーム画面用ウィジェットとは `<receiver>`（クラスと XML）を必ず分離してください。**
> 同じ `<receiver>` にホーム画面向けの `samsung.appwidget.colorful.info`（`home = 0x1`）を混ぜると、`widgetCategory` が `8192`（Complication）にならずロック画面の一覧に表示されなくなります。

### Step 1: `AndroidManifest.xml` に `<receiver>` を登録する

1×1（正方形 `tiny`）と 2×1（ワイド `small`）を両方提供する場合、別々の `<receiver>` に分けるとロック画面のウィジェット追加画面で分かりやすく並びます。

```xml
<application ...>

    <!-- 1x1 (tiny) ロック画面ウィジェット -->
    <receiver
        android:name=".widget.MyLockSquareWidgetProvider"
        android:exported="true"
        android:label="@string/lock_widget_square_label">
        <intent-filter>
            <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
        </intent-filter>

        <meta-data
            android:name="android.appwidget.provider"
            android:resource="@xml/my_lock_square_info" />

        <meta-data
            android:name="samsung.appwidget.monotone.info"
            android:resource="@xml/my_lock_square_oneui_info" />
    </receiver>

    <!-- 2x1 (small) ロック画面ウィジェット -->
    <receiver
        android:name=".widget.MyLockWideWidgetProvider"
        android:exported="true"
        android:label="@string/lock_widget_wide_label">
        <intent-filter>
            <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
        </intent-filter>

        <meta-data
            android:name="android.appwidget.provider"
            android:resource="@xml/my_lock_wide_info" />

        <meta-data
            android:name="samsung.appwidget.monotone.info"
            android:resource="@xml/my_lock_wide_oneui_info" />
    </receiver>

    <!-- (任意) 配置時・タップ後の設定画面を付ける場合 -->
    <activity
        android:name=".widget.MyLockWidgetConfigActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.appwidget.action.APPWIDGET_CONFIGURE" />
        </intent-filter>
    </activity>

</application>
```

---

### Step 2: `res/xml/` に 2 種類のメタデータ XML を作成する

OneCompose 同梱の `app:*` 属性と `@layout/one_lock_widget_*` をそのまま参照できます（独自レイアウトを使う場合は自アプリの `@layout/...` を指定してください）。

#### 1×1（正方形 / `tiny`）用

**`res/xml/my_lock_square_info.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:description="@string/lock_widget_square_desc"
    android:initialLayout="@layout/one_lock_widget_square_metric"
    android:previewLayout="@layout/one_lock_widget_square_metric"
    android:minWidth="56dp"
    android:minHeight="56dp"
    android:minResizeWidth="56dp"
    android:minResizeHeight="56dp"
    android:targetCellWidth="1"
    android:targetCellHeight="1"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="0x2000"
    app:initialLayoutTiny="@layout/one_lock_widget_square_metric"
    app:previewLayoutTiny="@layout/one_lock_widget_square_metric"
    app:targetHost="lock_and_aod"
    app:widgetSize="tiny"
    app:widgetStyle="monotone" />
```

**`res/xml/my_lock_square_oneui_info.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<samsung-appwidget-info xmlns:app="http://schemas.android.com/apk/res-auto"
    app:allowMultipleSizes="true"
    app:initialLayoutTiny="@layout/one_lock_widget_square_metric"
    app:previewLayoutTiny="@layout/one_lock_widget_square_metric"
    app:targetHost="lock_and_aod"
    app:widgetSize="tiny" />
```

#### 2×1（ワイド / `small`）用

**`res/xml/my_lock_wide_info.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:description="@string/lock_widget_wide_desc"
    android:initialLayout="@layout/one_lock_widget_wide_progress"
    android:previewLayout="@layout/one_lock_widget_wide_progress"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="2"
    android:targetCellHeight="1"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="0x2000"
    app:initialLayoutSmall="@layout/one_lock_widget_wide_progress"
    app:monotonePreviewLayoutSmall="@layout/one_lock_widget_wide_progress"
    app:monotonePreviewLayoutMedium="@layout/one_lock_widget_wide_progress"
    app:targetHost="lock_and_aod"
    app:widgetSize="small"
    app:widgetStyle="monotone" />
```

**`res/xml/my_lock_wide_oneui_info.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<samsung-appwidget-info xmlns:app="http://schemas.android.com/apk/res-auto"
    app:initialLayoutSmall="@layout/one_lock_widget_wide_progress"
    app:previewLayoutSmall="@layout/one_lock_widget_wide_progress"
    app:targetHost="lock_and_aod"
    app:widgetSize="small" />
```

> **オプション**:
> - 設定画面を付ける場合は `<appwidget-provider>` に `android:configure="com.example.app.widget.MyLockWidgetConfigActivity"` と `android:widgetFeatures="reconfigurable"` を追加します。
> - カバー画面（Galaxy Z Flip 等）にも対応させたい場合は `app:targetHost="lock_and_aod|cover"`（または `"0x6"`）を指定します。
> - `*_oneui_info.xml` のルートタグ名は必ず **`<samsung-appwidget-info>`** にしてください。

---

### Step 3: `OneLockWidgetProvider` を継承して描画する（Kotlin）

```kotlin
package com.example.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.app.MainActivity
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetCanvas
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetDpSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetProvider
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetSize
import io.github.fun7772ei.onecompose.lockwidget.OneLockWidgetTemplates

class MyLockSquareWidgetProvider : OneLockWidgetProvider() {

    override val widgetSize: OneLockWidgetSize = OneLockWidgetSize.Tiny1x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.app.action.OPEN_LOCK_WIDGET"
            data = Uri.parse("myapp://widget/lock/$appWidgetId")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val onClick = createActivityPendingIntent(
            context = context,
            requestCode = 80000 + appWidgetId,
            intent = openIntent,
        )

        // 1x1 円形ゲージ（Canvas Bitmap）
        val bitmap = OneLockWidgetCanvas.renderCircularGaugeBitmap(
            context = context,
            sizeDp = sizeDp,
            progress = 0.78f,
            secondaryProgress = 0.90f,
            valueText = "78%",
            label = "SYNC",
        )
        return OneLockWidgetTemplates.graphic(
            context = context,
            bitmap = bitmap,
            contentDescription = "進捗 78%",
            onClick = onClick,
        )
    }
}

class MyLockWideWidgetProvider : OneLockWidgetProvider() {

    override val widgetSize: OneLockWidgetSize = OneLockWidgetSize.Small2x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        // 2x1 デュアルダイヤル（または wideProgress / wideMetric / renderCapsuleBarBitmap）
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
        return OneLockWidgetTemplates.graphic(
            context = context,
            bitmap = bitmap,
            contentDescription = "CPU 64%, メモリ 82%",
        )
    }
}
```

アプリ内の状態が変わったときに即時再描画したい場合は `OneLockWidgetUpdater.requestUpdate(context, MyLockSquareWidgetProvider::class.java)` を呼びます。

---

## 3. モノトーンデザイン＆カスタム描画ルール

One UI の `ComplicationWidgetHostView` は、ロック画面の時計色・壁紙・AOD 状態に合わせて **ウィジェット全体に `SRC_IN` 系のモノトーンカラーフィルタを適用し、角丸のすりガラス背景もホスト側が付与** します。独自レイアウトやカスタム `Canvas` 描画を作る際は、以下を守ってください：

1. **背景は必ず透明にする**: ルートに不透明背景やカード枠を付けないこと（ホスト側の角丸ブラー枠と二重になり、四角く潰れます）。
2. **単色＋アルファ差で階層を作る**:
   - `OneLockWidgetTone.PRIMARY_ALPHA`（`255` = 100%）: 主数値・進捗弧・メインアイコン
   - `OneLockWidgetTone.SECONDARY_ALPHA`（`200` ≈ 78%）: ラベル・タイトル・カウントダウン
   - `OneLockWidgetTone.SUBTLE_ALPHA`（`140` ≈ 55%）: サブ弧・補助線
   - `OneLockWidgetTone.TRACK_ALPHA`（`51` = 20%）: ゲージ／バーの背景トラック
   - `OneLockWidgetCanvas.renderMonotoneBitmap(context, sizeDp) { w, h -> ... }` を使うと、高解像度 `ARGB_8888`・透過背景・dp 座標スケーリング済み `Canvas` 上にそのまま描画できます。
3. **フォント**: XML では `android:fontFamily="sec"`、Canvas では `Typeface.create("sec", ...)` を指定すると Samsung One UI のシステムフォントに揃います（他機種でも安全にフォールバック）。
4. **リアルタイムカウントダウン**: `OneLockWidgetTemplates.squareMetric(..., countdownBaseElapsedRealtimeMs = SystemClock.elapsedRealtime() + remainingMs)` を使うと、アプリを起こさずに `Chronometer` でリアルタイムカウントダウン表示ができます。
5. **実測サイズの目安（Galaxy S25 / 420 dpi）**: 1×1 は約 `61dp × 61dp`、2×1 は約 `137dp × 61dp` です。文字サイズは `7.5sp〜16sp`、外側余白は `5dp〜10dp` 程度に収めると切れずに美しく見えます。

---

## 4. 設定画面（`APPWIDGET_CONFIGURE`）とリアルタイムプレビュー

`OneSettingsScreen` + `OneLockWidgetWallpaperFrame` + `OneLockWidgetBitmapPreview` + `OneFloatingDualActionBar` を組み合わせると、One UI 9 純正と同等のウィジェット設定画面が数分で組めます（完全な実装見本はカタログの `CatalogLockWidgetConfigActivity` を参照してください）。

- `OneLockWidgetBitmapPreview` は `ColorFilter.tint(tintColor, BlendMode.SrcIn)` を適用するため、ダーク壁紙上の白文字・ライト壁紙上の濃色文字など、実際の One UI ホスト着色結果をアプリ内で正確にシミュレーションできます。
- Android 標準の `APPWIDGET_CONFIGURE` 規約どおり、起動直後に `setResult(RESULT_CANCELED)` を設定し、保存時に `OneLockWidgetUpdater.requestUpdate(...)` を呼んでから `setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))` → `finish()` します。

---

## 5. 実機での検証方法とトラブルシューティング

Galaxy 実機へインストール後、`adb` で OS 側の認識状態を即座に確認できます：

```bash
adb shell dumpsys appwidget
```

自分のパッケージ名付近に次の 2 点が出ていれば OS 認識は成功です（OneCompose カタログの Galaxy S25 実測出力例）：

```text
provider ProviderId{..., cmp:ComponentInfo{io.github.fun7772ei.onecompose.catalog/...CatalogLockSquareWidgetProvider}, ...}
  ... widgetCategory=8192 ...
monotoneInfo=Bundle[{allowMultipleSizes=true, previewLayoutTiny=@..., widgetSize=0x1, targetHost=0x2, initialLayoutTiny=@...}]
```

ロック画面に配置した後は `Widgets:` セクションに `host=...pkg:com.android.systemui`、`appWidgetCategory=8192`、`semWidgetStyle=2`、`semHostType=2` が記録されます。

### よくあるハマりポイント

| 症状 | 主な原因と対策 |
| :--- | :--- |
| `dumpsys` に `monotoneInfo=` が出ない | `*_oneui_info.xml` のルートタグが `<samsung-appwidget-info>` になっていない（`<appwidget-provider>` 等にすると失敗）。 |
| `widgetCategory` が `1` のままで `8192` にならない | 同一 `<receiver>` に `samsung.appwidget.colorful.info` を付けていて `home (0x1)` が含まれている。ホーム用とロック画面用の `<receiver>` を分離する。 |
| ロック画面の編集一覧に出ない | `targetHost` に `lock_and_aod`（`0x2`）が入っていない、または `widgetSize` に `tiny`（`0x1`）もしくは `small`（`0x2`）が入っていない。 |
| モノトーンの色が浮く／四角く潰れる | レイアウト背景が透明になっていない、または多色・不透明グラデーションを使っている。単色＋アルファ差（`OneLockWidgetTone`）で描画する。 |
| ビルド時に `Duplicate value for resource 'attr/targetHost'` が出る | 利用側アプリが自前の `samsung_widget_attrs.xml` を持っている場合は自前ファイルを削除して OneCompose 同梱属性を使う。別系統の Samsung View ライブラリ（SESL / `oneui-core` 等）と競合する場合は属性定義の重複元を確認する。 |
