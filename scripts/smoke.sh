#!/bin/bash
# Runs the pinned Maestro smoke flows on the installed debug APK.
# The script comes from the handbook, and its settings are in android-tools.config.

set -euo pipefail
cd "$(dirname "$0")/.."
exec scripts/handbook/android/maestro.sh "$@"
