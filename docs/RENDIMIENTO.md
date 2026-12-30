# Rendimiento y metodología

Todos los datos proceden de una **única unidad HY320** (Allwinner H713, Mali-G31,
~1 GB de RAM, Android 11, build `UI_Veng.projector.20241226.174652`), sin root, con
Internet bloqueado (sin ruta por defecto) y en las condiciones indicadas en cada caso.
Los datos saneados están en `docs/data/` y las gráficas se regeneran con
`scripts/generar_graficas.py`.

> **No mezclar condiciones.** Las cifras de *benchmark de 61 s* y las de *monitor de
> 10 min* no son intercambiables: cambian la duración, el estado de la caché y las apps
> en segundo plano. Las cifras de **debloating** (fase 2F) no son mérito de HY320
> Launcher. Las temperaturas son observaciones, no una relación causal.

## 1. Métricas y fuentes

| Métrica | Cómo se obtiene |
|---|---|
| CPU del launcher / SurfaceFlinger / HWC / SystemUI | Diferencia de `utime+stime` de `/proc/<pid>/stat` entre dos instantes, en % de un núcleo (HZ=100) |
| Fotogramas del launcher | `dumpsys gfxinfo <paquete>` («Total frames rendered») |
| Fotogramas de SurfaceFlinger | `frame-counter` de `dumpsys SurfaceFlinger` (fps = delta / tiempo) |
| PSS | `dumpsys meminfo <paquete>` → línea `TOTAL PSS` |
| MemAvailable | campo `MemAvailable` de `/proc/meminfo` |
| Temperaturas | `thermal_zone0` (CPU) y `thermal_zone1` (GPU), en °C |
| Servicios activos | número de `ServiceRecord{` en `dumpsys activity services` |
| Puertos TCP | `ss -ltn` (LISTEN) |
| Almacenamiento | `Data-Free` del sistema de archivos de datos |
| Errores | `logcat` con `FATAL EXCEPTION`, `E AndroidRuntime` o `ANR in` |

## 2. Comparativa de launchers (benchmark de 61 s)

**Diseño:** ciclos de 61 s con el launcher en primer plano y en reposo, medidos con el
mismo script y el mismo método de ticks. Series:

- **HTC original** (launcher de fábrica): HOME en reposo, 9 ciclos (campañas 2D, 2D.1 y
  2D.2).
- **FLauncher 0.18.0**: HOME en reposo, 9 ciclos (2D, 2D.1 y 2D.2).
- **HY320 Launcher 0.2.0**: HOME en reposo, 3 ciclos (2D.3).
- **HY320 Launcher 0.3.0 como app normal**: 3 ciclos (2D.3), antes de fijarla como HOME.
- **HY320 Launcher 0.3.0 como HOME**: monitor de **10,1 min**, 30 muestras × 20 s,
  arranque limpio tras el reinicio de la fase 2G (estado final de referencia).

Los datos completos (medias y número de ciclos) están en
`docs/data/rendimiento_launchers.csv`.

| Serie | Condición | n | CPU launcher | CPU SF | CPU HWC | PSS | Tª CPU | Tª GPU |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| HTC original | HOME, benchmark 61 s | 9 | 53,22 % | 51,34 % | 10,34 % | 63,92 MB | 62,22 °C | 60,78 °C |
| FLauncher 0.18.0 | HOME, benchmark 61 s | 9 | 69,36 % | 63,59 % | 12,14 % | 135,56 MB | 68,11 °C | 66,38 °C |
| HY320 Launcher 0.2.0 | HOME, benchmark 61 s | 3 | 0,30 % | 3,37 % | 1,25 % | 32,93 MB | 59,93 °C | 59,20 °C |
| HY320 Launcher 0.3.0 | app normal, benchmark 61 s | 3 | 0,28 % | 3,73 % | 1,23 % | 26,87 MB | 60,30 °C | 58,83 °C |
| HY320 Launcher 0.3.0 | **HOME, monitor 10,1 min (2G)** | 30 | **0,19 %** | **3,49 %** | **1,31 %** | **27,29 MB** | **59,67 °C** | **58,32 °C** |

Notas:

- La suma de CPU de launcher + SurfaceFlinger + HWC supera el 100 % porque cada proceso
  se expresa como porcentaje de **un** núcleo y el dispositivo tiene varios.
