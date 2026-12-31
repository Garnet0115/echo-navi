# Muse Echo Navi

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
adb install muse-echo-navi-v1.0.0.apk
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

## License

MIT. Author: Muse feat.Garnet
