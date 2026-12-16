# AI エージェント向け OneCompose 実装ガイド

このドキュメントは、**AI コーディングエージェント（および開発者）が OneCompose を使って迷わず One UI 9 品質の画面を組み立てるための実践ルール＆レシピ集**です。

---

## 0. AI 向け前提：`:onecompose`（配布ライブラリ）と `:app`（カタログ＆実機比較見本）の区別

このリポジトリを読む際は、以下のモジュール境界を混同しないでください：

- **`onecompose/`（`:onecompose`）が唯一の利用・配布対象ライブラリ**です。提供されるのは汎用・State-hoisted な UI コンポーネント（`OneTheme`, `OneScaffold`, `OneSettingsScreen`, `OneCard`, `OneDialog`, `OneLockWidgetProvider` 等）のみであり、特定の業務ドメイン画面（端末のディスプレイ設定画面など）やビジネスロジックは含まれません。
- **`app/`（`:app`）は確認用カタログ＆実機パリティ検証アプリ**であり、JitPack からは配布されません。
  - `DisplaySettingsDemoScreen`（Samsung ディスプレイ設定風の画面）、`SelectionModeDemoScreen`（アラーム風）、`DashboardDemoScreen`（デバイスケア / Reminder / Health / マイファイル / カレンダー風）、`AboutDemoScreen` などは、**Galaxy S25 純正 UI と並べて余白・角丸・挙動を 1dp 単位で検証し、あわせて OneCompose API の実践的な組み合わせ方を示すためのカタログ専用モック（お手本）**です。
  - 実際のアプリを作るときは、`:app` の文言やOS設定項目をそのままコピーするのではなく、**`:app` を「`OneSettingsGroup` や `OneScaffold` のレイアウト構成例」として参照しつつ、`:onecompose` の部品で対象アプリ固有の UI を組み立ててください**。

---

## 1. 最重要ルール（必ず守ること）

1. **アプリルートを必ず `OneTheme` で囲む**
   - `darkTheme = isSystemInDarkTheme()` を基本とし、`dynamicColor` はホスト設定から渡す（デフォルト `false`＝One UI 標準ブルー＆モノクロ、`true`＝Android 12+ 壁紙連動）。
   - `MaterialTheme` の色を直接ハードコードせず、`OneTheme.colors` / `OneTheme.typography` / `OneTheme.shapes` / `OneTheme.dimens` を使う。
2. **State-hoisted 設計を崩さない**
   - 画面状態・設定値の保存（DataStore / ViewModel）・画面遷移（Navigation）はホストアプリ側で管理し、OneCompose のコンポーネントには値とコールバックだけを渡す。
3. **One UI 9 の画面構造を守る**
   - **ルート画面・主要タブ画面**: `OneScaffold(expandable = true, title = ..., collapsedTitle = ...)` を使い、大見出しと親指操作エリアを作る。
   - **詳細画面・設定サブ画面**: `OneScaffold(expandable = false, onNavigateBack = ...)` または `OneSettingsScreen(expandable = false, ...)` を使う。スクロール時は自動で `48.dp` 正円フローティング戻るボタンへ変化する。
   - **コンテンツは必ず `OneCard` または `OneSettingsGroup` でグループ化する**: カードを画面端にくっつけず `padding(horizontal = OneTheme.dimens.cardHorizontalMargin)`（`10.dp`）を取る。
   - **アイコン付きリスト行のグループ**: `OneSettingsGroup(dividerStartIndent = 56.dp)` を指定すると、区切り線がアイコンを避けてテキスト開始位置に揃う。
   - **確認・選択ダイアログは標準の AlertDialog ではなく `OneDialog` / `OneChoiceDialog` を使う**: One UI 9 固有の下寄せ・`26.dp` 角丸・縦区切り線ボタンバーが自動で適用される。
   - **下部ナビゲーションは原則「アイコン＋ラベル」（`showLabels = true` / 既定値）を優先する**: One UI 9 純正アプリの大半（ギャラリー、電話、モードとルーチン、Samsung Health、Galaxy Store、Samsung Members 等）はアイコン＋ラベル構成です。アイコン専用（`showLabels = false`）は時計のようなタブ意味が極めて自明な少数ユーティリティに限定してください。
   - **FAB は必ず正円の `OneFab` を使う**（Material の角丸四角 FAB は使わない）。
   - **複数選択チェックは正円の `OneCheckbox` を使う**（四角チェックボックスは使わない）。
4. **`OneScaffold` の `innerPadding` を必ずスクロールコンテナへ渡す**
   - `Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(innerPadding))` または `LazyColumn(contentPadding = innerPadding)` に渡すことで、大見出し折りたたみ・フローティング戻るボタン・フローティング下部バーとの重なり回避がすべて自動連動する。