- En el monitor final de 2G: **30/30** muestras con el launcher en primer plano,
  **0** fotogramas del launcher, MemAvailable medio **444,5 MB** (438,7–450,3) y
  **0** errores de logcat. La media por intervalos del CSV (`docs/data/monitor_2g.csv`)
  da 0,183 % / 3,492 % / 59,643 °C / 58,232 °C; las cifras oficiales de la tabla
  proceden del resumen del monitor (0,19 / 3,49 / 59,67 / 58,32) y difieren solo por
  el redondeo y la ponderación de intervalos.
- En la fase 2F, el mismo launcher 0.3.0 como HOME en un monitor de 10 min en caliente
  (tras la validación de las apps) dio CPU 0,20 %, SurfaceFlinger 6,07 %, HWC 1,04 %,
  PSS 38,48 MB, 0 fotogramas y temperaturas 59,57/58,40 °C. SurfaceFlinger más alto en
  esa sesión no es atribuible al launcher (0 fotogramas) y muestra por qué no se deben
  mezclar sesiones.

### 2.1 CPU del launcher

![Gráfica de consumo de CPU del launcher: HTC 53,22 %, FLauncher 69,36 %, HY320 Launcher 0.2.0 0,30 %, 0.3.0 app normal 0,28 % y 0.3.0 HOME 0,19 %](imagenes/graficas/01_cpu_launcher.svg)

*Escala logarítmica. Fuente: `docs/data/rendimiento_launchers.csv`.*

### 2.2 CPU de SurfaceFlinger

![Gráfica de consumo de CPU de SurfaceFlinger: HTC 51,34 %, FLauncher 63,59 %, HY320 Launcher 0.2.0 3,37 %, 0.3.0 app normal 3,73 % y 0.3.0 HOME 3,49 %](imagenes/graficas/02_cpu_surfaceflinger.svg)

SurfaceFlinger es el compositor del sistema; no forma parte de HY320 Launcher.

### 2.3 CPU combinada (launcher + SurfaceFlinger + HWC)

![Gráfica de CPU combinada: HTC 114,90 %, FLauncher 145,09 %, HY320 Launcher 0.2.0 4,92 %, 0.3.0 app normal 5,24 % y 0.3.0 HOME 4,99 %](imagenes/graficas/03_cpu_combinado.svg)

### 2.4 Memoria PSS del launcher

![Gráfica de PSS del launcher: HTC 63,92 MB, FLauncher 135,56 MB, HY320 Launcher 0.2.0 32,93 MB, 0.3.0 app normal 26,87 MB y 0.3.0 HOME 27,29 MB](imagenes/graficas/04_pss.svg)

PSS es la memoria proporcional atribuible al proceso del launcher; **no** es un aumento
neto de RAM disponible del sistema.

### 2.5 Temperatura de CPU

![Gráfica de temperatura media de CPU: HTC 62,22 °C, FLauncher 68,11 °C, HY320 Launcher 0.2.0 59,93 °C, 0.3.0 app normal 60,30 °C y 0.3.0 HOME 59,67 °C](imagenes/graficas/05_temperatura_cpu.svg)

### 2.6 Temperatura de GPU

![Gráfica de temperatura media de GPU: HTC 60,78 °C, FLauncher 66,38 °C, HY320 Launcher 0.2.0 59,20 °C, 0.3.0 app normal 58,83 °C y 0.3.0 HOME 58,32 °C](imagenes/graficas/06_temperatura_gpu.svg)

### 2.7 Redibujado de la interfaz en reposo

![Gráfica de fotogramas por ventana de 61 s: fotogramas del launcher y de SurfaceFlinger para HTC, FLauncher, HY320 Launcher 0.2.0, 0.3.0 app normal y 0.3.0 HOME](imagenes/graficas/07_redibujado.svg)

- **HTC**: ~3 341 fotogramas del launcher y ~3 361 de SurfaceFlinger en 61 s (~55 fps):
  redibuja de forma continua en reposo.
- **FLauncher 0.18.0**: `gfxinfo` marca 0 fotogramas del launcher, pero SurfaceFlinger
  compone ~3 957 fotogramas (~64,5 fps). El coste está en el compositor.
- **HY320 Launcher**: 0 fotogramas del launcher en todas las variantes y ~116 de
  SurfaceFlinger por 61 s (~1,9 fps). En el monitor final de 2G (606 s): 0 fotogramas
  del launcher y 1 142 de SurfaceFlinger (1,88 fps; equivalente a ~114,9 por 61 s).

### 2.8 Evolución de la optimización del sistema (2F → 2G)

