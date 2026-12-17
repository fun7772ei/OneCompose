# OneCompose

**One UI 9.0 準拠で設計した、State-hoisted 設計の汎用 Jetpack Compose UI ライブラリです。**

今後 Android アプリを作るときに「この GitHub URL を使って」と伝えるだけで、One UI 9 の余白・角丸・配色・折りたたみ挙動・押し込み反応を毎回教え直さなくても高品質な UI を組めるように設計しています。

- **`:onecompose`（Android Library / 配布本体）**: 状態管理・永続化・通信・Navigation などの業務ロジックを一切持たない純粋な State-hoisted Compose UI ライブラリ。独自フォント（SamsungOne 等）は同梱せず、`OneFonts` 経由で外から差し替え可能。
- **`:app`（UI カタログ＆実機パリティ検証アプリ / 非配布）**: `:onecompose` の全コンポーネント操作デモ（ライト／ダーク／システム切替、Dynamic Color ON/OFF、フォント差し替え）および参考画面例を収録しています。なお、`:app` 内の「ディスプレイ設定」「アラーム選択」「ダッシュボード（デバイスケア・Health・Reminder 風）」「About」等の画面は **One UI 9 実機との見た目・挙動比較および API 組み合わせ見本として作ったカタログ専用のモック実装** であり、`:onecompose` ライブラリ本体には含まれず、端末の OS 設定を読み書きする機能も持ちません。
- **`verification/consumer`（独立 Consumer 検証 / 非配布）**: OneCompose のソースコードを参照せず、JitPack 座標の POM＋AAR だけでビルドできることを検証する独立プロジェクト。

---

## デザイン方針（One UI 9.0 準拠・実機ベース）

本ライブラリの色・寸法・角丸・タイポグラフィ・動的挙動は、特定の 1 機種専用ではなく汎用的な One UI 9.0 準拠のデザインシステムとして、One UI 9.0（Android 17 / 基準密度 420 dpi）上の 29 本の純正アプリ（設定、デバイスケア、時計、電卓、マイファイル、モードとルーチン、カレンダー、Notes、Reminder、ボイスレコーダー、連絡先、電話、ギャラリー、Samsung Music、Samsung Health、SmartThings、Samsung Find、Galaxy Store、Samsung Members など）をライト／ダーク両モードで実測して決定しています。

- **グループ化角丸カード**: 左右マージン `10.dp`・角丸 `26.dp`・内側水平パディング `18.dp`・`16.dp` インセット区切り線（アイコン付き行は `56.dp` インセット対応）。
- **折りたたみ大見出し＋フローティングツールバー**: 画面上部約 35% の大見出しエリア＋下端アクション行＋50% 閾値＆フリック速度連動スナップ。スクロール後は One UI 9 固有の `48.dp` 正円フローティング戻るボタン＆アクションピル＋上下エッジグラデーションフェードへ変化。
- **統一 `56.dp` フローティング下部バー＆Go-To-Top (`^`) 連動**: One UI 9 標準の**アイコン＋ラベル型（既定：ギャラリー・電話・モードとルーチン・Galaxy Store 型、`80×48.dp` 同心 `4.dp` 選択ピル＆`24.dp` アイコン）**／アイコン専用型（時計型、`64×48.dp` 選択ピル）／分離 `56.dp` 円形アクションボタン併設（Samsung Health 型）／中央 `244.dp` フローティング検索ピル（設定・マイファイル・Reminder 型）をすべて網羅。さらに純正ギャラリー実測の「ゆっくりスクロール時は残し、速い下スワイプ／フリック時のみその場でフェードアウトし、上スクロールまたは停止で即復帰する」挙動と、タブバー真上 `8.dp`・水平中央の `40.dp` 正円 `OneGoToTopButton` (`^`) を標準統合。
- **ライト／ダーク＋Dynamic Color**: デフォルトは One UI 定番のブルー（Light `#357CFF` / Dark `#387AFF`）＆ AMOLED 純黒 `#010101`・オフホワイトカード `#FCFCFC` 配色。`dynamicColor = true`（Android 12+）では One UI 9 の階層ルール（Dark 純黒キャンバス＋淡いカードティント、Light `#FCFCFC` カード＋淡いキャンバスティント、ビビッドなアクセント色）を保ったまま壁紙カラーへ連動します。
- **Samsung One UI ロック画面ウィジェット対応（`lockwidget`）**: Samsung 非公開 API ゼロのまま、One UI 標準のロック画面時計下 1×1（`tiny`）／2×1（`small`）Complication・Monotone ウィジェットを最小コードで実装可能。Samsung 独自 XML 属性・透過モノトーン `RemoteViews` テンプレート 5 種・`OneLockWidgetProvider`・高解像度モノトーン `Canvas` 描画（円形ゲージ／デュアルダイヤル／カプセルバー）・`SRC_IN` プレビュー UI を同梱。
- **リアルタイム背景ぼかし＋触覚＋予測型戻る**: `OneTheme(blurEnabled = true, hapticsEnabled = true, useDeviceFont = true)` を基盤に、Android 12+ `RenderEffect` によるフローティングバー・ポップアップ・ダイアログ・ボトムシート・ドロワーのリアルタイム背景ぼかし、実機 `vibrator_manager` 準拠の `OneHaptics`（スイッチ・スライダー端/目盛り・インデックスバー・長押し）、さらに `OnePredictiveBackHost` / `OneTransitions` による指追従 Predictive Back＆`350ms` パララックス遷移を標準装備。
- **Samsung 非公開 API ゼロ**: 標準 Jetpack Compose + Android 12+ 公開 API のみで実装。

