#!/usr/bin/env bash
# HY320 Launcher — comprobación de los APK construidos (firma, permisos, manifiesto,
# versión, filtro HOME y SHA-256). Uso: scripts/verificar_apk.sh [apk ...]
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BT="${BT_DIR:-${ANDROID_SDK_ROOT:-/opt/android-sdk}/build-tools/36.1.0}"
PKG="org.ea2fed.hy320launcher"
fatal() { echo "ERROR: $*" >&2; exit 1; }
[ -x "$BT/aapt2" ] || fatal "falta $BT/aapt2"
[ -x "$BT/apksigner" ] || fatal "falta $BT/apksigner"
if [ $# -eq 0 ]; then
  set -- "$ROOT/dist/HY320Launcher-0.3.0.apk" "$ROOT/dist/HY320Launcher-0.3.0-home.apk"
fi
for APK in "$@"; do
  echo "== $APK"
  [ -f "$APK" ] || fatal "no existe $APK"
  CERT="$("$BT/apksigner" verify --print-certs "$APK" 2>&1)" || { echo "$CERT"; fatal "firma no válida en $APK"; }
  echo "$CERT" | grep -E 'Signer #1 certificate (DN|SHA-256 digest)' || true
  PERMS="$("$BT/aapt2" dump permissions "$APK" 2>/dev/null | grep -c 'uses-permission' || true)"
  echo "permisos_declarados=$PERMS"
  [ "$PERMS" = "0" ] || fatal "$APK declara permisos"
  BADGING="$("$BT/aapt2" dump badging "$APK" 2>/dev/null | head -3)"
  echo "$BADGING"
  echo "$BADGING" | grep -q "name='$PKG'" || fatal "package inesperado en $APK"
  echo "$BADGING" | grep -q "versionCode='3'" || fatal "versionCode inesperado en $APK"
  echo "$BADGING" | grep -q "versionName='0.3.0'" || fatal "versionName inesperado en $APK"
  HOME_FILT="$("$BT/aapt2" dump xmltree --file AndroidManifest.xml "$APK" 2>/dev/null | awk '/E: activity \(/{main=0} /MainActivity/{main=1} /category\.HOME/{if(main) f=1} END{print f+0}')"
  echo "filtro_home_en_mainactivity=$HOME_FILT"
  case "$APK" in
    *-home.apk) [ "$HOME_FILT" = "1" ] || fatal "falta el filtro HOME en $APK" ;;
    *)          [ "$HOME_FILT" = "0" ] || fatal "la variante normal no debe llevar filtro HOME" ;;
  esac
  sha256sum "$APK"
done
