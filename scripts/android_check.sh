#!/usr/bin/env bash
# Builds the standalone Android sample from the focused closure, installs it on ONE explicitly
# named emulator and proves the multiplatform code ran on the device.
#
# Safety: the target serial must be given and must be an emulator whose AVD name matches
# FOCUS_AVD_NAME (default focus-poc-avd). The script refuses to run against anything else, and it
# only ever touches the package it just built.
#
# Assemble and install are timed separately and reported separately.
#
# Usage: ANDROID_SERIAL=emulator-5556 scripts/android_check.sh
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SERIAL="${ANDROID_SERIAL:-}"
AVD_NAME="${FOCUS_AVD_NAME:-focus-poc-avd}"
PACKAGE="dev.luisamartins.focus.sample"
ACTIVITY="$PACKAGE/.MainActivity"
OUT="${FOCUS_EVIDENCE_DIR:-$REPO/build/evidence}"
ADB="${ANDROID_SDK_ROOT:?set ANDROID_SDK_ROOT}/platform-tools/adb"
mkdir -p "$OUT"

[ -n "$SERIAL" ] || { echo "refusing to guess: set ANDROID_SERIAL to the dedicated emulator"; exit 1; }
case "$SERIAL" in emulator-*) ;; *) echo "refusing: $SERIAL is not an emulator serial"; exit 1 ;; esac
ACTUAL_AVD="$("$ADB" -s "$SERIAL" emu avd name 2>/dev/null | head -1 | tr -d '\r')"
[ "$ACTUAL_AVD" = "$AVD_NAME" ] || { echo "refusing: $SERIAL runs AVD '$ACTUAL_AVD', expected '$AVD_NAME'"; exit 1; }
echo "target: $SERIAL (AVD $ACTUAL_AVD)"

echo "== assemble (timed)"
ASSEMBLE_START=$(date +%s%3N)
"$REPO/gradlew" -Pfocus=:android-app :android-app:assembleDebug --console=plain > "$OUT/android-assemble.log" 2>&1
ASSEMBLE_MS=$(( $(date +%s%3N) - ASSEMBLE_START ))
APK="$(find "$REPO/android-app/build/outputs/apk/debug" -name '*.apk' | head -1)"
[ -n "$APK" ] || { echo "FAIL: no APK produced"; exit 1; }
echo "   apk: ${APK#$REPO/} ($(stat -c%s "$APK") bytes) assemble_ms=$ASSEMBLE_MS"

echo "== install only this package (timed separately)"
"$ADB" -s "$SERIAL" uninstall "$PACKAGE" > /dev/null 2>&1 || true
INSTALL_START=$(date +%s%3N)
"$ADB" -s "$SERIAL" install -r "$APK" > "$OUT/android-install.log" 2>&1
INSTALL_MS=$(( $(date +%s%3N) - INSTALL_START ))
grep -q "Success" "$OUT/android-install.log" || { echo "FAIL: install did not report Success"; cat "$OUT/android-install.log"; exit 1; }
echo "   install_ms=$INSTALL_MS"

echo "== verify the package is really installed"
"$ADB" -s "$SERIAL" shell pm list packages | tr -d '\r' | grep -x "package:$PACKAGE" > "$OUT/android-package.txt"
"$ADB" -s "$SERIAL" shell dumpsys package "$PACKAGE" | tr -d '\r' | grep -E "versionName|codePath" | head -4 >> "$OUT/android-package.txt"
cat "$OUT/android-package.txt"

echo "== launch and read what the multiplatform code printed on the device"
"$ADB" -s "$SERIAL" logcat -c
"$ADB" -s "$SERIAL" shell am start -n "$ACTIVITY" > "$OUT/android-launch.log" 2>&1
sleep 4
"$ADB" -s "$SERIAL" logcat -d -s FocusSample:I | tr -d '\r' > "$OUT/android-logcat.txt"
grep -q "feature-000:api@android" "$OUT/android-logcat.txt" || { echo "FAIL: device did not report the android actual"; cat "$OUT/android-logcat.txt"; exit 1; }
grep -q "feature-001:api@android" "$OUT/android-logcat.txt" || { echo "FAIL: second feature missing from device output"; exit 1; }
grep -q "platform@android" "$OUT/android-logcat.txt" || { echo "FAIL: transitive platform hub missing from device output"; exit 1; }
cat "$OUT/android-logcat.txt"

printf 'assemble_ms,install_ms\n%s,%s\n' "$ASSEMBLE_MS" "$INSTALL_MS" > "$OUT/android-timings.csv"
echo "android check OK -> $OUT (assemble_ms=$ASSEMBLE_MS install_ms=$INSTALL_MS)"
