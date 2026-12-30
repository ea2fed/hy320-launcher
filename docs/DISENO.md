# Diseño — HY320 Launcher 0.3.0

## 1. Principios

- **HDMI primero**: HDMI es el mosaico primario (columna izquierda, estilo destacado) y
  recibe el foco inicial; la rejilla no cambia de lugar.
- **Interfaz estática y legible**: sin animaciones, sin vídeo de fondo, sin tarjetas
  publicitarias ni elementos cambiantes. Todo se lee a distancia de proyección.
- **Mínimo privilegio**: cero permisos, sin Internet, sin servicios, sin receptores,
  sin temporizadores y sin dependencias de terceros.
- **Solo mecanismos legítimos**: actividades exportadas del firmware, acciones estándar
  de Android y componentes públicos; cada destino se comprueba con `resolveActivity`.
- **Fallo seguro**: si una pantalla no existe en el firmware, se avisa o se usa una
  alternativa sin dejar la interfaz bloqueada.
- **Accesibilidad**: D-pad, OK, Atrás, teclado y ratón; cada elemento enfocable tiene
  `contentDescription` «Título, subtítulo»; el foco tiene borde visible de 4–5 dp y
  contraste alto.

## 2. Paleta de colores

Tomada de `app/res/values/colors.xml`:

| Uso | Nombre | Hex |
|---|---|---|
| Fondo general | `bg` | `#0A0F14` |
| Panel / diálogo | `panel` | `#121A21` |
| Mosaico | `tile` | `#17222B` |
| Mosaico enfocado | `tile_focus` | `#1E4434` |
| Borde de mosaico | `tile_stroke` | `#33475A` |
| Mosaico primario (HDMI) | `tile_primary` | `#14301F` |
| Mosaico primario enfocado | `tile_primary_focus` | `#215B3F` |
| Borde primario | `primary_stroke` | `#2E7A54` |
| Texto | `text` | `#F2F6F9` |
| Texto enfocado | `text_focus` | `#FFFFFF` |
| Texto secundario | `dim` | `#A7B8C6` |
| Acento (iconos, énfasis) | `accent` | `#4CE89C` |
| Acento suave | `accent_soft` | `#1D5740` |
| Error | `error` | `#FF8A80` |
| Separador | `divider` | `#24323D` |

La cabecera y el logotipo públicos usan la misma paleta (`#0A0F14`, `#14301F`,
`#2E7A54`, `#4CE89C`) y el motivo del mosaico del icono de la app.

## 3. Tipografía y jerarquía

- Tipografía del sistema Android (`sans-serif`), pesos normal y negrita.
- Título de pantalla: ~30 sp negrita en color de acento.
- Títulos de mosaico: 20–24 sp negrita; subtítulo 12–13 sp en `dim`.
- Filas de herramientas: título 19–20 sp, subtítulo 13 sp.
- Textos de diagnóstico: etiquetas 13–14 sp en `dim`/acento y valores 16–18 sp.
- Sin fuentes externas ni recursos de terceros.

## 4. Composición de la pantalla principal

- Raíz horizontal 30/70:
  - **Izquierda (30 %)**: título «HY320 Launcher», subtítulo «Proyector · HDMI»,
    mosaico **HDMI** con icono de conector y subtítulo «Entrada HDMI2», mosaico
    **Aplicaciones** con subtítulo «Instaladas», y pie «Flechas: mover · OK: abrir ·
    Atrás: volver».
  - **Derecha (70 %)**: rejilla **5×2** —Proyección, Trapezoidal, Enfoque, Imagen,
    Sonido / Wi-Fi, Bluetooth, Fuente de arranque, Ajustes originales, Launcher
    original— y debajo una franja horizontal **Herramientas** (64 dp, icono 28 dp,
    título 19 sp, subtítulo 13 sp) con el mismo fondo y borde de foco.
- El mosaico primario HDMI tiene fondo verde oscuro (`tile_primary`) y borde
  `primary_stroke`; al enfocarse pasa a `tile_primary_focus` con borde más claro.
- Rejilla estable: los mosaicos no se reordenan ni aparecen/desaparecen según el
  firmware; si un destino no está disponible, se avisa al pulsarlo.

## 5. Foco y navegación

- Foco inicial: mosaico HDMI.
- Anillo de foco visible (borde 4–5 dp) con contraste suficiente sobre `#0A0F14`.
- Navegación con flechas (D-pad), OK (23 / Enter), Atrás (4); también TAB/Enter y
  eventos de puntero (rueda y clic) en la lista de aplicaciones y el diagnóstico.
