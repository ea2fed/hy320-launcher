# Compilación reproducible — HY320 Launcher 0.3.0

## 1. Entorno utilizado

| Herramienta | Versión / ruta | Notas |
|---|---|---|
| JDK | OpenJDK 27 (probado) | `javac --release 11` (bytecode 55, compatible con `d8`) |
| Android SDK build-tools | 36.1.0 (`/opt/android-sdk/build-tools/36.1.0`) | `aapt2`, `d8`, `zipalign`, `apksigner` |
| Plataforma Android | Android 11 / API 30 (`/opt/android-sdk/platforms/android-30/android.jar`) | `--min-sdk-version 30 --target-sdk-version 30` |
| `zip` | Info-ZIP | Añade `classes.dex` con fecha fija y `-X` |
| `keytool` | JDK | Solo para generar/inspeccionar la clave de firma |

La ruta del SDK se puede cambiar con `ANDROID_SDK_ROOT`, `BT_DIR` y `ANDROID_JAR`.

## 2. Compilar

```sh
scripts/build.sh            # app normal 0.3.0   -> dist/HY320Launcher-0.3.0.apk
scripts/build.sh --home     # variante HOME 0.3.0 -> dist/HY320Launcher-0.3.0-home.apk
scripts/verificar_apk.sh    # firma, permisos, manifiesto, versión y SHA-256
```

No hay Gradle, Maven, AndroidX ni descargas de dependencias; con el SDK instalado la
compilación funciona sin conexión.

Pasos de `scripts/build.sh`:

1. Copia `app/AndroidManifest.xml` a `build/AndroidManifest.xml`; con `--home` inserta
   `app/home-filter.xml` en el marcador `<!--HOME_FILTER-->`. Fija `versionCode 3` y
   `versionName 0.3.0`.
2. `aapt2 compile --dir app/res -o build/res.zip`.
3. `aapt2 link` con `android.jar`, recursos, `assets/` (licencia GPL-3.0) y
   `--java build/gen`.
4. `javac --release 11 -encoding UTF-8` sobre `app/src` y `build/gen`.
5. `d8 --release --min-api 30 --lib android.jar --output build/dex`.
6. Marca `classes.dex` con fecha fija (`SOURCE_DATE_EPOCH`, por defecto
   `2024-01-01T00:00:00Z`) y lo añade con `zip -q -X -j`.
7. `zipalign -f -p 4` y `apksigner sign` con la clave indicada.
8. Comprueba que el APK no declara permisos y calcula su SHA-256.

## 3. Clave de firma de distribución

Los APK oficiales de la **v0.3.0** están firmados con una clave RSA 4096 propia del
proyecto, **distinta** de las claves de pruebas usadas durante el desarrollo. El
certificado público es:

| Campo | Valor |
|---|---|
| DN | `CN=HY320 Launcher Release, OU=Signing, O=HY320 Launcher, C=ES` |
| Alias | `hy320launcher` |
| Validez | 2026-12-30 → 2054-05-17 |
| SHA-256 del certificado | `3eb8ac731b4a836d6eed8b44d605b3478b9cdad365e60cdf933d71355522fc58` |
| SHA-1 del certificado | `3c68e4bd82aec8386b9f46d80e7466a2c6f59c4e` |

La clave privada **no está en el repositorio**. Se guarda fuera, con permisos `0600`,
junto a un fichero de contraseña `0600` (dos líneas: almacén y clave) o mediante las
variables de entorno `HY320_KS_PASS` / `HY320_KEY_PASS`. `scripts/build.sh` usa por
defecto `~/.android/keystores/hy320launcher-release.jks`; se puede cambiar con
`HY320_KEYSTORE`. El alias se cambia con `HY320_KEY_ALIAS`.

### 3.1 Generar una clave propia (para compilaciones propias)

```sh
mkdir -p ~/.android/keystores && chmod 700 ~/.android/keystores
# Escribe dos líneas (almacén y clave) en un fichero 0600:
#   openssl rand -base64 33 | head -c 44 > /tmp/pass && (cat /tmp/pass; cat /tmp/pass) > ~/.android/keystores/hy320launcher-release.pass
#   chmod 600 ~/.android/keystores/hy320launcher-release.pass && rm -f /tmp/pass
keytool -genkeypair \
  -keystore ~/.android/keystores/hy320launcher-release.jks \
  -alias hy320launcher -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=<tu nombre o proyecto>, OU=Signing, O=<organización>, C=<país>" \
  -storepass:file ~/.android/keystores/hy320launcher-release.pass \
  -keypass:file ~/.android/keystores/hy320launcher-release.pass
chmod 600 ~/.android/keystores/hy320launcher-release.jks
```

Guarda la contraseña fuera del repositorio y no la imprimas en consolas compartidas.
Los APK que compiles con tu clave **no podrán actualizar** la instalación oficial (y
viceversa) sin desinstalar antes la app.

### 3.2 Custodia y copia de seguridad segura

- **Dos copias offline** en soportes distintos (por ejemplo, dos USB o discos externos),
  guardadas en lugares separados y preferiblemente **cifradas** (por ejemplo con
  `gpg --symmetric --cipher-algo AES256` o `age`). Una copia puede quedar en el equipo
  de desarrollo con permisos `0600` y otra en caja/ubicación física segura.
