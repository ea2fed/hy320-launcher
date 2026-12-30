# Seguridad y transparencia — resumen público de la auditoría

Este documento resume, en lenguaje claro y sin material explotable, lo que se encontró
al auditar el firmware original de la unidad HY320 de referencia y qué lugar ocupa
HY320 Launcher. **No contiene exploits, código decompilado ni evidencias privadas.**
Todo se obtuvo sin root, sin modificar el firmware y sin enviar datos a servicios de
protocolo desconocido.

> **Mensaje principal:** HY320 Launcher es un launcher pequeño, sin permisos y sin red,
> pero **no elimina malware, no corrige el firmware original y no convierte el
> proyector en un sistema completamente seguro**. Los problemas del firmware siguen
> ahí; este documento explica cuáles son y qué se puede hacer legítimamente.

## 1. Modelo de seguridad de HY320 Launcher

- **0 permisos** declarados: sin Internet, sin ubicación, sin accesibilidad, sin
  almacenamiento ni telefonía.
- **Sin red**: no abre sockets, no usa HTTP/HTTPS, no incluye SDK de publicidad ni
  telemetría.
- **Sin segundo plano**: no hay servicios, receptores, proveedores ni temporizadores.
- **Superficie mínima**: solo `MainActivity` está exportada; el resto de actividades son
  privadas. Solo abre pantallas públicas del firmware mediante intents comprobados con
  `resolveActivity`.
- **No modifica ajustes**: no escribe `Settings.*`, propiedades persistentes, ADB,
  depuración USB, OEM Unlock, modo USB ni calibración.

Más detalle en [SECURITY.md](../SECURITY.md) y [Arquitectura](ARQUITECTURA.md).

## 2. Hallazgos del firmware — hechos demostrados

Los siguientes puntos están **comprobados directamente** en la unidad de referencia
(no son suposiciones). Ninguno se ha explotado.

