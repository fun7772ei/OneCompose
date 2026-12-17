# 公開 API リファレンス (`io.github.fun7772ei.onecompose`)

OneCompose はすべて **State-hoisted 設計** です。データの永続化、権限要求、通信、Navigation はホストアプリ側で管理し、各 Composable には現在の状態と変更コールバックのみを渡します。

---

## 1. `theme` パッケージ

### `OneTheme`

```kotlin
@Composable
fun OneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    fonts: OneFonts = OneFonts(),
    colors: OneColors? = null,
    shapes: OneShapes = OneShapes(),
    dimens: OneDimens = OneDimens(),
    blurEnabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    useDeviceFont: Boolean = true,
    content: @Composable () -> Unit,
)
```

- `OneTheme.colors` / `OneTheme.typography` / `OneTheme.shapes` / `OneTheme.dimens` / `OneTheme.fonts` / `OneTheme.isDark` / `OneTheme.blurEnabled` / `OneTheme.hapticsEnabled` / `OneTheme.haptics` から現在のトークン・ハプティクスを参照できます。
- `blurEnabled = true`（既定）で `OneScaffold`・`OneNavigationDrawer` 配下のフローティングサーフェス、ポップアップ、ダイアログ、シートに Android 12+ `RenderEffect` リアルタイムぼかしを適用します（省電力・システムぼかし無効時は不透明フォールバック）。
- `useDeviceFont = true`（既定）かつ `fonts` 未指定時、`oneDeviceFontFamily()`（`DeviceFontFamilyName("sec")`）を用いて Galaxy 端末では純正フォント、非 Samsung 端末では標準フォントへ自動フォールバックします。
- 内部で `MaterialTheme` にも色を同期するため、必要に応じて標準 Material 3 部品を併用しても統一感を保ちます。

### `OneHaptics` (`OneTheme.haptics`)

`toggleOn()`, `toggleOff()`, `toggle(checked)`, `segmentTick()`, `tick()`, `click()`, `longPress()`, `confirm()`, `reject()` を公開。`OneSwitch` / `OneSlider` / `OneIndexScrollBar` では自動で発火し、長押し選択開始などではホストからも呼び出せます。

### `OneBlurStyle` & `rememberOneBlurActive`

`OneBlurStyle.FloatingChrome` / `Popup` / `Dialog` / `Drawer` でぼかし半径・Light/Dark ティント透明度を制御します。

### `OneFonts`

```kotlin
data class OneFonts(
    val display: FontFamily? = null, // 折りたたみ大見出し・About アプリ名
    val title: FontFamily? = null,   // コンパクト TopBar・ダイアログ見出し
    val body: FontFamily? = null,    // リスト項目・サマリー・ボタン・タブ
)
```

### `OneMotion` & `Modifier.onePressableScale`

```kotlin
Modifier.onePressableScale(
    interactionSource = interactionSource,
    enabled = true,
    pressedScale = 0.96f,
)
```

### `OneIcons`

One UI 9 の細身ストロークで描かれた純粋 Compose `ImageVector` 群：`Back`, `ChevronRight`, `ChevronDown`, `Menu`, `Search`, `Close`, `Add`, `MoreVert`, `Info`, `Check`, `GoToTop`。

---

## 2. `scaffold` パッケージ

### `OneScaffold`

```kotlin
@Composable
fun OneScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    collapsedTitle: String = title,
    expandable: Boolean = true,
    topBarStyle: OneTopBarStyle = OneTopBarStyle.FloatingOnScroll,
    topBarState: OneCollapsingTopBarState = rememberOneCollapsingTopBarState(expandable = expandable),
    onNavigateBack: (() -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    containerColor: Color = OneTheme.colors.background,
    headerTitleColor: Color = OneTheme.colors.headerTitle,
    headerContainerColor: Color = containerColor,
    enableEdgeFade: Boolean = true,
    bottomBarReservedHeight: Dp = if (bottomBar != null) 76.dp else 0.dp,
    bottomBarBehavior: OneBottomBarBehavior = OneBottomBarBehavior.HideOnFastDownScroll,
    scrollChromeState: OneScrollChromeState = rememberOneScrollChromeState(behavior = bottomBarBehavior),
    hideTopBarOnFastDownScroll: Boolean = false,
    onGoToTop: (() -> Unit)? = null,
    goToTopContentDescription: String = "先頭へ戻る",
    content: @Composable (PaddingValues) -> Unit,
)
```

