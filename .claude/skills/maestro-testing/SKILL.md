---
name: maestro-testing
description: Load before writing or changing Maestro smoke flows, their scripts, or fixture steps from Block 5 onward.
---

# Maestro smoke flows

Maestro is the small smoke layer on the built debug APK in this repository.
It starts in Block 5 with a pinned CLI, YAML flows, `scripts/smoke.sh`, the CI smoke step, and JUnit output.
The full cross-platform Appium regression suite is in `appium-multiplatform-e2e`; do not add Appium here.

## Flow scope

- Launch the built debug APK.
- Verify the identifier contract through `:core:testtags`.
- Complete the happy path to the completion screen.
- Exercise one configuration fixture through the debug-only Base64 intent-extras reader.

## Rules

- Use shared tag IDs, not copy or coordinates, where an identifier exists.
- Use Maestro's own waits and assertions; no sleeps.
- The fixture enters the real decode, validation, mapping, and fallback pipeline.
- Use only synthetic repository fixtures.
- Name the behavior and update `docs/TESTING.md`.
- Pin the Maestro CLI in the repository and record its official source and date.
- Run `scripts/smoke.sh` on the debug APK and report only a real result.

The 16 shared-suite journeys and B19 audit stay out of Maestro; they belong to the shared suite and native test layer.
