# Arquitectura — HY320 Launcher 0.3.0

## 1. Visión general

HY320 Launcher es una aplicación Android muy pequeña escrita en **Java** con **vistas
nativas** (`Activity`, `LinearLayout`, `ListView`, `ScrollView`, `TextView`). No usa
Gradle, AndroidX, Kotlin, librerías de terceros ni recursos externos. El APK contiene
solo código propio, recursos XML y el texto de la licencia GPL-3.0 en `assets/`.

```
app/
  AndroidManifest.xml        manifiesto (sin uses-permission; <queries> para resolver destinos)
  home-filter.xml            filtro HOME que build.sh --home inserta en MainActivity
  assets/gpl-3.0.txt         texto completo de la licencia
  res/
    color/ drawable/ layout/ values/   recursos y textos (castellano)
  src/org/ea2fed/hy320launcher/
    MainActivity.java        13 mosaicos, foco inicial HDMI, navegación D-pad
    AppsActivity.java        lista de apps lanzables
    ToolsActivity.java       menú Herramientas (8 filas)
    DeviceInfoActivity.java  diagnóstico de solo lectura
    AboutActivity.java       acerca de / licencia / aviso de no afiliación
    LicenseActivity.java     visor del texto GPL-3.0
    Shortcuts.java           resolución de intents y componentes OEM con alternativas
scripts/
  build.sh                   compilación normal y HOME con aapt2 + javac + d8 + apksigner
  instalar.sh / home_activar.sh / home_revertir.sh   instalación y gestión del HOME
  verificar_apk.sh           comprobación de APK (firma, permisos, manifiesto, versión)
  verificar_publicacion.sh   auditoría de privacidad antes de publicar
  generar_graficas.py        generador SVG de las gráficas a partir de docs/data/
```

## 2. Modelo de seguridad y permisos

- **Cero permisos en el manifiesto** (`uses-permission` inexistente). No hay
  `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_FINE_LOCATION`, accesibilidad,
  almacenamiento ni telefonía.
- **Sin componentes en segundo plano**: no hay `Service`, `BroadcastReceiver`,
  `ContentProvider`, `JobService` ni `AlarmManager`; no se usan temporizadores para
  refrescar datos (el diagnóstico se actualiza al abrir o al pulsar «Actualizar»).
- **Superficie mínima**: solo `MainActivity` es `exported="true"` (necesario para el
  icono de LAUNCHER y para el filtro HOME en la variante HOME). `AppsActivity`,
  `ToolsActivity`, `DeviceInfoActivity`, `AboutActivity` y `LicenseActivity` son
  `exported="false"`.
- **`<queries>`**: el manifiesto declara visibilidad (sin permisos) para resolver las
  apps con icono, el intent HOME y las pantallas de Ajustes/OEM que se abren desde
  Herramientas. `PackageManager.resolveActivity` decide en tiempo de ejecución si un
  destino existe antes de lanzarlo.
- **Solo mecanismos legítimos**: actividades exportadas sin permiso, acciones estándar
  de Android y componentes públicos del firmware. Prohibido en el código: componentes
  no exportados, broadcasts protegidos, `Settings.*` de escritura,
  `SystemProperties.set`, manipulación de ADB/OEM Unlock/modo USB, diálogos ocultos OEM.
- **`android:allowBackup="false"`, `android:debuggable="false"`**, sin `cleartextTraffic`
  ni tráfico de red.
- Los datos de la app son preferencias vacías; no almacena datos del usuario.

## 3. Pantallas y flujo

### 3.1 `MainActivity` (pantalla principal)

- Raíz horizontal 30/70: columna izquierda con título «HY320 Launcher», subtítulo
  «Proyector · HDMI», mosaico **HDMI** (primario, foco inicial) y mosaico
  **Aplicaciones**; columna derecha con rejilla 5×2 (Proyección, Trapezoidal, Enfoque,
  Imagen, Sonido / Wi-Fi, Bluetooth, Fuente de arranque, Ajustes originales, Launcher
  original) y franja horizontal **Herramientas** de 64 dp.
- Entrada de teclado: `dispatchKeyEvent` con antirrebote de 500 ms; `launchMode=singleTask`;
  `onNewIntent` reajusta el foco y el pie.
- Atrás en la pantalla principal se ignora si la app es el HOME predeterminado (evita
  bucles al salir); en cualquier otra pantalla vuelve al inicio.
- Cada mosaico tiene `contentDescription` «Título, subtítulo» y foco visible.
- Los destinos externos se abren con `Intent` y `FLAG_ACTIVITY_NEW_TASK` si son de otra
  tarea; los propios, en la misma tarea. Los errores (`ActivityNotFoundException` u
  otro `RuntimeException`) se muestran como aviso, nunca como cierre de la app.
- Mosaico **Enfoque**: muestra un aviso con las teclas F+/F− del mando; no se invoca
  el diálogo OEM porque no es accesible desde apps normales.
- Mosaico **Sonido**: diálogo propio con «Volumen» (broadcast estándar
  `intent.start.volume` de forma segura) y «Salida de audio» (pantalla OEM). Si el
  broadcast no está permitido, avisa de usar las teclas del mando.

### 3.2 `AppsActivity`