| # | Hecho | Por qué importa |
|---|---|---|
| 1 | **SELinux en modo Permissive** (`getenforce` → Permissive) | Sin confinamiento MAC efectivo: un fallo en una app o servicio alcanza más superficies de las que debería |
| 2 | **Apps del sistema firmadas con clave de pruebas AOSP** (`c8a2e9bc…`) aunque el build se declare `release-keys` | Cualquiera con la clave pública de pruebas podría firmar APKs que el ROM acepte como de plataforma si existiera un vector de instalación privilegiada |
| 3 | **Parche de seguridad de 2022-02-05** en un build de diciembre de 2024 (Android 11, kernel 5.4.99) | Más de dos años sin parches en el momento del build y más aún hoy: multitud de CVE de AOSP sin corregir |
| 4 | **Android System WebView 83.0.4103.120** (2020), proveedor fijo sin alternativa | Componente web obsoleto; riesgo si alguna app carga contenido web no confiable |
| 5 | **Datos sin cifrar** (`ro.crypto.state=unsupported`) | Acceso físico al almacenamiento → lectura de datos; no afecta a la exposición en red |
| 6 | **Desbloqueo OEM permitido** (`sys.oem_unlock_allowed=1`) con `vbmeta_device_state=locked` | Existe una vía de desbloqueo por USB/fastboot si alguien tiene acceso físico; el arranque verificado no se puede comprobar con propiedades estándar |
| 7 | **Servicios privilegiados nativos**: `tvserver`, `dbgserver`, `qw`, `gpioservice`, `multi_ir`, `systemmixservice`, `dom2reg`, `isomountservice`, `update_engine` y decenas de paquetes con uid 1000 | Superficie de ataque de sistema; algunos con acceso a hardware o a `su` |
| 8 | **Puerto TCP 65528 en `0.0.0.0`, uid 0: `dbgserver`** | Servidor de depuración root de Allwinner (acceso a i2c/registros en sus cadenas); en pruebas pasivas de conexión resultó alcanzable desde otro equipo de la red local. No se le envió ningún comando |
| 9 | **Puerto TCP 14035 en `0.0.0.0`, uid 1041: `audioserver`** (HAL de *sound trigger* de prueba) | HAL de audio expuesto en todas las interfaces; alcanzable desde la LAN en la prueba pasiva; protocolo sin autenticación aparente |
| 10 | **Puerto TCP 5555: ADB por Wi-Fi** (`ro.adb.secure=1`, clave RSA autorizada) | Herramienta legítima de desarrollo, pero shell remoto si se roba o autoriza una clave; debe restringirse al equipo de confianza |
| 11 | **Puerto 8873: Bluetooth en 127.0.0.1** | Solo loopback; no accesible desde la red |
| 12 | **`qw --daemon`: demonio `su` root** con socket Unix `/dev/com.koushikdutta.superuser.daemon/server` **`srwxrwxrwx`**, SELinux Permissive y **sin app Superuser instalada** | Configuración peligrosa: cualquier app local podría intentar pedir root al socket; no se ha intentado ni explotado |
| 13 | **Actualización local disponible**: `com.softwinner.update`, `settingsassist` y actividad `AbUpdate` exportada sin permiso | Vía legítima de recuperación y a la vez superficie a revisar; no se ejecutó ninguna actualización y no se auditó la verificación de firma del paquete en recuperación |
| 14 | **Telemetría y OTA del fabricante**: subida de eventos HTC (`event-api.aodintech.com`), tienda OEM (`store-api.aodintech.com`), OTA HTC (`ota.triplesai.com`), subida de logs de la app de casteo (`server.mphotool.com`) y SDK de estadísticas Baidu en el launcher HTC | Con Internet podrían salir datos del dispositivo; sin ruta por defecto no se observó salida. Los paquetes de telemetría/OTA HTC y la app de casteo se desactivaron en el perfil 2F |
| 15 | **GMS/Play Store/F-Droid**: firmas correctas de Google/F-Droid y versiones coherentes; GMS con permisos amplios y 8–9 servicios activos; F-Droid independiente | No son malware; su superficie y permisos son los estándar de Google/F-Droid. Con Internet bloqueado no hay salida; sin Play/GMS, YouTube y Netflix dejarían de funcionar |
| 16 | **Red plana sin ruta por defecto**: el proyector no tiene salida a Internet, pero comparte LAN doméstica y resuelve el portal cautivo del router | Cualquier equipo de la LAN puede alcanzar los puertos 65528, 14035 y 5555; el portal cautivo aparece al abrir Wi-Fi |
| 17 | **Comportamiento de red no pedido**: Plex (app de usuario conservada) abrió `*:32500` de forma transitoria al arrancar y lo cerró al morir el proceso | Muestra que apps de usuario pueden abrir puertos en todas las interfaces; se mitiga con aislamiento de red |

## 3. Indicios (no hechos concluyentes)

- **BADBOX 2.0**: se identificaron paquetes y endpoints compatibles con indicadores
  públicos de BADBOX 2.0 (tienda OEM, subida de eventos, OTA HTTP heredado). Los tres
  paquetes principales (`com.htc.storeos`, `com.htc.eventuploadservice`,
  `com.htc.htcotaupdate`) estaban habilitados de fábrica y se **desactivaron** en fases
  previas. **No hay evidencia de infección ni de descarga de payload**: con Internet
  bloqueado no se observó tráfico saliente; se trata de **indicios**, no de un hecho
  demostrado.
- **Utilidades de fábrica** (`DragonBox`, `com.hotack.hotackfeaturestest`, etc.): aplicaciones
  de pruebas de fábrica conservadas o desactivadas según el perfil; llamativas por sus
  permisos, pero sin indicios de malicia demostrados.
- **Aplicación de casteo `toofifi`**: permisos amplios y subida de logs a un servidor
  del fabricante; desactivada en 2F junto con AirPlay/Miracast. No se observó exfiltración
  con la red bloqueada.

## 4. Riesgos potenciales (hipótesis no demostradas)

- Explotación remota de los servicios expuestos 65528 (root) y 14035 (audio) desde la
  red local si se encontrara una vulnerabilidad en su protocolo; **no se ha probado**.
- Elevación local de privilegios usando el socket de `qw` si el demonio acepta
  peticiones sin control; **no se ha probado**.