![Tarjetas de evolución de la optimización: servicios 44 a 32, puertos TCP 11 a 4, hilos 1 104 a 1 007, paquetes 119 a 115 y estado tras reinicio 2G](imagenes/graficas/08_evolucion_optimizacion.svg)

### 2.9 Reducción de servicios y puertos TCP

![Gráfica de barras: servicios activos de 44 a 32 y puertos TCP en escucha de 11 a 4 antes y después del perfil de la fase 2F](imagenes/graficas/09_servicios_puertos.svg)

### 2.10 Almacenamiento recuperado y PSS de procesos eliminados

![Gráfica de almacenamiento libre: de 1 878,6 a 2 201,8 MiB (+323,2 MiB) y PSS de procesos eliminados: toofifi 20,0 MB, rockchip 6,8 MB y airplay 5,7 MB](imagenes/graficas/10_almacenamiento.svg)

## 3. Optimización del sistema (fase 2F) — antes y después

Medición equivalente antes y después del perfil personalizado (instantáneas con el
dispositivo en HOME y foto con ventana de CPU de 120 s). Datos:
`docs/data/optimizacion_2f.csv`; detalle de paquetes y reversión en
[Optimización](OPTIMIZACION.md).

| Métrica | Antes | Después | Lectura |
|---|---:|---:|---|
| Almacenamiento libre (`Data-Free`) | 1 878,6 MiB | 2 201,8 MiB | **+323,2 MiB** (APK y datos de 4 apps) |
| Servicios activos | 44 | 32 | −12 (toofifi 9, AirPlay 2, Rockchip 1) |
| Puertos TCP en escucha | 11 | 4 | −7; quedan 5555, 8873, 14035 y 65528 |
| Hilos | 1 104 | 1 007 | −97 |
| Procesos | 216 | 214 | −2 |
| Paquetes instalados / en `-d` | 119 / 9 | 115 / 14 | −4 / +5 |
| PSS procesos eliminados (toofifi, rockchip, airplay) | 32,5 MB | 0 | ganancia directa atribuible |
| PSS total de todos los procesos | 752,6 MB | 830,8 MB | **no atribuible** (más apps en caché) |
| MemAvailable (instantánea) | 393,7 MB | 374,2 MB | **no atribuible** |
| Errores logcat / ANR | 0 | 0 | — |

**Verificación tras reinicio (fase 2G, 30-12-2026):** los cambios persistieron: 115
paquetes, 9 terceros, 14 en `-d`, 5 con `enabled=3`, los 4 desinstalados ausentes,
HOME 0.3.0 y calibración intactos, 0 errores. En frío había 42 servicios y 32 al final
del monitor. En el arranque temprano apareció un quinto puerto, `*:32500` (Plex,
uid 10065), que se cerró solo al morir el proceso; el estado estable es de 4 puertos.

**Lectura correcta:** el almacenamiento sí aumenta 323,2 MiB medidos. La memoria
eliminada (32,5 MB de PSS de procesos que dejan de existir en reposo) es una ganancia
directa atribuible al debloating, pero **no** se presenta como un aumento neto de RAM
disponible; MemAvailable y el PSS total no mejoraron en las instantáneas. Las
diferencias de temperatura no se atribuyen a estos cambios.

## 4. Limitaciones y honestidad de los datos

- **Una sola unidad** y un único firmware: no son resultados universales para todos los
  HY320.
- **n pequeño** en benchmarks (3–9 ciclos de 61 s); el monitor final tiene 30 muestras
  (10,1 min), suficiente para detectar errores y medias estables, no para un estudio
  estadístico amplio.
- **Condiciones distintas** entre benchmark y monitor, y entre sesiones (caché de apps,
  servicios de fondo, temperatura ambiente). Por eso las comparaciones se hacen dentro
  de la misma condición y se etiquetan.
- **CPUs de varios núcleos**: los porcentajes son por núcleo (100 % = un núcleo).
- **PSS ≠ RAM libre**: PSS reparte la memoria compartida; la memoria disponible depende
  de cachés y servicios.
- **Debloating ≠ launcher**: la reducción de servicios, puertos y almacenamiento es del
  perfil personalizado, no de la aplicación HY320 Launcher.
- **Temperaturas**: dependen de la carga, del entorno y de la ventilación; no se usan
  para afirmar causalidad.
- **Sin Internet**: todas las pruebas se hicieron sin ruta por defecto; no se ha
  validado el comportamiento online de apps multimedia.
- **Fechas**: campañas realizadas entre el 28 y el 30 de diciembre de 2026.