- `ListView` propia con las apps que tengan `MAIN` + `LAUNCHER` o
  `MAIN` + `LEANBACK_LAUNCHER`, excluyendo la propia app.
- Nombre legible y paquete como subtítulos; foco visible; OK abre; Atrás vuelve.
- No necesita permiso de almacenamiento ni `QUERY_ALL_PACKAGES` gracias a `<queries>`.

### 3.3 `ToolsActivity`

Lista en `ScrollView` con secciones:

| Sección | Filas | Destino |
|---|---|---|
| Desarrollo y depuración | Opciones para desarrolladores | `android.settings.APPLICATION_DEVELOPMENT_SETTINGS`; si la bandera global es 0, guía manual + «Abrir Ajustes» (solo lectura de `Settings.Global`) |
| Desarrollo y depuración | USB y depuración | Diálogo informativo propio + «Abrir ajustes OEM»; no existe `USB_SETTINGS` estándar en este firmware |
| Sistema | Ajustes avanzados OEM | `com.htc.htcsettings/com.htc.activity.OtherSettingsActivity` |
| Sistema | Administración de aplicaciones | `ACTION_MANAGE_APPLICATIONS_SETTINGS` con alternativas |
| Sistema | Red y conectividad | `com.android.tv.settings/.connectivity.NetworkActivity` con alternativas |
| Sistema | Información del dispositivo (Android) | `ACTION_DEVICE_INFO_SETTINGS` con alternativas |
| Diagnóstico | Diagnóstico e información | `DeviceInfoActivity` |
| Acerca de | Acerca de HY320 Launcher | `AboutActivity` |

Las filas sin destino resuelto muestran «· no disponible» y, al pulsarlas, un aviso
explicando que no se ha abierto nada.

### 3.4 `DeviceInfoActivity` (diagnóstico)

- Pantalla propia de solo lectura. Arriba, acciones enfocables: «Actualizar datos»,
  «Estado del sistema (Android)», «Acerca de Android (sistema)».
- Datos: fabricante, modelo, marca, dispositivo, compilación, versión de Android, API,
  tipo de compilación, hardware, placa (valores de `android.os.Build`, etiquetados como
  declarados por Android); núcleos y arquitectura; `cpuinfo` (lectura del archivo);
  kernel; uptime; launcher predeterminado; versión de la app; RAM; almacenamiento;
  resolución y densidad; estado de interfaces.
- **Sin permisos**: `NetworkInterface.getNetworkInterfaces()` no devuelve interfaces en
  este Android 11 a una app sin permisos; la pantalla lo explica y remite a «Estado del
  sistema» o «Red y conectividad». No muestra SSID, BSSID, RSSI ni estado de conexión.
- Solo se actualiza al pulsar «Actualizar datos» (o al entrar); no hay temporizadores.

### 3.5 `AboutActivity` y `LicenseActivity`

- `AboutActivity`: nombre, versión y `versionCode` leídos de `PackageInfo`, descripción,
  licencia GPL-3.0, aviso de no afiliación y acceso a `LicenseActivity`.
- `LicenseActivity`: lee `assets/gpl-3.0.txt` del APK y lo muestra en un `ScrollView`.

## 4. Resolución de destinos (`Shortcuts`)

`Shortcuts` centraliza los `Intent` y componentes OEM con sus alternativas. Cada método
devuelve una lista ordenada; `ToolsActivity`/`MainActivity` consultan
`resolveActivity` y usan el primer destino disponible. Si ninguno existe, se informa al
usuario. Esto hace que la app sea tolerante a variantes de firmware sin asumir nada
sobre la unidad.

## 5. Ciclo de vida y estado

- `MainActivity` guarda referencias a diálogos y las cierra en `onDestroy` para evitar
  ventanas filtradas.
- No hay estado persistente propio más allá de las preferencias estándar de Android
  (vacías); `allowBackup=false`.
- No se usa `force-stop`, ni `System.exit`, ni servicios propios.

## 6. Variantes de compilación

- **Normal** (`scripts/build.sh`): sin filtro HOME. `applicationId`
  `org.ea2fed.hy320launcher`, `versionCode 3`, `versionName 0.3.0`.
- **HOME** (`scripts/build.sh --home`): inserta `app/home-filter.xml` en el marcador
  `<!--HOME_FILTER-->` de `MainActivity`; mismo paquete, versión y código; solo cambia el
  manifiesto resultante.
- No se compilan variantes experimentales ni de autoprueba en el árbol público.

## 7. Reproducibilidad y tamaño

- APK de ~84 KB, 0 permisos, 0 dependencias; `classes.dex` generado con `d8` a partir de
  `javac --release 11`, con fecha fija (`SOURCE_DATE_EPOCH`) y `zip -X`.
- El APK se firma con `apksigner` (v1 + v2; v4 desactivado) usando una clave externa al
  repositorio.
- Con el mismo JDK, build-tools, plataforma y clave, dos compilaciones producen el
  mismo SHA-256 (ver [Compilación](COMPILACION.md)).

## 8. Gráficas y datos públicos

`scripts/generar_graficas.py` lee los CSV saneados de `docs/data/` y genera las diez
gráficas SVG de `docs/imagenes/graficas/`. No necesita dependencias externas; puede
regenerarse tras actualizar los datos con `python3 scripts/generar_graficas.py`.
