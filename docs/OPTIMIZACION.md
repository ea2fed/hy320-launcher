# Optimización personalizada del sistema (debloating) — guía y advertencias

HY320 Launcher y la optimización de Android son **dos cosas distintas**:

- **HY320 Launcher** es una aplicación normal, sin permisos, que sustituye la pantalla
  de inicio. No desactiva ni desinstala nada.
- **La optimización del sistema** consiste en desactivar o desinstalar aplicaciones del
  firmware que no se usan. Se aplicó de forma manual en la unidad de referencia durante
  la fase 2F, con comprobaciones después de cada paso.

> **Advertencia importante.** Las desactivaciones y desinstalaciones de esta guía **solo
> se han validado en la unidad de referencia** (HY320, Android 11, build
> `UI_Veng.projector.20241226.174652`, Allwinner H713). **No es una lista universal de
> debloating** ni debe aplicarse automáticamente a cualquier proyector Android. Otras
> unidades o firmware pueden tener dependencias distintas. No existe HY320 Toolkit ni
> ningún mecanismo de eliminación masiva en este proyecto.

## 1. Qué se identificó y por qué

Durante la auditoría de las aplicaciones del firmware se clasificaron los paquetes por
función real, privilegios, consumo y dependencias. Los criterios para prescindir de una
app fueron: no usarla, no ser necesaria para proyección/HDMI/calibración/imagen/audio/
Bluetooth/Wi-Fi/USB/ADB/recuperación, y tener una reversión clara.

Se **conservaron expresamente** (no se tocan):

- HY320 Launcher y el **launcher original HTC** (`com.htc.htclauncherhighenglishd08`).
- **Aplicaciones protegidas**: F-Droid, Google Play Store, Google Play Services (GMS),
  Google Services Framework (GSF) y los módulos de GMS que usan YouTube, Netflix, Plex
  o File Manager+.
- VLC, YouTube, Netflix, Plex, File Manager+ (`com.alphainventor.filemanager`),
  `com.android.nfx` (servicio de accesibilidad para Netflix), Android System WebView
  (`com.android.webview`).
- DragonBox, Local Update (`com.softwinner.update`), gestor de archivos OEM
  (`com.softwinner.TvdFileManager`), `ImageParser`, `settingsassist`, teclado, overlays
  de tema, `providers.tv`, MusicFX y MTP.
- Servicios esenciales de HDMI, proyección, calibración, enfoque, imagen, audio,
  Bluetooth, Wi-Fi, USB, ADB y recuperación.

## 2. Perfil personalizado aplicado (fase 2F)

El usuario seleccionó un perfil personalizado (no los perfiles conservador,
minimalista o avanzado completos). Consta de **5 desactivaciones y 4 desinstalaciones**,
además de **9 paquetes que ya estaban desactivados** de fases anteriores. Estado final:
**14 paquetes en `-d`** y **4 apps de usuario desinstaladas**.

Datos completos: `docs/data/perfil_2f.csv`.

### 2.1 Desactivados en el perfil 2F (reversible, datos conservados)

| Paquete | App | Tipo | Motivo / efecto |
|---|---|---|---|
| `com.android.toofifi` | tranScreen (casteo inalámbrico) | usuario (uid 1000) | Casteo AirPlay/Miracast/DLNA/Huawei Cast; 9 servicios activos y subida de logs; no se usa |
| `com.mphotool.airplay` | FtAirPlayApp | usuario | Receptor AirPlay; 2 servicios activos; no se usa |
| `com.softwinner.miracastReceiver` | MiracastReceiver | sistema | Receptor Miracast AOSP heredado; inactivo |
| `android.rockchip.update.service` | System Update (Rockchip) | sistema | Actualizador residual; su dependencia con Local Update es unidireccional (rockchip → Allwinner) |
| `com.mobisystems.office` | OfficeSuite | **sistema** | Suite ofimática no usada; se desactiva, no se desinstala |

### 2.2 Desinstalados en el perfil 2F (datos privados no recuperables)