5. **Activity で Edge-to-Edge を有効にし、Predictive Back を宣言する**
   - `enableEdgeToEdge(statusBarStyle = ..., navigationBarStyle = ...)` を呼ぶことで、ステータスバー下の上端グラデーションフェードと下部フローティングバーが実機純正と同じ表示になる。
   - ホストアプリの `AndroidManifest.xml` の `<application>` に `android:enableOnBackInvokedCallback="true"` を指定し、サブ画面遷移には `OnePredictiveBackHost`（または Navigation Compose で `OneTransitions`）を使う。
6. **ぼかし・バイブ・フォントの規約を守る**
   - `OneTheme(blurEnabled = true, hapticsEnabled = true, useDeviceFont = true)` を既定のまま活かし、独自 `.ttf` フォントや Samsung 非公開 API を同梱・呼び出さない。
   - ぼかしは `OneFloatingSurface` / `OneScaffold` / `OneNavigationDrawer` / `OnePopupMenu` / `OneDialog` / `OneBottomSheet` が自動処理するため、自前の半透明板をべた置きしない。
   - 長押し複数選択モードへ入る時は `OneTheme.haptics.longPress()` を呼ぶ。

---

## 2. コンポーネント選定早見表

| 作りたい UI | 使うべき OneCompose API |
| :--- | :--- |
| トップ画面（大見出し折りたたみ） | `OneScaffold(expandable = true, title = ..., collapsedTitle = ...)` |
| サブ画面（戻る＋スクロール時フローティング丸ボタン） | `OneScaffold(expandable = false, onNavigateBack = ...)` |
| 下部ナビゲーション（3〜4タブ・アイコン＋ラベル標準） | `OneFloatingBottomBar(items = ...)`（既定 `showLabels = true`、時計型アイコン専用のみ `showLabels = false`） |
| 高速下スクロールで自動非表示＆停止で即復帰＋`^`トップへ戻る | `OneScaffold(bottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll, onGoToTop = { ... })`（ギャラリー型は `hideTopBarOnFastDownScroll = true` も指定） |
| 下部ナビ＋右に独立スキャン/追加ボタン（Health 風） | `OneFloatingBottomBar(..., trailingAction = { OneFab(...) })` |
| 下部フローティング検索トリガー（設定・マイファイル風） | `OneFloatingSearchPill(placeholder = "検索", onClick = ...)` |
| 編集・作成画面の下部「キャンセル \| 保存」バー | `OneFloatingDualActionBar(...)` |
| 複数選択モードの下部アクションバー | `OneFloatingActionBar(...)` + `OneCheckbox` + `OneTheme.haptics.longPress()` |
| 横スライドする左ナビゲーションドロワー | `OneNavigationDrawer` + `OneDrawerItem` + `OneDrawerDottedDivider` |
| サブ画面遷移＆Predictive Back | `OnePredictiveBackHost`（または `NavHost` に `OneTransitions.subScreen*()`） |
| 設定画面全体 | `OneSettingsScreen` + `OneSettingsGroup` + `OneSettings*Item` |
| 左タップ詳細＋右独立スイッチ行 | `OneSettingsSplitSwitchItem` |
| 明るさ／音量／左右バランスなどの太いバー型スライダー | `OneSlider` / `OneSettingsSliderItem`（中央ゼロは `centerValue = 0f, fillTrack = false, startLabel, endLabel`） |
| コンパニオン／デバイス管理ヒーロー（環境光＋ビジュアル＋円弧ゲージ列） | `OneDeviceHeroSection` + `OneArcGauge` / `OneDeviceGaugeItem`（`OneScaffold(headerContainerColor = Color.Transparent)` 併用） |
| アイコン＋ラベル付き連結ステップモード切替バー（ノイズ制御・風量・シーン等） | `OneSteppedModeSelector` + `OneSteppedModeOption` |
| 垂直マルチバンド調整（EQ・ミキサー・ゾーン別レベル等） | `OneVerticalBandSliders` + `OneBandSliderItem` |
| 2列（可変列）カプセルプリセット選択グリッド | `OnePillGridSelector` + `OnePillGridOption` |
| 下寄せアラート／確認／選択ダイアログ | `OneDialog` / `OneChoiceDialog` |
| 右上オーバーフロー・並べ替えメニュー | `OnePopupMenu` + `OnePopupMenuItem(selected = ...)` |
| ドラッグハンドル付きボトムシート | `OneBottomSheet` |
| ダッシュボード（ステータス／メトリクス／統計タイル） | `OneStatusHeroCard` / `OneMetricRow` / `OneStatTileGrid` / `OneQuickActionGridCard` |
| 検索バー＋フィルター／履歴／サジェストチップ | `OneSearchBar` + `OneFilterChip` / `OneInputChip` / `OneSuggestionChip` |
| 空状態表示 | `OneEmptyState` |
| アプリについて（About）画面 | `OneAboutScreen` + `OneAboutUpdateState` |
| ローディング表示（4色ドット回転） | `OneDotProgressIndicator` |
| Samsung ロック画面ウィジェット（1×1 / 2×1） | `OneLockWidgetProvider` + `OneLockWidgetTemplates` / `OneLockWidgetCanvas` + [ロック画面ウィジェットガイド](lockscreen-widgets.md) |
| ロック画面ウィジェット設定画面プレビュー | `OneLockWidgetWallpaperFrame` + `OneLockWidgetBitmapPreview` + `OneSettingsScreen` |
| Samsung One UI 9 Now Bar / Live Updates 通知対応 | Android 16+ 標準 `Notification.ProgressStyle` + `setRequestPromotedOngoing(true)` + [Now Bar 完全仕様＆実装ガイド](nowbar.md) |

