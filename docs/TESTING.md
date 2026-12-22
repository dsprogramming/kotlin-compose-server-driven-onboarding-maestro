# Testing

This document says what RouteReady for Android tests, where each test lives, and how to run it.
Its behavior table keeps the iOS IDs B1 to B19 and never claims evidence that does not exist yet.
Blocks 0a and 0b contain only infrastructure checks, the manifest contract test, and a launch smoke; product tests arrive in the named later blocks.

## 1. Test layers

| Layer | Tool | Where | Job |
|---|---|---|---|
| Unit | JUnit Jupiter 6.1.3 on the JVM | Module unit source sets | Every product rule at the lowest useful boundary. |
| Compose UI and instrumented | AndroidX Test, Compose UI Test, JUnit 4 | Emulator, primarily `:feature:onboarding` and `:core:navigation` | Screen behavior, back-stack adapter, B15, B19, configuration change. |
| Maestro smoke | Pinned Maestro CLI | Built debug APK, from Block 5 | Launch, identifier contract, happy path, one configuration fixture in every pull request. |
| Shared Appium regression | Java 25, Appium java-client 11, JUnit, Allure | Separate `routeready-mobile-e2e` repository | The 15 shared journeys against released artifacts after the first Android release. |

Android writes no native end-to-end journeys.
Screen-level tests stop at the screen.
Full journeys belong to Maestro smoke and the external shared Appium suite.
The shared suite starts at roadmap milestone M2; its rows below are planned, not current.

## 2. Behavior coverage

Each row names planned native evidence or a planned shared-suite row.
Until the named block is complete, the status is planned.
The shared-suite column never claims a run that has not happened.

| ID | Behavior | Native evidence | Shared suite or status |
|---|---|---|---|
| B1 | A loading screen shows at once; the loaded flow then starts at Welcome. | Configuration-loading and coordinator-loading unit tests are current in Blocks 2 and 3; the Maestro launch flow is added and awaits CI. | Every planned journey starts here; milestone M2. |
| B2 | Configuration may reorder the middle steps. | Flow validator and flow-mapping unit tests are current in Blocks 1 and 2; the Compose and Maestro reorder scenarios are added and await CI. | `testAConfigurationCanReorderTheMiddleSteps`; planned M2. |
| B3 | A flow that breaks the contract is rejected: Welcome first, summary last, equipment after transport, one step of every kind, unique IDs. | Unit validator tests for empty, count, duplicates, lifecycle, and prerequisites are current in Block 1. | Covered through B4; planned M2. |
| B4 | Any loading, decoding, mapping, or validation failure replaces both sections with the built-in definition. | Lossless loading, mapping, and atomic fallback unit tests are current in Block 2; the Maestro unsupported-flow scenario is added and awaits CI. | `testAnUnsupportedFlowDiscardsTheWholeConfiguration`; planned M2. |
| B5 | Unknown options are ignored, a selection step left with none is dropped with a warning, and an unknown equipment item fails mapping. | Flow and wire-mapping unit tests are current in Block 2. | Not applicable to a journey. |
| B6 | A choice step offers Continue only once something is selected. | Choice view-model tests are current locally in Block 4; the Compose transport gating test is added and awaits the emulator. | The two withholding scenarios; planned M2. |
| B7 | Every equipment item configured for the transport must be confirmed. | Equipment readiness and view-model unit tests are current in Blocks 1 and 4; the Compose screen test is added and awaits the emulator. | `testEquipmentWithholdsContinueUntilEveryItemIsConfirmed`; planned M2. |
| B8 | Changing transport clears equipment readiness. | Flow transport-change unit test is current in Block 1; Compose test is planned. | `testChangingTransportClearsEquipmentReadiness`; planned M2. |
| B9 | Weekly hours accept a point or a comma and must be within configured bounds. | Bounds, parser, view-model, and copy unit tests are current in Blocks 1 and 4; Compose validation tests are added and await the emulator. | Below-minimum, above-maximum, fractional, and configured-bound scenarios; planned M2. |
| B10 | The estimate is hours x base stops per hour x transport x area, computed with BigDecimal and rounded down once. | Capacity and decimal unit tests are current in Block 1; summary and journey Compose assertions are added; Maestro asserts `48 stops` and `16 stops`, awaiting CI. | Exact estimates in happy-path, weekly-hours, and configuration scenarios; planned M2. |
| B11 | Back, system or requested, rewinds to the visible step and keeps every answer; Start over moves to the top with answers kept. | Flow rewind and coordinator navigation tests are current in Blocks 1 and 3; Compose tests are planned. | `testSystemBackKeepsAnEarlierAnswerAvailable` and `testStartingOverKeepsEarlierAnswersForReview`; planned M2. |
| B12 | A repeated callback, or one from a screen the courier has left, cannot advance or navigate. | Coordinator stale-callback tests over a fake router are current in Block 3. | Not applicable to a journey. |
| B13 | Finishing the summary replaces the whole stack with completion, which states the estimate, offers no way back, and reports completion once. | Coordinator completion tests are current in Block 3; the Compose journey and Maestro happy path are added and await the emulator. | `testFinishingSetupShowsTheCompletedPlan` and Back from completion; planned M2. |
| B14 | Planning another week starts at Welcome with no answers, once per tap, and not after the coordinator stops. | Flow restart and coordinator plan-again tests are current in Blocks 1 and 3; the Compose journey and Maestro happy path are added and await the emulator. | `testPlanningAnotherWeekStartsWithNoAnswers`; planned M2. |
| B15 | Every screen scrolls instead of compressing and keeps its action reachable at accessibility text sizes. | A 200 percent font-scale and compact-window summary test is added and awaits CI; the full-screen walk remains planned. | `testEveryStepStaysUsableAtAccessibilityTextSizes`; planned M2. |
| B16 | Counted copy uses the singular for exactly one. | JVM counted-copy tests are current locally in Block 4. | Not applicable to a journey. |
| B17 | The navigation adapter replaces, pushes, and pops the stack and reports the index on top. | Router-seam JVM tests are current in Block 3; the Navigation 3 adapter instrumented test is added and awaits CI. | Exercised by every planned journey; M2. |
| B18 | Only a debug build lets automation replace a configuration section, and the replacement goes through the same validation. | Debug-override unit tests and the release-APK key check are current in Block 2; the Maestro narrow-hours flow is added and awaits CI. | Every fixture scenario passes the real pipeline in the shared suite; M2. |
| B19 | Every screen passes the platform accessibility audit. | Accessibility Test Framework checks are enabled on the screen and journey Compose tests and await CI; manual truncation and TalkBack remain. | Native only; manual truncation and TalkBack checks are recorded below. |

