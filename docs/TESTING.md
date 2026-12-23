# Testing

This document says what RouteReady for Android tests, where each test lives, and how to run it.
Its behavior table keeps the iOS IDs B1 to B19 and never claims evidence that does not exist.
The runbook below explains the entry points for terminal users and Android Studio users.

## Where each kind of test lives

Android uses standard source-set folders; there are no separate `auto/` or `native-auto/` directories.
The terms used in discussion map to the following places:

| Test type | Actual location in this repository | Count | Runner |
|---|---|---:|---|
| Unit tests (JVM) | `app/src/test/kotlin`, `core/data/src/test/kotlin`, `core/designsystem/src/test/kotlin`, `core/domain/src/test/kotlin`, `composition/src/test/kotlin`, `core/navigation/src/test/kotlin`, `feature/onboarding/src/test/kotlin` | 157 | `./scripts/verify.sh` or Gradle `test` |
| Compose UI and Android instrumented tests | `app/src/androidTest/kotlin`, `core/navigation/src/androidTest/kotlin`, `feature/onboarding/src/androidTest/kotlin` | 17 | `./scripts/instrumented.sh` on an emulator |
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
It does not run the nine onboarding Compose tests or the navigation adapter test.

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

1. Install JDK 17, the Node.js version from `.nvmrc`, and an Android SDK with platform tools, Platform 37.2, and an API 36.1 emulator image.
2. Point `ANDROID_HOME` at the SDK, or let the project find the SDK through local Android Studio settings.
3. Download the dependencies once with `./gradlew test lint ktlintCheck assembleDebug assembleDebugAndroidTest assembleRelease`.
4. Run `./scripts/verify.sh`; it runs Gradle offline and builds the debug APK.
5. Start an emulator with a visible window and confirm that `adb devices` lists it.
6. Run `./scripts/instrumented.sh` to watch the Compose tests, then `./scripts/smoke.sh` to watch Maestro.

The project uses the Gradle Wrapper at the repository root.
The wrapper downloads the pinned Gradle version if it is not already cached.
Step 3 needs network access, and `verify.sh` fails on a new clone without it.
Repeat step 3 after a dependency version changes.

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
| `app` | `AppLaunchSmokeTest`, `ConfigurationChangeTest` | 3 | Real launch without the platform action bar; state survives Activity recreation; a turn keeps the text and its focus. |
| `core:navigation` | `Navigation3RouterTest` | 1 | Push, pop, top-index reporting, and system Back through Navigation 3. |
| `feature:onboarding` | `OnboardingScreenTest`, `OnboardingJourneyTest`, `AccessibilityResilienceTest`, `TextContrastTest`, `OnboardingScaffoldTest` | 13 | Gating, validation, summary, completion, reordered flow, the visible Back control, dark mode, large text, text contrast, accessibility checks, and a scaffold that keeps text and focus in every window size. |

That is seventeen instrumented tests in this repository.
The JVM suites contain 157 tests, and six Maestro flows cover the built debug APK.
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
| `verify.sh` fails with `No cached version of … available for offline mode` | The dependencies were never downloaded on this machine, or a version changed. | Run the online Gradle command from the first-time setup, then `verify.sh` again. |
| `No running Android device or emulator was found` | The emulator is not started or `adb` is unreachable. | Start a device in Device Manager and check `adb devices`. |
| Tests fail in CI before the emulator | The fast gate or test APK build failed. | Read `gh run view <run-id> --log-failed` and download `emulator-smoke-reports`. |

## 2. Behavior coverage

The table names the tests that exist in this repository today.
They passed in [CI run 51112751045](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/runs/51112751045) on 2026-12-22, except `TextContrastTest`, which was added after that run and passed on a local emulator.
A dash means there is no test at that level, and a missing part is named in the last column.
Maestro flows are the files in [`maestro/flows`](../maestro/flows).

