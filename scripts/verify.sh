#!/bin/bash
# Runs the fast gate: hook tests, boundary checks, Kotlin lint, Android lint, unit tests, and builds.
# The Gradle step is offline; the first dependency sync is run separately with approval.

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "Running the Claude Code hook self-test"
node scripts/test-hooks.mjs

echo "Running the boundary guard self-test"
node scripts/check-boundaries.mjs --self-test

echo "Running the boundary guard"
node scripts/check-boundaries.mjs

echo "Running ktlint, Android Lint, JVM tests, and debug and release builds"
./gradlew --offline --console=plain ktlintCheck lint test assembleDebug assembleDebugAndroidTest assembleRelease

echo "Checking the debug override reader is absent from the release APK"
RELEASE_APK="$(find app/build/outputs/apk/release -maxdepth 1 -name '*.apk' -print -quit)"
DEBUG_APK="$(find app/build/outputs/apk/debug -maxdepth 1 -name '*.apk' -print -quit)"
if [ -z "$RELEASE_APK" ] || [ -z "$DEBUG_APK" ]; then
	echo "Missing an APK for the override check." >&2
	exit 1
fi
RELEASE_MATCHES="$(unzip -p "$RELEASE_APK" 'classes*.dex' | grep -a -c 'routeready.flow' || true)"
if [ "$RELEASE_MATCHES" -gt 0 ]; then
	echo "The release APK contains the debug override key routeready.flow." >&2
	exit 1
fi
DEBUG_MATCHES="$(unzip -p "$DEBUG_APK" 'classes*.dex' | grep -a -c 'routeready.flow' || true)"
if [ "$DEBUG_MATCHES" -eq 0 ]; then
	echo "The debug APK is missing the debug override key routeready.flow." >&2
	exit 1
fi

echo "Fast gate passed"
