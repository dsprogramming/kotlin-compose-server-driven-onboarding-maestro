#!/bin/bash
# Runs the connected debug smoke test on an already-running emulator.
# The script comes from the handbook, and its settings are in android-tools.config.

set -euo pipefail
cd "$(dirname "$0")/.."
exec scripts/handbook/android/device-tests.sh "$@"