- `expandable = true`: 画面上部約 35% の大見出し＋下端アクション行＋50%＆速度スナップ。
- `expandable = false`: 設定サブ画面のようなコンパクトヘッダー（`subtitle` を渡すと 2 行コンパクトヘッダー表示）。
- `OneTopBarStyle.FloatingOnScroll`（デフォルト）: スクロール開始後に戻るボタンが `48.dp` 正円フローティングボタン、アクション群が `48.dp` カプセルピルへ変化し、上下エッジにグラデーションフェードがかかります。
- `OneTopBarStyle.Pinned`: 折りたたみ後もコンパクトタイトルバーを固定表示します。
- `OneBottomBarBehavior.HideOnFastDownScroll`（デフォルト・One UI 9.0 純正ギャラリー実測準拠）: ゆっくり下スクロール時は下部タブバーを残し、速い下スワイプ／フリック時（下フリック `≥450 dp/s` または高速下ドラッグ `≥850 dp/s`）のみその場でフェードアウト、上スクロールおよびスクロール停止（自然停止／タッチ停止後の指離し）で即座にフェードイン復帰します。常時表示にしたい場合は `OneBottomBarBehavior.AlwaysVisible` を指定します。
- `hideTopBarOnFastDownScroll = true`: ギャラリー型コンテンツ画面向けに、高速下スクロール時に上部フローティングツールバーも下部バーと同時にフェードアウトさせます。
- `onGoToTop`: 指定すると `OneGoToTopButton`（`40.dp` 正円・`^` アイコン）を下部タブバーの真上 `8.dp`・水平中央へ自動配置します（約 `150.dp` 下スクロールで出現、タブバー非表示中は同時フェードアウト、停止後約 `1.5 秒` で自動消滅）。

### `OneScrollChromeState` & `rememberOneScrollChromeState`

`OneScaffold` の高速下スクロール非表示・停止時即復帰・`^` ボタン自動表示／消滅を制御する State-hoisted 状態ホルダ。速度・距離・自動消滅タイマーの各閾値は引数で調整可能です。

- **`OneScaffold` 経由**: `bottomBar` スロットに配置したすべての下部フローティングバー（`OneFloatingBottomBar`, `OneFloatingSearchPill`, `OneSearchBar`, `OneFloatingActionBar`, `OneFloatingDualActionBar`）へ自動で適用され、実高さ計測により `^` ボタンも常にバー上端 `8.dp` 上へ自動整列します（One UI 9.0 のギャラリータブバーおよび本体設定検索ピルの両実測と同一挙動）。
- **`OneScaffold` 外での単体利用**: ルートコンテナに `Modifier.oneObserveScrollChrome(scrollChromeState)` を付け、各下部バーの `scrollChromeState` 引数へ渡す（または `OneScrollChromeVisibility(scrollChromeState) { ... }` で包む）だけで同じ挙動を 1 行で適用できます。

---

## 3. `navigation` パッケージ

### `OneFloatingBottomBar`

```kotlin
@Composable
fun OneFloatingBottomBar(
    items: List<OneNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    useAccentSelection: Boolean = true,
    trailingAction: (@Composable () -> Unit)? = null,
)
```

- 高さは全アプリ共通の `56.dp`、アイコンサイズもラベル有無共通の `24.dp`。選択インジケーターピルは外側バー端から上下左右 `4.dp` の同心インセット（高さ `48.dp`）で描画されます。
- 既定は One UI 9 純正アプリの大半（ギャラリー／電話／モードとルーチン／Samsung Health／Galaxy Store）と同じ **アイコン＋ラベル（`showLabels = true`、`80×48.dp` 選択ピル、`72.dp` ピッチ、`10.sp` 選択時 Bold / 未選択 Normal）** です。時計アプリのようなアイコン専用にする場合は `showLabels = false`（`64×48.dp` 選択ピル、`56.dp` ピッチ）を指定します。
- 5 タブ構成や狭幅画面では `BoxWithConstraints` により幅を自動クランプし、先頭・末尾の同心 `4.dp` インセットを保ったまま画面内に収めます。
- `trailingAction` に `OneFab` を渡すと、Samsung Health 風の「ナビピル＋右の独立円ボタン」になります。
- Dynamic Color Light では実機同様にディープアクセント（`headerTitle`）と淡ティント未選択色が自動適用され、標準テーマでは `useAccentSelection = false` にすることでギャラリー／Galaxy Store 風のモノクロ高コントラスト選択になります。

