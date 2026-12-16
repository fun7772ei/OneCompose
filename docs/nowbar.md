# Samsung One UI 9 Now Bar / Live Notifications 完全仕様＆実装ガイド

このドキュメントは、**Galaxy S25（Android 17 / One UI 9.0）実機解析に基づく Now Bar の全体アーキテクチャ・許可ポリシー・カード出し分け・Android 標準 Live Updates（Promoted Notifications）との互換ブリッジ・開発者オプション挙動**を網羅した技術仕様書です。

AI コーディングエージェントおよび開発者が、**誤った前提（AOSP 経路との混同、非公開 API の捏造、開発者オプションの過信など）を避けながら**、One UI 9 の Now Bar 仕様を正確に理解し、標準 Android API のみで Live Updates 対応アプリを実装・検証できるよう設計しています。

---

## 0. AI エージェント向け：絶対に誤解してはいけない 6 つの前提（Invariants）

One UI 9 の Now Bar を扱う前に、以下の前提を必ず押さえてください：

1. **`aodservice` は別プロセス IPC ではなく、SystemUI プロセス内プラグインとして動く**
   - `com.samsung.android.app.aodservice` の FaceWidget / Now Bar 描画群は、FaceWidget プラグインとして **`com.android.systemui` 同一プロセス内にロード**されます。SystemUI → AODService 間は AIDL/Binder ではなく、`PluginNotificationController` インターフェースの直接呼び出しです。
2. **AOSP 標準の `PromotedNotificationsInteractor` は Now Bar に接続されていない**
   - SystemUI 内に AOSP 由来の `PromotedNotificationsInteractor` / `AODPromotedNotificationInteractor` / `aod_promoted_notification_frame` は残っていますが、実機では非表示（`GONE`）です。One UI 9 は **`NotificationEntry.mIsRon` → `OngoingActivityController` → `NowBarItem`** という Samsung 独自ブリッジで Android Live Updates を Now Bar とステータスバーチップへ流します。
3. **One UI 9 の標準状態はホワイトリスト制（`mIsOngoingActivityAllowListUsing = true`）**
   - 初期状態では `framework-res.apk` の `config_DefaultOngoingActivityAllowPackages`（＋ SCPM 動的ポリシー）に含まれるパッケージのみ Live Notifications / Now Bar 対象となります。非ホワイトリストのサードパーティアプリを実機検証するには、開発者向けオプション（`Settings.Secure.enable_notification_nowbar_test = 1`）が必要です。
4. **開発者オプション ON でも `Notification.hasPromotableCharacteristics()` の 7 条件と `blockedRONAppList` は必須**
   - `enable_notification_nowbar_test = 1` がバイパスするのは `NotificationEntry` 内のホワイトリスト判定とアプリ個別許可（`allowOngoingActivity`）のみです。通知自体の構造要件（`setRequestPromotedOngoing(true)`・`FLAG_ONGOING_EVENT`・タイトルあり・対応スタイル・非グループサマリ・非カスタム View・非 colorized）を満たさない通知は Now Bar に出ません。
5. **サードパーティアプリは Samsung 非公開 API を使わず Android 16+ 標準 Live Updates API で実装する**
   - `android.ongoingActivityNoti.*` は Samsung 内部拡張であり、さらに `android.ongoingActivityNoti.expandedRemoteView` は `system_server` 側（`mRonRemoteViewAllowList`）で非許可アプリから強制削除されます。サードパーティアプリは **`POST_PROMOTED_NOTIFICATIONS` + `setRequestPromotedOngoing(true)` + `Notification.ProgressStyle` + `setShortCriticalText(...)`** の標準公開 API を使用してください。
6. **AppSearch（Sports / Finance / Commute）は `aodservice` 自身が通知を発行して折り返す**
   - `AmbientDataSchema` のドキュメントを `aodservice` が `GlobalSearchSession` で購読し、自前の通知チャンネルに OngoingActivity 通知として発行 → `NotificationManagerService` → `SystemUI` → `NowBarItemManager` へ折り返して `NowBarAppSearchCardView` として描画します。

---

## 1. 全体アーキテクチャ（`system_server` × `SystemUI` × `AODService`）

