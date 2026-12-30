# Recuperación y vuelta al launcher original

Esta guía cubre cómo volver al launcher del firmware (HTC en la unidad de referencia) si
HY320 Launcher no responde, no arranca como HOME o quieres desinstalarlo. También
explica qué hacer si se pierde ADB o si la app se instaló con una firma distinta.

> **Regla de oro:** conserva siempre el launcher original instalado y habilitado. No lo
> desinstales ni lo desactives. HY320 Launcher no toca ese paquete.

## 1. Reversión normal (recomendada)

Con ADB disponible:

```sh
cd <ruta-del-repo>
ADB_DEVICE=<IP_DEL_PROYECTOR>:5555 scripts/home_revertir.sh --simular
ADB_DEVICE=<IP_DEL_PROYECTOR>:5555 scripts/home_revertir.sh --probar-home
```

El script, en este orden:

1. Fija el launcher original como HOME con
   `cmd package set-home-activity --user 0 com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity`.
2. Si la resolución no cambia, retira el rol HOME a `org.ea2fed.hy320launcher` y se lo
   concede al launcher original.
3. Instala la **app normal** (`HY320Launcher-0.3.0.apk`, sin filtro HOME) con
   `adb install -r`.
4. Con `--probar-home`, pulsa HOME y comprueba qué actividad queda en primer plano.

Sin `--probar-home` se omite el paso 4. Con `--simular` solo se muestra el plan.

### Reversión manual equivalente

```sh
A="adb -s $ADB_DEVICE"
$A shell cmd package set-home-activity --user 0 \
    com.htc.htclauncherhighenglishd08/com.htc.activity.HomeActivity
$A shell cmd role remove-role-holder --user 0 android.app.role.HOME org.ea2fed.hy320launcher
$A shell cmd role add-role-holder --user 0 android.app.role.HOME com.htc.htclauncherhighenglishd08
$A install -r <ruta-del-repo>/dist/HY320Launcher-0.3.0.apk
# Comprobaciones
$A shell cmd package resolve-activity --brief -a android.intent.action.MAIN \
   -c android.intent.category.HOME | tail -1
$A shell dumpsys role | grep -A2 'name=android.app.role.HOME'
$A shell input keyevent 3      # HOME: debe quedar el launcher original
```

### Reversión por interfaz (si la app sigue respondiendo)

1. Abre el mosaico **«Launcher original»** o **«Ajustes originales»**.
2. En Ajustes de Android TV → Aplicaciones → HY320 Launcher → «Aplicación de inicio» /
   «Abrir de forma predeterminada», elige el launcher HTC.
3. En los ajustes HTC también suele existir la opción de fijar el inicio en el launcher
   original.

## 2. Emergencia: la pantalla está ocupada o hay un bucle

1. **ADB sigue disponible por Wi-Fi** aunque el launcher falle. Ejecuta el bloque manual
   de la sección 1: fija el HTC como HOME e instala la app normal.
2. Si la pantalla está ocupada por otra app OEM, pulsa **HOME** o **Atrás** con el mando
   IR (los códigos NEC del mando original sirven con un Flipper Zero o un emisor IR), o
   ejecuta:
   ```sh
   adb -s "$ADB_DEVICE" shell input keyevent 3
   ```
3. Si el sistema no responde a HOME/Atrás y ADB sigue vivo, puedes desinstalar la app:
   ```sh
   adb -s "$ADB_DEVICE" uninstall org.ea2fed.hy320launcher
   ```
   Al desaparecer el filtro HOME, Android resuelve al launcher original o al selector.
4. Como último recurso por ADB, sin desinstalar:
   ```sh
   adb -s "$ADB_DEVICE" shell pm disable-user --user 0 org.ea2fed.hy320launcher
   ```
   Con el paquete deshabilitado, HOME vuelve al launcher original o al selector. Para
   recuperarla: `pm default-state --user 0 org.ea2fed.hy320launcher` (no uses
   `pm enable`, que deja `enabled=1` en lugar del estado original).

## 3. Si se pierde ADB

No reinicies a ciegas. El mando por infrarrojos sigue funcionando:

1. Pulsa HOME/Atrás con el mando para volver al launcher.
2. Si la app responde, abre **«Launcher original»** y, si hace falta, cambia el inicio
   en Ajustes → Aplicaciones → HY320 Launcher.
3. Si la app no responde, desinstálala desde Ajustes de Android TV → Aplicaciones →
   HY320 Launcher → «Desinstalar». Al quedar sin filtro HOME, Android vuelve al launcher
   original o al selector.
4. Para reinstalarla sin ADB, copia el APK a un USB e instálalo con el gestor de
   archivos del proyector (ver [Instalación](INSTALACION.md), sección 3).

La recuperación de ADB por USB/red depende del firmware y de la configuración de
depuración; HY320 Launcher no modifica ADB ni el modo USB.

## 4. Desinstalación completa

Con el launcher original ya fijado como HOME:

```sh
adb -s "$ADB_DEVICE" uninstall org.ea2fed.hy320launcher
```

Solo se borran los datos de HY320 Launcher (preferencias vacías). No se tocan paquetes
OEM, calibración, fuente de arranque, red ni ADB.

## 5. Cambio de firma, actualización y downgrade

- Los APK oficiales van firmados con una **clave de distribución dedicada** (ver
  [Compilación](COMPILACION.md)).
- Android solo permite `adb install -r` sobre una app instalada si coincide el paquete
  **y la firma**. Un APK oficial **no puede actualizar** una instalación previa firmada
  con otra clave (por ejemplo, una compilación propia o de pruebas).
- Procedimiento para cambiar de firma: fija el launcher original como HOME, desinstala
  `org.ea2fed.hy320launcher` e instala el APK nuevo. Se pierden solo los datos del
  launcher (preferencias vacías).
- Para bajar de versión (`versionCode` menor), Android puede rechazar la instalación
  aunque uses `-d`; si ocurre, desinstala e instala.
- Si alguna vez distribuyes tus propios APK, usa una clave propia y no la publiques;
  documenta su custodia y haz copias de seguridad (si la pierdes, no podrás actualizar
  tus instalaciones sin desinstalar).

## 6. Qué no hace falta revertir

- **HY320 Launcher no cambia** la calibración, la fuente de arranque, la red, ADB, el
  modo USB, el desbloqueo OEM, la depuración USB ni las propiedades persistentes.
- Si aplicaste el **perfil personalizado de optimización** (desactivaciones y
  desinstalaciones de apps del firmware), eso es independiente del launcher: consulta
  cómo revertirlo en [Optimización](OPTIMIZACION.md). No forma parte de la
  desinstalación de HY320 Launcher.
- Si solo quieres volver al launcher de fábrica pero conservar la app instalada como
  aplicación normal, usa `scripts/home_revertir.sh` (sección 1).
