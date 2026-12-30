#!/usr/bin/env bash
# HY320 Launcher — volver al launcher original (HTC) y dejar la app normal.
#
# Uso: scripts/home_revertir.sh --dispositivo SERIE_O_IP:PUERTO [--simular] [--probar-home]
#   o exporta ADB_DEVICE=...
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DEV="${ADB_DEVICE:-}"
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
HTC_PKG="com.htc.htclauncherhighenglishd08"
HTC_COMP="$HTC_PKG/com.htc.activity.HomeActivity"
fatal() { echo "ERROR: $*" >&2; exit 1; }
sh_() { adb -s "$DEV" shell "$@" 2>/dev/null; }
resuelve_home() { sh_ 'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME' | tail -1 | tr -d '\r'; }

adb -s "$DEV" get-state >/dev/null 2>&1 || fatal "no hay dispositivo ADB en $DEV"
echo "Estado previo: HOME=$(resuelve_home)"
if [ "$SIMULAR" = "1" ]; then
  echo "[simulación] set-home-activity --user 0 $HTC_COMP"
  echo "[simulación] role remove-role-holder HOME $PKG ; role add-role-holder HOME $HTC_PKG"
  echo "[simulación] install -r \"$APK_NORMAL\" (app normal, sin filtro HOME)"
  echo "SIMULACIÓN: no se ha modificado nada."
  exit 0
fi

echo "== 1) fijando el launcher HTC como HOME"
sh_ cmd package set-home-activity --user 0 "$HTC_COMP" >/dev/null 2>&1 || true
sleep 1
if ! resuelve_home | grep -q "^$HTC_COMP$"; then
  sh_ cmd role remove-role-holder --user 0 android.app.role.HOME "$PKG" >/dev/null 2>&1 || true
  sh_ cmd role add-role-holder --user 0 android.app.role.HOME "$HTC_PKG" >/dev/null 2>&1 || true
  sleep 1
fi
RES="$(resuelve_home)"; echo "  resolución HOME: $RES"
if ! echo "$RES" | grep -q "$HTC_PKG/"; then
  echo "AVISO: HOME no resuelve al HTC ($RES). Revisa docs/RECUPERACION.md (reversión manual)." >&2
fi

echo "== 2) instalando la app normal (sin filtro HOME)"
if [ -f "$APK_NORMAL" ]; then
  adb -s "$DEV" install -r "$APK_NORMAL" || echo "AVISO: no se pudo instalar la app normal; la app HOME sigue instalada (sin ser HOME)" >&2
else
  echo "AVISO: no existe $APK_NORMAL; se omite la reinstalación de la app normal" >&2
fi

if [ "$PROBAR" = "1" ]; then
  echo "== 3) prueba HOME"
  sh_ input keyevent 3 >/dev/null 2>&1; sleep 1.5
  echo "  tras HOME: $(sh_ dumpsys activity activities | grep -m1 mResumedActivity | tr -d '\r')"
fi
echo "OK: launcher original restaurado como HOME (si la resolución lo confirma)."