---

## ビルド要件

| 項目 | 値 |
| :--- | :--- |
| `minSdk` | **31**（Android 12+） |
| `compileSdk` | **36** |
| Java バイトコードターゲット | **11**（ビルド JDK 17） |
| AGP / Gradle | **8.9.1** / **8.11.1** |
| Kotlin / Compose Compiler | **2.1.20** |
| Compose BOM | **2025.04.01** |

---

## 導入方法（JitPack）

公開座標は `com.github.fun7772ei:OneCompose:<tag-or-commit-sha>` です。

### 1. `settings.gradle.kts` に JitPack リポジトリを追加

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
            content { includeGroup("com.github.fun7772ei") }
        }
    }
}
```

> [!NOTE]
> リポジトリが **Private** の状態で JitPack を利用する場合は、`maven { ... }` ブロックに `credentials { username = "<JITPACK_AUTH_TOKEN>" }` を追加してください。Public 化した後は認証不要でそのまま取得できます。詳細は [配布・JitPack ガイド](docs/distribution.md) を参照してください。

### 2. `app/build.gradle.kts` に依存を追加

```kotlin
dependencies {
    implementation("com.github.fun7772ei:OneCompose:v1.3.0")
}
```

利用アプリ側で Compose (`buildFeatures { compose = true }` と `org.jetbrains.kotlin.plugin.compose`) を有効にしてください。必要な Compose UI / Foundation / Animation / Material 3 は推移依存として提供されます。

---

## クイックスタート

```kotlin
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import io.github.fun7772ei.onecompose.settings.*
import io.github.fun7772ei.onecompose.theme.*

