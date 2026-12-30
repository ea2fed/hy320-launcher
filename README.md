<p align="center">
  <img src="docs/imagenes/cabecera.png" alt="HY320 Launcher: launcher minimalista para el proyector HY320. HDMI primero, Android 11, sin permisos, GPL-3.0" width="100%">
</p>

<p align="center">
  <a href="https://github.com/ea2fed/hy320-launcher/releases/tag/v0.3.0"><img alt="Versión 0.3.0" src="https://img.shields.io/badge/versi%C3%B3n-v0.3.0-2E7A54?style=flat-square"></a>
  <a href="LICENSE"><img alt="Licencia GPL-3.0" src="https://img.shields.io/badge/licencia-GPL--3.0-4CE89C?style=flat-square"></a>
  <img alt="Android 11 (API 30)" src="https://img.shields.io/badge/Android-11%20(API%2030)-33475A?style=flat-square">
  <img alt="Cero permisos" src="https://img.shields.io/badge/permisos-0-33475A?style=flat-square">
</p>

# HY320 Launcher

**HY320 Launcher** es un launcher minimalista, libre y específico para el proyector
**HY320** (Android 11, Allwinner H713, sin root). Su prioridad es abrir la **entrada
HDMI** en un toque y dar acceso ordenado a las funciones originales de proyección,
imagen, sonido y conexiones mediante los componentes legítimos del firmware, sin
publicidad, sin telemetría propia y con **cero permisos de Android**.

> **Proyecto independiente.** No está afiliado ni respaldado por HTC, Allwinner, Askey
> ni por los fabricantes del proyector HY320. Los nombres de productos y marcas
> pertenecen a sus respectivos propietarios.

<p align="center">
  <a href="https://github.com/ea2fed/hy320-launcher/releases/tag/v0.3.0"><strong>Descargar v0.3.0</strong></a>
  ·
  <a href="docs/INSTALACION.md">Guía de instalación</a>
  ·
  <a href="docs/RECUPERACION.md">Recuperación</a>
  ·
  <a href="docs/RENDIMIENTO.md">Rendimiento</a>
  ·
  <a href="docs/SEGURIDAD.md">Seguridad</a>
</p>

<p align="center">
  <img src="docs/imagenes/capturas/01_pantalla_principal.png" alt="Pantalla principal de HY320 Launcher 0.3.0: mosaico HDMI seleccionado en verde, Aplicaciones, rejilla de diez accesos OEM y barra Herramientas" width="820">
</p>

## Qué es y para quién

HY320 Launcher está pensado para **propietarios de un proyector HY320 con Android 11**
que quieren usar el equipo principalmente como proyector HDMI y no como un televisor
Android genérico. Los launchers de fábrica o de terceros están pensados para consumo
de vídeo: esconden la entrada HDMI, ocupan memoria con animaciones y servicios, y
llenan la pantalla de recomendaciones o telemetría.

HY320 Launcher resuelve eso con una interfaz propia, pequeña y estática:

- **HDMI primero**: el mosaico HDMI es el elemento principal y recibe el foco inicial.
- **Acceso directo a los menús OEM** de proyección, corrección trapezoidal, enfoque,
  imagen, sonido, Wi-Fi, Bluetooth, fuente de arranque y ajustes originales.
- **Cero permisos** (`uses-permission` vacío): no pide Internet, ubicación,
  accesibilidad ni almacenamiento.
- **Sin servicios, receptores, temporizadores ni publicidad** en segundo plano.
- **Sin telemetría propia**: la aplicación no abre sockets ni envía datos.
- **Open source** bajo GPL-3.0, en Java y vistas nativas, sin dependencias externas.
- **Compilación reproducible** byte a byte con el mismo entorno y clave.

**Importante:** HY320 Launcher **no** desbloquea el bootloader, **no** modifica el
firmware, **no** añade root, **no** elimina malware y **no** convierte el proyector en
un sistema seguro. Solo es un launcher; las limitaciones del firmware original siguen
existiendo (ver [Seguridad y transparencia](docs/SEGURIDAD.md)).

