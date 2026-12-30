# Preguntas frecuentes

### ¿Qué es HY320 Launcher?

Un launcher minimalista y de código abierto (GPL-3.0) para el proyector HY320 con
Android 11. Sustituye la pantalla de inicio por una rejilla propia con HDMI como
función principal y accesos a los menús originales de proyección, imagen, sonido y
conexiones.

### ¿Necesito root, desbloquear el bootloader o flashear?

No. Se instala como aplicación normal. No requiere root, ni modificar el firmware, ni
cambiar SELinux, ni desbloquear el bootloader.

### ¿Funciona en cualquier proyector HY320 o en otros Android TV?

Solo está verificado en la unidad de referencia: HY320 con Allwinner H713, Mali-G31,
~1 GB de RAM, Android 11 (API 30), firmware `UI_Veng.projector.20241226.174652`.
Otras revisiones comercializadas como HY320 pueden tener otro firmware o hardware; la
app avisará cuando una pantalla no exista, pero **no se garantiza compatibilidad**. En
Android 12+ no se ha probado.

### ¿Por qué pide cero permisos? ¿Cómo abre el HDMI o los ajustes entonces?

No necesita permisos porque solo lanza **actividades públicas** del firmware mediante
intents estándar y consulta si existen con `resolveActivity` (visible gracias a
`<queries>`, que no es un permiso). No lee almacenamiento, ni ubicación, ni red.

### ¿Necesita Internet o tiene telemetría?

No. No declara `INTERNET`, no abre sockets y no incluye SDK de publicidad ni
analítica. La propia app no envía nada. (El firmware del proyector sí tiene componentes
de telemetría; consulta [Seguridad](SEGURIDAD.md).)

### ¿Dónde está el mosaico HDMI?

Es el mosaico principal, en la columna izquierda, y recibe el foco al abrir la app.
Pulsa OK para entrar en la entrada HDMI. Si `awlivetv` no está disponible en tu
firmware, la app intentará el selector `awsource` o «Entradas» de Android TV.

### ¿Cómo hago que sea el launcher predeterminado (HOME)?

Instala la variante **`HY320Launcher-0.3.0-home.apk`** (añade el filtro HOME) y fija
`org.ea2fed.hy320launcher/.MainActivity` como launcher predeterminado. La vía probada es
por ADB (`scripts/home_activar.sh`); la ruta por interfaz no se ha verificado en la
unidad de referencia. Pasos y vuelta atrás en
[Instalación](INSTALACION.md) y [Recuperación](RECUPERACION.md).

### ¿Puedo instalar la variante normal y la HOME a la vez?

No: tienen el mismo paquete (`org.ea2fed.hy320launcher`). Instala una u otra. La
variante normal no aparece como candidato a HOME; la HOME sí.

### ¿Por qué el APK oficial no actualiza mi instalación anterior?

Porque los APK oficiales están firmados con una **clave de distribución** distinta de
las claves de pruebas usadas durante el desarrollo interno. Android exige que la firma
coincida para actualizar. Fija el launcher original, desinstala
`org.ea2fed.hy320launcher` e instala el APK oficial; solo se pierden las preferencias
vacías del launcher. Ver [Recuperación](RECUPERACION.md), sección 5.

### ¿El launcher sustituye al launcher HTC o lo desinstala?

No. El launcher HTC sigue instalado y se puede abrir desde el mosaico «Launcher
original». Es la vía de recuperación. HY320 Launcher tampoco desactiva ni desinstala
ninguna app del firmware.

### ¿Incluye el debloating o la optimización del sistema?

No automáticamente. El perfil personalizado de la fase 2F se aplicó a mano y se
documenta en [Optimización](OPTIMIZACION.md) como guía y registro; no es una lista
universal ni un mecanismo de eliminación masiva, y no forma parte del APK. HY320 Toolkit
no existe todavía.

### ¿Puedo usar Play Store, YouTube, Netflix, Plex o VLC?

Sí, si están instaladas y no las retiras. HY320 Launcher solo las muestra en la lista
de aplicaciones; no las modifica ni necesita Internet para abrirlas. El funcionamiento
online de esas apps no se ha validado con el bloqueo de Internet activo.

### ¿Por qué el diagnóstico no muestra la IP, el SSID ni las interfaces de red?

Porque la app no pide permisos. En Android 11, sin permisos, `NetworkInterface` no
devuelve las interfaces y el SSID/RSSI requieren ubicación. La pantalla lo explica y
remite a «Estado del sistema (Android)» o «Red y conectividad» de los Ajustes del
sistema, que sí pueden verlo.

### ¿Por qué el PSS dice 27 MB si a veces la RAM disponible es menor que antes?

PSS es la memoria atribuible al proceso del launcher, no la RAM libre del sistema. La
memoria disponible depende de la caché y de otros procesos. Por eso no se presenta como
una ganancia neta de RAM. Ver [Rendimiento](RENDIMIENTO.md).

### ¿Es seguro para mi proyector? ¿Puede romper algo?

La app solo abre pantallas públicas; no escribe ajustes ni toca calibración, ADB, USB,
OEM Unlock o el firmware. El riesgo principal está en lo que hagas **dentro** de las
pantallas OEM (por ejemplo, cambiar el modo USB) o en instalar modificaciones del
sistema. Conserva el launcher original y sigue las advertencias de
[Instalación](INSTALACION.md).

### ¿HY320 Launcher elimina el malware o los problemas de seguridad del firmware?

No. Reduce la superficie que aporta el launcher (sin permisos, sin red, sin telemetría
propia) y se han desactivado algunos componentes del firmware, pero el firmware sigue
teniendo SELinux permisivo, parche de 2022, WebView 83 y servicios expuestos. Ver
[Seguridad](SEGURIDAD.md).

### ¿Por qué hay puertos 65528 y 14035 abiertos si no uso el launcher?

No son de HY320 Launcher: son servicios nativos del firmware (`dbgserver` root y
`audioserver` / HAL de sound trigger). No se pueden desactivar desde Android sin
modificar el firmware; la mitigación práctica es aislar la red. Ver
[Seguridad](SEGURIDAD.md).

### ¿Puedo usar el mando original, un Flipper Zero, teclado y ratón?

Sí. La navegación funciona con flechas y OK del mando (o códigos NEC con Flipper), con
TAB/Enter de teclado y con rueda/clic de ratón. Las pruebas se hicieron con el mando
original, teclado y ratón; otros mandos IR pueden variar.

### ¿Cómo recupero el launcher original si algo falla?

Con ADB: `scripts/home_revertir.sh`. Sin ADB: mando IR → HOME/Atrás, mosaico «Launcher
original» o Ajustes → Aplicaciones → HY320 Launcher → desinstalar. Procedimiento
completo en [Recuperación](RECUPERACION.md).

### ¿Qué licencia tiene? ¿Puedo modificarlo o redistribuirlo?

GPL-3.0. Puedes usar, estudiar, modificar y redistribuir el código y los APK bajo los
términos de la GPL-3.0; si distribuyes el APK debes ofrecer el código fuente
correspondiente y conservar la licencia. Se distribuye sin garantías. Ver
[LICENSE](../LICENSE).

### ¿Por qué no está en Google Play?

Es un proyecto pequeño, sin cuenta de desarrollador ni infraestructura de publicación
en tienda; se distribuye como APK firmado desde GitHub Releases con su código fuente.