@Composable
fun MySettingsRoute(onBack: () -> Unit) {
    var autoBrightness by rememberSaveable { mutableStateOf(true) }
    var eyeComfort by rememberSaveable { mutableStateOf(false) }
    var brightness by rememberSaveable { mutableFloatStateOf(0.65f) }

    OneTheme(
        darkTheme = isSystemInDarkTheme(),
        dynamicColor = false, // true で Android 12+ 壁紙連動（One UI 9 階層保持）
        fonts = OneFonts(),   // 外から display / title / body の FontFamily を差し替え可能
    ) {
        OneSettingsScreen(
            title = "ディスプレイ",
            expandable = false, // true にすると折りたたみ大見出し付きになる
            onNavigateBack = onBack,
        ) {
            OneSettingsGroup {
                item("brightness") {
                    OneSettingsSliderItem(
                        title = "明るさ",
                        value = brightness,
                        warningThreshold = 0.85f,
                        onValueChange = { brightness = it },
                    )
                }
                item("adaptive") {
                    OneSettingsSwitchItem(
                        title = "明るさ自動調整",
                        checked = autoBrightness,
                        onCheckedChange = { autoBrightness = it },
                    )
                }
            }

            OneSettingsGroup(
                title = "表示",
                footer = "周囲の明るさに応じて色温度を調整します。",
            ) {
                item("eye_comfort") {
                    OneSettingsSplitSwitchItem(
                        title = "目の保護モード",
                        summary = if (eyeComfort) "最適化" else "OFF",
                        checked = eyeComfort,
                        onCheckedChange = { eyeComfort = it },
                        onClick = { /* 詳細画面へ遷移 */ },
                    )
                }
            }
        }
    }
}
```

---

## 公開 API 一覧

| パッケージ (`io.github.fun7772ei.onecompose.*`) | 主な公開 API |
| :--- | :--- |
| **`theme`** | `OneTheme`, `OneColors`, `oneLightColors`, `oneDarkColors`, `oneDynamicLightColors`, `oneDynamicDarkColors`, `OneFonts`, `OneTypography`, `oneDeviceFontFamily`, `OneShapes`, `OneDimens`, `OneMotion`, `OneBlurStyle`, `OneHaptics`, `Modifier.onePressableScale`, `OneIcons` |
| **`scaffold`** | `OneScaffold`, `OneCollapsingTopBarState`, `rememberOneCollapsingTopBarState`, `OneTopBarStyle`, `OneBottomBarBehavior`, `OneScrollChromeState`, `rememberOneScrollChromeState`, `Modifier.oneObserveScrollChrome`, `OneScrollChromeVisibility`, `OneFloatingIconButton`, `OneFloatingActionPill`, `OneTopBarAction` |
| **`navigation`** | `OneFloatingBottomBar`, `OneNavItem`, `OneFloatingActionBar`, `OneBottomAction`, `OneFloatingDualActionBar`, `OneSubTabs`, `OneMainTabs`, `OneSegmentedTabs`, `OneNavigationDrawer`, `OneDrawerItem`, `OneDrawerDottedDivider`, `OneDrawerExpandableSection`, `OnePredictiveBackHost`, `OneTransitions` |
| **`surface`** | `OneCard`, `OneFloatingSurface`, `OneDivider`, `OneVerticalDivider`, `OneSectionHeader`, `OneSectionHeaderAction`, `OneGroupFooter`, `OneEmptyState`, `OneDeviceHeroSection`, `OneArcGauge`, `OneDeviceGaugeItem`, `OneStatusHeroCard`, `OneMetricRow`, `OneStatTile`, `OneStatTileGrid`, `OneQuickActionGridCard`, `OneDismissibleBanner`, `OnePageIndicator` |
| **`control`** | `OneSwitch`, `OneRadioButton`, `OneCheckbox`, `OneSlider`, `OneSteppedModeSelector`, `OneSteppedModeOption`, `OneVerticalBandSliders`, `OneBandSliderItem`, `OnePillGridSelector`, `OnePillGridOption`, `OnePrimaryButton`, `OneTonalButton`, `OneOutlinedButton`, `OneTextButton`, `OneDestructiveButton`, `OneCircleButton`, `OneFab`, `OneExtendedFab`, `OneFabStyle`, `OneGoToTopButton`, `OneSearchBar`, `OneFloatingSearchPill`, `OneTextField`, `OneSuggestionChip`, `OneFilterChip`, `OneInputChip`, `OneChipRow`, `OneBadge`, `OneDotProgressIndicator`, `OneLinearProgressIndicator`, `OneCircularProgressIndicator`, `OneIndexScrollBar` |
| **`dialog`** | `OneDialog`, `OneDialogAction`, `OneChoiceDialog`, `OneChoice`, `OnePopupMenu`, `OnePopupMenuItem`, `OneBottomSheet`, `OneToastBanner` |
| **`settings`** | `OneSettingsScreen`, `OneSettingsGroup`, `OneSettingsGroupScope`, `OneSettingsItem`, `OneSettingsSwitchItem`, `OneSettingsSplitSwitchItem`, `OneSettingsRadioItem`, `OneSettingsCheckboxItem`, `OneSettingsSliderItem`, `OneSettingsMasterSwitch`, `OneSettingsRelatedCard`, `OneRelatedLink` |
| **`about`** | `OneAboutScreen`, `OneAboutInfo`, `OneAboutUpdateState`, `OneAboutAction` |
| **`lockwidget`** | `OneLockWidgetProvider`, `OneLockWidgetSize`, `OneLockWidgetDpSize`, `OneLockWidgetFlags`, `OneLockWidgetTone`, `OneLockWidgetTemplates`, `OneLockWidgetCanvas`, `OneLockWidgetUpdater`, `OneLockWidgetPreviewTile`, `OneLockWidgetBitmapPreview`, `OneLockWidgetWallpaperFrame`, `OneLockWidgetPreviewPresets` + 同梱 XML 属性＆モノトーンレイアウト 5 種 |

詳細なパラメータ・使用例・AI 向け画面構築ガイドは以下を参照してください：

- [公開 API リファレンス](docs/public-api.md)
- [AI エージェント向け実装ガイド（画面別レシピ集）](docs/ai-guide.md)
- [Samsung One UI ロック画面ウィジェット実装ガイド](docs/lockscreen-widgets.md)
- [Samsung One UI 9 Now Bar / Live Notifications 完全仕様＆実装ガイド](docs/nowbar.md)
- [One UI 9 実測デザイントークン仕様書](docs/design-tokens.md)
- [配布・JitPack・検証ガイド](docs/distribution.md)

---

## ローカルビルド・テスト・検証

```powershell
# ライブラリ Release AAR とカタログ Debug APK をビルド
.\gradlew.bat :onecompose:assembleRelease :app:assembleDebug

# ユニットテストを実行
.\gradlew.bat :onecompose:testDebugUnitTest

# 隔離ローカル Maven リポジトリへ JitPack 座標で発行し、独立 Consumer が POM 解決でビルドできるか検証
.\scripts\verify-jitpack.ps1
```

カタログアプリ `:app` を実機へインストールして確認する場合：

```powershell
.\gradlew.bat :app:installDebug
```

---

## ライセンス

[MIT License](LICENSE)。Samsung 固有の商標・独自フォント（SamsungOne 等）・非公開 API・アセットは一切同梱していません。
