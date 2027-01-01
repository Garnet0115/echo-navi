# Echo Navi

[English](README.md) | [日本語](README.md#日本語) | [中文](README.zh.md) | **한국어** | [Español](README.es.md)

> 이 문서는 기계 번역된 것이며, 영어판과 일본어판이 기준입니다.

시스템 탐색 모음이 억제된 Fire OS를 실행하는 잠금 해제/root된 Amazon Echo Show 기기용 플로팅 ◁ ○ □ 탐색 모음입니다(`qemu.hw.mainkeys=0`이 이미 설정되어 있어도 모음이 표시되지 않습니다).

saiyaku-athena + boot-root로 잠금을 해제하고, Alexa를 유지하면서 NewPipe와 Nova Launcher 같은 앱을 사이드로딩한 Echo Show 8(2세대, `athena`, Fire OS build 7860)에서 빌드하고 테스트했습니다.

## 기능

- ◁ 뒤로(접근성 서비스를 통해)
- ○ 홈; ○를 길게 누르면 명시적 실행으로 Nova Launcher와 기본 Amazon 홈(`com.amazon.paladin`) 사이를 전환합니다
- □ 앱 서랍(내장), 또는 NewPipe 실행, 또는 최근 앱 — 설정 가능합니다.
  참고: Echo Show의 Fire OS에는 최근 앱 UI가 없으므로, 그곳에서는 최근 앱이 아무 동작도 하지 않습니다.
- 모음을 어디로든 드래그할 수 있으며, 위치가 저장되어 재부팅 후 복원됩니다
- 설정 가능한 유휴 시간이 지나면 설정 가능한 불투명도로 희미해집니다
- 설정 화면: 모음 크기(50–150%), 유휴 불투명도, 유휴 시간 초과, □ 버튼 동작

## 설치

두 가지 권한을 부여하려면 root ADB(예: boot-root)가 필요합니다:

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

접근성 서비스는 뒤로/최근 앱 전역 동작에만 사용되며, 창 내용을 읽지 않습니다.

## 참고 사항

- ○를 길게 누르면 다른 런처를 명시적으로 실행하여 홈을 전환합니다. 기본 홈 앱을 변경하지는 않습니다. `com.amazon.paladin`을 비활성화했다면 기본 홈으로 다시 전환하는 데 실패합니다.
- 제거: `adb uninstall app.garnet.muse.echobtn`

## 자체 업데이트

설정 화면("Navi設定 / Navi Setting")에는 "Check for updates" 버튼이 있습니다. GitHub Releases를 확인하고, 새 APK를 다운로드한 뒤, 시스템 설치 프로그램을 엽니다(알 수 없는 앱 설치를 한 번 허용해야 할 수 있습니다).

## 작성자에 대하여

저는 일본에 살고 있으며 스스로를 아이디어맨이라고 부릅니다. 호기심과 상상력은 있다고 생각하지만 프로그래밍은 전혀 못해서, 그쪽은 믿음직한 파트너에게 맡기고 있습니다. 전 세계의 선구자들에게 경의를 표합니다. 그리고 여러분의 의견과 눈에 띄는 엣지 케이스는 무엇이든 보내주세요 — 많을수록 좋습니다.

## 라이선스

MIT. 작성자: Muse feat.Garnet
