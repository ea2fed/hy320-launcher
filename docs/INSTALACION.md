# Instalación y configuración inicial

Probado en una unidad **HY320** con Android 11 (build de firmware
`UI_Veng.projector.20241226.174652`, hardware declarado `sun50iw12p1`, Allwinner H713,
GPU Mali-G31, ~1 GB de RAM). Otras revisiones comercializadas como HY320 pueden variar:
consulta [Compatibilidad conocida](COMPATIBILIDAD.md).

HY320 Launcher se instala como una **aplicación normal** (no del sistema). No necesita
root, ni desbloquear el bootloader, ni cambiar SELinux, ni tocar el firmware. La app
declara **cero permisos**.

## 1. Antes de empezar

- **Conserva el launcher original (HTC) instalado y habilitado.** Es tu vía de
  recuperación si algo no responde.
- Prueba primero la **aplicación normal** (`HY320Launcher-0.3.0.apk`). Activar la
  variante HOME es opcional y conviene hacerlo solo cuando la app ya funciona.
- Descarga los APK y `SHA256SUMS` desde
  [GitHub Releases](https://github.com/ea2fed/hy320-launcher/releases/tag/v0.3.0) y
  comprueba la suma SHA-256 antes de instalar:

```sh
sha256sum -c SHA256SUMS
```

- La app no necesita Internet. Puedes instalar sin conexión a la red.

## 2. Instalar con ADB

Con ADB inalámbrico ya activo en el proyector (o ADB por USB):

```sh
export ADB_DEVICE=<IP_DEL_PROYECTOR>:5555     # o el número de serie si es por USB
adb -s "$ADB_DEVICE" install -r HY320Launcher-0.3.0.apk
adb -s "$ADB_DEVICE" shell am start -n org.ea2fed.hy320launcher/.MainActivity
```

El repositorio incluye un script que comprueba la identidad declarada por el
dispositivo, la firma del APK y que no sea la variante HOME:

```sh
export ADB_DEVICE=<IP_DEL_PROYECTOR>:5555
scripts/instalar.sh --simular
scripts/instalar.sh
```

Si conoces la huella SHA-256 de tu certificado de firma, puedes exigirla:

```sh
export HY320_CERT_SHA256=<huella_sha256_del_certificado>
```

Opcionalmente, para limitar la instalación a la build probada:

```sh
export HY320_BUILD_ESPERADO=UI_Veng.projector.20241226.174652
export HY320_MANUFACTURER_ESPERADO=askey
export HY320_HARDWARE_ESPERADO=sun50iw12p1
```

### Variante normal y variante HOME

| | `HY320Launcher-0.3.0.apk` | `HY320Launcher-0.3.0-home.apk` |
|---|---|---|
| Filtro `HOME` en `MainActivity` | No | **Sí** |
| Cómo aparece en HOME | No aparece | Aparece como candidato a launcher |
| Uso recomendado | Probar la app o usarla como app normal | Launcher predeterminado del proyector |
| Mismo paquete (`org.ea2fed.hy320launcher`) | Sí | Sí |
| Misma firma requerida para actualizar | Sí | Sí |

Ambas comparten paquete y versión (`0.3.0`, `versionCode 3`). Android solo permite
instalar una de ellas a la vez, y **la firma debe coincidir** con la instalación
previa para usar `adb install -r`. Si la app instalada procede de una compilación
propia (otra clave), desinstálala primero o compila con tu propia clave.

> **Firma de distribución.** Los APK de la release oficial están firmados con una clave
> de distribución dedicada. Su certificado y su gestión se documentan en
> [Compilación](COMPILACION.md). No es la clave de pruebas usada durante el desarrollo
> interno; por eso un APK oficial **no actualiza** una instalación previa firmada con
> otra clave sin desinstalar antes (ver [Recuperación](RECUPERACION.md), sección 5).

## 3. Instalar sin ADB (si el firmware lo permite)

Muchas unidades HY320 incluyen un gestor de archivos (`com.softwinner.TvdFileManager`
en la unidad de referencia) que permite instalar un APK desde un USB:

1. Copia el APK a una memoria USB en FAT32 y conéctala al proyector.
2. Abre el gestor de archivos OEM y selecciona el APK.
3. Si Android lo pide, activa la instalación de orígenes desconocidos para esa fuente
   (Ajustes de Android TV → Seguridad / Aplicaciones) y confirma.
4. Abre «HY320 Launcher» desde la lista de aplicaciones o desde el mosaico
   «Aplicaciones».

El menú exacto de «orígenes desconocidos» depende del firmware. En la unidad de
referencia **no se ha verificado por interfaz** la ruta para fijar la app como HOME sin
ADB; la vía comprobada es `cmd package set-home-activity` (sección 5). Si tu firmware
ofrece «Aplicación de inicio» o «Abrir de forma predeterminada» en Ajustes de Android TV
→ Aplicaciones → HY320 Launcher, puedes usarlo; si no, el mosaico «Launcher original»
siempre vuelve al launcher del fabricante.

## 4. Configuración inicial

1. **Primera apertura**: el foco está en el mosaico **HDMI**. Pulsa OK para ir a la
   entrada HDMI o usa las flechas para moverte por los mosaicos.
2. **Ajustes OEM**: los mosaicos «Proyección», «Trapezoidal», «Imagen», «Wi-Fi»,
   «Bluetooth», «Fuente de arranque» y «Ajustes originales» abren las pantallas
   originales del firmware. HY320 Launcher no modifica sus valores.
3. **Herramientas** (barra inferior): abre opciones de desarrollo, diagnóstico,
   administración de apps, red, información del dispositivo y «Acerca de».
4. No hay que conceder permisos: la app no los solicita.

## 5. Activar la variante HOME (opcional)

### Por ADB (vía verificada)

Con la variante HOME descargada en `dist/HY320Launcher-0.3.0-home.apk`:

```sh
export ADB_DEVICE=<IP_DEL_PROYECTOR>:5555
scripts/home_activar.sh --simular
scripts/home_activar.sh --probar-home
```

El script instala la variante HOME, fija `org.ea2fed.hy320launcher/.MainActivity` como
launcher predeterminado (`cmd package set-home-activity` y rol HOME) y verifica la
resolución de `MAIN`+`HOME`. Si la verificación falla, intenta restaurar el launcher
original (`com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity`) y la app
normal. Revisa siempre la salida antes de dar el cambio por bueno.

### Manualmente

```sh
A="adb -s $ADB_DEVICE"
$A install -r dist/HY320Launcher-0.3.0-home.apk
$A shell cmd package set-home-activity --user 0 org.ea2fed.hy320launcher/.MainActivity
$A shell cmd package resolve-activity --brief -a android.intent.action.MAIN \
   -c android.intent.category.HOME | tail -1
$A shell input keyevent 3     # debe quedar HY320 Launcher
```

Si `set-home-activity` no basta, añade el rol:

```sh
$A shell cmd role add-role-holder --user 0 android.app.role.HOME org.ea2fed.hy320launcher
```

### Por interfaz (no verificada en la unidad de referencia)

En Ajustes de Android TV → Aplicaciones → HY320 Launcher → «Aplicación de inicio» /
«Abrir de forma predeterminada», elige HY320 Launcher. Los ajustes HTC también suelen
permitir fijar el inicio. Si algo falla, vuelve al launcher original con el mosaico
«Launcher original» o con el procedimiento de [Recuperación](RECUPERACION.md).

## 6. Modo desarrollador: activación legítima y advertencia USB

HY320 Launcher **no activa ni modifica** la depuración ADB, el desbloqueo OEM, el modo
USB ni ninguna propiedad persistente. La opción «Herramientas → Opciones para
desarrolladores» abre la pantalla estándar de Android
(`android.settings.APPLICATION_DEVELOPMENT_SETTINGS`) si el firmware ya tiene las
opciones de desarrollo activadas; si no, muestra una guía para activarlas a mano.

Activación manual (si la necesitas para ADB):

1. Abre «Ajustes» de Android TV → «Preferencias del dispositivo» → «Acerca de».
2. Pulsa 7 veces «Número de compilación» hasta que Android confirme que eres
   desarrollador.
3. Entra en «Opciones para desarrolladores» y activa solo lo que necesites.
4. Para ADB por red, activa «Depuración ADB» / el ADB inalámbrico según tu firmware.

> **Advertencia sobre el modo de dispositivo USB (USB Device Mode).** Cambiar el modo
> USB (por ejemplo, de `adb` a otro modo) puede hacer que el proyector deje de
> comportarse como dispositivo USB: se pueden perder ADB, ratones, teclados o
> almacenamiento USB, y puede ser necesario reiniciar o usar el mando por infrarrojos
> para recuperar el control. La opción «USB y depuración» de HY320 Launcher es solo
> informativa y remite a los ajustes OEM; no cambia nada. Si no sabes qué hace un
> ajuste OEM, no lo toques.

## 7. Comprobar la instalación

```sh
A="adb -s $ADB_DEVICE"
$A shell dumpsys package org.ea2fed.hy320launcher | grep -E "versionName|versionCode|signatures" | head -3
$A shell dumpsys package org.ea2fed.hy320launcher | grep -c "granted=true"   # permisos concedidos: 0
$BT/aapt2 dump permissions HY320Launcher-0.3.0.apk                          # sin líneas uses-permission
```

- **Normal**: la app aparece en el cajón de aplicaciones y puede abrirse; el HOME
  actual no cambia.
- **HOME**: `resolve-activity MAIN,HOME` devuelve
  `org.ea2fed.hy320launcher/.MainActivity`; el botón HOME (mando o
  `input keyevent 3`) abre HY320 Launcher; Atrás en la pantalla principal no sale de
  la app ni entra en un bucle.

## 8. Desinstalar o cambiar de versión

```sh
adb -s "$ADB_DEVICE" uninstall org.ea2fed.hy320launcher
```

Antes de desinstalar, si la app es tu HOME, fija el launcher original con
[Recuperación](RECUPERACION.md). Al desinstalar solo se pierden los datos de HY320
Launcher (preferencias vacías); no se toca ninguna app del firmware ni la calibración.
Para actualizar entre versiones firmadas con la **misma** clave:

```sh
adb -s "$ADB_DEVICE" install -r HY320Launcher-<nueva>.apk
```

Android rechaza instalar un `versionCode` inferior salvo con `-d` y solo si el firmware
lo permite; si cambias de firma, desinstala e instala de nuevo.
