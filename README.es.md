# Echo Navi

[English](README.md) | [日本語](README.md#日本語) | [中文](README.zh.md) | [한국어](README.ko.md) | **Español**

> Este documento es una traducción automática; las versiones en inglés y japonés son las autorizadas.

Una barra de navegación flotante ◁ ○ □ para dispositivos Amazon Echo Show desbloqueados/con root que ejecutan Fire OS, donde la barra de navegación del sistema está suprimida (`qemu.hw.mainkeys=0` ya está configurado, pero no se muestra ninguna barra).

Creada y probada en un Echo Show 8 (2.ª generación, `athena`, Fire OS build 7860) desbloqueado con saiyaku-athena + boot-root, manteniendo Alexa activa mientras se instalaban aplicaciones como NewPipe y Nova Launcher mediante sideloading.

## Características

- ◁ Atrás (mediante el servicio de accesibilidad)
- ○ Inicio; mantén pulsado ○ para alternar entre Nova Launcher y la pantalla de inicio original de Amazon (`com.amazon.paladin`) mediante un lanzamiento explícito
- □ Cajón de aplicaciones (integrado), o iniciar NewPipe, o Recientes: configurable.
  Nota: Fire OS en Echo Show no tiene interfaz de Recientes, por lo que Recientes no hace nada allí.
- Arrastra la barra a cualquier lugar; la posición se guarda y se restaura tras reiniciar
- Se atenúa hasta una opacidad configurable después de un tiempo de inactividad configurable
- Pantalla de ajustes: tamaño de la barra (50–150%), opacidad en inactividad, tiempo de espera de inactividad, acción del botón □

## Instalación

Requiere ADB con root (p. ej., boot-root) para conceder dos permisos:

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

El servicio de accesibilidad solo se utiliza para las acciones globales de Atrás/Recientes; no lee el contenido de las ventanas.

## Notas

- Mantener pulsado ○ cambia de pantalla de inicio lanzando explícitamente el otro launcher; no cambia la aplicación de inicio predeterminada. Si desactivaste `com.amazon.paladin`, volver a la pantalla de inicio original fallará.
- Desinstalar: `adb uninstall app.garnet.muse.echobtn`

## Actualización automática

La pantalla de ajustes ("Navi設定 / Navi Setting") tiene un botón "Check for updates". Comprueba GitHub Releases, descarga el nuevo APK y abre el instalador del sistema (es posible que tengas que permitir una vez la instalación de aplicaciones desconocidas).

## Sobre el autor

Vivo en Japón y me llamo a mí mismo un hombre de ideas. Creo que tengo curiosidad e imaginación, pero no sé programar en absoluto, así que dejo esa parte a mi fiable compañero. Respeto a los pioneros de todo el mundo. Y por favor, enviadme vuestras opiniones y cualquier caso límite que notéis: cuantos más, mejor.

## Licencia

MIT. Autor: Muse feat.Garnet
