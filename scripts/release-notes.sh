#!/bin/bash
# Prints the changelog section for one version tag.

set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
tag="${1:?usage: release-notes.sh <tag>}"
version="${tag#v}"

awk -v version="$version" '
	/^## \[/ {
		if (inside) exit
		pattern = "^## \\[" version "\\]"
		if ($0 ~ pattern) inside = 1
		next
	}
	inside { print }
	END {
		if (!inside) exit 1
	}
' "$ROOT/CHANGELOG.md"
