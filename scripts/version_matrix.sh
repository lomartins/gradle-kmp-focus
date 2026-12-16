#!/usr/bin/env bash
# Smokes the focused build across several Gradle and Kotlin Gradle plugin versions.
#
# Every distribution is verified against the authenticated checksums in gradle/distributions.sha256
# before it is used. Distributions are expected in $FOCUS_DIST_DIR (default: ../gradle-kmp-focus-exp/dist),
# and are downloaded there if missing.
#
# Usage: scripts/version_matrix.sh ["<gradle>:<kgp>:<agp>:<android yes|no>" ...]
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DIST="${FOCUS_DIST_DIR:-$REPO/../gradle-kmp-focus-exp/dist}"
OUT="${FOCUS_EVIDENCE_DIR:-$REPO/benchmarks/results}"
SUMS="$REPO/gradle/distributions.sha256"
mkdir -p "$OUT" "$DIST"

ARMS=("$@")
if [ ${#ARMS[@]} -eq 0 ]; then
  ARMS=(
    "8.14.9:2.5.0:8.13.2:no"
    "9.6.0:2.5.0:9.4.1:yes"
    "9.8.1:2.5.0:9.4.1:yes"
    "9.9.4:2.5.0:9.4.1:yes"
    "9.6.0:2.4.21:9.3.1:no"
  )
fi

RESULTS="$OUT/version-matrix.csv"
echo "gradle,kgp,agp,scenario,status,exit_code,detail" > "$RESULTS"

for arm in "${ARMS[@]}"; do
  IFS=":" read -r GRADLE_VERSION KGP_VERSION AGP_VERSION WITH_ANDROID <<< "$arm"
  ZIP="gradle-$GRADLE_VERSION-bin.zip"
  if [ ! -d "$DIST/gradle-$GRADLE_VERSION" ]; then
    [ -f "$DIST/$ZIP" ] || curl -sSL -o "$DIST/$ZIP" "https://services.gradle.org/distributions/$ZIP"
    ( cd "$DIST" && grep " $ZIP\$" "$SUMS" | sha256sum -c - ) || { echo "checksum FAILED for $ZIP"; exit 1; }
    ( cd "$DIST" && unzip -q "$ZIP" )
  else
    ( cd "$DIST" && grep " $ZIP\$" "$SUMS" | sha256sum -c - > /dev/null ) || { echo "checksum FAILED for $ZIP"; exit 1; }
  fi
  GRADLE_BIN="$DIST/gradle-$GRADLE_VERSION/bin/gradle"

  run_arm() {
    local scenario="$1"; shift
    local log="$OUT/matrix-$GRADLE_VERSION-$KGP_VERSION-$AGP_VERSION-$scenario.log"
    set +e
    "$GRADLE_BIN" -p "$REPO" "-Pfocus.kgpVersion=$KGP_VERSION" "-Pfocus.agpVersion=$AGP_VERSION" \
      --console=plain "$@" > "$log" 2>&1
    local rc=$?
    set -e
    local detail
    detail="$(grep -m1 -E '^focus: mode' "$log" | tr ',' ';' || true)"
    if [ "$rc" -ne 0 ]; then
      detail="$(grep -m1 -A2 'What went wrong' "$log" | tail -1 | tr ',' ';' | cut -c1-160)"
    fi
    printf '%s,%s,%s,%s,%s,%s,"%s"\n' "$GRADLE_VERSION" "$KGP_VERSION" "$AGP_VERSION" "$scenario" \
      "$([ $rc -eq 0 ] && echo pass || echo fail)" "$rc" "$detail" >> "$RESULTS"
    echo "  $scenario: $([ $rc -eq 0 ] && echo pass || echo "fail (exit $rc), see ${log#$REPO/}")"
  }

  # A different KGP version regenerates kotlin-js-store/yarn.lock; keep the checked-in lock file
  # intact by restoring it after the arm.
  LOCK_BACKUP=""
  if [ -f "$REPO/kotlin-js-store/yarn.lock" ]; then
    LOCK_BACKUP="$(mktemp)"
    cp "$REPO/kotlin-js-store/yarn.lock" "$LOCK_BACKUP"
  fi

  echo "== Gradle $GRADLE_VERSION + KGP $KGP_VERSION + AGP $AGP_VERSION"
  run_arm focused-jvm-js -Pfocus=feature-100 kotlinUpgradeYarnLock :feature-100-test:jvmTest :feature-100-test:jsNodeTest
  run_arm focused-config -Pfocus=feature-100 focusReport
  if [ "$WITH_ANDROID" = "yes" ] && [ -n "${ANDROID_SDK_ROOT:-}" ]; then
    run_arm focused-android -Pfocus=:android-app :android-app:assembleDebug
  fi
  "$GRADLE_BIN" -p "$REPO" --stop > /dev/null 2>&1 || true
  if [ -n "$LOCK_BACKUP" ]; then
    cp "$LOCK_BACKUP" "$REPO/kotlin-js-store/yarn.lock"
    rm -f "$LOCK_BACKUP"
  fi
done

column -s, -t < "$RESULTS"
echo "matrix: ${RESULTS#$REPO/}"