```mermaid
flowchart TB
    subgraph SystemServer["system_server (services.jar / framework-res.apk)"]
        NMS["NotificationManagerService & PreferencesHelper"]
        SCPM["SCPMAgent (動的ポリシー JSON)"]
        FWRes["framework-res.apk (初期ホワイトリスト)"]
        SCPM --> NMS
        FWRes --> NMS
    end

    subgraph Sources["コンテンツ供給元"]
        OAApp["Samsung OngoingActivity アプリ\n(android.ongoingActivityNoti.*)"]
        RONApp["Android Live Updates / RON アプリ\n(requestPromotedOngoing + ProgressStyle等)"]
        AppSearchPub["AppSearch Publisher\n(Google Search / Maps / Naver)"]
        SmartSug["Now Brief\n(com.samsung.android.smartsuggestions)"]
    end

    subgraph SystemUI["com.android.systemui プロセス"]
        AllowMgr["AllowedOngoingActivityListManager\n(allowedList / isAllowListUsing / blockedRONAppList)"]
        NotifEntry["NotificationEntry\n(setSbn -> mIsRon / isPromotedState)"]
        OACoord["OngoingActivityCoordinator\n(NotifSection bucket=1003 / ongoingFilter)"]
        OACtrl["OngoingActivityController & OngoingActivityDataHelper\n(OngoingActivityData -> NowBarItem 変換)"]
        ExtSend["SystemUI 直結 ExternalView 送信元\n(ChargerNowBarView / SoundCraftNowBarController)"]
        FWWrapper["FaceWidgetNotificationControllerWrapper\n(PluginNotificationController ブリッジ)"]

        subgraph AODPlugin["com.samsung.android.app.aodservice (FaceWidget Plugin として同プロセス内ロード)"]
            NBItemMgr["NowBarItemManager\n(項目管理・フィルタ・AOD制御・スタック順序)"]
            NBCtrl["NowBarController & NowBarCardViewModel"]
            NBStack["NowBarCardStackView\n(最大3枚スタック / 9種 CardView 生成)"]
            GenUI["GenUISuggestionManagerController\n(SmartSuggestions GenUI Bind)"]
            ASObs["AppSearchObserverCallbackManager\n(AmbientDataSchema 監視 -> 自前通知発行)"]
        end
    end

    NMS -->|"INotificationManager (Binder)\n+ ONGOING_ACTIVITY_LIST*_CHANGED"| AllowMgr
    NMS -->|"Ranking (isOngoingActivityTurnedOn)\n+ StatusBarNotification"| NotifEntry
    OAApp --> NMS
    RONApp --> NMS
    AppSearchPub -->|"GlobalSearchSession"| ASObs
    ASObs -->|"aodservice 自身の通知Chへ\nOngoingActivity通知を発行"| NMS

    AllowMgr --> NotifEntry
    NotifEntry --> OACoord
    NotifEntry --> OACtrl
    OACtrl -->|"notifyUpdateItemNowbarObservers(NowBarItem)"| FWWrapper
    ExtSend -->|"NowBarItem (contentViewForNormalCard直渡し)"| FWWrapper
    FWWrapper -->|"PluginNotificationController\n.onNowBarItemUpdated / Removed"| NBItemMgr
    SmartSug -->|"aisuggestion.genui.BIND"| GenUI
    GenUI --> NBItemMgr
    NBItemMgr --> NBCtrl
    NBCtrl --> NBStack
```

### コンポーネント責務と主要クラス（FQCN）

| レイヤー | パッケージ / バイナリ | 主要クラス（FQCN） | 役割 |
| :--- | :--- | :--- | :--- |
| **OS ポリシー / 永続化** | `system_server` (`services.jar`) | `com.android.server.notification.NotificationManagerService`<br>`com.android.server.notification.PreferencesHelper` | 初期ホワイトリスト読込（`framework-res.apk`）、SCPM ポリシー JSON 反映、`allowOngoingActivity` 永続化、`setCanBePromoted` 連動、`mRonRemoteViewAllowList` による `expandedRemoteView` 削除 |
| **Feature 宣言** | `/system/etc/permissions/` | `com.samsung.feature.nowbar.xml` | Feature flag `com.samsung.feature.nowbar` を宣言 |
| **許可リスト同期** | `com.android.systemui` | `com.android.systemui.statusbar.notification.AllowedOngoingActivityListManager` | `INotificationManager` から `allowedList` / `isAllowListUsing` / `blockedRONAppList` をキャッシュし、変更ブロードキャストで追従 |
| **通知判定・分類** | `com.android.systemui` | `com.android.systemui.statusbar.notification.collection.NotificationEntry`<br>`com.android.systemui.statusbar.notification.collection.coordinator.OngoingActivityCoordinator` | `setSbn()` で `mIsRon` を計算、`setRanking()` で `mIsPromoted` を同期。通知シェード側では `NotifSection`（`bucket=1003`, name `"OngoingActivity"`）と `NotifFilter`（`"ongoingFilter"`: `tag == "noti_DoNotDisturb"` または `style == 2` を除外）を提供 |
| **データ変換・チップ制御** | `com.android.systemui` | `com.android.systemui.statusbar.phone.ongoingactivity.OngoingActivityController`<br>`com.android.systemui.statusbar.phone.ongoingactivity.OngoingActivityData`<br>`com.android.systemui.statusbar.phone.ongoingactivity.OngoingActivityDataHelper`<br>`com.android.systemui.statusbar.phone.ongoingactivity.OngoingActivityLayoutCreatorImpl` | 通知を `OngoingActivityData` へ変換し、ステータスバーのチップ・展開カードおよびプラグイン共通 DTO **`NowBarItem`** を生成して `nowbarObservers` に配信 |
| **プラグイン契約・ブリッジ** | `com.android.systemui` | `com.android.systemui.plugins.keyguardstatusview.NowBarItem`<br>`com.android.systemui.facewidget.plugin.FaceWidgetPluginControllerImpl`<br>`com.android.systemui.facewidget.plugin.FaceWidgetNotificationControllerWrapper` | `FaceWidgetNotificationControllerWrapper` が `OngoingActivityDataHelper.nowbarObservers` に自身を登録し、`PluginNotificationController.onNowBarItemUpdated()` / `onNowBarItemRemoved()` で AODService 側へ直接受け渡し |
| **SystemUI 直結 View** | `com.android.systemui` | `com.android.systemui.power.utils.ChargerAnimationUtils`<br>`com.android.systemui.power.view.ChargerNowBarView`<br>`com.android.systemui.audio.soundcraft.SoundCraftNowBarController` | 通知パイプラインを介さず、`NowBarItem.contentViewForNormalCard` 等に `View` インスタンスを直接格納して送信 |
| **Now Bar 本体・描画** | `com.samsung.android.app.aodservice`（SystemUI 内ロード） | `com.samsung.android.app.facewidget.domain.NowBarController`<br>`com.samsung.android.app.facewidget.domain.NowBarItemManager`<br>`com.samsung.android.app.facewidget.presentation.NowBarCardViewModel`<br>`com.samsung.android.app.facewidget.utils.NowBarCardStackView` | 全種 `NowBarItem` の統合管理、可視フィルタ、ロック画面／AOD 制御、スタック順序・アニメーション・各種 `NowBar*CardView` 生成 |
| **設定 UI** | `com.android.settings` (`SecSettings.apk`) | `com.samsung.android.settings.lockscreen.controller.NowBarPreferenceController`<br>`com.samsung.android.settings.notification.app.SecAppShowLiveNotificationController`<br>`com.android.settings.notification.app.PromotedNotificationsPreferenceController`<br>`com.samsung.android.settings.development.NotificationNowBarPreferenceController` | ロック画面 Now Bar 設定入口、アプリ個別ライブ通知トグル、AOSP Promoted トグル、開発者オプション「すべてのアプリのライブ通知」トグル |

