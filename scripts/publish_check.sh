#!/usr/bin/env bash
# Publishes selected Kotlin Multiplatform modules to a local *file* repository (nothing leaves the
# machine) and verifies the published contract two ways:
#
#   A. leaf only            -> only :feature-NNN-api is staged; a real consumer build must FAIL
#                              because the `api` dependency on :platform is missing from the repo;
#   B. dependency closure   -> leaf plus its closure is staged; the same consumer build must PASS
#                              and resolve :platform / :platform-core transitively.
#
# Usage: scripts/publish_check.sh [feature]
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FEATURE="${1:-feature-100}"
MODULE=":$FEATURE-api"
OUT="${FOCUS_EVIDENCE_DIR:-$REPO/build/evidence}"
LEAF_REPO="$REPO/build/staging-leaf"
CLOSURE_REPO="$REPO/build/staging-closure"
mkdir -p "$OUT"
rm -rf "$LEAF_REPO" "$CLOSURE_REPO"

PUBLISH_TASK="publishAllPublicationsToLocalStagingRepository"

echo "== A. publish the leaf only"
"$REPO/gradlew" "-Pfocus=$FEATURE:api" "-Pfocus.stagingDir=build/staging-leaf" \
  "$MODULE:$PUBLISH_TASK" --console=plain > "$OUT/publish-leaf.log" 2>&1
find "$LEAF_REPO" -type f | sed "s|$REPO/||" | sort > "$OUT/publish-leaf-files.txt"
echo "   staged files: $(wc -l < "$OUT/publish-leaf-files.txt")"

echo "== B. publish the whole focused closure"
"$REPO/gradlew" "-Pfocus=$FEATURE:api" "-Pfocus.stagingDir=build/staging-closure" \
  "$PUBLISH_TASK" --console=plain > "$OUT/publish-closure.log" 2>&1
find "$CLOSURE_REPO" -type f | sed "s|$REPO/||" | sort > "$OUT/publish-closure-files.txt"
echo "   staged files: $(wc -l < "$OUT/publish-closure-files.txt")"

MODULE_JSON="$CLOSURE_REPO/dev/luisamartins/focus/$FEATURE-api/0.1.0/$FEATURE-api-0.1.0.module"
[ -f "$MODULE_JSON" ] || { echo "FAIL: no Gradle Module Metadata at $MODULE_JSON"; exit 1; }
cp "$MODULE_JSON" "$OUT/$FEATURE-api-0.1.0.module.json"
python3 - "$MODULE_JSON" <<'EOF'
import json, sys
data = json.load(open(sys.argv[1]))
variants = sorted(v["name"] for v in data["variants"])
print("   module metadata variants: " + ", ".join(variants))
assert any("jvm" in v for v in variants), "no jvm variant published"
assert any("js" in v.lower() for v in variants), "no js variant published"
EOF

echo "== C. consumer resolves against the leaf-only repository (must FAIL)"
set +e
"$REPO/gradlew" --project-dir "$REPO/verification/consumer" \
  "-PstagingRepo=$LEAF_REPO" "-Pcoordinates=dev.luisamartins.focus:$FEATURE-api:0.1.0" \
  jvmTest --console=plain > "$OUT/consumer-leaf.log" 2>&1
LEAF_RC=$?
set -e
[ "$LEAF_RC" -ne 0 ] || { echo "FAIL: consumer resolved against an incomplete repository"; exit 1; }
echo "   consumer failed as expected (exit $LEAF_RC)"

echo "== D. consumer resolves against the closure repository (must PASS)"
"$REPO/gradlew" --project-dir "$REPO/verification/consumer" \
  "-PstagingRepo=$CLOSURE_REPO" "-Pcoordinates=dev.luisamartins.focus:$FEATURE-api:0.1.0" \
  jvmTest --console=plain > "$OUT/consumer-closure.log" 2>&1
grep -q "BUILD SUCCESSFUL" "$OUT/consumer-closure.log" || { echo "FAIL: consumer build did not succeed"; exit 1; }
echo "   consumer passed against the staged closure"
echo "publish check OK -> $OUT"
