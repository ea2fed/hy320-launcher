# Compatibilidad conocida — HY320 Launcher 0.3.0

HY320 Launcher **no asume** que todos los proyectores vendidos como «HY320» tengan el
mismo hardware ni el mismo firmware. Cada acceso externo se comprueba en tiempo de
ejecución con `PackageManager.resolveActivity`; si una pantalla no existe, la app
muestra «no disponible» o prueba una alternativa.

## 1. Unidad verificada

| Dato | Valor |
|---|---|
| Producto | HY320 (proyector Android) |
| SoC | Allwinner H713 |
| GPU | Mali-G31 |
| Memoria | ~1 GB de RAM (~939 MiB visibles) |
| Android | 11 (API 30) |
| Build de firmware | `UI_Veng.projector.20241226.174652` |
| Kernel | `5.4.99` |
| Hardware / placa (declarados por Android) | `sun50iw12p1` / `sun50iw12` |
| Fabricante / modelo / marca (declarados) | `askey` / `adt3` / `ADT-3` |
| Pantalla | 1920×1080, 320 ppp (×2,0) |
| Versiones probadas | **0.3.0** normal y **0.3.0 HOME** como launcher predeterminado |

El firmware declara valores de una base de desarrollo (`adt3` / `ADT-3` / `askey`) y el
Hardware SoC no es consultable desde una app normal en Android 11 (`Build.SOC_*` llegó
en API 31). La ficha de H713 / Mali-G31 / ~1 GB corresponde a las especificaciones
comerciales de la unidad de referencia; el launcher muestra siempre lo que declara
Android.

> **Otras unidades «HY320»** (otras fechas de firmware, otro `ro.hardware`, Android 12+,
> otro fabricante o una ROM modificada) están **sin verificar**. No se garantiza
> compatibilidad con todas las revisiones comercializadas con ese nombre.

Antes de instalar en otra unidad:

```sh
adb -s "$ADB_DEVICE" shell getprop ro.product.manufacturer
adb -s "$ADB_DEVICE" shell getprop ro.hardware
adb -s "$ADB_DEVICE" shell getprop ro.build.display.id
adb -s "$ADB_DEVICE" shell getprop ro.build.version.release
# Para cada destino de la tabla siguiente:
adb -s "$ADB_DEVICE" shell cmd package resolve-activity --brief -a <ACCION>
# o: adb -s "$ADB_DEVICE" shell cmd package resolve-activity --brief -n <PAQUETE>/<CLASE>
```

## 2. Destinos usados por el launcher

Resueltos con `resolve-activity` y probados abriendo cada pantalla desde el UID normal de
la app (sin permisos) en la unidad de referencia.

