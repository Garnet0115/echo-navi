# Echo Navi

[English](README.md) | [日本語](README.md#日本語) | **中文** | [한국어](README.ko.md) | [Español](README.es.md)

> 本文档为机器翻译，如有出入，以英文版和日文版为准。

一款适用于已解锁/root 的 Amazon Echo Show 设备（运行 Fire OS）的悬浮 ◁ ○ □ 导航栏。在这类设备上，系统导航栏被抑制（即使已设置 `qemu.hw.mainkeys=0`，也不会显示导航栏）。

已在 Echo Show 8（第 2 代，`athena`，Fire OS build 7860）上构建和测试，该设备使用 saiyaku-athena + boot-root 解锁，在保留 Alexa 的同时侧载了 NewPipe 和 Nova Launcher 等应用。

## 功能

- ◁ 返回（通过无障碍服务）
- ○ 主页；长按 ○ 可通过显式启动在 Nova Launcher 和 Amazon 原生主页（`com.amazon.paladin`）之间切换
- □ 应用抽屉（内置），或启动 NewPipe，或最近任务——可配置。
  注意：Echo Show 上的 Fire OS 没有最近任务界面，因此在那里最近任务没有任何作用。
- 可将导航栏拖到任意位置；位置会被保存，重启后恢复
- 在可配置的闲置时间后，淡化为可配置的不透明度
- 设置界面：导航栏大小（50–150%）、闲置不透明度、闲置超时、□ 按钮操作

## 安装

需要 root ADB（例如 boot-root）来授予两项权限：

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

无障碍服务仅用于返回/最近任务的全局操作；它不会读取窗口内容。

## 注意事项

- 长按 ○ 通过显式启动另一个启动器来切换主页；它不会更改默认主页应用。如果你禁用了 `com.amazon.paladin`，切换回原生主页将会失败。
- 卸载：`adb uninstall app.garnet.muse.echobtn`

## 自我更新

设置界面（"Navi設定 / Navi Setting"）有一个 "Check for updates" 按钮。它会检查 GitHub Releases，下载新的 APK，并打开系统安装程序（你可能需要一次性允许安装未知应用）。

## 关于作者

我住在日本，自称是一个点子王。我想我有好奇心和想象力，但我完全不会编程，所以那方面就交给我可靠的伙伴了。向全世界的先驱者致敬。另外，请把你的意见和你注意到的任何边缘情况都发给我——越多越好。

## 许可证

MIT。作者：Muse feat.Garnet
