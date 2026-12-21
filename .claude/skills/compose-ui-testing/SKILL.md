---
name: compose-ui-testing
description: Load before writing Compose UI tests, instrumented tests, or screen test tags.
---

# Compose UI and instrumented tests

Compose UI and instrumented tests use AndroidX Test and JUnit 4 on an emulator.
They cover screen-level behavior and stop at the screen; they are not a native end-to-end journey layer.

## Identity

- Every iOS accessibility identifier has the identical Compose `testTag` string.
- Declare the constants in `:core:testtags` and import them; never write a literal at a call site.
- The root sets `testTagsAsResourceId = true`.
- Find elements by tag or semantics, not copy when a tag exists.
- Selectable rows are positional when configuration controls their order.

## Coverage

- Continue gating and the input that enables it.
- Equipment readiness and transport-change clearing.
- Weekly-hours errors, accepted values, and configured bounds.
- Summary and completion estimates with arithmetic in a comment.
- Back, Start over, Plan another week, and stale screen callbacks.
- Back-stack adapter, B15 font scale and display size, B17, and configuration change.
- Accessibility Test Framework checks on every screen.

Do not claim visual truncation coverage from semantics; record truncation and TalkBack as manual.
Use explicit conditions and no fixed sleeps.
Run the narrowest instrumented test while editing and `scripts/instrumented.sh` on a running emulator.
Block 0b has only the one-screen `AppLaunchSmokeTest`; product screen tests arrive later.