### `OneFloatingActionBar` & `OneFloatingDualActionBar`

- `OneFloatingActionBar(actions, onActionClick)`: 複数選択モード時のアイコン＋ラベル下部フローティングバー。
- `OneFloatingDualActionBar(negativeLabel, onNegativeClick, positiveLabel, onPositiveClick)`: 「キャンセル \| 保存」の縦区切り線付き 2 ボタンフローティングピル。

### `OneSubTabs` / `OneMainTabs` / `OneSegmentedTabs`

- `OneSubTabs(tabs, selectedIndex, onSelect)`: 横スクロール・ピル型サブタブ（電卓単位換算・検索画面風）。
- `OneMainTabs(tabs, selectedIndex, onSelect)`: スライド角丸バーインジケーター付き均等メインタブ。
- `OneSegmentedTabs(options, selectedIndex, onSelect)`: カード内などに置くスライドセグメントピル。

### `OneNavigationDrawer`

```kotlin
@Composable
fun OneNavigationDrawer(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    drawerWidth: Dp = 300.dp,
    headerContent: (@Composable RowScopeSpacer.() -> Unit)? = null,
    headerAction: (@Composable () -> Unit)? = null,
    footerContent: (@Composable () -> Unit)? = null,
    drawerContent: @Composable ColumnScope.() -> Unit,
    content: @Composable () -> Unit,
)
```

- 左 `10.dp` マージン・四隅 `26.dp` 角丸・リアルタイム背景ぼかし・Predictive Back／左スワイプ指追従閉じ対応の One UI 9 フローティングドロワー。
- 内部部品：`OneDrawerItem`, `OneDrawerDottedDivider`, `OneDrawerExpandableSection`。

### `OnePredictiveBackHost` & `OneTransitions`

```kotlin
@Composable
fun <T> OnePredictiveBackHost(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    key: (T) -> Any = { it as Any },
    content: @Composable (T) -> Unit,
)
```

- Navigation ライブラリ非依存の State-hoisted 画面遷移コンテナ（単一サブ画面用 `current, root` オーバーロードも提供）。One UI 9 実測の `350ms` 横スライド＋`-28%` 背面パララックス＋指追従 Predictive Back と `SaveableStateHolder` を標準統合。
- `OneTransitions`: Navigation Compose `NavHost` や `AnimatedContent` 向けの `subScreenEnter()` / `subScreenExit()` / `subScreenPopEnter()` / `subScreenPopExit()` / `subScreenPushTransform()` / `subScreenPopTransform()` / `tabCrossfade()` プリセット。

---

## 4. `surface` パッケージ

- `OneCard`: `26.dp` 角丸のグループカード（通常版・クリック可能版）。
- `OneFloatingSurface`: フローティングボタン／バー／メニューの共通浮遊コンテナ。
- `OneDivider` / `OneVerticalDivider`: `16.dp` インセット水平区切り線／`22.dp` 縦区切り線。
- `OneSectionHeader` / `OneSectionHeaderAction` / `OneGroupFooter`: カード外の見出し・`>` や `全て消去` 付きヘッダー・補足文。
- `OneEmptyState`: 中央アイコン＋タイトル＋説明文＋任意アクションの空状態表示。
- ダッシュボード／コンパニオンカード群：
  - `OneDeviceHeroSection(gauges, topContentPadding, ambientGlowColor, showAmbientGlow, onGaugeClick, statusContent, visual)` / `OneArcGauge` / `OneDeviceGaugeItem`（環境光グラデーション背景＋中央ビジュアル＋`240°` 円弧ゲージ並列）
  - `OneStatusHeroCard`（デバイスケア風ステータス＋最適化ボタンカード）
  - `OneMetricRow`（`12.dp` 太めプログレスバー付きメトリクス行）
  - `OneStatTile` / `OneStatTileGrid`（リマインダー風 2〜3 列カウントタイルグリッド）
  - `OneQuickActionGridCard`（マイファイル 2 列カテゴリ／Samsung Health 4 列丸アイコン）
  - `OneDismissibleBanner`（右上 `×` 閉じるボタン付きお知らせカード）
  - `OnePageIndicator`（丸ドットページインジケーター）

