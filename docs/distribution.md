# 配布・JitPack・独立 Consumer 検証ガイド

## 配布アーティファクト

公開対象は `:onecompose` モジュールの `release` publication（AAR + `sources.jar` + POM + Gradle Module Metadata）のみです。カタログアプリ `:app` および `verification/consumer` は配布対象に含めません。

| 環境 | Maven 座標 |
| :--- | :--- |
| ローカル開発 | `io.github.fun7772ei:onecompose:1.2.0-SNAPSHOT` |
| JitPack | `com.github.fun7772ei:OneCompose:<tag-or-commit-sha>` |

`jitpack.yml` は `openjdk17` を選択し、`scripts/jitpack-prepare.sh` で Android SDK Platform 36 および Build Tools 35.0.0 のライセンス受諾と導入を確認したうえで `sh gradlew :onecompose:publishReleasePublicationToMavenLocal` を実行します。

---

## JitPack での導入

### Public リポジトリとして公開している場合

`settings.gradle.kts`:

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

`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.fun7772ei:OneCompose:v1.2.0") // または固定 commit SHA
}
```

### Private リポジトリのまま JitPack を利用する場合

1. JitPack に GitHub アカウントでサインインし、認証トークン（`jp_...`）を取得します。
2. 利用側プロジェクトの `settings.gradle.kts` に認証情報を設定します（トークンは `local.properties` や環境変数から読み込み、Git にコミットしないでください）：

```kotlin
maven {
    url = uri("https://jitpack.io")
    credentials {
        username = providers.environmentVariable("JITPACK_TOKEN").orNull
            ?: providers.gradleProperty("jitpack.token").orNull
            ?: ""
    }
    content { includeGroup("com.github.fun7772ei") }
}
```

---

## ローカル Maven 発行と独立 Consumer 検証

ユーザーのグローバル `~/.m2` を汚さずに、JitPack 座標と POM 推移依存解決をローカルで完全再現する検証スクリプトを用意しています：

```powershell
# 隔離ローカル Maven リポジトリへ JitPack 座標で発行し、verification/consumer を POM-only でビルド検証
.\scripts\verify-jitpack.ps1

# 公開済みタグ / コミット SHA を JitPack リモートから取得して検証する場合
.\scripts\verify-jitpack.ps1 -Revision 'v1.2.0'
```

`verification/consumer` には OneCompose のソースコードも `project(":onecompose")` 依存も含まれておらず、発行された AAR と POM の推移依存だけで Android アプリがビルドできることを保証します。

また、カタログアプリ `:app` 自体をローカル発行済み AAR に切り替えてビルドすることもできます：

```powershell
.\gradlew.bat :onecompose:publishReleasePublicationToOneComposeLocalRepository
.\gradlew.bat :app:assembleDebug -Ponecompose.usePublishedArtifact=true
```