---

## 3. 画面別コピー可能レシピ

### レシピ A: 大見出し＋フローティングボトムバーのメイン画面

```kotlin
@Composable
fun MainScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAddClick: () -> Unit,
) {
    val navItems = remember {
        listOf(
            OneNavItem("home", "ホーム", Icons.Outlined.Home, Icons.Rounded.Home),
            OneNavItem("list", "一覧", Icons.Outlined.List, Icons.Rounded.List),
            OneNavItem("settings", "設定", Icons.Outlined.Settings, Icons.Rounded.Settings),
        )
    }

    OneScaffold(
        title = "マイアプリ",
        subtitle = "3件のアクティブ項目",
        collapsedTitle = "ホーム",
        expandable = true,
        actions = {
            OneTopBarAction(onClick = onAddClick) {
                Icon(OneIcons.Add, contentDescription = "追加", modifier = Modifier.size(24.dp))
            }
        },
        bottomBar = {
            OneFloatingBottomBar(
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = onSelectTab,
                // 既定でアイコン＋ラベル表示（ギャラリー／電話／モードとルーチン型）
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
            verticalArrangement = Arrangement.spacedBy(OneTheme.dimens.cardGroupSpacing),
        ) {
            item {
                OneSettingsGroup(title = "クイック設定") {
                    item("item1") {
                        OneSettingsItem(title = "項目 1", summary = "有効", onClick = {})
                    }
                }
            }
        }
    }
}
```

### レシピ B: 確認ダイアログ & 単一選択ダイアログ

```kotlin
if (showDiscardDialog) {
    OneDialog(
        onDismissRequest = { showDiscardDialog = false },
        message = "変更を保存または破棄しますか？",
        actions = listOf(
            OneDialogAction("キャンセル", onClick = { showDiscardDialog = false }),
            OneDialogAction("破棄", onClick = onDiscard),
            OneDialogAction("保存", emphasized = true, onClick = onSave),
        ),
    )
}

if (showThemeDialog) {
    OneChoiceDialog(
        title = "テーマ",
        choices = listOf(
            OneChoice("system", "システム設定に従う"),
            OneChoice("light", "ライト"),
            OneChoice("dark", "ダーク"),
        ),
        selectedValue = currentTheme,
        onSelect = { onThemeChange(it); showThemeDialog = false },
        onDismissRequest = { showThemeDialog = false },
        dismissLabel = "キャンセル",
    )
}
```

### レシピ C: About 画面

```kotlin
OneAboutScreen(
    info = OneAboutInfo(appName = "MyApp", versionText = "バージョン 1.0.0"),
    updateState = OneAboutUpdateState.UpToDate("最新バージョンは既にインストールされています。"),
    onNavigateBack = onBack,
    onAppInfoClick = onOpenSystemAppInfo,
    actions = listOf(
        OneAboutAction("licenses", "オープンソースライセンス", onOpenLicenses),
    ),
)
```

### レシピ D: Samsung One UI ロック画面ウィジェット（1×1 / 2×1）

OneCompose には Samsung 独自 XML 属性（`targetHost` / `widgetSize` / `widgetStyle` 等）と透過モノトーン `RemoteViews` レイアウトが同梱されているため、`attrs.xml` を手書きせずにそのまま登録できます。