---

## 5. `control` パッケージ

- **トグル・選択**: `OneSwitch` (`33×20.dp`), `OneRadioButton` (`20.dp`), `OneCheckbox` (正円 `20.dp`), `OneSteppedModeSelector` + `OneSteppedModeOption`（`44.dp` 円形アイコン＋`6.dp` 連結トラック＋多行ラベル）, `OnePillGridSelector` + `OnePillGridOption`（2〜4列 `36.dp` カプセルピル選択グリッド）
- **スライダー**: `OneSlider` (`14.dp` カプセルバー＋`19.dp` 中抜きリングつまみ、任意 `steps`・`warningThreshold`・`centerValue` 中央ゼロデテント・`fillTrack`・`fillFromCenter`・`showEndpointTicks`), `OneVerticalBandSliders` + `OneBandSliderItem`（11段水平グリッド＋`3.dp` 垂直トラック＋`13.dp` リングつまみ）
- **ボタン**: `OnePrimaryButton`, `OneTonalButton`, `OneOutlinedButton`, `OneTextButton`, `OneDestructiveButton`, `OneCircleButton`（全種 `onePressableScale` 付き）
- **FAB・トップへ戻る**: `OneFab` (`56.dp` 正円、`OneFabStyle.Surface / Primary / Destructive`), `OneExtendedFab`, `OneGoToTopButton` (`40.dp` 正円・`^` アイコン)
- **検索・入力**: `OneSearchBar`, `OneFloatingSearchPill` (`244×54.dp` 中央フローティング検索ピル), `OneTextField`
- **チップ**: `OneSuggestionChip`, `OneFilterChip`, `OneInputChip` (`×` 削除付き), `OneChipRow`
- **インジケーター・インデックス**: `OneBadge`（`6.dp` オレンジドット／数値）, `OneDotProgressIndicator`（4色ドット回転）, `OneLinearProgressIndicator`, `OneCircularProgressIndicator`, `OneIndexScrollBar`

---

## 6. `dialog` パッケージ

- `OneDialog`: 画面下寄せ・左右 `10.dp` マージン・`26.dp` 角丸・`1×16.dp` 縦区切り線付き下部ボタンバー（2ボタン簡易版＆最大3ボタン `List<OneDialogAction>` 版）。
- `OneChoiceDialog<T>`: 下寄せ単一選択ラジオダイアログ。
- `OnePopupMenu` / `OnePopupMenuItem`: `26.dp` 角丸浮遊メニュー（`selected = true` でアクセント太字＋右端 `✓`）。
- `OneBottomSheet`: 左右 `10.dp` マージン（`floating = true`）・`36×4.dp` ドラッグハンドル付きボトムシート。
- `OneToastBanner`: 角丸ダークピル型トースト／スナックバー。

---

## 7. `settings` & `about` パッケージ

- `OneSettingsScreen` / `OneSettingsGroup(dividerStartIndent = ...)`
- `OneSettingsItem` / `OneSettingsSwitchItem` / `OneSettingsSplitSwitchItem` / `OneSettingsRadioItem` / `OneSettingsCheckboxItem` / `OneSettingsSliderItem`（`centerValue`, `fillTrack`, `startLabel`, `endLabel` 対応） / `OneSettingsMasterSwitch` / `OneSettingsRelatedCard`
- `OneAboutScreen(info, updateState, actions, onNavigateBack, onAppInfoClick, appIcon, extraContent)`
  - `OneAboutUpdateState`: `Hidden` / `Checking`（4ドット回転） / `UpToDate` / `UpdateAvailable` / `Error`

---

## 8. `lockwidget` パッケージ（Samsung One UI ロック画面ウィジェット）

