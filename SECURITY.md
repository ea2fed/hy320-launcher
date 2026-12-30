# Política de seguridad — HY320 Launcher

## Modelo de seguridad de la aplicación

- La app se instala como **aplicación normal** (no del sistema), sin root, y declara
  **cero permisos**.
- Su superficie de ataque es mínima por diseño: no abre sockets ni usa Internet, no
  expone receptores, servicios ni proveedores, y todas sus actividades salvo
  `MainActivity` (necesaria para el icono/LAUNCHER) son `exported="false"`.
- Todas las acciones se limitan a **abrir pantallas públicas** mediante intents; no
  escribe ajustes del sistema, propiedades persistentes ni datos de otras apps.
- El manifiesto usa solo `<queries>` (sin permisos) para consultar con
  `resolveActivity` si un destino existe antes de lanzarlo.

## Riesgos conocidos y límites

- La app abre pantallas del firmware (Ajustes OEM, Opciones para desarrolladores). Lo
  que el usuario haga **dentro** de esas pantallas es responsabilidad suya; en especial
  cambiar el modo de dispositivo USB, la depuración USB o el desbloqueo OEM puede
  afectar al funcionamiento del equipo. La app no realiza esos cambios y advierte de
  ellos donde corresponde (opción «USB y depuración»).
- **La seguridad del firmware no cambia por usar HY320 Launcher.** El firmware de
  referencia tiene SELinux permisivo, firmas de sistema con clave de pruebas AOSP,
  parche de seguridad de 2022, WebView obsoleto y servicios de red expuestos. Consulta
  [Seguridad y transparencia](docs/SEGURIDAD.md).
- El firmware de terceros puede variar: una pantalla presente en una unidad puede no
  existir o comportarse distinto en otra. La app lo detecta y avisa, pero no puede
  garantizar el comportamiento del firmware del fabricante.
- La licencia GPL-3.0 excluye garantías; ver `LICENSE`.

## Informar de una vulnerabilidad

Por favor **no** abras un issue público con detalles explotables. Usa el canal privado
de **GitHub Security Advisories** del repositorio
(`Security` → `Report a vulnerability`) o, si no está disponible, contacta con el
mantenedor por privado a través de GitHub. Incluye:

- versión/commit afectado y variante (`normal` o `home`);
- descripción del problema y alcance (¿afecta a datos del usuario, al control del
  dispositivo, a la instalación?);
- pasos para reproducirlo, **sin** datos personales, IP, SSID, MAC, cuentas ni número
  de serie;
- versión de Android y build de firmware aproximada (por ejemplo, «Android 11, HY320»).

Intentaremos responder en un plazo razonable y coordinar la corrección y la divulgación
responsable. No se ofrece recompensa económica. Para problemas del **firmware del
fabricante** (no de HY320 Launcher), este proyecto no puede corregirlos: valóralos con
el vendedor y evita publicar exploits contra terceros.

## Versiones soportadas

Solo la última versión publicada recibe correcciones de seguridad. Si usas una versión
antigua, actualiza o vuelve a la versión anterior documentada en
[docs/RECUPERACION.md](docs/RECUPERACION.md).