| ID | Behavior | JVM tests | Device tests and Maestro | Not covered here |
|---|---|---|---|---|
| B1 | A loading screen shows at once; the loaded flow then starts at Welcome. | `OnboardingCoordinatorTest`: completed load, superseded load | `AppLaunchSmokeTest`; `launch.yaml` | — |
| B2 | Configuration may reorder the middle steps. | `OnboardingFlowTest`: reordered steps; `OnboardingDefinitionRepositoryTest`: overridden flow | `OnboardingJourneyTest`: reordered flow; `flow-area-first.yaml` | — |
| B3 | A flow that breaks the contract is rejected: Welcome first, summary last, equipment after transport, one step of every kind, unique IDs. | `OnboardingFlowTest`: one test per broken rule | — | — |
| B4 | Any loading, decoding, mapping, or validation failure replaces both sections with the built-in definition. | `OnboardingDefinitionRepositoryTest`, `FlowMapperTest`, `WireMappingTest`: fallback tests | `flow-unsupported-version.yaml` | — |
| B5 | Unknown options are ignored, a selection step left with none is dropped with a warning, and an unknown equipment item fails mapping. | `FlowMapperTest`: dropped options and steps; `WireMappingTest`: misspelled equipment | — | — |
| B6 | A choice step offers Continue only once something is selected. | `OnboardingViewModelTest`: choice | `OnboardingScreenTest`: choice screens | — |
| B7 | Every equipment item configured for the transport must be confirmed. | `ProductConfigurationTest`, `OnboardingViewModelTest`: equipment readiness | `OnboardingScreenTest`: equipment | — |
| B8 | Changing transport clears equipment readiness. | `OnboardingFlowTest`: changing transport, choosing the same transport | — | A screen-level check |
| B9 | Weekly hours accept a point or a comma and must be within configured bounds. | `WeeklyHoursParserTest`; `OnboardingViewModelTest`: weekly-hours feedback | `OnboardingScreenTest`: invalid hours, then valid hours; `config-narrow-hours.yaml` | — |
| B10 | The estimate is hours x base stops per hour x transport x area, computed with `BigDecimal` and rounded down once. | `DeliveryCapacityTest`, including the `0.29 * 100` trap | `OnboardingScreenTest`: summary; `happy-path.yaml` (`48 stops`), `config-narrow-hours.yaml` (`16 stops`) | — |
| B11 | Back, system or requested, rewinds to the visible step and keeps every answer; Start over moves to the top with answers kept. | `OnboardingFlowTest`: rewinding; `OnboardingCoordinatorTest`: previous step, first step, reported index | `Navigation3RouterTest`: system Back; `OnboardingJourneyTest`: visible Back and the kept answer | — |
| B12 | A repeated callback, or one from a screen the courier has left, cannot advance or navigate. | `OnboardingCoordinatorTest`, `OnboardingCompletionTest`: stale and repeated callbacks | — | — |
| B13 | Finishing the summary replaces the whole stack with completion, which states the estimate, offers no way back, and reports completion once. | `OnboardingCompletionTest`: finishing the summary | `OnboardingJourneyTest`: bundled flow; `happy-path.yaml` | System Back on the completion screen |
| B14 | Planning another week starts at Welcome with no answers, once per tap, and not after the coordinator stops. | `OnboardingFlowTest`: restarting; `OnboardingCompletionTest`: planning again, repeated tap, stopped coordinator | `OnboardingJourneyTest`: bundled flow; `happy-path.yaml` | — |
| B15 | Every screen scrolls instead of compressing and keeps its action reachable at accessibility text sizes. | — | `AccessibilityResilienceTest`: summary at 200 percent text on a 320 x 640 dp window | Every other screen |
| B16 | Counted copy uses the singular for exactly one. | `OnboardingViewModelTest`: counted noun | — | — |
| B17 | The navigation adapter replaces, pushes, and pops the stack and reports the index on top. | `NavigationRouterSeamTest` | `Navigation3RouterTest` | — |
| B18 | Only a debug build lets automation replace a configuration section, and the replacement goes through the same validation. | `IntentExtrasResourceLoaderTest`; the release-APK check in `scripts/verify.sh` | `flow-area-first.yaml`, `config-narrow-hours.yaml`, `flow-unsupported-version.yaml` | — |
| B19 | Every screen passes the platform accessibility audit. | — | Accessibility Test Framework checks in `OnboardingScreenTest`, `OnboardingJourneyTest`, and `AccessibilityResilienceTest`; `TextContrastTest` in both themes | Clipped labels and TalkBack speech |