---

## 2. Now Bar のコンテンツ種別・ルーティング・優先度・スタック仕様

### 2-1. `NowBarViewStyle` と全 9 種類の CardView ルーティング

AODService 内部の `NowBarViewStyle` Enum は 0〜8 の 9 値を定義しています：

| Ordinal | Enum 名 | 用途 |
| :---: | :--- | :--- |
| `0` | `UNDEFINED` | 通知由来の OngoingActivity / RON / AppSearch / Call（`extraData`・`isCall`・`notiID` で細分類） |
| `1` | `MEDIA` | メディアプレーヤー（`servicebox_music`） |
| `2` | `MODE` | モードとルーチン / 通知のミュート（`com.samsung.android.app.routines` / `do_not_disturb`） |
| `3` | `BRIEFING` | ブリーフィング（レガシー） |
| `4` | `BATTERY` | 常駐充電ステータスカード（`AODBatteryManager`） |
| `5` | `CONTACT_INFO` | 緊急連絡先・オーナー情報カード |
| `6` | `CHARGING_VI` | 充電開始アニメーション（`ChargerNowBarView`） |
| `7` | `AI_BRIEF` | ExternalView 経路の AI Brief |
| `8` | `NOWBRIEF_ON_LOCKSCREEN` | ロック画面 Now Brief（GenUI 経路） |

`NowBarCardStackView` は以下の **厳密な評価順（if / else チェーン）** で `NowBarItem` を対応する `CardView` にルーティングします：

| 評価順 | 判定条件 | 生成される CardView クラス | レイアウト名 |
| :---: | :--- | :--- | :--- |
| 1 | `viewStyle == NOWBRIEF_ON_LOCKSCREEN (8)` | `NowBarBriefCardView` | `nowbar_brief_view_layout` |
| 2 | `viewStyle == CHARGING_VI (6)` または `AI_BRIEF (7)` | `NowBarExternalViewCardView` | `nowbar_external_view_layout` |
| 3 | `viewStyle == BATTERY (4)` | `NowBarBatteryCardView` | `nowbar_battery_layout` |
| 4 | `viewStyle == CONTACT_INFO (5)` | `NowBarContactCardView` | `nowbar_contact_layout` |
| 5 | `viewStyle == MODE (2)` | `NowBarModeCardView` | `nowbar_mode_layout` |
| 6 | `viewStyle == MEDIA (1)` | `NowBarMediaCardView` | `nowbar_media_layout` |
| 7 | `extraData["nowbar_key_app_search_data_card"] == true` | `NowBarAppSearchCardView` | `nowbar_app_search_card_layout` |
| 8 | `NowBarUtils.isCall(item)`（`nowbar_key_call_type` 等） | `NowBarCallCardView` | `nowbar_call_layout` |
| 9 | `item.notiID` が非空 | `NowBarOngoingCardView` | `nowbar_ongoing_layout` |

---

### 2-2. 外部データ経路の詳細（ExternalView / Now Brief / AppSearch）

1. **SystemUI 直結 ExternalView 系**
   - **充電アニメーション**: `ChargerAnimationUtils.getNowBarItem()` が `nowBarKey = "charging_vi_now_bar_key"`, `nowBarPackage = "com.android.systemui"`, `nowBarViewStyle = 6 (CHARGING_VI)`, `extraData["nowbar_key_screen_type"] = 3` を生成し、`ChargerNowBarView` を `contentViewForNormalCard` へ直接渡します。終了・削除されると `NowBarItemManager` が `BATTERY`（`NowBarBatteryCardView`）へ自動引き継ぎします。
   - **SoundCraft**: `PluginFaceWidgetManager` 経由で `SoundCraftNowBarController` が展開カードと dismiss コールバックを連携します。
2. **Now Brief（`com.samsung.android.smartsuggestions`）**
   - AODService の `GenUISuggestionManagerController` が `com.samsung.android.smartsuggestions.feature.aisuggestion.genui.BIND` にバインドし、Samsung GenUI モデルでカードを描画します。
   - `NowBarItemManager` 内で `NOW_BRIEF_INSIGHT_ON_NORMAL_KEY`（`com.android.systemui.aibrief_insight`）または `NOW_BRIEF_SUGGESTION_ON_NORMAL_KEY`（`com.android.systemui.aibrief_suggestion`）を生成（`viewStyle = 8`）。
   - タップ時は `com.samsung.android.smartsuggestions.feature.aisuggestion.ui.activity.SuggestionUiActivity` を `fromKeyguard` / `fromNowBar` 付きで起動します。
