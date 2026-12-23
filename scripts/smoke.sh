#!/bin/bash
# Runs the pinned Maestro smoke flows on the installed debug APK.

set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

# shellcheck source=../maestro/cli.env
. "$ROOT/maestro/cli.env"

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
export PATH="$(dirname "$ADB"):$PATH"

APK="${ROUTEREADY_APK:-$ROOT/app/build/outputs/apk/debug/app-debug.apk}"
if [ ! -f "$APK" ]; then
	echo "The debug APK is missing at $APK; run ./scripts/verify.sh first." >&2
	exit 1
fi
"$ADB" install -r -t "$APK" >/dev/null

MAESTRO_DIR="$ROOT/build/maestro/cli-$MAESTRO_VERSION"
MAESTRO="$MAESTRO_DIR/maestro/bin/maestro"
if [ ! -x "$MAESTRO" ]; then
	mkdir -p "$MAESTRO_DIR"
	archive="$(mktemp)"
	curl -fsSL "$MAESTRO_RELEASE_URL" -o "$archive"
	if command -v sha256sum >/dev/null 2>&1; then
		printf '%s  %s\n' "$MAESTRO_SHA256" "$archive" | sha256sum -c -
	else
		printf '%s  %s\n' "$MAESTRO_SHA256" "$archive" | shasum -a 256 -c -
	fi
	unzip -q "$archive" -d "$MAESTRO_DIR"
	rm -f "$archive"
fi

RESULT_DIR="${MAESTRO_RESULT_DIR:-$ROOT/build/maestro-results}"
MAESTRO_USER_HOME="${MAESTRO_USER_HOME:-$ROOT/build/maestro/home}"
mkdir -p "$RESULT_DIR" "$MAESTRO_USER_HOME"
export MAESTRO_CLI_NO_ANALYTICS=1
export MAESTRO_CLI_ANALYSIS_NOTIFICATION_DISABLED=true
export JAVA_TOOL_OPTIONS="-Duser.home=$MAESTRO_USER_HOME${JAVA_TOOL_OPTIONS:+ $JAVA_TOOL_OPTIONS}"

CONFIG_OVERRIDE="$(base64 <"$ROOT/core/data/src/test/resources/fixtures/config-narrow-hours.json" | tr -d '\r\n')"
AREA_FIRST_FLOW="$(base64 <"$ROOT/core/data/src/test/resources/fixtures/flow-area-first.json" | tr -d '\r\n')"
UNSUPPORTED_FLOW="$(base64 <"$ROOT/core/data/src/test/resources/fixtures/flow-unsupported-version.json" | tr -d '\r\n')"
# Maestro ignores ANDROID_SERIAL, so without a name it may drive another connected device.
"$MAESTRO" --device "$("$ADB" get-serialno)" test \
	--platform android \
	--no-ansi \
	--format JUNIT \
	--output "$RESULT_DIR/maestro-junit.xml" \
	--test-output-dir "$RESULT_DIR/artifacts" \
	--debug-output "$RESULT_DIR/debug" \
	-e "ROUTEREADY_CONFIG=$CONFIG_OVERRIDE" \
	-e "ROUTEREADY_AREA_FIRST=$AREA_FIRST_FLOW" \
	-e "ROUTEREADY_UNSUPPORTED_FLOW=$UNSUPPORTED_FLOW" \
	"$ROOT/maestro/flows"
status=$?

if [ "$status" -ne 0 ]; then
	mkdir -p "$ROOT/build/emulator-artifacts"
	"$ADB" exec-out screencap -p >"$ROOT/build/emulator-artifacts/maestro-failure.png" || true
	"$ADB" logcat -d -t 400 >"$ROOT/build/emulator-artifacts/maestro-logcat.txt" || true
fi

exit "$status"