The accessibility checks passed even when dark-theme text was black on a dark background, so they are not evidence of readable contrast.
`TextContrastTest` measures the drawn pixels instead: every text on every screen needs a contrast of at least 4.5:1 in the light and dark themes.

### Android-only rows

| ID | Behavior | Evidence | Not covered here |
|---|---|---|---|
| A1 | A configuration change keeps the current step and every answer. | `ConfigurationChangeTest`: recreation, and a turn that keeps the text and its focus | — |
| A2 | Process death restarts at Welcome with no answers. | `process-death.yaml` | — |
| A3 | Predictive back previews the previous step, and cancelling leaves the flow unchanged. | — | The whole row; only a completed system Back is tested, in `Navigation3RouterTest` |
| A4 | The manifest declares no `INTERNET` permission, sets `allowBackup="false"`, and exports only the launcher activity. | `ManifestContractTest`: one test per rule | — |
| A5 | A dark-theme walkthrough reaches completion. | `OnboardingJourneyTest`: bundled flow; `TextContrastTest` for readability | — |

The system Back from the completion screen leaves the app and relaunch starts at Welcome with empty answers.
That is the Android adaptation of B13, and its test is planned in the shared suite at M2.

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
- Compare every design token with the table of design 5.0, and check the contrast of each text and graphic pair in light and dark.
- Match the vector files with their Kotlin names and design sizes, so a missing dark file fails a test.
- Pin every limit of the screen layout and the screen plan with the least size that passes and the largest that does not.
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
The CI emulator job runs all six flows after the device tests.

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

[CI run 51112751045](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/runs/51112751045) passed on 2026-12-22 for commit `6e6cc06`.
The run has 10 of the 17 device tests: the two in `TextContrastTest`, the three in `OnboardingScaffoldTest`, the Back journey, and the turn of the device were added after it and passed on a local emulator.
It has 106 of the 157 JVM tests: the 39 in `core:designsystem` and the 12 of `ScreenPlanTest` were added after it and passed in the local fast gate on 2026-12-23.

| Suite | Count | Breakdown |
|---|---:|---|
| JVM tests | 157 | `core:domain` 47, `core:data` 23, `core:designsystem` 39, `feature:onboarding` 35, `composition` 6, `core:navigation` 4, `app` 3 |
| Device tests | 17 | `feature:onboarding` 13, `app` 3, `core:navigation` 1 |
| Maestro flows | 6 | launch, happy path, area first, narrow hours, unsupported version, process death |
| Hook checks | 27 | `scripts/test-hooks.mjs` |
| Boundary rule classes | 6 | `scripts/check-boundaries.mjs --self-test` |

When a count changes, change it here, in the inventory above, and in the README results.

## 8. Not automated

| What | Why | How it is checked instead |
|---|---|---|
| Truncated labels at large text sizes | Semantics can report the full label while drawing it clipped. | Manual inspection in the release check and the B15 tests. |
| TalkBack spoken output | A Compose test cannot listen reliably. | Manual TalkBack review in the release check. |
| Real-device behavior | The CI emulator is the shared environment. | Shared Appium and Maestro runs on emulator artifacts; a release check may use a device. |
| Visual regressions | A snapshot stack is not approved. | Visual check in the release check; structural layout assertions in tests. |
| Coverage percentage | Not a target. | The behavior table and documented gaps. |
