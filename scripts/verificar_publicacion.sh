#!/usr/bin/env bash
# HY320 Launcher — auditoría previa a publicación (árbol de trabajo o copia limpia).
# Falla (exit 1) si encuentra claves, datos personales, rutas del entorno, evidencias,
# binarios o restos de variantes internas que no deben publicarse.
# Uso: scripts/verificar_publicacion.sh [ruta_raiz]
set -u
ROOT="${1:-$(cd "$(dirname "$0")/.." && pwd)}"
cd "$ROOT" || exit 2
FALLOS=0
informa() { echo "FALLO: $1"; FALLOS=$((FALLOS+1)); }

echo "== Auditoría de publicación en $ROOT"

# 1. Ficheros prohibidos por nombre/extensión
while IFS= read -r f; do
  [ -n "$f" ] && informa "fichero prohibido: $f"
done < <(find . -path ./.git -prune -o -type f \( -name '*.jks' -o -name '*.keystore' -o -name '*.pass' -o -name '*.password' -o -name '*.p12' -o -name '*.apk' -o -name '*.idsig' -o -name '*.dex' -o -name '*.class' -o -name '*.log' -o -iname 'keystore*' \) -print)

# 2. Patrones sensibles en ficheros de texto (imágenes revisadas aparte)
PATRONES=(
  'BEGIN [A-Z ]*PRIVATE KEY'
  '192\.168\.'
  '10\.42\.0\.'
  '([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}'
  '2200106891'
  'Sputnik-V7'
  '/home/[a-z]'
  '/Users/[A-Za-z]'
  'ea2fed@'
  'BWS_ACCESS_TOKEN'
  'OP_SERVICE_ACCOUNT_TOKEN'
  'HERMES_'
  'gho_[A-Za-z0-9]'
  'github_pat_'
  '01_evidencias'
  '04_ingenieria'
  'L\xc3\xa1mina|Lámina|Laboratorio_Android'
  'android_id|ANDROID_ID'
)
for pat in "${PATRONES[@]}"; do
  HITS="$(grep -rInE --exclude-dir=.git --exclude-dir=build --exclude-dir=dist --exclude='*.png' --exclude='*.jpg' --exclude='*.jpeg' --exclude='*.webp' --exclude='*.svg' --exclude='verificar_publicacion.sh' -- "$pat" . 2>/dev/null | head -5)"
  if [ -n "$HITS" ]; then
    informa "patrón sensible '$pat':"
    echo "$HITS" | sed 's/^/    /'
  fi
done

# 3. Restos de variantes internas o nombres de paquete experimentales
HITS="$(grep -rInE --exclude-dir=.git --exclude-dir=build --exclude-dir=dist --exclude='verificar_publicacion.sh' 'org\.ea2fed\.hy320launcher\.exp|AUTOTEST|autotest|--exp\b|--autotest' . 2>/dev/null | head -5)"
[ -n "$HITS" ] && { informa "restos de variantes internas:"; echo "$HITS" | sed 's/^/    /'; }

# 4. Enlaces externos sospechosos o privados
HITS="$(grep -rInE --exclude-dir=.git --exclude-dir=build --exclude-dir=dist --exclude='*.png' --exclude='*.jpg' --exclude='*.svg' --exclude='verificar_publicacion.sh' 'file://|ssh://|git@' . 2>/dev/null | head -5)"
[ -n "$HITS" ] && { informa "enlaces no públicos:"; echo "$HITS" | sed 's/^/    /'; }

# 5. Lista de ficheros para revisión manual
echo "-- Ficheros que se publicarían ($(find . -path ./.git -prune -o -type f -print | wc -l) ficheros):"
find . -path ./.git -prune -o -type f -print | sort | sed 's/^/   /'

if [ "$FALLOS" -eq 0 ]; then
  echo "RESULTADO: sin hallazgos automáticos. Revisa igualmente la lista de ficheros, las imágenes y el historial Git antes de publicar."
  exit 0
else
  echo "RESULTADO: $FALLOS hallazgo(s). NO publicar hasta corregirlos."
  exit 1
fi