3. **AppSearch 連携（`AmbientDataSchema`）**
   - `AppSearchObserverCallbackManager` が監視するスキーマ：
     - `AmbientDataSchema:SportsScore`（Google Sports）
     - `AmbientDataSchema:InvestmentRecap`（Google Finance）
     - `AmbientDataSchema:Commute`（Google Maps 通勤）
     - `AmbientDataSchema:Thing` / `AmbientDataSchema:TypedThing` / `AmbientDataSchema:BlobStoreHandle`
     - `NaverSportsEventDocument` / `OpenSportsEventDocument`（Naver Sports / Open Sports）
   - 監視対象パブリッシャー：`com.google.android.googlequicksearchbox`, `com.google.android.apps.maps`, `com.samsung.android.app.appsearchsimulator`, `com.google.android.ambient.app.test`（および設定キー `key_now_bar_com_nhn_android_search` / `support_nowbar_naver_sports` による Naver）。
   - `aodservice` は受信ドキュメントを `AppSearchViewDecoratorApi` で RemoteViews 化し、自前の通知チャンネル（`google_sports_nowbar_ongoing_channel`, `google_finance_nowbar_ongoing_channel`, `google_commute_nowbar_ongoing_channel`, `naver_sports_nowbar_ongoing_channel`）へ発行。SystemUI 経由で戻ってきた際、パッケージが `aodservice` / `clockpack` かつ通知 ID が `"1000"` / `"2000"` / `"3000"` / `"4000"` であることを `NowBarItemManager` が検知して `nowbar_key_app_search_data_card = true` を付与し、`NowBarAppSearchCardView` で描画します。

---

### 2-3. 表示条件・優先度・スタックルール

| 項目 | 仕様（`NowBarItemManager` / `NowBarCardStackView` 実実装） |
| :--- | :--- |
| **スタック最大枚数** | 通常ロック画面：**最大 3 枚**（スワイプ切替）。AOD / 最小化モード：**最大 1 枚**（`NowBarCardStackView.getStackMaxSize()`）。 |
| **画面 ON（ロック画面）** | 可視フィルタ通過済みの全有効アイテムをスタック表示。 |
| **画面 OFF（AOD）＋ `now_bar_aod_enabled = 1`** | 可視リストの先頭 **1 枚のみ**（展開中アイテムがあればそれ 1 枚）に切り詰めて表示。 |
| **画面 OFF（AOD）＋ `now_bar_aod_enabled = 0`** | **`CHARGING_VI`（充電アニメーション）のみ例外表示**し、他はすべて非表示。 |
| **Knox 制御** | `PluginKnoxStateMonitor.isLockscreenBatteryInfoEnabled() == false` の場合、バッテリー系カードを強制除外。 |
| **挿入順序（基本）** | 新規・更新アイテムを **index `0`（スタック最前面）** に積む LIFO（新着優先）方式。 |
| **展開中アイテム保護** | カード展開中（`expandedItem != null`）に別カードが届いた場合、`CHARGING_VI` だけは展開状態を解除して index `0` に割り込み。それ以外のカードは展開中カードの背後（**index `1`**）に挿入。 |
| **特殊タイマー／置換** | `MODE` カード追加時は 5 秒タイマー（`MSG_MODE_CARD_CHECK_ON_TOP`）をセット。`nowbar_key_new_briefcard` 付きの新規 Brief 到着時は旧 Brief および展開中 Brief を自動置換。 |
| **可視フィルタ除外条件** | `nowbar_key_need_to_blockcard == true`、`nowbar_key_is_group_summary == true`、ロック画面通知非表示設定、または各機能の個別トグル OFF（`Settings.System` の `key_now_bar_*`）。 |

---

## 3. ホワイトリスト＆SCPM ポリシー仕様（Live Notifications / Ongoing Activity）

### 3-1. ポリシーの仕組み（`NotificationManagerService`）

1. **初期ロード（`loadDefaultOngoingActivitySupportAppList()`）**
   - `framework-res.apk` の文字列リソース 2 つを `:` 区切りで読み込みます：
     - `string/config_DefaultOngoingActivityAllowPackages`（`0x01040346`）→ `mOngoingActivityPolicyList`
     - `string/config_DefaultOngoingActivityRemoteViewAllowPackages`（`0x01040347`）→ `mRonRemoteViewAllowList`
   - 初期フラグ：`mIsOngoingActivityAllowListUsing = true`、`mIsRonRemoteViewAllowListUsing = true`。
2. **SCPM 動的更新（`readScpmNotificationPoliciesJson()`）**
   - `SCPMAgent` 経由で以下の JSON キーを受信・反映し、変更時に `com.samsung.intent.action.ONGOING_ACTIVITY_LIST_CHANGED` および `ONGOING_ACTIVITY_LIST_USING_CHANGED` をブロードキャストします：
     - `policy_version`
     - `ongoingActivityAllowList`（配列）
     - `usingAllowList`（Boolean → `mIsOngoingActivityAllowListUsing`）
     - `ronBlockList`（配列 → `mRonBlockPolicyList`）
     - `usingRonRemoteViewAllowList`（Boolean → `mIsRonRemoteViewAllowListUsing`）
     - `ronRemoteViewAllowList`（配列 → `mRonRemoteViewAllowList`）
     - `aiNotificationNudgeEnabled`
3. **2 つの登録枠の違い（`updateOngoingActivityCurrentSupportAppList()`）**
   - **通常枠（`<pkg>`）**: Samsung 独自 OngoingActivity 対象。インストール済みアプリの `AndroidManifest.xml` に **`<meta-data android:name="com.samsung.android.support.ongoing_activity" android:value="true" />`** があることも追加検証されます。
   - **RON 枠（`<pkg>,on,RON`）**: Android 標準 Live Updates（Rich Ongoing Notification）対象。`mOngoingActivityRonUsingAppList` に登録され、`com.samsung.android.support.ongoing_activity` メタデータ不要でサポート対象に入ります。