| Paquete | App | Motivo |
|---|---|---|
| `com.android.chrome` | Chrome | Navegador no usado; **WebView es otro paquete** (`com.android.webview`) y se conserva |
| `com.internet.tvbrowser` | TV Browser | Navegador no usado; 0 referencias en apps protegidas |
| `cm.aptoide.pt` | Aptoide | Tienda de terceros no usada |
| `cm.aptoidetv.pt.cvt_hv553` | Aptoide TV | Tienda de terceros no usada |

Antes de desinstalar se comprobó que eran apps de **usuario** (no componentes del
sistema) y que ninguna app protegida dependía de ellas como librería. Las referencias
de Play/GMS a Chrome son intents opcionales a un navegador (Custom Tabs), no
dependencias; tras desinstalarlo, Play, GMS y las apps siguen abriendo.

### 2.3 Desactivados en fases anteriores (se conservan así)

`com.android.nfc`, `com.hotack.hotackfeaturestest`, `com.htc.eventuploadservice`,
`com.htc.htcotaupdate`, `com.htc.hyk_test`, `com.htc.storeos`,
`com.softwinner.agingdragonbox`, `com.softwinner.awlogsettings` y
`com.softwinner.dragonatt`. Motivos: NFC no usado, utilidades de pruebas/fábrica,
telemetría/OTA HTC y tienda OEM. Todos son reversibles con `pm default-state`.

## 3. Dependencias y verificación previa

- **Chrome ≠ WebView**: el proveedor de WebView es `com.android.webview`
  (83.0.4103.120); sigue siendo el proveedor tras desinstalar Chrome.
- **Rockchip vs Local Update**: `android.rockchip.update.service` llama a
  `com.softwinner.update/com.softwinner.update.ui.AbUpdate`, pero Local Update tiene 0
  referencias a Rockchip. Tras desactivar Rockchip, «Actualización local / OTA / Dynamic
  System Update» sigue abriendo; no se ejecutó ninguna actualización.
- **OfficeSuite** es app de sistema (`/product/app/...`): se desactivó, no se borraron
  sus archivos.
- **Casteo**: `toofifi` y `airplay` están relacionados funcionalmente (comparten
  `sharedUserId` declarado), pero tienen uid distinto; se desactivaron de menor a mayor
  acoplamiento (`miracastReceiver` → `airplay` → `toofifi`).
- **GMS/Play/GSF**: no se tocaron; GMS mantiene sus 8–9 servicios y es necesario para
  YouTube, Netflix y la tienda. No se recomienda desactivarlos.
- **Cada cambio** se verificó con: HOME/rol, calibración, Wi-Fi, Bluetooth, audio,
  HDMI, ajustes OEM, launcher HTC, Local Update y 0 errores de logcat.

## 4. Resultados antes y después

Medición equivalente (instantáneas y ventana de CPU de 120 s), en
`docs/data/optimizacion_2f.csv`.

| Métrica | Antes | Después |
|---|---:|---:|
| Almacenamiento libre (`Data-Free`) | 1 878,6 MiB | 2 201,8 MiB (**+323,2 MiB**) |
| Servicios activos | 44 | **32** (−12) |
| Puertos TCP en escucha | 11 | **4** |
| Hilos | 1 104 | **1 007** |
| Procesos | 216 | 214 |
| Paquetes instalados / terceros | 119 / 13 | **115 / 9** |
| Paquetes en `-d` | 9 | **14** |
| PSS de procesos eliminados (toofifi 20,0 + rockchip 6,8 + airplay 5,7) | 32,5 MB | **0** |
| Errores logcat / ANR | 0 | **0** |

- **Ganancia directa atribuible**: 323,2 MiB de almacenamiento y 32,5 MB de PSS de
  procesos que dejan de existir en reposo, 12 servicios activos menos, 7 puertos TCP
  menos y 6 receptores de arranque suprimidos.
- **No atribuible**: MemAvailable y PSS total de todos los procesos no mejoraron en las
  instantáneas (más apps en caché tras la validación); las temperaturas no se usan como
  prueba. Ver [Rendimiento](RENDIMIENTO.md) para las gráficas y la metodología.

