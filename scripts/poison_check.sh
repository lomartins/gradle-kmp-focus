#!/usr/bin/env bash
# Proves that build scripts outside the focused closure are never evaluated.
#
# It poisons the build script of a module that is NOT part of the focused closure with a hard
# failure, then shows the full build fails and the focused build succeeds, and finally restores the
# file and verifies the restoration against the generator.
#
# Usage: scripts/poison_check.sh [focused-feature] [poisoned-feature]
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FOCUSED="${1:-feature-100}"
POISONED="${2:-feature-005}"
VICTIM="$REPO/features/$POISONED/impl/build.gradle.kts"
BACKUP="$(mktemp)"
OUT="${FOCUS_EVIDENCE_DIR:-$REPO/build/evidence}"
mkdir -p "$OUT"

cleanup() {
  cp "$BACKUP" "$VICTIM"
  rm -f "$BACKUP"
}
trap cleanup EXIT

cp "$VICTIM" "$BACKUP"
cat >> "$VICTIM" <<'EOF'

// POISON (temporary, inserted by scripts/poison_check.sh): any evaluation of this script fails.
error("POISON: the build script of an unrelated module was evaluated")
EOF

echo "== poisoned: $VICTIM"
echo "== 1/3 full build must FAIL"
set +e
"$REPO/gradlew" focusReport --console=plain > "$OUT/poison-full.log" 2>&1
FULL_RC=$?
set -e
grep -q "POISON" "$OUT/poison-full.log" || { echo "FAIL: full build did not report the poison"; exit 1; }
[ "$FULL_RC" -ne 0 ] || { echo "FAIL: full build unexpectedly succeeded"; exit 1; }
echo "   full build failed as expected (exit $FULL_RC), poison seen in the log"

echo "== 2/3 focused build must SUCCEED and never read that script"
"$REPO/gradlew" "-Pfocus=$FOCUSED" focusReport --console=plain > "$OUT/poison-focused.log" 2>&1
grep -q "POISON" "$OUT/poison-focused.log" && { echo "FAIL: focused build read the poisoned script"; exit 1; }
grep -q "BUILD SUCCESSFUL" "$OUT/poison-focused.log" || { echo "FAIL: focused build did not succeed"; exit 1; }
cp "$REPO/build/focus/projects.txt" "$OUT/poison-focused-projects.txt"
grep -q ":$POISONED-impl" "$OUT/poison-focused-projects.txt" && { echo "FAIL: poisoned module was included"; exit 1; }
echo "   focused build succeeded; :$POISONED-impl absent from the included project list"

echo "== 3/3 restore and verify"
cleanup
trap - EXIT
python3 "$REPO/tools/generate_graph.py" --check
echo "poison check OK -> $OUT/poison-full.log, $OUT/poison-focused.log"