4. **RemoteViews サニタイズ（`fixNotification()`）**
   - `mIsRonRemoteViewAllowListUsing == true` の場合、`mRonRemoteViewAllowList` に含まれないアプリの通知から `android.ongoingActivityNoti.expandedRemoteView` を `system_server` 側で強制削除します。
5. **設定画面でのトグル表示条件（`SecAppShowLiveNotificationController.isAvailable()`）**
   - `com.samsung.android.app.aodservice` 自体は個別設定非表示。
   - `getAllowedOngoingActivityAppList().contains(pkg)` が真なら表示。
   - 含まれない場合でも、**`getOngoingActivityAllowListUsingState() == false`**（全面解禁モード）かつ `!getBlockedRONAppList().contains(pkg)` かつ `PackageInfo.requestedPermissions` に `android.permission.POST_PROMOTED_NOTIFICATIONS` が含まれていれば表示。
   - トグル変更時は `INotificationManager.setAllowOngoingActivity(pkg, uid, enabled)` を呼び出し、**内部で AOSP の `setCanBePromoted(pkg, uid, enabled, true)` も連動更新**します。

### 3-2. `framework-res.apk` 収録の標準ホワイトリスト一覧（One UI 9.0）

#### A. `config_DefaultOngoingActivityAllowPackages`（計 52 パッケージ）

| カテゴリ | 枠 | パッケージ名 |
| :--- | :--- | :--- |
| **Samsung システム / 純正（通常枠: 21）** | 通常 | `com.samsung.android.app.aodservice`, `com.samsung.android.app.clockpack`, `com.android.systemui`, `com.sec.android.app.shealth`, `com.samsung.android.app.interpreter`, `com.sec.android.app.clockpackage`, `com.sec.android.app.voicenote`, `com.samsung.android.app.notes`, `com.sec.android.app.safetyassurance`, `com.samsung.android.app.sreminder`, `com.samsung.android.gimbaltrackingkit`, `com.samsung.android.bixby.agent`, `com.samsung.android.sm_cn`, `com.samsung.android.oneconnect`, `com.samsung.android.smartmeeting`, `com.samsung.android.game.gametools`, `com.samsung.android.spay`, `com.android.bluetooth`（Auracast対応端末のみ）, `com.sec.android.app.fm`, `com.samsung.android.highqualityrecordingkit`, `com.samsung.wearable.armanager` |
| **Samsung 純正（RON枠: 1）** | `,on,RON` | `com.samsung.android.carlink` |
| **検証・サンプル（2）** | 通常 / `,on,RON` | `com.sampleapp`, `com.android.cts.verifier` (`,on,RON`) |
| **3rd-Party（通常枠: 11）** | 通常 | `com.ubercab`, `com.ubercab.eats`, `com.google.android.apps.maps`, `com.locnall.KimGiSa`, `com.nhn.android.nmap`, `com.kakao.taxi`, `com.lguplus.navi`, `com.towneers.www`, `com.naver.papago.plus`, `ai.perplexity.app.android`, `com.starbucks.co` |
| **3rd-Party（RON枠: 20）** | `,on,RON` | `com.google.android.apps.walletnfcrel`, `com.turkishairlines.mobile`, `com.daumkakao.android.brunchapp`, `com.hoice.thisstop`, `co.kr.catchtable.android.catchtable_app`, `de.komoot.android`, および Just Eat Takeaway 系 14 パッケージ（`com.justeat.app.uk`, `com.justeat.app.es`, `com.justeat.app.it`, `com.justeat.app.ie`, `at.lieferservice.android`, `com.yopeso.lieferando`, `com.takeaway.android`, `com.eat.ch`, `com.yourdelivery.pyszne`, `lu.takeaway.android`, `be.pizza.android`, `com.bgmenu.android`, `sk.azet.bistro`, `uk.takeaway.android`） |

#### B. `config_DefaultOngoingActivityRemoteViewAllowPackages`（3 パッケージ）
- `com.samsung.android.app.aodservice`
- `com.samsung.android.app.clockpack`
- `com.samsung.android.bixby.agent`

#### C. ハードコード例外（`OngoingActivityDataHelper.isExceptionalOngoingActivity`）
- `NotiRune.NOTI_ONGOING_GEMINI_DEMO == true` の場合、`com.google.android.googlequicksearchbox`（通知 ID `100`、チャンネル `convmode_notification_channel_id` ＝ Gemini Live）は無条件で OngoingActivity / Promoted 扱いになります。

---

## 4. Android 標準 Live Updates（Promoted Notifications）との互換ブリッジ ＆ 開発者オプション

### 4-1. 判定ロジックの正確なコード相当（`NotificationEntry`）