1. `AndroidManifest.xml` の `<receiver>` に `android.appwidget.provider` と **`samsung.appwidget.monotone.info`** の 2 つの `<meta-data>` を定義する（ホーム画面用ウィジェットとは `<receiver>` を分離すること）。
2. `res/xml/lock_square_oneui_info.xml` のルートタグを **`<samsung-appwidget-info>`** にし、`app:targetHost="lock_and_aod"`・`app:widgetSize="tiny"`（2×1 は `"small"`）・`app:initialLayoutTiny="@layout/one_lock_widget_square_metric"` を設定する。
3. `OneLockWidgetProvider` を継承し、`OneLockWidgetCanvas` または `OneLockWidgetTemplates` で `RemoteViews` を返す：

```kotlin
class MyLockWidgetProvider : OneLockWidgetProvider() {
    override val widgetSize = OneLockWidgetSize.Tiny1x1

    override fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        sizeDp: OneLockWidgetDpSize,
    ): RemoteViews {
        val bitmap = OneLockWidgetCanvas.renderCircularGaugeBitmap(
            context = context,
            sizeDp = sizeDp,
            progress = 0.78f,
            valueText = "78%",
            label = "SYNC",
        )
        return OneLockWidgetTemplates.graphic(context, bitmap, contentDescription = "進捗 78%")
    }
}
```

詳細な XML テンプレート・カウントダウン（`Chronometer`）・設定画面（`APPWIDGET_CONFIGURE`）・`adb shell dumpsys appwidget` 検証手順は [docs/lockscreen-widgets.md](lockscreen-widgets.md) を参照してください。

---

### レシピ E: コンパニオン／デバイス管理アプリ（ヒーロー・モード切替・バランス・マルチバンド調整）

スマートホーム機器・オーディオ機器・ウェアラブル等のコンパニオン画面は、以下の組み合わせで One UI 9 純正品質を再現できます（サンプル実装は `:app` の `DeviceManagerDemoScreen.kt` 参照）：

1. **上部ヒーローをシームレスに繋ぐ**: `OneScaffold(expandable = false, headerContainerColor = Color.Transparent, onNavigateBack = ...)` にし、スクロール先頭へ `OneDeviceHeroSection(topContentPadding = innerPadding.calculateTopPadding(), gauges = ...)` を置く。これにより、環境光グラデーションがステータスバー裏まで継ぎ目なく広がり、スクロール時のみ `48.dp` ぼかしピルへ遷移する。
2. **モード切替＋展開オプションを 1 カードに統合**: `OneCard` 内に `OneSteppedModeSelector` →（必要に応じて `AnimatedVisibility` で `OneSettingsSliderItem`）→ `OneDivider()` → `OneSettingsItem` の順で並べる。詳細画面付きスイッチ項目には `OneSettingsSplitSwitchItem`、下部クイック操作バー（名前変更・切断・解除等）には `OneScaffold(bottomBar = { OneFloatingActionBar(...) })` を使う。
3. **バランス系の中央ゼロスライダー**: `OneSettingsSliderItem(valueRange = -1f..1f, centerValue = 0f, fillTrack = false, showEndpointTicks = true, startLabel = "左", endLabel = "右")` を指定すると、中央デテントで `OneHaptics.segmentTick()` が発火する。
4. **マルチバンド＋プリセットグリッド**: `OneCard` 内に `OneVerticalBandSliders(bands = ..., onBandValueChange = ...)` を置き、その下に `OnePillGridSelector(options = ..., columns = 2, ...)` を配置する。多段サブ画面遷移は `OnePredictiveBackHost(backStack, onBack)` へ配列を渡すだけで指追従 Predictive Back に対応する。

```kotlin
OneScaffold(
    title = "MyDevice",
    expandable = false,
    headerContainerColor = Color.Transparent,
    onNavigateBack = onBack,
) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = innerPadding.calculateBottomPadding()),
        verticalArrangement = Arrangement.spacedBy(OneTheme.dimens.cardGroupSpacing),
    ) {
        OneDeviceHeroSection(
            topContentPadding = innerPadding.calculateTopPadding(),
            gauges = listOf(
                OneDeviceGaugeItem("battery", "本体", "95%", 0.95f, Icons.Outlined.BatteryFull),
                OneDeviceGaugeItem("dock", "ドック", "80%", 0.80f, Icons.Outlined.ChargingStation),
            ),
        ) {
            DeviceGraphic()
        }

        OneCard(modifier = Modifier.padding(horizontal = OneTheme.dimens.cardHorizontalMargin)) {
            OneSteppedModeSelector(
                options = modeOptions,
                selectedIndex = selectedMode,
                onSelect = onSelectMode,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 18.dp),
            )
            OneDivider()
            OneSettingsItem(
                title = "自動モード設定",
                summary = "環境に応じて自動調整",
                onClick = onOpenAutoMode,
            )
        }
    }
}
```
