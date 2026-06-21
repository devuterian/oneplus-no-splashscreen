<div align="center">

# ≡ OnePlus No Splashscreen

### TMAP、NAVER Map、Baemin の起動画面を静かにする LSPosed モジュール

[한국어](README.md) | [English](README.en.md) | **日本語**

</div>

このモジュールは、特定アプリの起動時に出るスプラッシュ、全画面広告 Activity、大きな起動画像をできるだけ短くします。

すべてのスプラッシュを完全に消すものではありません。Android の starting window はアプリのコードより先に表示されることがあるため、LSPosed のアプリ側 hook だけでは完全には防げません。このプロジェクトでは、その後に表示される画面をできるだけ早く隠すことを目的にしています。

## 機能

- TMAP `com.skt.tmap.ku`: `TmapIntroActivity` の起動フローをスキップします。
- NAVER Map `com.nhn.android.nmap`: Google ad activity を閉じ、大きな起動画像と背景を隠します。
- NAVER Map: 通常のランチャー起動を維持し、ルート画面へ誤って入らないようにします。
- NAVER Map: アプリが自動回転を再度有効にしようとした場合でも、縦向き固定を維持します。
- Baemin 解析 APK `com.sampleapp`: `StoryAdFullScreenActivity` を閉じます。

## 互換性

- Android 8.0 以降
- LSPosed、または互換性のある Xposed 環境
- scope に登録されているアプリ:
  - `com.skt.tmap.ku`
  - `com.nhn.android.nmap`
  - `com.sampleapp`

**注意:** このモジュールはアプリ内部のクラス名を直接 hook します。アプリ更新でクラスやメソッドが変わると、一部の機能が動かなくなる可能性があります。

## インストール

1. APK をビルドします。

```sh
./gradlew assembleDebug
```

2. 端末にインストールします。

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

3. LSPosed で `No Splash` モジュールを有効にします。
4. 上記 3 つの対象アプリを scope で選択します。
5. 端末を再起動するか、対象アプリを強制終了してから再度開きます。

## ビルド

```sh
./gradlew assembleDebug
```

出力先:

```text
app/build/outputs/apk/debug/app-debug.apk
```

簡単な回帰チェック:

```sh
./scripts/check.sh
```

## トラブルシュート

- 効果がない場合は、まず LSPosed でモジュールが有効か確認してください。
- 対象アプリが module scope に入っているか確認してください。
- アプリを強制終了してから、もう一度開いてください。
- それでも動かない場合は、Xposed log で `NoSplash:` を確認してください。
- NAVER Map の実際の UI まで消える場合は、起動画像のヒューリスティックが広すぎます。その場合は正確な resource ID ベースの hook に絞る必要があります。

## 緊急停止

問題が起きた場合は、LSPosed でこのモジュールを無効にして再起動してください。APK を削除しても構いません。

```sh
adb uninstall com.marierie.nosplash
```

## 注意事項

- このモジュールは広告サーバーやアプリデータを変更しません。
- Android の starting window 自体を削除するものではありません。
- root/Xposed 環境は端末ごとの差があります。実機で確認してから使ってください。
- `apks/` と `analysis/` はローカル解析用ファイルなので、リポジトリには含めません。

## ライセンス

ライセンスファイルはまだありません。