```kotlin
// 1) NotificationEntry.setSbn(sbn)
val isDevTestOn = Settings.Secure.getInt(cr, "enable_notification_nowbar_test", 0) == 1
val isAllowed = isDevTestOn || allowedOngoingActivityListManager.allowedList.contains(pkg)

if (isAllowed
    || !allowedOngoingActivityListManager.isAllowListUsing
    || entry.isAutomation() // extras["android.ongoingActivityNoti.automation"] == true
    || settingsHelper.isDevelopRonTestAllowed() // enable_notification_nowbar_test == 1
) {
    if (!allowedOngoingActivityListManager.blockedRONAppList.contains(pkg)) {
        entry.mIsRon = sbn.notification.hasPromotableCharacteristics()
    }
}

// 2) NotificationEntry.isOngoingActivity()
fun isOngoingActivity(): Boolean {
    if (NotiRune.NOTI_ONGOING_GEMINI_DEMO && isExceptionalOngoingActivity(this)) return true
    if (mSbn == null) return false
    if (mSbn.notification.extras.getInt("android.ongoingActivityNoti.style", 0) > 0) {
        mIsRon = false
        return true
    }
    return mIsRon
}

// 3) NotificationEntry.isPromotedState()
fun isPromotedState(): Boolean {
    if (NotiRune.NOTI_ONGOING_GEMINI_DEMO && isExceptionalOngoingActivity(this)) return true
    if (settingsHelper.isDevelopRonTestAllowed()) return true // enable_notification_nowbar_test == 1
    if (isAutomation()) return true
    if (mIsRon && !allowedOngoingActivityListManager.isAllowListUsing) return true
    return mIsPromoted // setRanking() で Ranking.isOngoingActivityTurnedOn() から同期
}
```

### 4-2. `Notification.hasPromotableCharacteristics()` の必須 7 条件（`framework.jar`）

以下 7 つを **すべて** 満たさないと `mIsRon = false` となり、開発者オプション ON でも Now Bar に出ません：

| # | メソッド / 条件 | 必要な設定 |
| :-: | :--- | :--- |
| 1 | `isRequestPromotedOngoing()` | `Notification.Builder.setRequestPromotedOngoing(true)`（`extras["android.requestPromotedOngoing"] = true`） |
| 2 | `isOngoingEvent()` | `Notification.Builder.setOngoing(true)`（`FLAG_ONGOING_EVENT`） |
| 3 | `hasTitle()` | `setContentTitle(...)` に空でないタイトルを設定 |
| 4 | `hasPromotableStyle()` | 標準スタイル（`null`）、`BigTextStyle`、`CallStyle`、または **`ProgressStyle`** |
| 5 | `!isGroupSummary()` | `setGroupSummary(true)` を**付けない** |
| 6 | `!containsCustomViews()` | `setCustomContentView` / `setCustomBigContentView` / `setCustomHeadsUpContentView` を**使わない** |
| 7 | `!isColorizedRequested()` | `setColorized(true)` を**付けない** |

> [!NOTE]
> `NotificationManagerService.fixNotificationWithChannel()` 側で `FLAG_PROMOTED_ONGOING` を付与するには、上記 7 条件に加えて **`android.permission.POST_PROMOTED_NOTIFICATIONS`** 権限、チャンネル重要度 `> IMPORTANCE_MIN`（`IMPORTANCE_LOW` 以上）、非バンドルチャンネルが必要です。アプリは必ずマニフェストに `POST_PROMOTED_NOTIFICATIONS` を宣言してください。

### 4-3. Android Live Updates → Now Bar / チップへのフィールド対応表

`mIsRon == true` の通知は `OngoingActivityController` と `OngoingActivityLayoutCreatorImpl` により以下のように自動変換されます：

| Android 通知 API（入力） | `OngoingActivityData` フィールド | UI 表示先（ステータスバーチップ / Now Bar） |
| :--- | :--- | :--- |
| `setSmallIcon(...)` | `mChipIcon`, `mNowbarIcon` | ステータスバーチップアイコン・Now Bar 左アイコン |
| `setShortCriticalText(...)` | `mExpandedChipText`, `mNowbarSecondaryInfo` | ステータスバーチップ内テキスト・Now Bar サブ行（2 行目） |
| `setContentTitle(...)`（`android.title`） | `mPrimaryInfo`, `mNowbarPrimaryInfo` | Now Bar メイン行（1 行目） |
| `Notification.ProgressStyle`（Segment / Point / TrackerIcon 等） | `NotificationRowContentBinderImpl` の標準 BigContentView 経由 | Now Bar 展開カード（`OngoingActivityLayoutCreatorImpl.createExpandView()` が Samsung 独自レイアウト生成をスキップし、Android 標準 `ProgressStyle` View をそのまま使用） |

### 4-4. 開発者向けオプション（`enable_notification_nowbar_test`）の正確な効果と限界

`SecSettings.apk` の `NotificationNowBarPreferenceController`（key: `notification_nowbar_test`）は **`Settings.Secure.enable_notification_nowbar_test`** に `0` / `1` を書き込むだけです（開発者向けオプション全体を OFF にすると `0` に戻ります）。

全システム APK / JAR 横断調査で確認された参照箇所は **`SystemUI` の `NotificationEntry.setSbn()` と `NotificationEntry.isPromotedState()` の 2 箇所のみ** です：

- **バイパスされるもの**:
  1. `AllowedOngoingActivityListManager.allowedList`（ホワイトリスト）チェック
  2. `Ranking.isOngoingActivityTurnedOn()`（アプリ個別の `allowOngoingActivity` 許可状態）チェック
- **バイパスされないもの**:
  1. `blockedRONAppList`（SCPM ブロックリスト）
  2. `Notification.hasPromotableCharacteristics()` の 7 条件
  3. `system_server`（`NotificationManagerService`）側の全処理（`POST_PROMOTED_NOTIFICATIONS` 権限検証、`mRonRemoteViewAllowList` による `expandedRemoteView` 削除、`SecAppShowLiveNotificationController` の設定画面表示有無）

---

## 5. サードパーティアプリ向け最小実装レシピ（Android 16+ 公開 API のみ）

Samsung 非公開 API を一切使わず、One UI 9 の Now Bar / ステータスバーチップおよび Android 標準 Live Updates の両方で動作する実装手順です（`compileSdk = 36` 以上）。

