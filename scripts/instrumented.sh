#!/bin/bash
# Runs the connected debug smoke test on an already-running emulator.

set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ARTIFACTS="$ROOT/build/emulator-artifacts"
cd "$ROOT"

if command -v adb >/dev/null 2>&1; then
	ADB="$(command -v adb)"
elif [ -n "${ANDROID_HOME:-}" ] && [ -x "$ANDROID_HOME/platform-tools/adb" ]; then
	ADB="$ANDROID_HOME/platform-tools/adb"
elif [ -n "${ANDROID_SDK_ROOT:-}" ] && [ -x "$ANDROID_SDK_ROOT/platform-tools/adb" ]; then
	ADB="$ANDROID_SDK_ROOT/platform-tools/adb"
elif [ -x "$HOME/Library/Android/sdk/platform-tools/adb" ]; then
	ADB="$HOME/Library/Android/sdk/platform-tools/adb"
else
	echo "adb is not available; start an emulator and make adb reachable before running this script." >&2
	exit 1
fi

if ! "$ADB" get-state >/dev/null 2>&1; then
	echo "No running Android device or emulator was found by adb." >&2
	exit 1
fi

"$ADB" wait-for-device

# Keep this invocation online: UTP's Android-test runtime is not part of the offline gate's cache.
./gradlew --console=plain connectedDebugAndroidTest
status=$?

if [ "$status" -ne 0 ]; then
	mkdir -p "$ARTIFACTS"
	"$ADB" exec-out screencap -p >"$ARTIFACTS/smoke-failure.png" || true
	"$ADB" logcat -d -t 400 >"$ARTIFACTS/smoke-logcat.txt" || true
fi

exit "$status"
