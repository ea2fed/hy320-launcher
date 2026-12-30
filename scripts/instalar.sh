#!/usr/bin/env bash
# HY320 Launcher — instalación/actualización de la app normal (sin filtro HOME).
#
# Uso: scripts/instalar.sh --dispositivo SERIE_O_IP:PUERTO [--simular] [--apk RUTA]
#   o exporta ADB_DEVICE=...
# Comprobaciones opcionales por entorno (si no se definen, no se exige):
#   HY320_BUILD_ESPERADO        p.ej. UI_Veng.projector.20241226.174652
#   HY320_MANUFACTURER_ESPERADO p.ej. askey
#   HY320_HARDWARE_ESPERADO     p.ej. sun50iw12p1
#   HY320_CERT_SHA256           huella SHA-256 del certificado de firma esperado
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEV="${ADB_DEVICE:-}"
APK="${HY320_APK:-$ROOT/dist/HY320Launcher-0.3.0.apk}"
SIMULAR=0
while [ $# -gt 0 ]; do
  case "$1" in
    --simular|-n) SIMULAR=1; shift;;
    --dispositivo) DEV="$2"; shift 2;;
    --apk) APK="$2"; shift 2;;
    *) echo "Opción desconocida: $1" >&2; exit 2;;
  esac
done
[ -n "$DEV" ] || { echo "Indica el dispositivo: --dispositivo IP:PUERTO o ADB_DEVICE=..." >&2; exit 2; }

PKG="org.ea2fed.hy320launcher"
COMP="$PKG/.MainActivity"
BT="${BT_DIR:-${ANDROID_SDK_ROOT:-/opt/android-sdk}/build-tools/36.1.0}"
fatal() { echo "ERROR: $*" >&2; exit 1; }
sh_() { adb -s "$DEV" shell "$@" 2>/dev/null; }

command -v adb >/dev/null 2>&1 || fatal "no se encuentra adb"
adb -s "$DEV" get-state >/dev/null 2>&1 || fatal "no hay dispositivo ADB en $DEV"
[ -n "${HY320_BUILD_ESPERADO:-}" ] && [ "$(sh_ getprop ro.build.display.id | tr -d '\r')" != "$HY320_BUILD_ESPERADO" ] && fatal "ro.build.display.id inesperado"
[ -n "${HY320_MANUFACTURER_ESPERADO:-}" ] && [ "$(sh_ getprop ro.product.manufacturer | tr -d '\r')" != "$HY320_MANUFACTURER_ESPERADO" ] && fatal "fabricante inesperado"
[ -n "${HY320_HARDWARE_ESPERADO:-}" ] && [ "$(sh_ getprop ro.hardware | tr -d '\r')" != "$HY320_HARDWARE_ESPERADO" ] && fatal "hardware inesperado"
echo "Dispositivo: $DEV ($(sh_ getprop ro.product.manufacturer | tr -d '\r') $(sh_ getprop ro.build.display.id | tr -d '\r'))"

[ -f "$APK" ] || fatal "no existe el APK: $APK"
if [ -x "$BT/apksigner" ]; then
  if [ -n "${HY320_CERT_SHA256:-}" ]; then
    SIGNER="$("$BT/apksigner" verify --print-certs "$APK" 2>/dev/null | awk '/certificate SHA-256 digest/{print $NF; exit}')"
    [ "$SIGNER" = "$HY320_CERT_SHA256" ] || fatal "firma del APK no coincide ($SIGNER)"
  else
    "$BT/apksigner" verify "$APK" >/dev/null 2>&1 || fatal "el APK no está firmado correctamente"
  fi
  if [ -x "$BT/aapt2" ]; then
    HOME_FILT="$("$BT/aapt2" dump xmltree --file AndroidManifest.xml "$APK" 2>/dev/null | awk '/E: activity \(/{main=0} /MainActivity/{main=1} /category\.HOME/{if(main) f=1} END{print f+0}')"
    [ "${HOME_FILT:-0}" = "0" ] || fatal "el APK indicado es la variante HOME; usa home_activar.sh"
  fi
fi
echo "APK OK: $APK (SHA-256 $(sha256sum "$APK" | cut -d' ' -f1))"

if [ "$SIMULAR" = "1" ]; then
  echo "[simulación] adb -s $DEV install -r \"$APK\""
  echo "[simulación] adb -s $DEV shell am start -n $COMP"
  echo "SIMULACIÓN: no se ha modificado nada."
  exit 0
fi

adb -s "$DEV" install -r "$APK" || fatal "adb install -r falló"
VER="$(sh_ dumpsys package "$PKG" | grep -m1 versionName | tr -d '\r' | awk '{print $NF}')"
[ -n "$VER" ] || fatal "instalación no verificable (paquete ausente)"
echo "Instalado: $PKG $VER (uid $(sh_ dumpsys package "$PKG" | grep -m1 userId= | tr -d '\r' | cut -d= -f2))"
adb -s "$DEV" shell am start -n "$COMP" >/dev/null 2>&1
echo "OK: instalado y abierto. El launcher HOME no se ha tocado."