- La contraseña no debe viajar en el mismo medio que el `.jks`; anótala en un gestor de
  contraseñas o en un sobre sellado separado.
- Nunca subas `.jks`, `.pass`, `keystore`, `*.p12` ni variables con contraseñas a Git,
  foros, issues, capturas ni logs. El `.gitignore` del repositorio los excluye, y
  `scripts/verificar_publicacion.sh` falla si aparecen.
- **Si pierdes la clave privada**, no podrás publicar actualizaciones que se instalen
  encima de la v0.3.0 oficial: los usuarios tendrían que desinstalar y reinstalar
  (perdiendo solo las preferencias vacías del launcher). Por eso la copia de seguridad
  es obligatoria antes de publicar.
- **Si la clave se compromete**, retírala, publica una versión con una clave nueva y
  documenta el procedimiento de migración (desinstalar + instalar).
- Para comprobar el certificado de un APK:

```sh
$BT/apksigner verify --print-certs dist/HY320Launcher-0.3.0.apk | grep -E 'DN|SHA-256'
```

## 4. Resultado de la release v0.3.0 (30-12-2026)

| APK | Tamaño | SHA-256 |
|---|---:|---|
| `HY320Launcher-0.3.0.apk` (normal) | 88 801 B | `9e5a63a7907e23173615433cf35b3cad4a47a4945a11d163ba34bb1f8fe0ee09` |
| `HY320Launcher-0.3.0-home.apk` (HOME) | 88 801 B | `43cc8f912e32e929b4d2833f8425486a0cee4700c6607057dbb863489e26a1d4` |

- Paquete: `org.ea2fed.hy320launcher`; `versionCode 3`; `versionName 0.3.0`;
  `minSdkVersion 30`; `targetSdkVersion 30`.
- **Permisos declarados: 0** en ambos APK (`aapt2 dump permissions` sin
  `uses-permission`).
- **Filtro HOME**: ausente en la variante normal y presente en `MainActivity` de la
  variante HOME (`scripts/verificar_apk.sh` lo comprueba).
- **Firma**: certificado de distribución
  `3eb8ac731b4a836d6eed8b44d605b3478b9cdad365e60cdf933d71355522fc58` en ambos APK.
- **Reproducibilidad**: dos compilaciones consecutivas con el mismo entorno y clave
  producen los mismos SHA-256 (comprobado). Una compilación desde una copia limpia del
  repositorio (clon nuevo, sin `build/` ni `dist/`) reproduce los mismos hashes.
- **Equivalencia con el código estable local**: el árbol público deriva del código
  0.3.0 estable; el único cambio de código es la retirada del código muerto de las
  antiguas autopruebas (bandera de compilación, fila de prueba y tres cadenas
  asociadas). No se ha cambiado ningún comportamiento visible ni destino OEM; los
  recursos y el manifiesto solo difieren en esas cadenas y comentarios. La firma es
  distinta, por lo que el APK público es un producto nuevo a efectos de actualización.

> **Nota de verificación:** los APK públicos se han validado estáticamente (firma,
> manifiesto, permisos, recursos, versión, hashes y reproducibilidad) y por comparación
> de código con la versión 0.3.0 ya validada físicamente en la unidad de referencia. No
> se han instalado en el proyector durante la preparación de la publicación para no
> alterar la instalación de laboratorio ni su firma; la validación funcional descrita en
> [Rendimiento](RENDIMIENTO.md) corresponde al código 0.3.0 estable local. La primera
> instalación en una unidad nueva corresponde al usuario.

## 5. Comprobaciones de los APK

```sh
BT=/opt/android-sdk/build-tools/36.1.0
APK=dist/HY320Launcher-0.3.0.apk
$BT/aapt2 dump badging "$APK" | head -4
$BT/aapt2 dump permissions "$APK"            # sin líneas uses-permission
$BT/apksigner verify --print-certs "$APK" | grep -E 'DN|SHA-256'
unzip -l "$APK"
sha256sum "$APK" "dist/HY320Launcher-0.3.0-home.apk"
scripts/verificar_apk.sh
```

Reproducibilidad paso a paso:

```sh
scripts/build.sh >/dev/null && scripts/build.sh --home >/dev/null
sha256sum dist/*.apk > /tmp/uno.sha
scripts/build.sh >/dev/null && scripts/build.sh --home >/dev/null
sha256sum dist/*.apk > /tmp/dos.sha
diff /tmp/uno.sha /tmp/dos.sha && echo "reproducible"
```

Copia limpia:

```sh
git clone <URL-del-repositorio> /tmp/hy320-limpio
cd /tmp/hy320-limpio
HY320_KEYSTORE=<ruta-de-tu-clave> scripts/build.sh
HY320_KEYSTORE=<ruta-de-tu-clave> scripts/build.sh --home
sha256sum dist/*.apk
```

## 6. Auditoría previa a publicar

```sh
scripts/verificar_publicacion.sh
gitleaks detect --source . --no-git   # u otra herramienta de secretos
```

`verificar_publicacion.sh` comprueba que no haya `.jks`, `.apk`, `.dex`, logs,
direcciones IP privadas, MAC, rutas personales, tokens, restos de variantes internas
ni enlaces privados, y lista todos los ficheros que se publicarían.