### Step 1: `AndroidManifest.xml` に権限を追加

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.POST_PROMOTED_NOTIFICATIONS" />
```

### Step 2: `ProgressStyle` + `setRequestPromotedOngoing(true)` で通知を発行（Kotlin）

```kotlin
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.Color
import android.os.Build

object LiveUpdateNotifier {

    const val CHANNEL_ID = "live_updates_progress"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        // IMPORTANCE_MIN 以下は昇格対象外になるため IMPORTANCE_DEFAULT または IMPORTANCE_LOW を指定
        val channel = NotificationChannel(
            CHANNEL_ID,
            "ライブ進捗",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(channel)
    }

    fun postProgressLiveUpdate(
        context: Context,
        notificationId: Int,
        smallIconRes: Int,
        title: String,
        contentText: String,
        shortCriticalText: String, // チップ・Now Bar 2行目に表示（短いテキスト推奨）
        progress: Int,             // 0..100
        contentIntent: PendingIntent? = null,
    ) {
        ensureChannel(context)
        val nm = context.getSystemService(NotificationManager::class.java)

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIconRes)
            .setContentTitle(title)          // 必須（非空）
            .setContentText(contentText)
            .setOngoing(true)                // 必須（FLAG_ONGOING_EVENT）
            .setOnlyAlertOnce(true)
            // 注意: setColorized(true) / setGroupSummary(true) / setCustom*View() は禁止

        if (contentIntent != null) {
            builder.setContentIntent(contentIntent)
        }

        if (Build.VERSION.SDK_INT >= 36) {
            val style = Notification.ProgressStyle()
                .setProgress(progress.coerceIn(0, 100))
                .setProgressSegments(
                    listOf(
                        Notification.ProgressStyle.Segment(100).setColor(Color.parseColor("#357CFF")),
                    ),
                )
            builder
                .setStyle(style)
                .setRequestPromotedOngoing(true)       // 必須（android.requestPromotedOngoing）
                .setShortCriticalText(shortCriticalText)
        }

        nm.notify(notificationId, builder.build())
    }
}
```

> [!TIP]
> - ランタイムで Promoted 許可状態を確認するには Android 16+ の `notificationManager.canPostPromotedNotifications()` を利用できます。未許可時は `Settings.ACTION_MANAGE_APP_POST_PROMOTED_NOTIFICATIONS`（`"android.settings.MANAGE_APP_POST_PROMOTED_NOTIFICATIONS"`）で設定画面へ誘導できます。
> - 非ホワイトリストのアプリを One UI 9 実機でテストする場合は、端末の **設定 → 開発者向けオプション →「すべてのアプリのライブ通知」**（または後述の `adb` コマンド）を ON にして検証してください。

---

## 6. 内部キー・アクション・Settings リファレンス（AI 参照用辞書）

### 6-1. `Settings` キー一覧

| テーブル | キー名 | 役割 |
| :--- | :--- | :--- |
| `Settings.Secure` | `enable_notification_nowbar_test` | 開発者オプション「すべてのアプリのライブ通知」（`0` / `1`） |
| `Settings.System` | `now_bar_aod_enabled` | AOD 上の Now Bar 表示 ON/OFF（`0` / `1`） |
| `Settings.System` | `key_now_bar_servicebox_music` | メディアプレーヤーの Now Bar 表示 |
| `Settings.System` | `key_now_bar_com_samsung_android_smartsuggestions` | Now Brief の Now Bar 表示 |
| `Settings.System` | `key_now_bar_com_google_android_googlequicksearchbox` | Google スポーツ／ファイナンス等の Now Bar 表示 |
| `Settings.System` | `key_now_bar_com_nhn_android_search` | Naver Sports の Now Bar 表示 |
| `Settings.System` | `key_now_bar_flash_light` | フラッシュライトの Now Bar 表示 |
| `Settings.System` | `support_nowbar_naver_sports` | Naver Sports サポート有効状態 |
| `Settings.Global` | `brief_now_bar_need_to_unlock` | Now Brief タップ時のロック解除要否 |
| `Settings.Global` | `show_brief_without_unlock` | ロック解除前の Now Brief 表示可否 |

### 6-2. システム Broadcast Action 一覧（`services.jar` → `SystemUI`）

- `com.samsung.intent.action.ONGOING_ACTIVITY_LIST_CHANGED`（許可パッケージリスト変更）
- `com.samsung.intent.action.ONGOING_ACTIVITY_LIST_USING_CHANGED`（`isAllowListUsing` / `blockedRONAppList` 変更）
- `com.samsung.intent.action.ONGOING_ACTIVITY_SETTING_CHANGED`（個別アプリの `allowOngoingActivity` 変更）
- `com.samsung.intent.action.ONGOING_ACTIVITY_PACKAGE_ADD` / `_REMOVE` / `_RESET`

### 6-3. `NowBarItem.extraData` 内部キー（`nowbar_key_*`）

`nowbar_key_actual_package_name`, `nowbar_key_app_icon`, `nowbar_key_app_search_data_card`, `nowbar_key_briefcard_type`, `nowbar_key_call_chip_bg`, `nowbar_key_call_type`, `nowbar_key_chronometerPosition`, `nowbar_key_chronometerRemoteViewPosition`, `nowbar_key_close_nowbar_card`, `nowbar_key_has_fullscreen_card`, `nowbar_key_ignore_bouncer`, `nowbar_key_is_automation`, `nowbar_key_is_group_summary`, `nowbar_key_linear_gradient`, `nowbar_key_media_bg_color_primary`, `nowbar_key_media_extracted_colors`, `nowbar_key_media_has_album_art`, `nowbar_key_media_is_playing`, `nowbar_key_media_is_white_album_art`, `nowbar_key_need_to_blockcard`, `nowbar_key_need_to_expand_state`, `nowbar_key_need_to_fullview`, `nowbar_key_need_to_hide_content`, `nowbar_key_new_briefcard`, `nowbar_key_new_card`, `nowbar_key_nowbar_icon_type`, `nowbar_key_only_app_icon`, `nowbar_key_only_small_icon`, `nowbar_key_screen_type`, `nowbar_key_second_info_icon`, `nowbar_key_when`

### 6-4. Samsung 独自通知 Extras（参考：内部解析用／サードパーティ非推奨）

> [!WARNING]
> 以下は Samsung システムおよびホワイトリスト提携アプリが使用する非公開 Extras です。サードパーティアプリでは使用せず、第 5 章の Android 標準 Live Updates API を使用してください。

- **基本 / チップ**: `android.ongoingActivityNoti.style`, `primaryInfo`, `secondaryInfo`, `description`, `chipBgColor`, `chipIcon`, `chipExpandedText`, `chipExpandedView`, `firstIcon`, `secondIcon`, `secondaryInfoIcon`, `actionType`, `actionBgColor`, `actionPrimarySet`
- **Now Bar 専用**: `nowbarPrimaryInfo`, `nowbarSecondaryInfo`, `nowbarIcon`, `nowbarIconType`, `nowbarRemoteView`, `nowbarExpandRemoteView`, `nowbarExtraData`, `nowbarChronometerPosition`, `nowbarCallChronometerWithText`, `nowBarHasFullscreenCard`, `subScreenNowbarRemoteView`, `subScreenExpandedRemoteView`, `nowbarExpandRemoteViewOnSubScreen`, `nowbarPendingIntentOnSubScreen`
- **進捗 / クロノメータ / 展開**: `progress`, `progressMax`, `progressIndeterminate`, `progressSegments`, `progressSegments.icon`, `progressSegments.progressColor`, `progressSegments.segmentColor`, `progressSegments.segmentStart`, `chronometerRemoteView`, `chronometerRemoteViewPosition`, `chronometerRemoteViewTag`, `expandedRemoteView`（`mRonRemoteViewAllowList` 外は `system_server` で削除）
- **AOD / オートメーション**: `aodRemoteAppIcon`, `aodRemoteAppName`, `aodRemoteAppPendingIntent`, `automation`, `automationPackage`

---

## 7. 実機での検証コマンドとトラブルシューティング

### 7-1. `adb` 検証コマンド

```bash
# 開発者オプション「すべてのアプリのライブ通知」の現在値確認
adb shell settings get secure enable_notification_nowbar_test