## Características

| Función | Qué hace |
|---|---|
| **Interfaz minimalista** | Rejilla fija de 13 accesos, tema oscuro, alto contraste, sin animaciones ni publicidad |
| **HDMI como función principal** | Abre `awlivetv` con `input_source=HDMI2`; alternativas: selector `awsource` y «Entradas» de Android TV |
| **Proyección y trapezoidal** | Acceso al menú OEM de proyección (`ProjectionActivity3`); la corrección trapezoidal, el zoom y la orientación se manejan en los menús OEM |
| **Imagen** | Modo de imagen OEM (`PictureModeActivity`) |
| **Enfoque** | Aviso con las teclas F+ / F− del mando (el diálogo OEM no es accesible desde apps normales) |
| **Sonido** | Diálogo propio de volumen y salida; pantalla OEM de canales de sonido |
| **Wi-Fi y Bluetooth** | Ajustes del sistema con alternativa por componente OEM |
| **Fuente de arranque** | Abre el menú OEM (`SignalActivity`) sin modificar su valor |
| **Ajustes originales / Launcher original** | Acceso a los ajustes HTC y al launcher de fábrica (vía de recuperación) |
| **Lista de aplicaciones** | Lista propia de apps lanzables (`LAUNCHER` / `LEANBACK_LAUNCHER`) |
| **Herramientas** | Menú propio: desarrollo, USB informativo, ajustes OEM, administración de apps, red, información del dispositivo, diagnóstico y acerca de |
| **Diagnóstico** | Pantalla de solo lectura: dispositivo declarado por Android, CPU, kernel, uptime, launcher, RAM, almacenamiento, pantalla y red |
| **Mando, Flipper, teclado y ratón** | Navegación completa con D-pad, OK, Atrás; teclas TAB/Enter y eventos de puntero (rueda y clic) |
| **Sin permisos ni rastreadores** | 0 permisos declarados, 0 librerías de terceros, 0 servicios propios |

### Acceso ordenado a las funciones OEM

Todos los accesos externos se comprueban en tiempo de ejecución con
`PackageManager.resolveActivity`. Si el firmware no ofrece una pantalla, la fila indica
«no disponible» y se muestra un aviso o se usa una alternativa; nunca se fuerza un
componente no exportado ni se modifican ajustes del sistema.

## Compatibilidad probada

| Dato | Unidad de referencia |
|---|---|
| Producto | HY320 (proyector) |
| SoC / GPU | Allwinner H713 / Mali-G31 |
| Memoria | ~1 GB de RAM (≈939 MiB visibles) |
| Android | 11 (API 30) |
| Build de firmware | `UI_Veng.projector.20241226.174652` |
| Kernel | 5.4.99 |
| Resolución / densidad | 1920×1080 / 320 ppp (×2,0) |
| Valores declarados por Android | `askey` / `adt3` / `ADT-3`, hardware `sun50iw12p1` |
| Variante probada | 0.3.0 normal y 0.3.0 HOME como launcher predeterminado |

Solo esta combinación está verificada. **No se garantiza compatibilidad con otras
revisiones comercializadas como HY320**: pueden cambiar el firmware, los componentes
OEM o el propio hardware. Antes de instalar en otra unidad, consulta
[Compatibilidad conocida](docs/COMPATIBILIDAD.md) y las comprobaciones previas.

## Descarga e instalación