- Compromiso de WebView con contenido web malicioso en apps que lo usen; sin Internet y
  sin navegador instalado, la exposición es menor, pero no nula si se carga contenido
  local o de una red no confiable.
- Aprovechamiento de la clave de pruebas AOSP si se encontrara un vector de instalación
  privilegiada (actualización local, recuperación, etc.).
- Telemetría si se habilita Internet sin filtrado: HTC, GMS/Play y apps de terceros
  podrían enviar datos.
- CVE conocidas de Android 11/kernel 5.4.99 sin parchear: el riesgo depende del vector
  de entrada (app local, red, contenido web, USB).

## 5. Beneficios y límites de las medidas de contención

**Lo que sí se ha hecho (y ayuda):**

- Bloqueo de Internet en el proyector (sin ruta por defecto) → corta exfiltración y
  actualizaciones no deseadas mientras no se necesite red.
- Perfil personalizado de debloating (fase 2F) → fuera la app de casteo (9 servicios),
  AirPlay (2), Rockchip Update (1), OfficeSuite y cuatro apps de usuario; **7 puertos TCP
  menos**, **12 servicios menos**, **6 receptores de arranque menos** y **323,2 MiB**
  de almacenamiento recuperados. **No es mérito de HY320 Launcher.**
- HY320 Launcher como HOME → interfaz pequeña sin permisos, sin red y sin telemetría;
  reduce la superficie que el launcher de fábrica mantenía.
- Aislamiento de red propuesto (red dedicada con acceso ADB solo desde el equipo de
  desarrollo; ver más abajo) → única mitigación efectiva inmediata para los puertos
  nativos 65528 y 14035, que no se pueden desactivar desde Android sin modificar el
  firmware.
- No instalar APKs de origen desconocido; mantener la clave ADB protegida y no
  emparejar otros equipos.

**Lo que no se puede resolver con estas medidas:**

- SELinux Permissive, la firma con testkey AOSP, el parche de seguridad de 2022, WebView
  83, la falta de cifrado y los demonios nativos **solo se corrigen con una imagen de
  firmware del fabricante** (o modificando firmware/root, fuera del alcance de este
  proyecto).
- El aislamiento de red protege frente a otros equipos de la LAN, **no** frente a una
  app maliciosa instalada dentro del proyector.
- HY320 Launcher **no** detecta ni elimina malware; no es un antivirus ni un cortafuegos.
- Desactivar paquetes del firmware puede romper funciones no previstas en otra unidad o
  versión: las desactivaciones solo están validadas en este firmware.

## 6. Recomendaciones prácticas

1. **No expongas el proyector a Internet** mientras no sea imprescindible; si lo haces,
   úsalo en una red aislada con filtrado por lista blanca y sin acceso a la LAN doméstica.
2. **No lo conectes a redes con equipos no confiables** mientras 65528/14035 sigan
   escuchando en todas las interfaces.
3. **Mantén ADB solo para tu equipo**: clave RSA protegida, sin emparejar otros hosts;
   si no lo necesitas, desactiva el ADB inalámbrico según el procedimiento de tu
   firmware.
4. **No instales apps de terceros** fuera de F-Droid/Play Store y no aceptes
   actualizaciones de firmware de origen desconocido; **no uses el actualizador local
   con paquetes que no hayas verificado**.
5. **Conserva el launcher original y una copia de los APK** que retires; no borres
   evidencias ni hagas cambios irreversibles.
6. Para redes domésticas, aplica la segmentación descrita en el informe técnico de
   aislamiento: red propia para el proyector, sin NAT, con nftables y allowlist futura.
7. Si encuentras una vulnerabilidad en HY320 Launcher, sigue [SECURITY.md](../SECURITY.md).
   Si es del firmware del fabricante, valórala con el vendedor y no publiques exploits
   contra terceros.

## 7. Qué no afirma este documento

- No afirma que el dispositivo esté libre de malware.
- No afirma que HY320 Launcher corrija los problemas del firmware.
- No afirma que las desactivaciones sean seguras en otros firmwares.
- No incluye exploits, pruebas de concepto, código decompilado ni datos personales.
- No sustituye a una auditoría de seguridad profesional del firmware.
