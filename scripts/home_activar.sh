#!/usr/bin/env bash
# HY320 Launcher — activar la variante HOME como launcher predeterminado.
#
# Uso: scripts/home_activar.sh --dispositivo SERIE_O_IP:PUERTO [--simular] [--probar-home]
#   o exporta ADB_DEVICE=...
# Requiere: el paquete org.ea2fed.hy320launcher ya instalado (app normal o HOME de la
# misma firma) y dist/HY320Launcher-0.3.0-home.apk (o HY320_APK_HOME). Si la
# verificación posterior falla, restaura el launcher HTC y la app normal.
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEV="${ADB_DEVICE:-}"
APK_HOME="${HY320_APK_HOME:-$ROOT/dist/HY320Launcher-0.3.0-home.apk}"
APK_NORMAL="${HY320_APK:-$ROOT/dist/HY320Launcher-0.3.0.apk}"
SIMULAR=0; PROBAR=0
while [ $# -gt 0 ]; do
  case "$1" in
    --simular|-n) SIMULAR=1; shift;;
    --probar-home) PROBAR=1; shift;;
    --dispositivo) DEV="$2"; shift 2;;
    *) echo "Opción desconocida: $1" >&2; exit 2;;
  esac
done
[ -n "$DEV" ] || { echo "Indica el dispositivo: --dispositivo IP:PUERTO o ADB_DEVICE=..." >&2; exit 2; }

PKG="org.ea2fed.hy320launcher"
COMP="$PKG/.MainActivity"
HTC_PKG="com.htc.htclauncherhighenglishd08"
HTC_COMP="$HTC_PKG/com.htc.activity.HomeActivity"
BT="${BT_DIR:-${ANDROID_SDK_ROOT:-/opt/android-sdk}/build-tools/36.1.0}"
fatal() { echo "ERROR: $*" >&2; exit 1; }
sh_() { adb -s "$DEV" shell "$@" 2>/dev/null; }
resuelve_home() { sh_ 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME' | tail -1 | tr -d '\r'; }
rol_home() { sh_ dumpsys role 2>/dev/null | grep -A3 'name=android.app.role.HOME' | grep -m1 'holders=' || echo 'sin titulares'; }

adb -s "$DEV" get-state >/dev/null 2>&1 || fatal "no hay dispositivo ADB en $DEV"
[ -n "${HY320_BUILD_ESPERADO:-}" ] && [ "$(sh_ getprop ro.build.display.id | tr -d '\r')" != "$HY320_BUILD_ESPERADO" ] && fatal "build inesperado"
[ -f "$APK_HOME" ] || fatal "no existe la variante HOME: $APK_HOME (compílala con scripts/build.sh --home)"
if [ -x "$BT/aapt2" ]; then
  HOME_FILT="$("$BT/aapt2" dump xmltree --file AndroidManifest.xml "$APK_HOME" 2>/dev/null | awk '/E: activity \(/{main=0} /MainActivity/{main=1} /category\.HOME/{if(main) f=1} END{print f+0}')"
  [ "${HOME_FILT:-0}" = "1" ] || fatal "el APK no contiene el filtro HOME en MainActivity"
  "$BT/aapt2" dump permissions "$APK_HOME" 2>/dev/null | grep -q "uses-permission" && fatal "el APK declara permisos (no debe)"
fi
[ -x "$BT/apksigner" ] || fatal "falta apksigner"
"$BT/apksigner" verify "$APK_HOME" >/dev/null 2>&1 || fatal "firma del APK HOME no válida"
[ "$(sh_ pm list packages | grep -c "^package:$PKG$")" = "1" ] || fatal "el paquete $PKG no está instalado; instala antes la app normal (scripts/instalar.sh)"
CODE="$(sh_ dumpsys package "$PKG" | grep -m1 'codePath=' | tr -d '\r' | cut -d= -f2)"
TMPD="$(mktemp -d)"; trap 'rm -rf "$TMPD"' EXIT
SIG_INST=""
if [ -n "$CODE" ] && adb -s "$DEV" pull "$CODE/base.apk" "$TMPD/inst.apk" >/dev/null 2>&1; then
  SIG_INST="$("$BT/apksigner" verify --print-certs "$TMPD/inst.apk" 2>/dev/null | awk '/certificate SHA-256 digest/{print $NF; exit}')"
fi
SIG_APK="$("$BT/apksigner" verify --print-certs "$APK_HOME" 2>/dev/null | awk '/certificate SHA-256 digest/{print $NF; exit}')"
if [ -n "$SIG_INST" ] && [ -n "$SIG_APK" ] && [ "$SIG_INST" != "$SIG_APK" ]; then
  fatal "la firma instalada no coincide con la del APK HOME: usa la misma clave de firma"
fi

echo "Estado previo:"
echo "  resolución HOME : $(resuelve_home)"
echo "  rol HOME        : $(rol_home)"

if [ "$SIMULAR" = "1" ]; then
  echo "[simulación] adb -s $DEV install -r \"$APK_HOME\""
  echo "[simulación] adb -s $DEV shell cmd package set-home-activity --user 0 $COMP"
  echo "[simulación] verificación: resolve-activity MAIN/HOME == $COMP"
  [ "$PROBAR" = "1" ] && echo "[simulación] prueba HOME/BACK (keyevent 3/4)"
  echo "SIMULACIÓN: no se ha modificado nada."
  exit 0
fi

echo "== 1) instalando variante HOME (misma firma)"
adb -s "$DEV" install -r "$APK_HOME" || fatal "adb install -r falló; el HOME no se ha tocado"
echo "== 2) fijando $COMP como HOME"
sh_ cmd package set-home-activity --user 0 "$COMP" >/dev/null 2>&1 || true
sleep 1
if ! resuelve_home | grep -q "^$COMP$"; then
  sh_ cmd role add-role-holder --user 0 android.app.role.HOME "$PKG" >/dev/null 2>&1 || true
  sleep 1
fi
echo "== 3) verificación posterior"
RES="$(resuelve_home)"
echo "  resolución HOME: $RES"
echo "  rol HOME       : $(rol_home)"
if ! echo "$RES" | grep -q "^$COMP$"; then
  echo "ERROR: verificación fallida; restaurando el launcher HTC y la app normal" >&2
  sh_ cmd package set-home-activity --user 0 "$HTC_COMP" >/dev/null 2>&1 || true
  sh_ cmd role add-role-holder --user 0 android.app.role.HOME "$HTC_PKG" >/dev/null 2>&1 || true
  adb -s "$DEV" install -r "$APK_NORMAL" >/dev/null 2>&1 || true
  fatal "activación no confirmada; revisa el estado del HOME (docs/RECUPERACION.md)"
fi
if [ "$PROBAR" = "1" ]; then
  sh_ am start -n "$PKG/.AppsActivity" >/dev/null 2>&1 || true
  sleep 1
  sh_ input keyevent 3 >/dev/null 2>&1; sleep 1.5
  R="$(sh_ dumpsys activity activities | grep -m1 mResumedActivity | tr -d '\r')"
  echo "  tras HOME: $R"
  sh_ input keyevent 4 >/dev/null 2>&1; sleep 1
  R2="$(sh_ dumpsys activity activities | grep -m1 mResumedActivity | tr -d '\r')"
  echo "  tras BACK: $R2"
fi
echo "OK: HOME = $PKG. Reversión: scripts/home_revertir.sh (ver docs/RECUPERACION.md)."
