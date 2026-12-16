# One UI 9 実測デザイントークン仕様書

本仕様は **Galaxy S25（SM-S931Q / Android 17 API 37 / One UI 9.0 `ro.build.version.oneui = 90000`）** にて、物理解像度 `1080 × 2340`・実効密度（Override）`420 dpi`（`2.625 px/dp`、論理 `411.4 × 891.4 dp`）およびフォントスケール補正のうえで 29 本の純正アプリから直接計測した数値に基づいています。

---

## 1. カラーパレット (`OneColors`)

### 標準パレット（`dynamicColor = false`）

| トークン | Light | Dark | 実測根拠・用途 |
| :--- | :--- | :--- | :--- |
| `background` | `#F6F6F8` | `#010101` | 画面キャンバス（Dark は AMOLED 純黒 `#010101`） |
| `surfaceCard` | `#FCFCFC` | `#17171A` | グループ化角丸カード（Samsung Cloud / 設定実測） |
| `surfaceFloating` | `#F9F9FB` | `#242428` | フローティング戻るボタン・ボトムナビ・検索ピル |
| `surfaceDialog` | `#F5F5F7` | `#393939` | 下寄せ `OneDialog`（アラーム破棄ダイアログ実測） |
| `surfacePopup` | `#FDFDFD` | `#26262A` | オーバーフローメニュー・ドロップダウン・ボトムシート |
| `primary` | `#357CFF` | `#387AFF` | One UI 9 標準ブルー（設定ミニプレビュー＆Samsung Cloud 実測） |
| `tonalContainer` | `#E5E6EA` | `#2E2E32` | Tonal ボタン・選択中 SubTab ピル |
| `selectedPill` | `#E0E1E5` | `#3A3A3F` | `OneFloatingBottomBar` 選択インジケーターピル |
| `textPrimary` | `#010101` | `#FAFAFA` | 主文・設定項目タイトル |
| `textSecondary` | `#636368` | `#9E9EA4` | サブタイトル・セクション見出し・未選択ラベル |
| `divider` | `#E4E4E7` | `#3A3A3D` | カード内インセット区切り線 |
| `verticalDivider` | `#D6D6DA` | `#48484C` | 分割スイッチ縦線・ダイアログボタン縦線 |
| `switchTrackOff` | `#A3A3A7` | `#636368` | `OneSwitch` OFF 時トラック |
| `switchThumb` | `#FCFCFC` | `#FCFCFC` | `OneSwitch` つまみ（Light/Dark 共通） |
| `notificationDot` | `#E65B17` | `#E65B17` | One UI 9 共通オレンジ未読ドット（マイファイル／デバイスケア／Members 実測） |
| `error` | `#D93829` | `#FF5B4D` | 破壊的アクション・警告 |

### Dynamic Color マッピング方針（`dynamicColor = true`, Android 12+）

標準の Material 3 Dynamic Color をそのまま流用すると「ダーク背景が純黒にならない」「アクセントがパステル調に褪せる」など One UI らしさが損なわれます。`OneCompose` は Android 12+ 公開システムリソース（`android.R.color.system_accent1_500 / 400 / 300 / 700`）を用いて以下を厳守します：

- **Dark**: キャンバス背景は常に `#010101` を維持。カード背景は `#17171A` にアクセント色を約 `7.5%` ブレンド。アクセント自体は彩度を維持した `system_accent1_400/300` 系を使用。
- **Light**: カード背景は常に `#FCFCFC` を維持。キャンバス背景は `#F5F5F7` にアクセント色を約 `5.5%` ブレンド。ヘッダータイトルはコントラスト確保のため `system_accent1_700` を使用。

---

## 2. 寸法＆形状 (`OneDimens` / `OneShapes`)