### 4.1 Verificación tras reinicio

Tras el reinicio único de comprobación (fase 2G): 115 paquetes, 9 terceros, 14 en `-d`
(con `enabled=3` en los 5 nuevos), los 4 desinstalados siguen ausentes, sin
reactivaciones ni reinstalaciones, HOME 0.3.0, calibración intacta, Wi-Fi/Bluetooth OK,
HDMI y ajustes OEM operativos, 0 errores. Servicios: 42 en frío → 32 al final del
monitor de 10 min. Puertos: 4 estables; durante el arranque Plex abrió `*:32500` de
forma transitoria y lo cerró al morir el proceso.

## 5. Pérdidas de funcionalidad

- **Casteo inalámbrico**: sin AirPlay, Miracast, DLNA ni duplicación inalámbrica
  (`toofifi`, `airplay`, `miracastReceiver`). HDMI, Wi-Fi, Bluetooth y USB siguen
  funcionando.
- **Actualizador Rockchip**: desaparece «System Update» de Rockchip. **Local Update de
  Allwinner** (`com.softwinner.update`) sigue disponible; `settingsassist` y la
  recuperación local no se han tocado. Esto no es una recomendación de actualizar el
  firmware; solo indica que la vía de recuperación sigue presente.
- **OfficeSuite**: deja de estar disponible la suite ofimática OEM.
- **Navegadores y tiendas**: sin Chrome, TV Browser, Aptoide ni Aptoide TV. Se
  conservan Android System WebView y Play Store/F-Droid (protegidas).
- **NFC y utilidades de fábrica/telemetría HTC**: desactivadas desde fases previas.
- **Sin validación online**: las apps multimedia abren sin Internet; no se ha probado
  la reproducción en streaming.

## 6. Reversión de la optimización

Los cambios de esta guía son **independientes** de HY320 Launcher. Para revertirlos hace
falta ADB (o una herramienta equivalente) y, en las desinstalaciones, disponer de los
APK originales que hayas conservado tú mismo (este repositorio **no distribuye APK ni
datos de aplicaciones del fabricante**).

```sh
A="adb -s $ADB_DEVICE"

# 1) Volver al estado de fábrica de los paquetes desactivados (datos conservados).
#    Usa default-state, no enable (default-state restaura enabled=0, el original).
for p in \
  com.android.toofifi com.mphotool.airplay com.softwinner.miracastReceiver \
  android.rockchip.update.service com.mobisystems.office; do
  $A shell pm default-state --user 0 "$p"
done

# 2) Reinstalar las apps desinstaladas desde TUS copias de los APK/splits:
$A install-multiple -r <ruta-a-tu-copia>/chrome.apk ...
$A install-multiple -r <ruta-a-tu-copia>/tvbrowser-base.apk <splits...>
$A install-multiple -r <ruta-a-tu-copia>/aptoide.apk
$A install-multiple -r <ruta-a-tu-copia>/aptoidetv.apk
```

- Los **datos privados** de las cuatro apps desinstaladas se borraron y no se
  recuperan; las apps vuelven vacías.
- Comprueba después: `pm list packages -d` (debe reducirse), la apertura de HDMI,
  ajustes OEM, Wi-Fi, Bluetooth, audio y Local Update.
- Un restablecimiento de fábrica del proyector recupera todas las apps del sistema y sus
  estados originales, pero **borra todos los datos del usuario**.

## 7. Lo que no se debe hacer

- No copies esta lista a ciegas en otro proyector ni en otra versión de firmware.
- No desinstales apps de sistema ni fuerces paradas (`force-stop`) de servicios del
  firmware.
- No desactives GMS, GSF, Play Store, F-Droid, WebView, el launcher original ni los
  servicios de HDMI/proyección/calibración/audio/Bluetooth/Wi-Fi/USB.
- No actives Internet para «probar» sin revisar antes la exposición de la red.
- No uses herramientas de eliminación masiva ni scripts que no puedas revertir.
- Si aparece cualquier regresión, revierte primero el último cambio y verifica HDMI,
  ajustes OEM y la vuelta al launcher original.
