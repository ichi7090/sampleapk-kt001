# sampleapk-kt001
ａｎｄｒｏｉｄ開発ひな形

# Android Single-Activity / 1-Screen-1-File Template

外部ライブラリやXMLレイアウトに依存せず、Android標準SDKのViewコード生成のみで構築するAndroidアプリテンプレートです。  
AI（LLM）に最小限のファイルだけを渡して安全かつ高速に機能追加・改修を行うことを目的としています。

## 1. ディレクトリ構成

```text
app/src/main/java/com/example/singlefileapp/
├── MainActivity.kt    # 共通基盤（画面遷移・戻る制御・SharedPreferences・HTTP通信）
├── MainScreen.kt      # メイン画面
└── SettingsScreen.kt  # 設定画面
```

---

## 2. AI向け設計方針・コーディング規則（プロンプト添付用）

本リポジトリのコードをAIに生成・修正させる際は、以下の規則を厳守させること。

### アーキテクチャ規則
1. **1画面1ファイル原則**:
   - 1つの画面につき1つの `.kt` ファイル（例: `HogeScreen.kt`）にUI生成・イベント処理・画面固有ロジックをすべて集約すること。
   - 画面ごとに `Activity` や `Fragment`、`ViewModel`、`Adapter` などのクラス・ファイルを細分化しないこと。
2. **XMLレイアウト禁止**:
   - `res/layout/*.xml` は一切使用しない。UIはすべてKotlinコード上で `LinearLayout`, `ScrollView`, `TextView`, `EditText`, `Button` 等の標準Viewをインスタンス化して構築すること。
3. **外部ライブラリ追加禁止（ゼロ依存）**:
   - `app/build.gradle.kts` の `dependencies` にサードパーティライブラリ（AndroidX, Jetpack Compose, Retrofit, OkHttp, Gson等）を追加しないこと。
   - 通信は `java.net.HttpURLConnection`、JSON処理は `org.json.JSONObject` / `JSONArray`、永続化は `android.content.SharedPreferences`、非同期処理は `Thread` + `Handler(Looper.getMainLooper())` など、すべてAndroid標準SDKのみで実装すること。
4. **単一Activity・View差し替え方式**:
   - 画面遷移は `MainActivity` の `showScreen(view, addToBackStack)` を使用し、ルートコンテナ（`FrameLayout`）内のViewを差し替えることで行う。
   - 新しい画面を追加する場合も `AndroidManifest.xml` は変更しないこと。

### コーディングスタイル規則
1. **UI構築の書き方**:
   - 各画面クラスは `class XxxScreen(private val app: MainActivity)` のシグネチャを持ち、`fun buildView(): View` でルートViewを返すこと。
   - レイアウト構築は上から下へ直線的に記述し、部品の生成・プロパティ設定（`.apply { ... }`）・イベントリスナー登録・`addView()` の流れを明確に保つこと。
2. **共通処理の集約**:
   - 複数画面から利用する設定値の読み書き、API通信、トースト表示、ダイアログ表示は `MainActivity` にメソッドとして集約し、各画面からは `app.xxx()` で呼び出すこと。
3. **出力形式（AIへの依頼時）**:
   - 修正依頼時は、断片的なスニペットではなく **対象ファイルの先頭（`package` 宣言）から末尾まで省略なしの完全なコード** を出力すること。

---

## 3. ビルド方法（GitHub Actions）

- `main` ブランチへのプッシュ、または GitHub の **Actions** タブから `Build Android APK` を手動実行（`workflow_dispatch`）すると自動でビルドが走る。
- 完了後、ワークフロー実行画面下部の **Artifacts** (`android-apk`) から `app-debug.apk` をダウンロードできる。
