#!/usr/bin/env bash
# Compilación reproducible de HY320 Launcher sin Gradle ni dependencias externas.
#
# Uso:
#   scripts/build.sh          -> app normal 0.3.0 (sin filtro HOME)  -> dist/HY320Launcher-0.3.0.apk
#   scripts/build.sh --home   -> variante HOME 0.3.0 (filtro HOME)   -> dist/HY320Launcher-0.3.0-home.apk
#
# Requisitos (ver docs/COMPILACION.md):
#   - JDK >= 11 (probado con OpenJDK 27)
#   - Android SDK build-tools 36.1.0 (ANDROID_SDK_ROOT/build-tools/36.1.0)
#   - Plataforma Android 11 / API 30 (ANDROID_SDK_ROOT/platforms/android-30/android.jar)
#   - Clave de firma PROPIA fuera del repositorio:
#       HY320_KEYSTORE  ruta del .jks (por defecto ~/.android/keystores/hy320launcher-release.jks)
#       HY320_KS_PASS   contraseña del almacén (o fichero <keystore>.pass, dos líneas)
#       HY320_KEY_PASS  contraseña de la clave (si difiere de la del almacén)
#       HY320_KEY_ALIAS alias de la clave (por defecto: hy320launcher)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
BT="${BT_DIR:-$SDK/build-tools/36.1.0}"
ANDROID_JAR="${ANDROID_JAR:-$SDK/platforms/android-30/android.jar}"
PKG="org.ea2fed.hy320launcher"
VERSION_NAME="0.3.0"
VERSION_CODE="3"
VARIANT="normal"

case "${1:-}" in
    --home) VARIANT="home" ;;
    "")     ;;
    *) echo "Opción desconocida: $1 (usa --home o ninguna opción)" >&2; exit 2 ;;
esac

[ -x "$BT/aapt2" ] || { echo "Falta $BT/aapt2" >&2; exit 1; }
[ -x "$BT/d8" ] || { echo "Falta $BT/d8" >&2; exit 1; }
[ -x "$BT/apksigner" ] || { echo "Falta $BT/apksigner" >&2; exit 1; }
[ -x "$BT/zipalign" ] || { echo "Falta $BT/zipalign" >&2; exit 1; }
[ -f "$ANDROID_JAR" ] || { echo "Falta $ANDROID_JAR" >&2; exit 1; }

BUILD="$ROOT/build"
rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$ROOT/dist"

# 1. Manifiesto (filtro HOME solo en la variante home)
if [ "$VARIANT" = "home" ]; then
    sed -e "/<!--HOME_FILTER-->/r $ROOT/app/home-filter.xml" -e '/<!--HOME_FILTER-->/d' \
        "$ROOT/app/AndroidManifest.xml" > "$BUILD/AndroidManifest.xml"
else
    sed -e '/<!--HOME_FILTER-->/d' "$ROOT/app/AndroidManifest.xml" > "$BUILD/AndroidManifest.xml"
fi
sed -i \
    -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$VERSION_CODE\"/" \
    -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$VERSION_NAME\"/" \
    "$BUILD/AndroidManifest.xml"

# 2. Recursos
"$BT/aapt2" compile --dir "$ROOT/app/res" -o "$BUILD/res.zip"

# 3. Enlace de recursos + R.java
"$BT/aapt2" link \
    -I "$ANDROID_JAR" \
    --manifest "$BUILD/AndroidManifest.xml" \
    --java "$BUILD/gen" \
    --min-sdk-version 30 --target-sdk-version 30 \
    --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
    --auto-add-overlay \
    -A "$ROOT/app/assets" \
    -o "$BUILD/base.apk" \
    "$BUILD/res.zip"

# 4. Java -> class
find "$ROOT/app/src" "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac --release 11 -encoding UTF-8 -nowarn \
    -classpath "$ANDROID_JAR" \
    -d "$BUILD/classes" \
    @"$BUILD/sources.txt"

# 5. class -> dex
find "$BUILD/classes" -name '*.class' > "$BUILD/classes.txt"
"$BT/d8" --release --min-api 30 --lib "$ANDROID_JAR" \
    --output "$BUILD/dex" @"$BUILD/classes.txt"

# 6. Añadir classes.dex al APK (misma marca de tiempo siempre -> reproducible)
find "$BUILD/dex" -name '*.dex' -exec touch -d "@${SOURCE_DATE_EPOCH:-1704067200}" {} +
( cd "$BUILD/dex" && zip -q -X -j "$BUILD/base.apk" classes.dex )

# 7. Alinear y firmar con la clave de distribución (fuera del repositorio)
KS="${HY320_KEYSTORE:-$HOME/.android/keystores/hy320launcher-release.jks}"
KEY_ALIAS="${HY320_KEY_ALIAS:-hy320launcher}"
if [ ! -f "$KS" ]; then
    echo "Falta la clave de firma: $KS" >&2
    echo "Genera tu propia clave (docs/COMPILACION.md) o indica su ruta con HY320_KEYSTORE." >&2
    exit 1
fi
PASSFILE="${KS%.jks}.pass"
if [ -n "${HY320_KS_PASS:-}" ]; then
    KS_ARG="env:HY320_KS_PASS"
    KEY_ARG="env:HY320_KEY_PASS"
    [ -n "${HY320_KEY_PASS:-}" ] || KEY_ARG="env:HY320_KS_PASS"
elif [ -f "$PASSFILE" ]; then
    KS_ARG="file:$PASSFILE"
    KEY_ARG="file:$PASSFILE"
else
    echo "Falta la contraseña: define HY320_KS_PASS (y HY320_KEY_PASS) o crea $PASSFILE con dos líneas (almacén y clave)." >&2
    exit 1
fi
"$BT/zipalign" -f -p 4 "$BUILD/base.apk" "$BUILD/aligned.apk"
if [ "$VARIANT" = "home" ]; then
    OUT="$ROOT/dist/HY320Launcher-${VERSION_NAME}-home.apk"
else
    OUT="$ROOT/dist/HY320Launcher-${VERSION_NAME}.apk"
fi
"$BT/apksigner" sign \
    --ks "$KS" --ks-key-alias "$KEY_ALIAS" \
    --ks-pass "$KS_ARG" --key-pass "$KEY_ARG" \
    --v1-signing-enabled true --v2-signing-enabled true --v4-signing-enabled false \
    --out "$OUT" "$BUILD/aligned.apk"
"$BT/apksigner" verify --print-certs "$OUT" | head -8
PERMS="$("$BT/aapt2" dump permissions "$OUT" | grep -c 'uses-permission' || true)"
[ "$PERMS" = "0" ] || { echo "ERROR: el APK declara permisos ($PERMS)" >&2; exit 1; }

echo "VARIANTE=$VARIANT"
echo "APK=$OUT"
echo "PERMISOS=$PERMS"
sha256sum "$OUT"
ls -l "$OUT"
