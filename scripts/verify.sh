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
./gradlew --offline --console=plain ktlintCheck lint test assembleDebug assembleRelease

echo "Block 0a fast gate passed"