### Android-only rows

| ID | Behavior | Evidence |
|---|---|---|
| A1 | A configuration change keeps the current step and every answer. | An Activity recreation test is added and awaits CI; shared rotation scenario planned M2. |
| A2 | Process death restarts at Welcome with no answers. | The Maestro process-death flow is added and awaits CI; shared relaunch-after-kill scenario planned M2. |
| A3 | Predictive back previews the previous step, and cancelling leaves the flow unchanged. | Instrumented navigation adapter/UI test, Blocks 3 and 7. |
| A4 | The manifest declares no INTERNET permission, sets allowBackup=false, and exports only the launcher activity. | `ManifestContractTest`, Block 0a; all three checks are current. |
| A5 | A dark-theme walkthrough reaches completion. | The Compose journey now runs in dark mode and awaits CI; shared dark-theme walkthrough planned M2. |

The system Back from the completion screen leaves the app and relaunch starts at Welcome with empty answers.
That is the Android adaptation of B13 and is planned in the shared suite at M2.

### Planned shared-suite journeys at M2

These names are the Android shared-suite targets, not files in this repository.
They are listed once here to fix the parity scope and are not counted as current tests.

- `testBuildsAPlanFromWelcomeToSummary`
- `testFinishingSetupShowsTheCompletedPlan`
- `testPlanningAnotherWeekStartsWithNoAnswers`
- `testAChoiceStepWithholdsContinueUntilSomethingIsSelected`
- `testServiceAreaWithholdsContinueUntilSomethingIsSelected`
- `testEquipmentWithholdsContinueUntilEveryItemIsConfirmed`
- `testChangingTransportClearsEquipmentReadiness`
- `testWeeklyHoursBelowTheMinimumKeepTheCourierOnTheStep`
- `testWeeklyHoursAboveTheMaximumAreRejectedAndFractionsAccepted`
- `testSystemBackKeepsAnEarlierAnswerAvailable`
- `testStartingOverKeepsEarlierAnswersForReview`
- `testAConfigurationCanReorderTheMiddleSteps`
- `testAnUnsupportedFlowDiscardsTheWholeConfiguration`
- `testConfiguredHourBoundsApplyToTheWeeklyHoursStep`
- `testEveryStepStaysUsableAtAccessibilityTextSizes`

The B19 accessibility audit stays native and is not a shared-suite journey.
The three fixtures are `flow-area-first.json`, `flow-unsupported-version.json`, and `config-narrow-hours.json`.
The shared suite uses the same `testTag` strings through `AppiumBy.id` and enables `disableIdLocatorAutocompletion` in its Android session.
The Android debug reader accepts those fixtures from Base64 `routeready.flow` and `routeready.config` intent extras.

## 3. Unit tests

