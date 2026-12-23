#!/bin/bash
# Runs the fast gate: hook tests, boundary checks, Kotlin lint, Android lint, unit tests, and builds.
# The script comes from the handbook, and its settings are in android-tools.config.

set -euo pipefail
cd "$(dirname "$0")/.."
exec scripts/handbook/android/verify.sh "$@"