# 有効化 / 無効化（テスト用）
adb shell settings put secure enable_notification_nowbar_test 1
adb shell settings put secure enable_notification_nowbar_test 0

# Now Bar 関連の設定キー一覧を確認
adb shell settings list system | grep -iE "now_bar|nowbar"
adb shell settings list global | grep -iE "brief|now_bar"

# SystemUI 内の NowBarItemManager / OngoingActivityCoordinator の稼働状態を確認
adb shell dumpsys activity service com.android.systemui/.SystemUIService | grep -iE "NowBarItemManager|isNowBarVisible|OngoingActivityCoordinator|AppSearchObserverCallbackManager"

# 各アプリの allowOngoingActivity 許可状態を確認
adb shell dumpsys notification | grep "allowOngoingActivity="
```

### 7-2. よくあるハマりポイント

| 症状 | 主な原因と対策 |
| :--- | :--- |
| 開発者オプション ON なのに Now Bar に出ない | `Notification.hasPromotableCharacteristics()` の 7 条件のいずれかを満たしていない。特に `setColorized(true)`・`setCustom*View()`・`setGroupSummary(true)` の混入、または `setOngoing(true)` / `setRequestPromotedOngoing(true)` / 非空 `setContentTitle()` の漏れを確認する。 |
| 通知は通常シェードに出るがチップ・Now Bar にならない | チャンネル重要度が `IMPORTANCE_MIN`（`1`）以下になっている、または `enable_notification_nowbar_test` が `0` でアプリがホワイトリスト外。チャンネル重要度は `IMPORTANCE_LOW` 以上に設定する。 |
| Now Bar の 2 行目やステータスバーチップに文字が出ない | `setShortCriticalText(...)` が未設定。`OngoingActivityController` は RON 通知の `mExpandedChipText` と `mNowbarSecondaryInfo` に `getShortCriticalText()` を割り当てる。 |
| AOD 画面で Now Bar が 1 枚しか出ない／出ない | AOD では仕様上最大 1 枚表示。また `Settings.System.now_bar_aod_enabled = 0` のときは充電アニメーション（`CHARGING_VI`）以外は非表示になる。 |
| カスタム `expandedRemoteView` が反映されない | `NotificationManagerService.fixNotification()` が `mRonRemoteViewAllowList`（`aodservice` / `clockpack` / `bixby.agent` のみ）以外のアプリから `android.ongoingActivityNoti.expandedRemoteView` を強制削除する。標準の `Notification.ProgressStyle` を使用する。 |
| `PromotedNotificationsInteractor` を追っても Now Bar の挙動が説明できない | One UI 9 の Now Bar は AOSP の `PromotedNotificationsInteractor` ではなく、`NotificationEntry.mIsRon` → `OngoingActivityController` → `FaceWidgetNotificationControllerWrapper` → `NowBarItemManager` 経路で描画される。 |
