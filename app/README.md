# `:app` — OneCompose UI カタログ＆実機パリティ検証アプリ

このディレクトリ（`:app`）は **JitPack 配布対象外のサンプル＆検証用アプリケーション** です。実際のライブラリ本体は [`../onecompose`](../onecompose) にあります。

## 収録されている画面の位置づけ（AI・開発者向けメモ）

- **コンポーネント操作デモ**（`HomeTabScreen`, `ControlsTabScreen`, `DialogsTabScreen`）:
  `OneTheme`（ライト／ダーク／Dynamic Color／`OneFonts`）・各種ボタン・スライダー・タブ・ダイアログ・ボトムシート等の単体動作確認用です。
- **実機パリティ検証＆複合レイアウト見本**（`DeviceManagerDemoScreen`, `DisplaySettingsDemoScreen`, `SelectionModeDemoScreen`, `SearchAndTabsDemoScreen`, `DashboardDemoScreen`, `AboutDemoScreen`, `LockWidgetDemoScreen`）:
  Galaxy S25（One UI 9.0）純正アプリ（コンパニオンデバイス管理・設定のディスプレイ画面・時計/アラーム・デバイスケア・Reminder・Samsung Health・マイファイル・カレンダー等）の画面構造を意図的に模した **カタログ専用のモック実装** です。
  - 余白・角丸・区切り線・折りたたみ挙動を純正アプリと実機上で並べて比較検証し、あわせて「複数の `One*` コンポーネントを組み合わせて 1 画面を作る書き方見本」として配置しています。
  - **`:onecompose` ライブラリ自体はこれらの特定画面や OS 設定の読み書き機能を含みません。** 別アプリを構築する際は、レイアウト構成や API の使い方の参考として参照してください。
