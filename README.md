# iOS Launcher (MVP)

Xiaomi の HyperOS や Oppo の ColorOS のように、Android の上に載せる
「独自ホームアプリ(ランチャー)」の第一歩となる MVP です。
見た目は iOS 26 系のガラス質感・スクワークル型アイコン・フローティング Dock を意識しています。

## 実装済みの機能

- **HOME ランチャーとして起動可能**（`AndroidManifest.xml` に `CATEGORY_HOME` を設定済み）
- インストール済みアプリを `LauncherApps` API で取得し、ホーム画面に表示
- 複数ページ対応のホーム画面（4列グリッド、スワイプでページ送り、ページインジケータ）
- 下部固定のガラス風 **Dock**（先頭4アプリを自動配置）
- ホーム下端を上にスワイプすると **全アプリ一覧（ドロワー）** が開く。検索バー付き
- ドロワーを下にスワイプするとホームへ戻る
- iOS のアプリアイコンに近い **スクワークル(超楕円)形状** でアイコンをマスク
- タップ時にアイコンが軽く縮む簡易プレスアニメーション

## まだ未実装（次のステップ候補）

- アイコンの並び替え・フォルダ分け（jiggle mode）
- ウィジェット
- コントロールセンター（画面右上からのスワイプ）
- 通知シェード / ステータスバーのカスタムUI
- 壁紙をユーザーが選べるようにする
- 設定アプリ（アイコン形状、グリッド列数、テーマカラーなどのカスタマイズ）
- SF Pro 相当のカスタムフォント適用（`res/font` に配置して `Type.kt` を差し替え）

## セットアップ手順

1. [Android Studio](https://developer.android.com/studio)（Koala 以降推奨）をインストール
2. このフォルダを `File > Open` で開く（`iOSLauncher` フォルダごと選択）
3. 初回は Gradle Sync が走り、Gradle Wrapper の実体（`gradle-8.7-bin.zip`）が
   自動ダウンロードされます（ネット接続が必要）
4. 実機 or エミュレータ（**Android 8.0 / API 26 以上**）を接続し、Run ▶ ボタンで実行
5. アプリを起動したら、端末の「設定 > アプリ > デフォルトアプリ > ホームアプリ」から
   `iOS Launcher` をデフォルトホームに設定すると、ホームボタンでこのランチャーが開きます

## プロジェクト構成

```
app/src/main/java/com/oyu/ioslauncher/
├── MainActivity.kt          # 画面遷移(ホーム⇔ドロワー)のルート
├── model/AppInfo.kt         # アプリ1件分のデータモデル
├── data/AppRepository.kt    # LauncherApps でインストール済みアプリを取得
└── ui/
    ├── theme/                # 色・タイポグラフィ・スクワークル形状
    ├── home/                 # ホーム画面・Dock・アイコン
    └── drawer/               # 全アプリ一覧(ドロワー)
```

## デザインメモ（iOS 26 風にするための要点）

- **アイコン形状**: `ui/theme/Shape.kt` の `SquircleShape` が肝。単なる角丸(RoundedCornerShape)
  ではなく超楕円(superellipse)にすることで iOS らしい柔らかい角になります。
- **ガラス質感**: 半透明の白 + 薄いボーダー + わずかなシャドウで表現（`Dock.kt`）。
  Android 12 (API 31) 以降であれば `RenderEffect.createBlurEffect` を
  `Modifier.graphicsLayer { renderEffect = ... }` に噛ませると本物のすりガラス(背景ぼかし)
  にできます。次のステップで対応可能です。
- **配色**: 紫〜藍のグラデーション壁紙（`Color.kt` の `Wallpaper*`）。iOS のダークモード的な
  トーンに寄せています。

パッケージ名 `com.oyu.ioslauncher` は仮のものです。実際に配布する場合は
`app/build.gradle.kts` の `namespace` / `applicationId` を変更してください。
