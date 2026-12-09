# Evolución Xhirox AI

Este repositorio es una copia de Muun Wallet (Android, licencia MIT) rebautizada como
**Evolución Xhirox AI** y con un panel propio de personalización.

## Qué cambia respecto de Muun

1. **Nombre de la app**: en la variante `prod` se muestra como *Evolución Xhirox AI*
   (`android/apolloui/build.gradle`, `resValue "string", "app_name", ...`).
2. **Panel nuevo**: Ajustes → Configuración avanzada → *Evolución Xhirox AI*
   (`ui/evolucion/EvolucionSettingsFragment.kt`).
3. **Tres ajustes locales**, guardados solo en el teléfono
   (`data/preferences/EvolucionSettingsRepository.kt`):

   | Ajuste | Qué hace hoy |
   | --- | --- |
   | País | Guarda el código ISO del país elegido y lo muestra en el panel. |
   | Versión de Muun mostrada | Guarda la etiqueta de versión que quieras mostrar. La versión real sigue visible en el panel. |
   | Modelo de teléfono mostrado | Guarda la etiqueta del modelo que quieras mostrar. |

Ninguno de los tres se envía a ningún servidor: son preferencias locales.

## Ícono y logo

- **Ícono de la app**: `ic_launcher`, `ic_launcher_round` y `ic_launcher_foreground` en
  todas las densidades (`mipmap-*`). Es una "X" con degradado azul→cian sobre fondo
  azul noche, y `ic_launcher_background` ahora es `#0B0E14`.
- **Logotipo**: se reemplazó `wordmark_blue_beta_big_top` en todas las densidades
  (`drawable-*`), que es el que se usa en la pantalla de inicio y en las pantallas de
  acción simple.
- La pantalla de inicio ya no reproduce el logo animado de Muun: siempre muestra el
  wordmark propio.

Los originales están en el historial de git, por si quieres volver atrás.

## Lo que NO se tocó (a propósito)

- `applicationId` sigue siendo `io.muun.apollo`. Cambiarlo rompe el plugin de Google
  Services, porque `google-services.json` está atado a ese paquete. Si algún día registras
  tu propio proyecto de Firebase, cambia el `applicationId` **y** agrega tu propio
  `google-services.json` en `android/apolloui/src/prod/release/`.
- No se falsifica el modelo real del dispositivo ni la versión real frente a los servidores
  de Muun. Eso sería telemetría engañosa y además estos datos se usan para soporte y
  diagnóstico.

## Cómo compilar

Los requisitos están en `BUILD.md`: OpenJDK 11+, Go 1.24.x, Android NDK ≥ 22, Docker ≥ 28
y `ANDROID_NDK_HOME` configurado.

```shell
libwallet/librs/makelibs.sh
tools/bootstrap-gomobile.sh
tools/libwallet-android.sh
./gradlew :android:apolloui:assembleProdRelease
```

El APK sale en `android/apolloui/build/outputs/apk/prod/release/`.

## Advertencia importante

Muun no es solo la app: también es su backend (Houston). Un APK recompilado apunta a los
servidores de producción de Muun usando sus credenciales, así que lo más probable es que
no funcione como billetera real (o que Muun lo bloquee). Para tener una app propia que
opere de verdad necesitas tu propio backend, tus propias claves y tu propio proyecto de
Firebase. La licencia MIT te permite copiar y modificar el código, pero sí exige mantener
el aviso de copyright original (`LICENSE`).
