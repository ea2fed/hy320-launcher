# Solución de problemas

Antes de abrir una incidencia, comprueba estos puntos y reúne la información indicada
(sin datos personales: nada de IP, SSID, MAC, número de serie, correo ni capturas con
esos datos).

## 1. La instalación falla

| Error de `adb install` | Causa habitual | Solución |
|---|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` / `signatures do not match` | Ya hay una versión instalada firmada con otra clave (por ejemplo, una compilación propia o de pruebas) | Fija el launcher original, desinstala `org.ea2fed.hy320launcher` e instala el APK oficial. Pierdes solo las preferencias del launcher |
| `INSTALL_FAILED_VERSION_DOWNGRADE` | El APK tiene un `versionCode` menor que el instalado | No debería ocurrir con la 0.3.0 oficial; si pasa, desinstala e instala, o usa un APK más reciente |
| `INSTALL_PARSE_FAILED_NO_CERTIFICATES` / `INSTALL_PARSE_FAILED_INCONSISTENT_CERTIFICATES` | APK corrupto o descarga incompleta | Vuelve a descargar y comprueba `sha256sum -c SHA256SUMS` |
| `INSTALL_FAILED_INVALID_APK` | APK modificado o empaquetado con otra herramienta | Usa el APK oficial de la release; si lo compilas tú, sigue [Compilación](COMPILACION.md) |
| `device unauthorized` | ADB no tiene autorizada la clave RSA del equipo | Acepta el diálogo de depuración USB en el proyector o vuelve a autorizar la clave desde tu equipo; no copies claves de otros equipos |
| `device offline` / `no devices` | Cable/red, depuración desactivada o IP incorrecta | Comprueba `adb devices`, que la depuración ADB esté activa y que el equipo esté en la misma red; usa `-s <dispositivo>` si hay varios |
| `Permission denied` al ejecutar scripts | Falta permiso de ejecución | `chmod +x scripts/*.sh` |

Si falla la instalación **sin ADB** desde USB: comprueba que el APK está completo, que
el firmware permite instalar orígenes desconocidos para el gestor de archivos y que la
memoria USB es FAT32. El menú exacto varía según el firmware.

## 2. Se queda en el selector de launcher o entra en bucle

1. Pulsa **HOME** o **Atrás** con el mando; si responde, entra en **Launcher original**
   (mosaico de la pantalla principal) para volver al HTC.
2. Por ADB, fija el HTC como HOME y desinstala la app o instala la normal:
   ```sh
   adb -s "$ADB_DEVICE" shell cmd package set-home-activity --user 0 \
       com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity
   adb -s "$ADB_DEVICE" uninstall org.ea2fed.hy320launcher
   ```
3. No reinicies a ciegas. Procedimiento completo en [Recuperación](RECUPERACION.md).

## 3. La pantalla se queda en negro o no abre el HDMI

- **HDMI sin señal**: el mosaico HDMI abre `awlivetv` y selecciona `input_source=HDMI2`.
  Comprueba cable, fuente y entrada; prueba el alternativo selector `awsource` o
  «Entradas» de Android TV desde los Ajustes.
- Comprueba que el proyector no está en otra entrada o con una app OEM en primer plano:
  pulsa HOME con el mando.
- Si la app se cerró, mira `adb logcat -d | grep -E "FATAL EXCEPTION|AndroidRuntime"`
  (solo la salida de HY320 Launcher; no publiques logs con datos personales).
- Si aparece el portal cautivo del router al abrir Wi-Fi, no es un fallo de la app:
  ocurre cuando hay red local sin Internet (ver [Seguridad](SEGURIDAD.md)).

## 4. Las pantallas OEM no abren o dicen «no disponible»

HY320 Launcher comprueba cada destino con `resolveActivity`. Si tu firmware no tiene esa
actividad, la fila muestra «· no disponible» y el aviso correspondiente. No es un fallo
de la app: ese firmware no ofrece la pantalla. Consulta la tabla de
[Compatibilidad](COMPATIBILIDAD.md) y, si conoces el componente alternativo en tu
unidad, abre una incidencia con el resultado de `cmd package resolve-activity`.

## 5. El diagnóstico no muestra IP ni interfaces de red

Es lo esperado: la app no pide permisos y Android 11 no permite enumerar interfaces sin
ellos. Usa «Estado del sistema (Android)» o «Red y conectividad» desde Herramientas. La
app tampoco muestra SSID, BSSID ni RSSI porque requieren ubicación.

## 6. La lista de aplicaciones está vacía o incompleta

La lista incluye apps con `MAIN` + `LAUNCHER` o `MAIN` + `LEANBACK_LAUNCHER`, salvo
HY320 Launcher. Si una app no aparece, puede que no declare esas categorías o que esté
deshabilitada. Comprueba con `adb shell cmd package resolve-activity --brief -n <pkg>/<act>`.

## 7. Problemas al compilar

- **`Falta .../aapt2` o `android.jar`**: instala Android SDK build-tools 36.1.0 y la
  plataforma API 30, o define `ANDROID_SDK_ROOT`, `BT_DIR` y `ANDROID_JAR`.
- **`Falta la clave de firma`**: indica `HY320_KEYSTORE` o crea tu clave según
  [Compilación](COMPILACION.md).
- **`Falta la contraseña`**: define `HY320_KS_PASS` (y `HY320_KEY_PASS` si difiere) o
  crea `<keystore>.pass` con dos líneas (almacén y clave) y permisos `0600`.
- **El APK no es reproducible**: usa exactamente el mismo JDK, build-tools y plataforma;
  JDK o `d8` distintos pueden cambiar el `classes.dex`.
- **`aapt2` se queja de XML**: no añadas comentarios con `--` dentro de comentarios XML;
  revisa el manifiesto.

## 8. Problemas al regenerar las gráficas

```sh
python3 scripts/generar_graficas.py
```

- No necesita dependencias externas; si falla, revisa que existan los CSV de
  `docs/data/` y que uses Python 3.8 o superior.
- Para obtener también PNG: `python3 scripts/generar_graficas.py --png` (requiere
  `rsvg-convert` instalado).
- Las gráficas SVG se muestran directamente en GitHub; no las edites a mano: cambia los
  datos o el script y vuelve a generarlas.

## 9. Información útil para una incidencia

Incluye siempre, sin datos personales:

- versión de HY320 Launcher (`0.3.0`, código 3) y variante (`normal` o `home`);
- build de firmware aproximada (por ejemplo, «Android 11, HY320,
  `UI_Veng.projector.…`»), sin número de serie;
- pasos para reproducir el fallo y qué esperabas que ocurriera;
- si es un mosaico o fila concreta, cuál;
- salida de `adb logcat` filtrada por tu app y por `FATAL EXCEPTION`, revisada antes
  para quitar IP, SSID, cuentas y números de serie.

No adjuntes APK propietarios del firmware, capturas con datos personales ni claves.
Para vulnerabilidades, usa el canal privado de [SECURITY.md](../SECURITY.md).