| 項目 | 値 | 実測値（px @ 420 dpi） |
| :--- | :--- | :--- |
| グループカード左右マージン | `10.dp` | `26 px = 9.9 dp` |
| グループカード・ダイアログ・メニュー・ドロワー角丸 | `26.dp` | `68 px = 25.9 dp` |
| カード内水平パディング | `18.dp` | `47 px = 17.9 dp` |
| カード間垂直ギャップ | `18.dp` | `52 px ≈ 18–20 dp` |
| インセット区切り線（標準 / アイコン付き行） | `16.dp` / `56.dp` | `42 px = 16.0 dp` / `147–163 px` |
| 折りたたみ大見出し高さ（ステータスバー除く） | `268.dp` | `704 px = 268.2 dp` |
| コンパクト TopAppBar 高さ | `60.dp` | `158 px = 60.2 dp` |
| フローティング戻るボタン / アクションピル高さ | `48.dp` | `126 px = 48.0 dp`（左マージン `12.dp`） |
| フローティング下部ナビゲーション高さ（ラベル有無共通） | `56.dp` | `147 px = 56.0 dp`（下マージン `8.dp` = `21 px`） |
| フローティング下部バー・選択ピル同心インセット | `4.dp`（上下左右） | `10–12 px = 3.8–4.5 dp`（高さ `48.dp` = `126 px`） |
| 下部バー（アイコン＋ラベル標準：ギャラリー／電話／ルーチン） | ピル `80×48.dp`・ピッチ `72.dp`（枠 `64.dp`＋間隔 `8.dp`） | 3タブ `608 px = 231.6 dp` / 4タブ `797 px = 303.6 dp`（公式 `16 + 72×N dp`） |
| 下部バー（アイコン専用：時計） | ピル `64×48.dp`・ピッチ `56.dp`（枠 `48.dp`＋間隔 `8.dp`） | 4タブ `629 px = 239.6 dp`（公式 `16 + 56×N dp`） |
| 下部バー・アイコンサイズ（ラベル有無共通） | `24.dp` | `63 × 63 px = 24.0 dp`（アイコン↔ラベル間隔 `3 px ≈ 1.dp`） |
| Go-To-Top (`^`) ボタン直径／タブバー上端ギャップ（ギャラリー実測） | `40.dp` / `8.dp` | `105 px = 40.0 dp` / `22 px = 8.4 dp`（画面水平中央・停止後 `1.5s` 自動消滅） |
| フローティング検索ピル（設定・マイファイル・Reminder） | `244 × 54.dp` | `640 × 137–147 px` |
| 正円 FAB 直径（Notes・録音・Health・通訳） | `56.dp` | `147 × 147 px = 56.0 dp` |
| フローティングドロワー幅（左マージン `10.dp`） | `300.dp` | `788 px = 300.2 dp` |
| `OneSwitch` ビジュアル寸法（トラック / つまみ） | `33 × 20.dp` / `16.dp` | `85 × 53 px = 32.4 × 20.2 dp` / `42 px = 16.0 dp` |
| `OneRadioButton` / `OneCheckbox` ビジュアル直径 | `20.dp` | `52–54 px = 19.8–20.6 dp` |
| `OneSlider` トラック高さ / つまみ径 | `14.dp` / `19.dp` | `38 px = 14.5 dp` |
| ダッシュボード `OneMetricRow` プログレスバー高さ | `12.dp` | `32 px = 12.2 dp` |
| 分割スイッチ縦線 / ダイアログボタン縦線 | `1 × 22.dp` / `1 × 16.dp` | `2 × 58 px` / `3 × 42 px` |

---

## 3. タイポグラフィ＆フォント差し替え (`OneTypography` / `OneFonts`)

- 独自フォントファイルは一切同梱しません（デフォルトは `FontFamily.Default`）。
- `OneFonts(display, title, body)` を `OneTheme(fonts = ...)` へ渡すことで、役割別に任意の `FontFamily`（カスタム書体・NotoSansJP・Serif 等）を差し替えられます。
- 大見出し `displayTitle` は `33.sp / SemiBold`、コンパクト見出し `topBarTitle` は `20.sp / Bold`、項目タイトル `itemTitle` は `17.sp / Regular`、サマリー `itemSummary` は `13.sp / Regular` に調整し、日本語フォントでも純正と同等の視認性と太さのバランスを保ちます。
- フローティング下部バーのラベル `bottomBarLabel` は実測高さ `34 px = 13.0 dp`（「コレクション」等 6 文字日本語ラベル幅 `152 px = 57.9 dp`）に基づき `10.sp / lineHeight 13.sp` を基準とし、選択中は **`FontWeight.Bold`**、未選択は **`FontWeight.Normal`** で強弱を付けます。
