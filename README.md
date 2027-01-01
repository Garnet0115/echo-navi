# Echo Navi

**English** | [日本語](#日本語) | [中文](README.zh.md) | [한국어](README.ko.md) | [Español](README.es.md)

A floating ◁ ○ □ navigation bar for unlocked/rooted Amazon Echo Show devices
running Fire OS, where the system navigation bar is suppressed
(`qemu.hw.mainkeys=0` is already set, yet no bar is shown).

Built and tested on an Echo Show 8 (2nd gen, `athena`, Fire OS build 7860)
unlocked with saiyaku-athena + boot-root, keeping Alexa alive while
sideloading apps such as NewPipe and Nova Launcher.

## Features

- ◁ Back (via accessibility service)
- ○ Home; long-press ○ toggles between Nova Launcher and the stock
  Amazon home (`com.amazon.paladin`) by explicit launch
- □ App drawer (built-in), or launch NewPipe, or Recents — configurable.
  Note: Fire OS on Echo Show has no Recents UI, so Recents does nothing there.
- Drag the bar anywhere; position is saved and restored after reboot
- Fades to a configurable opacity after a configurable idle time
- Settings screen: bar size (50–150%), idle opacity, idle timeout,
  □ button action

## Install

Requires root ADB (e.g. boot-root) to grant two permissions:

```sh
adb install echo-navi-v1.1.0.apk
adb shell appops set app.garnet.muse.echobtn SYSTEM_ALERT_WINDOW allow
adb shell settings get secure enabled_accessibility_services
# if empty/null:
adb shell settings put secure enabled_accessibility_services app.garnet.muse.echobtn/app.garnet.muse.echobtn.NavAccessibilityService
# if something is already set, append ":app.garnet.muse.echobtn/app.garnet.muse.echobtn.NavAccessibilityService" instead of overwriting
adb shell settings put secure accessibility_enabled 1
adb shell am start-foreground-service -n app.garnet.muse.echobtn/.BtnService
```

The accessibility service is only used for Back/Recents global actions;
it does not read window content.

## Notes

- Long-press ○ switches homes by explicitly launching the other launcher;
  it does not change the default home app. If you disabled
  `com.amazon.paladin`, switching back to the stock home will fail.
- Uninstall: `adb uninstall app.garnet.muse.echobtn`

## Self-update

Settings screen ("Navi設定 / Navi Setting") has a "Check for updates"
button. It checks GitHub Releases, downloads the new APK, and opens the
system installer (you may need to allow installing unknown apps once).

## About the author

I live in Japan and call myself an ideas man. I think I have curiosity and imagination, but I can't program at all, so I leave that side to my reliable partner. Respect to the pioneers around the world. And please, send me your opinions and any edge cases you notice — the more, the better.

## License

MIT. Author: Muse feat.Garnet

---

## 日本語

Echo Naviは、BLU（ブートローダーアンロック）済みEcho ShowのFire OS向け
フローティングナビゲーションバーです。Echo Showは `qemu.hw.mainkeys=0` が
入っていてもシステムのナビバーが表示されないため、アプリに入ると戻る手段が
なくなります。本アプリは画面上に◁○□バーを常駐させてそれを解決します。

Echo Show 8 第2世代（`athena`、Fire OS 7860）をsaiyaku-athena + boot-rootで
アンロックし、Alexaを維持したままNewPipeやNova Launcherを入れた環境で
動作確認しています。

### 機能

- ◁ 戻る（ユーザー補助サービス経由）
- ○ ホーム。長押しでNova Launcherと標準ホーム（`com.amazon.paladin`）を切替
- □ アプリドロワー（内蔵）。NewPipe起動や履歴にも変更可能。
  ※Echo ShowのFire OSには履歴画面自体が無いため、履歴は無反応です
- ドラッグで自由移動、位置は保存され再起動後も復元
- 無操作で薄くなる（薄さ・秒数は設定可能）
- 設定画面: バーの大きさ（50〜150%）、無操作時の薄さ、薄くなるまでの秒数、
  □ボタンの動作

### インストール

root ADB（boot-root等）で権限を2つ付与する必要があります。

```sh
adb install echo-navi-v1.1.0.apk
adb shell appops set app.garnet.muse.echobtn SYSTEM_ALERT_WINDOW allow
adb shell settings get secure enabled_accessibility_services
# 空/nullの場合:
adb shell settings put secure enabled_accessibility_services app.garnet.muse.echobtn/app.garnet.muse.echobtn.NavAccessibilityService
# 既に何か入っている場合は上書きせず、末尾に
# ":app.garnet.muse.echobtn/app.garnet.muse.echobtn.NavAccessibilityService" を追記
adb shell settings put secure accessibility_enabled 1
adb shell am start-foreground-service -n app.garnet.muse.echobtn/.BtnService
```

ユーザー補助サービスは戻る/履歴のグローバルアクション専用で、
画面内容は読み取りません。

### 注意

- ○長押しの切替は相手ランチャーの明示起動で、デフォルトホームは変更しません。
  `com.amazon.paladin` を無効化していると標準ホームへ戻れません
- アンインストール: `adb uninstall app.garnet.muse.echobtn`

### 自己アップデート

設定画面（Navi設定）の「アップデートを確認」から、GitHub Releasesの
最新版を確認してダウンロードし、インストーラを開きます。
初回のみ「不明なアプリのインストール」の許可が必要な場合があります。

### 作者について

日本在住、自称アイデアマンです。興味と発想力はあるのかと思いますが、プログラミングが全然できないので、そっち方面は頼れる相棒に任せてます。世界中の先駆者に敬意を。そしてみんなの意見や、気になるエッジケースはドシドシ連絡ください。

### ライセンス

MIT。作者: Muse feat.Garnet