| Opción | Acción / componente | Destino verificado | Resultado | Alternativa |
|---|---|---|---|---|
| Mosaico **HDMI** | `com.softwinner.awlivetv/.MainActivity` con `input_source=HDMI2` | `awlivetv` | OK | `awsource`, `tv.settings/.system.InputsActivity` |
| Proyección | `com.htc.htcsettings/com.htc.activity.ProjectionActivity3` | misma | OK | `ProjectionActivity4` |
| Trapezoidal | menú de proyección (aviso + abrir) | `ProjectionActivity3` | OK | — |
| Enfoque | diálogo propio con las teclas F+/F− | — | informativo (sin pantalla OEM accesible) | — |
| Imagen | `com.htc.htcsettings/com.htc.activity.PictureModeActivity` | misma | OK | `BrightnessActivity` |
| Sonido | diálogo propio → `intent.start.volume` / `SoundChannelActivity` | `SoundChannelActivity` | OK | aviso de teclas del mando |
| Wi-Fi | `android.settings.WIFI_SETTINGS` | `com.htc.htcsettings/.activity.WIFIActivity` | OK* | componente `WIFIActivity` |
| Bluetooth | `android.settings.BLUETOOTH_SETTINGS` | `com.htc.htcsettings/.activity.BluetoothSettingActivity` | OK | componente |
| Fuente de arranque | `com.htc.htcsettings/com.htc.activity.SignalActivity` | misma | OK | `OtherSettingsActivity` |
| Ajustes originales | `com.htc.htcsettings/com.htc.activity.HomeActivity` | misma | OK | — |
| Launcher original | `com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity` | misma | OK | — |
| Aplicaciones | pantalla propia `AppsActivity` | — | OK | — |
| **Herramientas → Opciones para desarrolladores** | `android.settings.APPLICATION_DEVELOPMENT_SETTINGS` | `com.android.tv.settings/.system.development.DevelopmentActivity` | OK | guía manual + «Abrir Ajustes» |
| Herramientas → USB y depuración | información en pantalla | — | aviso + acceso OEM | — |
| Herramientas → Ajustes avanzados OEM | `com.htc.htcsettings/com.htc.activity.OtherSettingsActivity` | misma | OK | aviso |
| Herramientas → Administración de aplicaciones | `android.settings.MANAGE_APPLICATIONS_SETTINGS` | `com.android.tv.settings/.device.apps.AppsActivity` | OK | `tv.settings/...AppsActivity`, `MainSettings` |
| Herramientas → Red y conectividad | `com.android.tv.settings/.connectivity.NetworkActivity` | misma | OK | `WIFI_SETTINGS`, `MainSettings` |
| Herramientas → Información del dispositivo (Android) | `android.settings.DEVICE_INFO_SETTINGS` | `com.android.tv.settings/.about.AboutActivity` | OK | `tv.settings/.about.AboutActivity`, `MainSettings` |
| Herramientas → Diagnóstico e información | pantalla propia `DeviceInfoActivity` | — | OK | — |
| Herramientas → Acerca de / Licencia | `AboutActivity`, `LicenseActivity` | — | OK (GPL-3.0 en assets) | — |
| Diagnóstico → Estado del sistema | `com.android.tv.settings/.about.StatusActivity` | misma | OK | `tv.settings/.about.AboutActivity`, `MainSettings` |
| Diagnóstico → Acerca de Android | `com.android.tv.settings/.about.AboutActivity` | misma | OK | `MainSettings` |
| Ajustes de Android (genérico) | `android.settings.SETTINGS` | `com.android.tv.settings/.MainSettings` | OK (alternativa) | `MainSettings` |

\* El portal cautivo del router puede superponerse al abrir Wi-Fi en una red sin
Internet; no es una pantalla del launcher ni del firmware.

**No existe en este firmware:** `android.settings.USB_SETTINGS` (por eso la opción USB
es informativa), `ACCESSIBILITY_SETTINGS`, `TETHER_SETTINGS`, `DISPLAY_SETTINGS`,
`STORAGE_SETTINGS` y una actividad útil para `DATE_SETTINGS`.

## 3. Verificación funcional de la 0.3.0

- **13 mosaicos**: los 13 accesos abren la pantalla esperada y vuelven al launcher.
- **Herramientas**: las 8 filas están disponibles; desarrollo, USB, OEM, apps, red,
  información del dispositivo, diagnóstico y acerca de funcionan.
- **Navegación**: HOME, Atrás, D-pad, teclado (TAB/Enter) y ratón (rueda/clic) sin
  selectores intermedios ni bucles; 0 `ResolverActivity`.
- **HDMI**: apertura y vuelta correctas en ciclos consecutivos con Atrás y HOME.
- **Diagnóstico**: solo lectura; la app no solicita permisos y no muestra SSID/BSSID/RSSI
  (requerirían ubicación) ni interfaces de red (Android 11 no las expone a apps sin
  permisos).
- **Tras reinicio**: la 0.3.0 HOME se recupera en ~49 s desde el arranque, conserva rol
  y preferencia, y la calibración del proyector queda intacta.

## 4. Pendiente de verificar

- Otras builds de firmware HY320 (`UI_Veng.projector.*` con otra fecha), otros
  `ro.hardware` y proyectores «HY320» de otros fabricantes: la app mostrará «no
  disponible» o usará alternativas; sin prueba física.
- Escenario real de una unidad de fábrica con **opciones de desarrollador
  desactivadas** (`development_settings_enabled=0`): la ruta de aviso está implementada,
  pero solo se ha comprobado en pruebas controladas, no en una unidad virgen.
- Activación del HOME por interfaz sin ADB (Ajustes → Aplicación de inicio): no
  verificada en la unidad de referencia; la vía probada es `cmd package
  set-home-activity`.
- Android 12 o superior: la app declara `targetSdk 30`; no se ha probado en versiones
  más recientes.
- Combinaciones de teclado/ratón distintas de las probadas y mandos IR que no sean el
  original.
