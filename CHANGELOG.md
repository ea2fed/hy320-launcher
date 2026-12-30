# Historial de cambios

Todas las versiones públicas se etiquetan con `vX.Y.Z` y se acompañan de sus APK
firmados y `SHA256SUMS` en GitHub Releases.

## 0.3.0 — 30-12-2026 — primera versión pública

**HY320 Launcher 0.3.0** es la primera versión distribuida públicamente. Sustituye a
las versiones 0.1.0 y 0.2.0 usadas durante el desarrollo interno y consolida el
launcher para el proyector HY320 (Android 11, Allwinner H713, sin root).

### Funciones

- Pantalla principal con **HDMI** como mosaico primario y foco inicial, **Aplicaciones**
  y rejilla 5×2 con Proyección, Trapezoidal, Enfoque, Imagen, Sonido, Wi-Fi, Bluetooth,
  Fuente de arranque, Ajustes originales y Launcher original.
- Barra **Herramientas** con ocho opciones: Opciones para desarrolladores, USB y
  depuración (informativo), Ajustes avanzados OEM, Administración de aplicaciones, Red
  y conectividad, Información del dispositivo (Android), Diagnóstico e información y
  Acerca de HY320 Launcher.
- Pantalla propia **Diagnóstico e información** de solo lectura: dispositivo declarado
  por Android, CPU, kernel, uptime, launcher, RAM, almacenamiento, pantalla y red.
- Pantallas propias **Acerca de** y **Licencia** con texto GPL-3.0 incluido en el APK.
- **Cero permisos** de Android; sin Internet, sin publicidad, sin telemetría propia y
  sin servicios, receptores ni temporizadores.
- Navegación con mando (D-pad/OK/Atrás), teclado (TAB/Enter) y ratón (rueda/clic);
  foco visible y `contentDescription` en todos los elementos enfocables.
- Variantes **normal** y **HOME** (filtro HOME en `MainActivity`), paquete
  `org.ea2fed.hy320launcher`, `versionCode 3`.
- Compilación reproducible byte a byte con `aapt2`, `javac`, `d8`, `zipalign` y
  `apksigner`; sin Gradle ni dependencias externas.

### Validación

- Validada como app normal y como HOME en una unidad HY320 (build
  `UI_Veng.projector.20241226.174652`): 13 mosaicos, 8 filas de Herramientas, BACK/HOME,
  USB informativo, diagnóstico, Acerca/Licencia, teclado y ratón; 0 selectores y
  0 errores.
- HDMI: apertura y vuelta correctas con Atrás y HOME en ciclos consecutivos.
- Como HOME en reposo (monitor de 10,1 min): CPU 0,19 %, SurfaceFlinger 3,49 %,
  PSS 27,29 MB, 0 fotogramas del launcher, 30/30 muestras en primer plano y 0 errores.
- Persistencia tras reinicio: rol HOME, preferencias, calibración y funcionamiento
  general verificados. Documentación y metodología en [docs/RENDIMIENTO.md](docs/RENDIMIENTO.md).

### Seguridad y firma

- APK firmados con una **clave de distribución dedicada**, distinta de las claves de
  pruebas internas. Certificado (SHA-256):
  `3eb8ac731b4a836d6eed8b44d605b3478b9cdad365e60cdf933d71355522fc58`.
- Notas de seguridad del firmware original (hechos demostrados, indicios y riesgos)
  en [docs/SEGURIDAD.md](docs/SEGURIDAD.md). HY320 Launcher no corrige el firmware ni
  elimina malware.
- Compatibilidad y límites en [docs/COMPATIBILIDAD.md](docs/COMPATIBILIDAD.md).

### Artefactos

| APK | SHA-256 |
|---|---|
| `HY320Launcher-0.3.0.apk` | `9e5a63a7907e23173615433cf35b3cad4a47a4945a11d163ba34bb1f8fe0ee09` |
| `HY320Launcher-0.3.0-home.apk` | `43cc8f912e32e929b4d2833f8425486a0cee4700c6607057dbb863489e26a1d4` |

### Limitaciones conocidas

- Solo se ha probado en una unidad HY320 con el firmware indicado; no se garantiza
  compatibilidad con otras revisiones.
- El diagnóstico no muestra IP/SSID/interfaces por no pedir permisos (limitación de
  Android 11 explicada en pantalla).
- La activación del HOME por interfaz sin ADB no está verificada en la unidad de
  referencia.
- Android 12 o superior: sin probar.
