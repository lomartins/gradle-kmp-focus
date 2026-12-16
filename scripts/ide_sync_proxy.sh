#!/usr/bin/env bash
# Tooling API model fetch, a labelled PROXY for an IDE sync (not Android Studio end to end).
#
# Three arms:
#   full     - no selection, every project in the graph
#   focused  - selection passed as a command line property
#   ide-file - selection taken from the git-ignored local.focus.properties with NO command line
#              argument at all, which is how IntelliJ / Android Studio would pick it up
#
# Usage: scripts/ide_sync_proxy.sh [runs] [feature]
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUNS="${1:-5}"
FEATURE="${2:-feature-100}"
OUT="${FOCUS_EVIDENCE_DIR:-$REPO/benchmarks/results}"
PROBE="$REPO/tooling/build/install/focus-tooling-probe/bin/focus-tooling-probe"
mkdir -p "$OUT"

[ -x "$PROBE" ] || "$REPO/gradlew" --project-dir "$REPO/tooling" installDist --console=plain

LOCAL_FILE="$REPO/local.focus.properties"
[ -e "$LOCAL_FILE" ] && { echo "refusing to overwrite an existing $LOCAL_FILE"; exit 1; }
cleanup() { rm -f "$LOCAL_FILE"; }
trap cleanup EXIT

"$PROBE" "$REPO" "$RUNS" full                  > "$OUT/tooling-full.csv"
"$PROBE" "$REPO" "$RUNS" focused "-Pfocus=$FEATURE" > "$OUT/tooling-focused.csv"

printf 'focus=%s\n' "$FEATURE" > "$LOCAL_FILE"
"$PROBE" "$REPO" "$RUNS" ide-file              > "$OUT/tooling-ide-file.csv"
cleanup
trap - EXIT

{
  head -1 "$OUT/tooling-full.csv"
  tail -n +2 "$OUT/tooling-full.csv"
  tail -n +2 "$OUT/tooling-focused.csv"
  tail -n +2 "$OUT/tooling-ide-file.csv"
} > "$OUT/tooling.csv"

python3 - "$OUT/tooling.csv" <<'EOF'
import csv, statistics, sys
rows = list(csv.DictReader(open(sys.argv[1])))
print("%-14s %-9s %3s %10s %8s %8s %8s %9s" %
      ("model", "label", "n", "median_ms", "min_ms", "max_ms", "mad_ms", "projects"))
for model in sorted({r["model"] for r in rows}):
    for label in ("full", "focused", "ide-file"):
        selected = [int(r["wall_ms"]) for r in rows if r["model"] == model and r["label"] == label]
        if not selected:
            continue
        projects = {r["projects"] for r in rows if r["model"] == model and r["label"] == label}
        median = statistics.median(selected)
        mad = statistics.median([abs(v - median) for v in selected])
        print("%-14s %-9s %3d %10d %8d %8d %8d %9s" %
              (model, label, len(selected), median, min(selected), max(selected), mad,
               ",".join(sorted(projects))))
EOF
echo "raw: $OUT/tooling.csv"
