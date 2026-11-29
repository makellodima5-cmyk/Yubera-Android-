#!/usr/bin/env bash
set -euo pipefail

OUTPUT="${RUNNER_TEMP:-/tmp}/yubera-hardcoded-colors.txt"
ROOT="app/src/main"
PATTERN='Color[[:space:]]*\([[:space:]]*0x[[:xdigit:]]{6,8}[[:space:]]*\)|Color\.(White|Black|Red|Green|Blue|Yellow|Gray|LightGray|DarkGray|Cyan|Magenta|WHITE|BLACK|RED|GREEN|BLUE|YELLOW|GRAY|LTGRAY|DKGRAY|CYAN|MAGENTA)\b|#[[:xdigit:]]{6,8}\b|android\.graphics\.Color\.[A-Z_]+' 

: > "$OUTPUT"
while IFS= read -r -d '' file; do
  case "$file" in
    */core/ui/theme/Color.kt|*/core/ui/theme/Theme.kt|*/res/values/colors.xml|*/res/values/themes.xml) continue ;;
  esac
  grep -nE "$PATTERN" "$file" | sed "s#^#$file:#" >> "$OUTPUT" || true
done < <(find "$ROOT/java" "$ROOT/res/values" -type f \( -name '*.kt' -o -name '*.xml' \) -print0)

echo "Hardcoded color literal inventory (central Color.kt and Theme.kt excluded):"
if [ -s "$OUTPUT" ]; then
  cat "$OUTPUT"
else
  echo "No direct color literals found outside centralized theme files."
fi
echo "Total matches: $(wc -l < "$OUTPUT")"\nif [ -s "$OUTPUT" ]; then\n  echo "::error::Hardcoded color literals outside the centralized theme must be replaced with theme tokens."\n  exit 1\nfi