- Antirrebote de 500 ms en `MainActivity` y en las filas de herramientas para evitar
  dobles aperturas con mandos IR.
- `launchMode=singleTask`; `onNewIntent` reajusta foco y pie al volver.
- Atrás en la pantalla principal se ignora cuando la app es el HOME predeterminado
  (evita bucles); en el resto de pantallas vuelve al inicio.

## 6. Menú Herramientas

Lista en `ScrollView` con secciones «Desarrollo y depuración», «Sistema», «Diagnóstico»
y «Acerca de». Ocho filas enfocables con título, subtítulo e icono. Las filas no
disponibles muestran «· no disponible» y un aviso al pulsarlas. Los diálogos propios
(aviso de enfoque, sonido, USB y desarrollo desactivado) usan el tema oscuro
`Theme.Hy320.Dialog` con el acento verde.

## 7. Diagnóstico y Acerca de

- **Diagnóstico**: acciones arriba («Actualizar datos», «Estado del sistema»,
  «Acerca de Android»); debajo, secciones de solo lectura con separadores y pares
  etiqueta/valor. Aviso explícito de que los datos de dispositivo son los declarados
  por Android y de que la app no puede ver la IP sin permisos.
- **Acerca de**: título, versión y código, descripción corta, licencia GPL-3.0, aviso
  de no afiliación, mención al código fuente y fila enfocada para abrir el texto
  completo de la licencia.
- **Licencia**: texto GPL-3.0 completo embebido en `assets/gpl-3.0.txt`, mostrado sin
  formato propietario.

## 8. Icono y logotipo

- `app/res/drawable/ic_launcher.xml`: icono vectorial de 48×48 con fondo verde oscuro
  (`#14301F`) y la silueta de un proyector/conector en verde (`#3EE08C`).
- `docs/imagenes/logo.svg` y `logo.png`: versión pública del mismo motivo, con marco
  redondeado y borde `#2E7A54`.
- `docs/imagenes/cabecera.svg` y `cabecera.png`: cabecera 1200×300 (PNG 2400×600) con
  logotipo, título, subtítulo y motivo tenue de mosaicos. **No se usan logotipos,
  imágenes ni fuentes propietarias del fabricante.**

## 9. Capturas públicas

Las seis capturas de `docs/imagenes/capturas/` son capturas reales de la app 0.3.0 en
el proyector de referencia (1920×1080), sin recreaciones, con metadatos eliminados y sin
datos sensibles:

| Archivo | Contenido |
|---|---|
| `01_pantalla_principal.png` | Pantalla principal con HDMI seleccionado |
| `02_navegacion_seleccion.png` | Diagnóstico con «Actualizar datos» seleccionado |
| `03_lista_aplicaciones.png` | Lista de aplicaciones con Calculadora seleccionada |
| `04_herramientas.png` | Menú Herramientas con «Opciones para desarrolladores» seleccionada |
| `05_diagnostico.png` | Diagnóstico: almacenamiento, pantalla y aviso de red sin permisos |
| `06_acerca.png` | Acerca de: versión, licencia, aviso de no afiliación y código fuente |

## 10. Gráficas

Las gráficas de `docs/imagenes/graficas/` usan fondo claro, tipografía sans-serif del
sistema y una paleta derivada de la app: verde oscuro para datos propios, verde y
acento para HY320 Launcher, gris azulado para HTC/FLauncher y verde claro para la
referencia final. Cada gráfica incluye título, unidad, condiciones de la prueba, nota
metodológica y fuente de datos; se generan con `scripts/generar_graficas.py` a partir de
`docs/data/`.

## 11. Decisiones de interfaz y compatibilidad

- **No se reordena la rejilla** según lo que exista en el firmware: posiciones estables
  y avisos claros si falta un destino.
- **No se añaden animaciones** ni transiciones: menos coste de CPU/GPU y más claridad.
- **No se piden permisos** para funciones que exigirían ubicación o red (SSID, IP):
  se explica la limitación y se remite a los ajustes de Android.
- **Textos en recursos** (`strings.xml`), en castellano; para añadir otro idioma basta
  crear `values-<idioma>/strings.xml`.
- **Sin tema claro**: el proyector se usa en habitaciones oscuras y el tema oscuro
  reduce destello; los colores están centralizados en `colors.xml`.