La versión **0.3.0** se publica en
[GitHub Releases](https://github.com/ea2fed/hy320-launcher/releases/tag/v0.3.0) con
dos APK y el fichero `SHA256SUMS`:

| APK | Uso |
|---|---|
| `HY320Launcher-0.3.0.apk` | Aplicación normal (sin filtro HOME); permite instalar sin cambiar el launcher actual |
| `HY320Launcher-0.3.0-home.apk` | Variante HOME; añade el filtro HOME a `MainActivity` para usarla como launcher predeterminado |

**Instalación rápida por ADB** (el ADB inalámbrico o USB debe estar ya activo):

```sh
adb -s <IP>:<PUERTO> install -r HY320Launcher-0.3.0.apk
adb -s <IP>:<PUERTO> shell am start -n org.ea2fed.hy320launcher/.MainActivity
```

También puede instalarse desde un USB con el gestor de archivos del proyector, si el
firmware permite instalar orígenes desconocidos. Los pasos detallados, la configuración
inicial, las diferencias entre variante normal y HOME, la activación legítima del modo
desarrollador y las advertencias sobre el **modo de dispositivo USB** están en la
[Guía de instalación](docs/INSTALACION.md).

### Antes de activar la variante HOME

- Prueba primero la **app normal**.
- Conserva el launcher original (HTC) instalado y habilitado: es tu vía de recuperación.
- Si usas la variante HOME, fija el launcher predeterminado solo después de comprobar
  que la app abre y responde con el mando; el procedimiento y la vuelta atrás están en
  [Recuperación del launcher original](docs/RECUPERACION.md).

> **Firma de distribución:** los APK oficiales están firmados con una clave de
> distribución dedicada cuyo certificado se documenta en
> [Compilación](docs/COMPILACION.md). Esa clave es distinta de las claves de pruebas
> usadas durante el desarrollo: un APK firmado con otra clave **no puede actualizar**
> una instalación existente sin desinstalar antes la app (perdiendo solo los datos del
> launcher, que son preferencias vacías). No cambies de firma sin seguir ese
> procedimiento.

## Capturas

Capturas reales de la aplicación 0.3.0 ejecutada a 1920×1080 en el proyector de
referencia. No hay recreaciones ni montajes.

| Pantalla principal | Navegación y elemento seleccionado |
|---|---|
| [![Pantalla principal: mosaico HDMI seleccionado](docs/imagenes/capturas/01_pantalla_principal.png)](docs/imagenes/capturas/01_pantalla_principal.png) | [![Pantalla de diagnóstico con «Actualizar datos» seleccionado](docs/imagenes/capturas/02_navegacion_seleccion.png)](docs/imagenes/capturas/02_navegacion_seleccion.png) |
| **Pantalla principal.** HDMI es el mosaico primario y recibe el foco inicial; a la derecha, los diez accesos OEM y la barra «Herramientas». | **Navegación con elemento seleccionado.** Foco visible en «Actualizar datos» dentro de «Diagnóstico e información»; todo se maneja con flechas y OK. |

| Lista de aplicaciones | Menú de herramientas |
|---|---|
| [![Lista de aplicaciones instaladas con Calculadora seleccionada](docs/imagenes/capturas/03_lista_aplicaciones.png)](docs/imagenes/capturas/03_lista_aplicaciones.png) | [![Menú Herramientas con Opciones para desarrolladores seleccionada](docs/imagenes/capturas/04_herramientas.png)](docs/imagenes/capturas/04_herramientas.png) |
| **Aplicaciones instaladas.** Lista propia de apps lanzables, con foco visible y sin permisos de almacenamiento. | **Herramientas.** Ocho opciones agrupadas en desarrollo, sistema, diagnóstico y acerca de. |

| Diagnóstico | Información del proyecto |
|---|---|
| [![Pantalla de diagnóstico: almacenamiento, pantalla y aviso de red sin permisos](docs/imagenes/capturas/05_diagnostico.png)](docs/imagenes/capturas/05_diagnostico.png) | [![Pantalla Acerca de HY320 Launcher con versión, licencia GPL-3.0 y aviso de no afiliación](docs/imagenes/capturas/06_acerca.png)](docs/imagenes/capturas/06_acerca.png) |
| **Diagnóstico.** Datos de solo lectura; la sección de red explica que Android 11 no permite enumerar interfaces sin permisos. | **Acerca de.** Versión, licencia GPL-3.0, aviso de no afiliación y acceso al texto completo de la licencia. |

## Rendimiento y optimización

Resultados medidos en la unidad de referencia, en su firmware original y sin root. Se
distinguen dos cosas que **no deben confundirse**:

1. **Rendimiento de HY320 Launcher** como launcher en reposo.
2. **Optimización del sistema** (perfil personalizado de debloating aplicado en la
   fase 2F), que no es mérito del launcher y que solo está validada en este firmware.

### HY320 Launcher 0.3.0 como HOME — monitor de 10 minutos (estado final, tras reinicio)

| Métrica | Valor |
|---|---:|
| CPU del launcher (media) | **0,19 %** de un núcleo |
| CPU de SurfaceFlinger (media) | **3,49 %** |
| CPU combinada launcher + SurfaceFlinger + HWC | **4,99 %** |
| PSS del launcher (media) | **27,29 MB** |
| Memoria disponible (MemAvailable, media) | **444,5 MB** |
| Temperatura CPU / GPU (media) | **59,67 / 58,32 °C** |
| Fotogramas dibujados por el launcher en reposo | **0** |
| Muestras con el launcher en primer plano | **30 / 30** |

Frente a los launchers medidos en las mismas condiciones de benchmark (61 s, HOME en
reposo): HTC original ≈53,2 % de CPU y 63,9 MB de PSS; FLauncher 0.18.0 ≈69,4 % de CPU
y 135,6 MB de PSS; HY320 Launcher 0.3.0 ≈0,3 % de CPU y 27 MB de PSS. Los datos
completos, la metodología, las condiciones de cada prueba y las gráficas están en
[Rendimiento y metodología](docs/RENDIMIENTO.md).

### Optimización del sistema (fase 2F) — perfil personalizado

| Métrica | Antes | Después |
|---|---:|---:|
| Almacenamiento libre (`Data-Free`) | 1 878,6 MiB | 2 201,8 MiB (**+323,2 MiB**) |
| Servicios activos | 44 | **32** |
| Puertos TCP en escucha | 11 | **4** |
| Hilos | 1 104 | **1 007** |
| Paquetes instalados / deshabilitados | 119 / 9 | **115 / 14** |
| PSS de los procesos eliminados en reposo | 32,5 MB | **0** (ganancia directa) |
| Errores de logcat / ANR | 0 | **0** |

La reducción de servicios, puertos y paquetes es consecuencia del **debloating**, no
de HY320 Launcher. La memoria recuperada de 32,5 MB es PSS de procesos que dejan de
existir, **no** un aumento neto demostrado de RAM disponible. Tras el reinicio de
verificación (fase 2G) se confirmó que los cambios persisten: 115 paquetes, 14 en `-d`,
32 servicios, 4 puertos estables y calibración intacta. Durante el arranque apareció
de forma transitoria el puerto `*:32500` de Plex, que se cerró solo al morir el proceso;
se documenta en [Rendimiento](docs/RENDIMIENTO.md).

<p align="center">
  <img src="docs/imagenes/graficas/08_evolucion_optimizacion.svg" alt="Tarjetas de evolución: servicios 44 a 32, puertos TCP 11 a 4, hilos 1 104 a 1 007 y paquetes 119 a 115, verificados tras reinicio" width="820">
</p>

La guía completa —aplicaciones identificadas, perfil aplicado, aplicaciones
protegidas, reversión, pérdidas de funcionalidad y advertencias— está en
[Optimización personalizada del sistema](docs/OPTIMIZACION.md). **No es una lista
universal de debloating**: las desactivaciones solo se han validado en este firmware.

## Seguridad y transparencia

- **HY320 Launcher** declara **0 permisos**, no usa Internet y no incluye rastreadores
  ni telemetría. Su superficie es mínima: solo `MainActivity` está exportada, el resto
  de actividades son privadas y no hay servicios, receptores ni proveedores.
- **El firmware original** presenta problemas que el launcher no corrige: SELinux en
  modo permisivo, firmas de sistema con clave de pruebas AOSP, parche de seguridad de
  febrero de 2022, WebView 83 obsoleto, datos sin cifrar, servicios privilegiados y
  puertos TCP expuestos en la red local (incluidos 65528 y 14035).
- **Telemetría**: se identificaron componentes de telemetría/OTA del fabricante
  (HTC, tienda OEM, actualizador Rockchip y aplicaciones de casteo); algunos se
  desactivaron en el perfil personalizado. Hay indicadores compatibles con BADBOX 2.0,
  pero **no hay evidencia de infección**: son indicios, no un hecho demostrado.
- **HY320 Launcher no elimina malware, no corrige el firmware original y no hace que
  el dispositivo sea completamente seguro.** El resumen público, separando hechos
  demostrados, indicios y riesgos potenciales, está en
  [Seguridad y transparencia](docs/SEGURIDAD.md).

## Documentación

| Documento | Contenido |
|---|---|
| [Instalación y configuración](docs/INSTALACION.md) | APK por ADB o USB, variante normal vs HOME, modo desarrollador legítimo, advertencia de USB Device Mode, launcher predeterminado |
| [Recuperación del launcher original](docs/RECUPERACION.md) | Vuelta al launcher HTC, recuperación con y sin ADB, desinstalación, cambio de firma |
| [Compatibilidad conocida](docs/COMPATIBILIDAD.md) | Unidad verificada, destinos OEM comprobados, qué falta por probar |
| [Arquitectura](docs/ARQUITECTURA.md) | Clases, pantallas, flujo de datos, permisos, compilación normal/HOME |
| [Diseño](docs/DISENO.md) | Paleta, tipografía, rejilla, foco, icono y decisiones de interfaz |
| [Compilación reproducible](docs/COMPILACION.md) | Requisitos, clave de distribución y su custodia, verificación de APK, reproducibilidad |
| [Rendimiento y metodología](docs/RENDIMIENTO.md) | Pruebas, condiciones, resultados 2F/2G, gráficas y limitaciones |
| [Optimización personalizada](docs/OPTIMIZACION.md) | Debloating aplicado, aplicaciones protegidas, reversión, advertencias |
| [Seguridad y transparencia](docs/SEGURIDAD.md) | Auditoría pública saneada: hechos, indicios, riesgos y límites |
| [Preguntas frecuentes](docs/PREGUNTAS_FRECUENTES.md) | Dudas habituales sobre instalación, HOME, permisos y compatibilidad |
| [Solución de problemas](docs/SOLUCION_PROBLEMAS.md) | Fallos típicos y qué comprobar antes de abrir una incidencia |
| [Contribuir](CONTRIBUTING.md) / [Seguridad](SECURITY.md) | Reglas del proyecto y cómo informar de vulnerabilidades |
| [Historial de cambios](CHANGELOG.md) | Notas de la versión 0.3.0 |

## Compilación

Requisitos: JDK ≥ 11, Android SDK build-tools 36.1.0, plataforma Android 11 (API 30) y
una **clave de firma propia fuera del repositorio**.

```sh
scripts/build.sh            # app normal 0.3.0   -> dist/HY320Launcher-0.3.0.apk
scripts/build.sh --home     # variante HOME 0.3.0 -> dist/HY320Launcher-0.3.0-home.apk
scripts/verificar_apk.sh    # firma, permisos, manifiesto, versión y SHA-256
```

No se usa Gradle, AndroidX ni ninguna otra dependencia. El procedimiento completo,
incluida la creación y custodia de la clave de distribución y la verificación de que
la compilación es reproducible byte a byte, está en
[Compilación reproducible](docs/COMPILACION.md). Si eres colaborador, lee antes
[Contribuir](CONTRIBUTING.md).

## Licencia

Copyright © 2026 los autores de HY320 Launcher.

Este programa es software libre: puedes redistribuirlo y/o modificarlo bajo los
términos de la **Licencia Pública General de GNU, versión 3 (GPL-3.0)**, tal como la
publica la Free Software Foundation. Se distribuye **sin ninguna garantía**; consulta
el texto completo en [LICENSE](LICENSE). Si distribuyes el APK, acompaña el código
fuente correspondiente y conserva esta licencia.

HY320 Launcher es un proyecto independiente y no está afiliado ni respaldado por HTC,
Allwinner, Askey ni los fabricantes del proyector HY320. Los nombres de productos y
marcas pertenecen a sus respectivos propietarios.