- Use JUnit Jupiter 6.1.3 with the JUnit Platform launcher on the JVM.
- Use fakes for the router and resource source.
- Port iOS package tests rule for rule: flow validation, mapping, fallback, lossless numbers, weekly-hours parsing, capacity, coordinator staleness, completion, restart, counted copy, and composition.
- Include the floating-point trap: binary `0.29 * 100` is `28.999999999999996`, while the `BigDecimal` path yields `29`.
- Keep fakes with the module that consumes them.
- Do not unit-test Compose rendering; that belongs to Compose UI tests.

## 4. Compose UI and instrumented tests

- Use AndroidX Test and Compose UI Test with JUnit 4.
- Find elements by shared tag and semantics, not copy where a tag exists.
- Cover screen gating, copy, identifiers, back-stack adapter, B15, B19, and configuration change.
- Test the largest display size and font scale 200 percent explicitly.
- Run Accessibility Test Framework checks on every screen.
- Use explicit conditions for waits; no fixed sleeps.
- Pair an unavailable action with the input that enables it and a rejected value with an accepted one.

Block 0b has exactly one instrumented test: `AppLaunchSmokeTest.appLaunchesToSmokeScreen`.
It launches `MainActivity` and asserts the temporary `RouteReady` smoke text.
It is launch infrastructure, not product behavior, and it is replaced by real screen tests in Block 4.

## 5. Maestro smoke

Block 5 adds pinned Maestro CLI 2.14.0, YAML flows, and `scripts/smoke.sh`.
The flows launch the built debug APK, verify the identifier contract, complete the happy path, and exercise the narrow-hours configuration fixture.
Maestro emits JUnit output for CI under `build/maestro-results`.
The emulator job is the only currently claimed execution path; Maestro evidence remains pending until that run is green.

## 6. Shared Appium contract

The external suite lives in `routeready-mobile-e2e` and starts at milestone M2.
This repository owns only the contract it consumes:

- the root Compose semantics sets `testTagsAsResourceId = true`;
- every needed element has a tag from `:core:testtags`;
- tag strings equal the iOS identifiers exactly;
- the debug-only intent-extras reader accepts the three fixtures through the real pipeline;
- debug APKs are published as CI artifacts and release assets;
- the release APK contains no debug reader.

The external suite is discussed in `routeready-mobile-e2e`; no Appium, TestNG, Cucumber, or Allure dependency enters this Gradle build.

## 7. Current infrastructure evidence

The current checks are infrastructure, not product-behavior coverage.

- `ManifestContractTest` has three JUnit tests for no INTERNET permission, allowBackup=false, and launcher-only export.
- `AppLaunchSmokeTest` has one JUnit 4 Compose smoke test that launches `MainActivity` and checks the visible temporary smoke text.
- Block 1 adds 47 JUnit Jupiter unit tests across `OnboardingFlowTest`, `WeeklyHoursParserTest`, `DeliveryCapacityTest`, and `ProductConfigurationTest`.
- Those tests cover the current domain parts of B2, B3, B7, B8, B9, B10, B11, and B14 plus equipment readiness, flow order, session transitions, and the floating-point trap.
- Block 3 adds 16 coordinator/completion tests and 4 router-seam tests.
- Those tests cover loading, stale loads and callbacks, requested and system Back, rewind, completion, Plan another week, and stop behavior.
- Block 4 adds 7 view-model/copy tests and 5 Compose tests in the feature module.
- The Compose tests cover selection and equipment gating, weekly-hours errors, summary actions, and a full journey through completion and Plan another week.
- `scripts/test-hooks.mjs` passes 27 checks.
- `scripts/check-boundaries.mjs --self-test` detects all five rule classes and accepts a clean tree.
- The real boundary check passes for the source files that currently exist.
- `scripts/verify.sh` runs ktlint, Android Lint with warnings as errors, the JVM test tasks, and debug and release builds offline.
- `scripts/instrumented.sh` runs the connected debug test and captures a screenshot and logcat on failure.
- The CI emulator job runs `scripts/instrumented.sh` on API 36.1 Google APIs x86_64 after the fast gate.
- GitHub Actions run `50767504249` passed both jobs, and its JUnit XML records one smoke test, zero failures, zero errors, and zero skipped tests.

Rows name current evidence where it exists.
Remaining layers and product behaviors are added with the block that implements them.

## 8. Not automated

| What | Why | How it is checked instead |
|---|---|---|
| Truncated labels at large text sizes | Semantics can report the full label while drawing it clipped. | Manual inspection in the release check and the B15 tests. |
| TalkBack spoken output | A Compose test cannot listen reliably. | Manual TalkBack review in the release check. |
| Real-device behavior | The CI emulator is the shared environment. | Shared Appium and Maestro runs on emulator artifacts; a release check may use a device. |
| Visual regressions | A snapshot stack is not approved. | Visual check in the release check; structural layout assertions in tests. |
| Coverage percentage | Not a target. | The behavior table and documented gaps. |
