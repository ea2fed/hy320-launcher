# Contribuir a HY320 Launcher

Gracias por tu interés. El proyecto es pequeño y deliberadamente conservador:
priorizamos **estabilidad, privacidad, seguridad y reproducibilidad** sobre funciones
nuevas.

## Licencia de las contribuciones

El proyecto se distribuye bajo **GPL-3.0** (`LICENSE`). Al enviar una contribución
aceptas que se publique bajo la misma licencia. No incluyas código, recursos, APK,
imágenes ni fragmentos propietarios de fabricantes o de terceros sin una licencia
compatible. Tampoco incluyas datos personales, credenciales, claves ni capturas de tu
red o de tu dispositivo.

## Reglas de diseño (no negociables)

- **Cero permisos** en el manifiesto: nada de Internet, ubicación, accesibilidad,
  `ACCESS_NETWORK_STATE` ni permisos peligrosos. Si una función los necesita, no entra.
- **Java y vistas nativas**; sin Gradle, sin AndroidX, sin librerías externas, sin
  Kotlin.
- **Solo mecanismos legítimos**: actividades exportadas sin permiso, acciones estándar
  de Android y componentes públicos del firmware. Prohibido: componentes no exportados,
  broadcasts protegidos, escritura en `Settings.*`, `SystemProperties.set`, ADB,
  depuración USB, OEM Unlock, modo USB, secuencias ocultas de menús OEM o lanzar
  paquetes de pruebas.
- **Disponibilidad comprobada en ejecución** (`resolveActivity`) con alternativa o aviso
  claro; nunca asumir que todos los HY320 tienen el mismo firmware.
- **Sin textos visibles en Java**: todo en `app/res/values/strings.xml` (castellano;
  `values-en` para inglés), con formatos posicionales `%1$s`/`%1$d`.
- **Sin temporizadores, servicios, receptores, animaciones, publicidad ni telemetría.**
- **D-pad/teclado/ratón**: todo enfocable con `contentDescription` «Título, subtítulo».
- **Interfaz**: rejilla 5×2 intacta y HDMI como mosaico primario y foco inicial.
- **Sin variantes experimentales ni autopruebas** en el árbol público: solo normal y
  HOME.

## Cómo probar antes de enviar

1. Compila las dos variantes:
   ```sh
   scripts/build.sh
   scripts/build.sh --home
   scripts/verificar_apk.sh
   ```
2. Comprueba que la compilación es reproducible (mismo SHA-256 dos veces) y que
   `aapt2 dump permissions <apk>` no muestra `uses-permission`.
3. Instala en un dispositivo de pruebas (nunca en un proyector de uso diario sin
   recuperación preparada) y comprueba: los 13 mosaicos, las 8 filas de Herramientas,
   HOME/BACK, diagnóstico, lista de aplicaciones, diálogos y navegación con mando,
   teclado y ratón.
4. Revisa `logcat` sin `FATAL EXCEPTION`/`ANR`.
5. Si tocas rendimiento o datos públicos, actualiza `docs/data/`, regenera las gráficas
   con `python3 scripts/generar_graficas.py` y revisa [Rendimiento](docs/RENDIMIENTO.md).
6. Actualiza `CHANGELOG.md` y la documentación afectada. Si verificas otra unidad o
   firmware, añádelo a [Compatibilidad](docs/COMPATIBILIDAD.md) con datos **sin**
   número de serie, IP, SSID ni MAC.
7. Ejecuta `scripts/verificar_publicacion.sh` antes de abrir la PR.

## Idioma y estilo

- Castellano de España en textos, documentación, plantillas y mensajes de commit.
- Código claro y pequeño; comentarios que expliquen el **porqué** (decisiones,
  restricciones del firmware), no lo obvio.
- No incluyas datos personales ni de tu red en issues, capturas, logs o parches (IP
  local, SSID, BSSID, número de serie, MAC, correo, cuentas). Redáctalos antes de
  publicar.

## Pull requests

- Un cambio por PR, con descripción de qué, por qué y cómo se ha probado (dispositivo o
  emulador, build de firmware aproximada **sin datos personales**).
- Indica si cambia `versionCode`/`versionName` y si afecta a la variante HOME.
- La primera versión pública es la 0.3.0 (`versionCode 3`). Cualquier versión funcional
  nueva debe incrementar `versionCode` (≥ 4) y actualizar `CHANGELOG.md` y las hashes
  documentadas.
- No cambies la clave de firma oficial ni publiques claves privadas.

## Seguridad

Para vulnerabilidades no abras un issue público: consulta [SECURITY.md](SECURITY.md).