Samsung One UI の時計下 Complication / Monotone ロック画面ウィジェット（1×1 `tiny` / 2×1 `small`）を、非公開 API なし・最小ボイラープレートで組むための API と XML リソース一式です。詳細は [ロック画面ウィジェット実装ガイド](lockscreen-widgets.md) を参照してください。

### 仕様・フラグ・ベースクラス
- `OneLockWidgetSize`: `Tiny1x1`（既定 `61×61.dp`, `0x1`）, `Small2x1`（既定 `137×61.dp`, `0x2`）
- `OneLockWidgetDpSize(widthDp, heightDp)`
- `OneLockWidgetFlags`: `META_DATA_MONOTONE_INFO`, `WIDGET_CATEGORY_COMPLICATION (0x2000)`, `HOST_LOCK_AND_AOD (0x2)`, `HOST_COVER (0x4)`, `HOST_LOCK_AOD_AND_COVER (0x6)`, `SIZE_TINY (0x1)`, `SIZE_SMALL (0x2)`, `STYLE_MONOTONE (0x2)`, `resolveGrantedDpSize(...)`, `selectGrantedDpSize(...)`
- `OneLockWidgetTone`: `PRIMARY_ALPHA (255)`, `SECONDARY_ALPHA (200)`, `SUBTLE_ALPHA (140)`, `TRACK_ALPHA (51)`, `monotoneColor(alpha, baseColor)`
- `OneLockWidgetProvider`: `onUpdate` / `onAppWidgetOptionsChanged` 統合＋`SizeF` 解決済み `AppWidgetProvider` 基底クラス（`createActivityPendingIntent` 同梱）
- `OneLockWidgetUpdater`: `getInstalledWidgetIds(context, providerClass)` / `requestUpdate(context, providerClass)`

### RemoteViews テンプレート & Canvas 描画
- `OneLockWidgetTemplates`:
  - `squareMetric(context, value, label, countdownBaseElapsedRealtimeMs, countdownFormat, contentDescription, onClick)`
  - `squareIconMetric(context, iconRes, value, label, contentDescription, onClick)`
  - `wideMetric(context, title, value, subtitle, countdownBaseElapsedRealtimeMs, countdownFormat, contentDescription, onClick)`
  - `wideProgress(context, title, valueText, progress, subtitle, contentDescription, onClick)`
  - `graphic(context, bitmap, contentDescription, onClick)`
- `OneLockWidgetCanvas`:
  - `renderMonotoneBitmap(context, sizeDp, minDensity, maxDensity, draw)`
  - `renderCircularGaugeBitmap(context, sizeDp, progress, valueText, label, secondaryProgress, sweepAngle, strokeWidthDp, baseColor)`
  - `renderDualDialBitmap(context, sizeDp, leftProgress, leftValue, leftLabel, rightProgress, rightValue, rightLabel, strokeWidthDp, baseColor)`
  - `renderCapsuleBarBitmap(context, sizeDp, title, valueText, progress, subtitle, barHeightDp, baseColor)`

### Compose プレビュー UI（設定画面・デモ用）
- `OneLockWidgetPreviewStyle` / `OneLockWidgetPreviewPresets`（`DeepNight`, `IceBlue`, `WarmDusk`, `BrightWallpaper`, `All`）
- `OneLockWidgetPreviewTile(size, tintColor, containerColor, borderColor, modifier, content)`
- `OneLockWidgetBitmapPreview(bitmap, size, tintColor, containerColor, borderColor, contentDescription, modifier)`（`BlendMode.SrcIn` カラーフィルタ適用）
- `OneLockWidgetWallpaperFrame(style, clockTime, dateText, modifier, content)`

### 同梱 XML リソース（`:onecompose` AAR 経由で自動提供）
- `res/values/one_lockwidget_attrs.xml`: `targetHost`, `widgetSize`, `widgetStyle`, `allowMultipleSizes`, `initialLayout*`, `previewLayout*`, `monotoneInitialLayout*`, `monotonePreviewLayout*`
- `res/drawable/one_lock_widget_progress_bar.xml`
- `res/layout/one_lock_widget_square_metric.xml` / `one_lock_widget_square_icon_metric.xml` / `one_lock_widget_wide_metric.xml` / `one_lock_widget_wide_progress.xml` / `one_lock_widget_graphic.xml`
