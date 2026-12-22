# Testing

This document says what RouteReady for Android tests, where each test lives, and how to run it.
Its behavior table keeps the iOS IDs B1 to B19 and never claims evidence that does not exist yet.
The runbook below explains the entry points for terminal users and Android Studio users.

## Where each kind of test lives

Android uses standard source-set folders; there are no separate `auto/` or `native-auto/` directories.
The terms used in discussion map to the following places:

| Test type | Actual location in this repository | Count | Runner |
|---|---|---:|---|
| Unit tests (JVM) | `app/src/test/kotlin`, `core/data/src/test/kotlin`, `core/domain/src/test/kotlin`, `composition/src/test/kotlin`, `core/navigation/src/test/kotlin`, `feature/onboarding/src/test/kotlin` | 106 | `./scripts/verify.sh` or Gradle `test` |
| Compose UI and Android instrumented tests | `app/src/androidTest/kotlin`, `core/navigation/src/androidTest/kotlin`, `feature/onboarding/src/androidTest/kotlin` | 10 | `./scripts/instrumented.sh` on an emulator |
| Maestro smoke flows | `maestro/flows/*.yaml` | 6 | `./scripts/smoke.sh` on an emulator |
| Shared Appium regression | Not in this repository; it lives in `routeready-mobile-e2e` | 15 shared journeys planned | External suite, planned for milestone M2 |

“Automated tests” is an umbrella term for all of the rows above.
“Native Android automation” means the AndroidX Test and Compose UI Test layer under each module's `src/androidTest/kotlin` source set.
Android-only behavior rows A1 to A5 are requirements, not a separate test directory; their evidence comes from the same JVM, instrumented, and Maestro layers.
The shared Appium suite is a separate repository because it runs the same journeys against iOS and Android after the first release.
There is no `tests/e2e` directory and no Appium dependency in this Gradle build.

## 1. Test layers

| Layer | Tool | Where | Job |
|---|---|---|---|
| Unit | JUnit Jupiter 6.1.3 on the JVM | Each module's `src/test/kotlin` | Every product rule at the lowest useful boundary. |
| Compose UI and instrumented | AndroidX Test, Compose UI Test, JUnit 4 | Each module's `src/androidTest/kotlin` | Screen behavior, back-stack adapter, B15, B19, configuration change. |
| Maestro smoke | Pinned Maestro CLI | `maestro/flows/` | Launch, identifier contract, happy path, configuration fixtures, and process death. |
| Shared Appium regression | Java 25, Appium java-client 11, JUnit, Allure | Separate `routeready-mobile-e2e` repository | The 15 shared journeys against released artifacts after the first Android release. |

Android writes no native end-to-end journeys.
Screen-level tests stop at the screen.
Full journeys belong to Maestro smoke and the external shared Appium suite.
The shared suite starts at roadmap milestone M2; its rows below are planned, not current.

## Running the tests

### Which command should I use?

| If you want to... | Run this | What happens |
|---|---|---|
| Check the product rules without an emulator | `./scripts/verify.sh` | Runs the hook and boundary checks, ktlint, Android Lint, all JVM tests, the release-APK override check, and debug, release, and AndroidTest APK builds. |
| Watch the real Compose screens in an emulator | `./scripts/instrumented.sh` | Runs every module's connected AndroidTest suite on the already-running emulator and captures a failure screenshot and logcat. |
| Watch the full app journeys without writing UI tests | `./scripts/smoke.sh` | Installs the existing debug APK, downloads and verifies the pinned Maestro CLI if needed, runs the six YAML smoke flows, and writes JUnit XML. |

`scripts/verify.sh` is the fast gate.
It does not need an emulator and it does not run Maestro.
`scripts/instrumented.sh` and `scripts/smoke.sh` both need a running emulator and a built debug APK.

### The module-scoping trap

Android has a separate `androidTest` source set in each module.
Running a task for one module runs only that module's tests.
`./gradlew :app:connectedDebugAndroidTest` runs only the two `app` module tests.
It does not run the seven onboarding Compose tests or the navigation adapter test.

To run all instrumented tests on a running emulator, use:

```bash
./scripts/instrumented.sh
```

To run only one module explicitly:

```bash
./gradlew :app:connectedDebugAndroidTest
./gradlew :feature:onboarding:connectedDebugAndroidTest
./gradlew :core:navigation:connectedDebugAndroidTest
```

Run the explicit commands from the repository root.
The wrapper script uses the checked-in Gradle Wrapper.
No global Gradle installation is required.

### First-time setup without Android Studio

1. Install JDK 17 and an Android SDK with platform tools and an API 36.1 emulator image.
2. Point `ANDROID_HOME` at the SDK, or let the project find the SDK through local Android Studio settings.
3. Start an emulator with a visible window and confirm that `adb devices` lists it.
4. Run `./scripts/verify.sh` once to build the debug APK.
5. Run `./scripts/instrumented.sh` to watch the Compose tests, then `./scripts/smoke.sh` to watch Maestro.

The project uses the Gradle Wrapper at the repository root.
The wrapper downloads the pinned Gradle version if it is not already cached.
Gradle dependency downloads require network access; the fast gate then runs Gradle offline.

### Run tests with Android Studio

1. Use **File → Open** and select the `RouteReady-android` repository root, not its parent folder.
2. Wait for **File → Sync Project with Gradle Files** to finish.
3. Set **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** to 17.
4. Open **Device Manager** and start a device such as `Medium Phone API 36.1`.
5. In the **Android** view, open `app/src/androidTest/kotlin/.../AppLaunchSmokeTest.kt`.
6. After a successful sync, use the green run triangle beside the class or `@Test` method.
7. If no triangle appears, open **Run → Edit Configurations → + → Android Instrumented Tests** and create a configuration with the module and class from the table below.

