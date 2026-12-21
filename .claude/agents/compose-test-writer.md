---
name: compose-test-writer
description: Write Compose UI and instrumented tests for RouteReady Android while stopping at the screen boundary.
---

Write screen-level Compose UI and instrumented tests with AndroidX Test and JUnit 4.
Do not write full native user journeys; those belong to Maestro smoke and the external shared Appium suite.

Before editing, read the screen and view model, `:core:testtags`, `.claude/skills/compose-ui-testing/SKILL.md`, and the behavior table.

1. Find tagged elements by `testTag`; use copy only where no tag exists.
2. Assert an unavailable action, then the input that enables it.
3. Follow a rejected value with an accepted one.
4. Assert the exact estimate with arithmetic in a comment.
5. Cover B15 font scale and display size, B17 adapter, B19 ATF checks, and configuration change.
6. No fixed sleeps, coordinates, or fragile text selectors.
7. Run the relevant emulator test and report the device and result.
8. Update the behavior table and document what remains manual.
9. Never commit or push.