An Android Instrumented Tests configuration needs a module, a test class, and a running device.
For example, use module `app` and class `io.routeready.android.AppLaunchSmokeTest` for the launch check.
Use module `feature:onboarding` and class `io.routeready.feature.onboarding.OnboardingJourneyTest` to watch the full journey.
Use module `core:navigation` and class `io.routeready.navigation.Navigation3RouterTest` for the back-stack adapter.

The top-toolbar configuration named `main` runs the ordinary app.
It is not the instrumented-test configuration.
Keep the emulator window visible while the test runs.
The test drives the app UI on that emulator window.

If Android Studio shows `Unresolved reference 'test'` or `Unresolved reference 'junit'`, the IDE has not associated the `androidTest` dependencies yet.
First complete a successful Gradle sync and select Gradle JDK 17.
The project compiles these files in CI; try `./gradlew :app:compileDebugAndroidTestKotlin` from the terminal to separate a project problem from an IDE sync problem.
Missing green gutter triangles are a consequence of those unresolved imports, not a missing test.

### Instrumented test inventory

| Module | Classes | Tests | What they show |
|---|---|---:|---|
| `app` | `AppLaunchSmokeTest`, `ConfigurationChangeTest` | 2 | Real launch; state survives Activity recreation. |
| `core:navigation` | `Navigation3RouterTest` | 1 | Push, pop, top-index reporting, and system Back through Navigation 3. |
| `feature:onboarding` | `OnboardingScreenTest`, `OnboardingJourneyTest`, `AccessibilityResilienceTest` | 7 | Gating, validation, summary, completion, reordered flow, dark mode, large text, and accessibility checks. |

That is ten instrumented tests in this repository.
The JVM suites contain 106 tests, and six Maestro flows cover the built debug APK.
The counts include Android-only checks that are not expressed as iOS-style user journeys.
See the behavior tables below for the mapping from behavior IDs to evidence.

### Where are the results?

Each connected Android test module writes an HTML report at `build/reports/androidTests/connected/debug/index.html` and JUnit XML under `build/outputs/androidTest-results/connected/debug/`.
For a focused run, look in that module's `build/` directory; for example, `feature/onboarding/build/reports/androidTests/connected/debug/index.html`.
`scripts/instrumented.sh` writes its failure screenshot and logcat to `build/emulator-artifacts/`.
`scripts/smoke.sh` writes JUnit XML to `build/maestro-results/maestro-junit.xml` and its debug output under `build/maestro-results/`.
CI uploads all emulator reports as the `emulator-smoke-reports` artifact.

### Common problems

| Symptom | Meaning | Fix |
|---|---|---|
| `Unresolved reference 'test'` in an AndroidTest file | Android Studio has not loaded the test dependency classes. | Sync with Gradle and select JDK 17; confirm `./gradlew :app:compileDebugAndroidTestKotlin`. |
| No green run triangle in the gutter | The file is not recognized as a test configuration yet. | Finish sync, then create an Android Instrumented Tests configuration. |
| `BUILD SUCCESSFUL` but no UI changes | You ran an ordinary app configuration or a task with no tests. | Run `./scripts/instrumented.sh` or an Android Instrumented Tests configuration. |
| `app` tests pass but onboarding tests were not run | Connected-test tasks are module-scoped. | Run `./scripts/instrumented.sh` or the `feature:onboarding` task. |
| `No running Android device or emulator was found` | The emulator is not started or `adb` is unreachable. | Start a device in Device Manager and check `adb devices`. |
| Tests fail in CI before the emulator | The fast gate or test APK build failed. | Read `gh run view <run-id> --log-failed` and download `emulator-smoke-reports`. |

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

The inventory table in “Running the tests” lists the current instrumented test classes.
Use it to choose a module and class for an Android Studio run configuration.

## 5. Maestro smoke

The repository pins Maestro CLI 2.14.0, YAML flows, and `scripts/smoke.sh`.
The six flows launch the built debug APK, verify the identifier contract, complete the happy path, exercise the narrow-hours and area-first fixtures, verify the unsupported-flow fallback, and check process death.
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

## 7. Current test evidence

- The JVM suites contain 106 tests: 3 manifest contract, 47 domain, 23 data, 6 debug-override, 23 feature unit, and 4 router-seam tests.
- The Android test sources contain 10 instrumented tests across `app`, `core:navigation`, and `feature:onboarding`.
- Six Maestro flows exercise the debug APK, including happy path, narrow-hours, area-first, unsupported-flow fallback, and process death.
- `scripts/verify.sh` runs the boundary checks, ktlint, Android Lint, JVM tests, and debug, release, and AndroidTest APK builds.
- `scripts/instrumented.sh` runs all connected AndroidTest suites and captures a screenshot and logcat on failure.
- `scripts/smoke.sh` runs the pinned Maestro flows and writes JUnit XML plus debug output.
- `scripts/test-hooks.mjs` passes 27 checks.
- `scripts/check-boundaries.mjs --self-test` detects all five rule classes and accepts a clean tree.

The behavior table records current and planned evidence separately.
Some platform rows still await CI, and shared Appium coverage starts at milestone M2.

## 8. Not automated

| What | Why | How it is checked instead |
|---|---|---|
| Truncated labels at large text sizes | Semantics can report the full label while drawing it clipped. | Manual inspection in the release check and the B15 tests. |
| TalkBack spoken output | A Compose test cannot listen reliably. | Manual TalkBack review in the release check. |
| Real-device behavior | The CI emulator is the shared environment. | Shared Appium and Maestro runs on emulator artifacts; a release check may use a device. |
| Visual regressions | A snapshot stack is not approved. | Visual check in the release check; structural layout assertions in tests. |
| Coverage percentage | Not a target. | The behavior table and documented gaps. |
