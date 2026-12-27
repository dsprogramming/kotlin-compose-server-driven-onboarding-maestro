# Plan and recorded decisions

This document records the current design so future changes do not silently replace earlier trade-offs.
The behavioral specification is the iOS repository at tag `v0.0.2`, commit `928daea36764587d212706dd91d17451ac7dbf2e`.
The appearance and the layout follow design 5.0 at iOS commit `ee457a22bb0d49bc995907800dbf8112efa4bbe0`, as D16 records.
[`server-driven-app-contracts`](https://github.com/dsprogramming/server-driven-app-contracts) has version 2 of the flow and replaces that reference when this app moves to it.
The web port and the platform roadmap are references, not product specifications.

## 1. Decisions

### D1 - Specification and scope

Implement RouteReady iOS `v0.0.2` behavior B1 to B19 in Kotlin and Jetpack Compose.
Copy, rules, the configuration contract, the estimate, and test identifiers match the specification.
Android-specific behavior is recorded below and in the testing table, not described as product invention.
Until this app moves to version 2 of the flow in `server-driven-app-contracts`, implement the iOS tag directly and defer the spec lock, machine behavior coverage, identifier parity check, and fixture checksums.
The trigger for those artifacts is that move; until 2026-12-27 it was a tagged contract `1.0.0` with the content of iOS `v0.0.2`, but the repository started with version 2 instead.

### D2 - Toolchain and presentation

Use Kotlin, Jetpack Compose, Material 3, and a JDK 17 toolchain.
Pin AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0, Compose BOM 2026.12.00, compileSdk 37.2, targetSdk 37, and minSdk 26.
The verified source and date for each version is in section 3.
Design 5.0 owns the visual style, as D16 and D17 record; Material 3 supplies the behavior of the controls without imitating UIKit.

### D3 - Module ownership

Mirror the iOS package boundaries as Gradle modules: `:app`, `:composition`, `:core:domain`, `:core:data`, `:core:designsystem`, `:core:navigation`, `:core:testtags`, and `:feature:onboarding`.
`:core:domain` and `:core:testtags` are pure Kotlin/JVM modules.
`:feature:onboarding` never depends on `:core:data` or `:composition`.
`:app` is lifecycle-only and depends only on `:composition` among project modules.
There is no `:appium-tests` module.
Gradle enforces the module graph, and `scripts/check-boundaries.mjs` enforces the rules a dependency declaration cannot express.

### D4 - Dependency injection

Use manual composition in `:composition`.
Hilt and KSP are not dependencies of this repository.
This mirrors the iOS composition root and avoids a code-generation framework for a small graph.

### D5 - Navigation

Use Navigation 3 1.2.2 behind the `:core:navigation` seam.
The version is the latest stable `navigation3-runtime` and `navigation3-ui` release in Google Maven on 2026-12-21.
Its published 1.2.2 UI sources contain gesture-back tracking (`InProgress` progress, `inPredictiveBack`, and completed/cancelled seeking), which satisfies the predictive-back requirement.
The coordinator still owns flow and screen identity; the router seam exposes replace, push, pop-to-index, and the top-screen-index callback.
This decision is the navigation-library decision from brief section 12.

### D6 - Kotlin linter

Use ktlint 1.8.0 through the third-party Gradle plugin 15.0.1.
Both versions were verified from their official repositories on 2026-12-21.
The plugin is an approved build-time-only dependency; it never enters the APK.
Android Lint runs with warnings as errors and retains the Android-specific checks.

### D7 - Testing layers

Use JUnit 6.1.3 (the current stable JUnit Jupiter line) on the JVM for unit tests.
Use AndroidX Test and Compose UI Test with JUnit 4 on an emulator for screen-level and platform behavior.
Use Maestro only for a few smoke flows on the built debug APK, beginning in Block 5.
The full black-box Appium regression suite is in the separate [`appium-multiplatform-e2e`](https://github.com/dsprogramming/appium-multiplatform-e2e) repository, in six languages, and tests the released debug APK.
Android writes no native end-to-end journeys.
The shared suite consumes the same identifier strings and intent-extras fixture contract; it has no Gradle dependency on this repository.

### D8 - Completion, state, and platform behavior

A configuration change keeps the current step and answers in a ViewModel.
Process death deliberately loses state and returns to Welcome because nothing is persisted.
Back and predictive back rewind to the displayed step and keep answers.
Finish setup replaces the stack with the completion screen; system Back there leaves the app.
Plan another week resets the session and returns to Welcome.
Start over keeps the answers for review.

### D9 - Manifest and security

Set `allowBackup="false"` and export only the launcher activity.
Declare no `INTERNET` permission in the current scope.
A JVM manifest-contract test proves the no-permission rule, the backup rule, and the launcher-only export rule in Block 0a.
The debug configuration override is the only automation hook and is compiled out of release.

### D10 - Runtime and test dependency policy

Runtime dependencies may come only from AndroidX, Compose, Kotlin, and kotlinx.
Every direct dependency is pinned in `gradle/libs.versions.toml`.
Third-party libraries are allowed only in test or build tooling with a recorded decision and approval.
Appium, TestNG, Cucumber, and Allure are not dependencies of this repository.

### D11 - Configuration override

The debug source-set reader in `:composition` accepts standard Base64-encoded JSON in the `routeready.flow` and `routeready.config` launch intent extras.
The decoded text goes through the real decode, map, validate, and atomic fallback pipeline.
The release source-set reader returns nothing.
The three iOS fixtures are copied byte for byte when data work starts, and are vendored from `server-driven-app-contracts` with checksum verification after the move to version 2 of the flow.
The rejected alternative is a debug content provider or pushed file unless intent extras are proven insufficient.

### D12 - Accessibility and honest coverage

B19 claims Accessibility Test Framework checks plus the B15 font-scale and display-size tests.
It does not claim the same audit machinery or taxonomy as iOS XCUITest.
Truncation inspection and TalkBack spoken output remain manual checks.
The journeys of the shared suite test a release from another repository, so they are never named as evidence here.

### D13 - CI and delivery

Use GitHub Actions.
The Block 0a fast gate runs `scripts/verify.sh` on push to `main`, pull requests, and manual dispatch.
Block 0b adds an emulator smoke job on API 36.1 x86_64 after the fast gate, with a cached AVD.
The emulator job is not working until a real run is green.
The first Android release is `v0.0.3`: the behavior of the iOS 0.0.2 specification with the appearance of design 5.0.
Version 0.0.2 has its own changelog section but was never tagged.
The public repository is `kotlin-compose-server-driven-onboarding-maestro`.
One branch and one pull request per block are preferred; every GitHub command is printed for the person to run.

### D14 - Agent workspace and guardrails

`AGENTS.md` is the single instruction file and `CLAUDE.md` imports it.
The workspace has six skills, three reporting agents, three writing agents, and eight commands.
The Appium skill and test-writer agent are replaced by Maestro equivalents.
Hooks refuse commits, pushes, history rewrites, secret reads, network clients, and GitHub writes.
The Bash guard asks before Gradle commands without `--offline`, `--refresh-dependencies`, `sdkmanager`, `avdmanager`, and npm installs or registry queries.
After the first successful dependency sync, `scripts/verify.sh` invokes Gradle with `--offline`.
The hook and boundary guard are tested programs, not only written rules.

### D15 - Emulator image

Use API 36.1 as the first Linux/KVM CI baseline.
The emulator job downloads the `android-36.1;google_apis;x86_64` system image from the official Android SDK repository.
The locally installed API 36.1 and 37.0 AVDs are arm64 Google Play images and cannot serve as the Linux KVM image.
API 37.0 becomes a second CI target after the Block 0b gate is green.

### D16 - Design source

Design 5.0 is a new appearance of the same flow.
Its source is the iOS repository at commit `ee457a22bb0d49bc995907800dbf8112efa4bbe0`: `docs/design` for the rules and values, and `LocalPackages/DesignSystem` for the vector files.
Only the appearance and the layout come from that commit; behavior, copy, validation, and test identifiers stay with `v0.0.2`.
When a picture and a number disagree, the number wins.
The order of work is the one in `docs/design/PORTING.md` of that commit, with one commit per step.

### D17 - Design tokens and font

The tokens live in the `theme` package of `:core:designsystem`, under the names the design gives them.
Screens read them through `RouteReadyTheme`, and Material components read the same colors through the mapped Material roles.
The appearance follows the system configuration only, because the night illustrations do too, so colors and pictures cannot disagree.
Dynamic color stays off.
The font is Nunito, the stand-in the design names for SF Pro Rounded, as one bundled variable font file with weights 400, 700, and 800.
Bundling it needs no network and no Google Play services.
The person approved the download, and the SIL Open Font License 1.1 ships beside the font in `core/designsystem/licenses/Nunito-OFL.txt`.
A press keeps the native ripple instead of a lower opacity, because the design leaves touch, focus, and hover feedback to the platform.

### D18 - Artwork

The 17 icons and 11 illustrations are vector drawables, converted from the SVG files of the design commit with `Svg2Vector` from `com.android.tools:sdk-common` 32.5.3, which Android Studio uses too.
The dark artwork lives in `drawable-night`, so the system picks it together with the dark colors.
Icons have one file, because the component that shows an icon tints it; the parcel has one file, because the design draws it once.
The parcel declares the 124 x 124 of the design instead of the 200 x 200 of its SVG file.
Lint advises at most 200 x 200 for vector icons, so `core/designsystem/lint.xml` lifts that limit for the illustrations only.
Compose caches a loaded vector, so a test that compares light and dark pictures must use the system night mode and not switch `DarkMode` inside one composition.

### D19 - Components

The components live in the `component` package of `:core:designsystem` and wrap Material 3 or Compose foundation, so roles, focus, and touch feedback stay native.
`SelectionCard` has two forms: `selected` announces a radio button for a single choice, and `checked` announces a checkbox for an item to confirm.
The label, the placeholder, and the message of `FormField` belong to the field itself, so a tap on any of them focuses it.
The Back control draws the 44 dp circle of the design inside the 48 dp touch area of Android.
A short label shrinks as far as the design allows and then wraps, where the design would cut it off, so no word is lost.
Text counts as large from a font scale of 1.5, the limit the design sets for Android.

### D20 - Scenes

A scene is drawn on one canvas from the vector parts, so it fills any area without a layout of its own.
`SceneGeometry` calculates every position as a pure function, and JVM tests check it without a device.
In a right-to-left layout the sun and the subject behind a title move to the other side, as the design follows the reading direction.

### D21 - Screen plan

`ScreenLayout` in `:core:designsystem` picks one of four arrangements from the size of the window and the text size, never from the device or the orientation.
`ScreenPlan` in `:feature:onboarding` adds what a step shows and the measured heights, and decides the picture, the title, and the buttons in one place.
Both are pure, so JVM tests pin every limit, and the same window with the same content always gives the same screen.
A window is regular from 600 dp of width and 480 dp of height, so a phone on its side stays in one short column.
The upper inset of a plan covers the Back control too, because on Android the screen draws it, while on iOS it belongs to the system bar.
The iOS plan also has a state before the first measurement; Android measures and places a screen in one pass, so its plan always knows the heights.

### D22 - Screen scaffold

One layout pass measures the buttons and the content, makes the plan, and places every part, so no screen is drawn with an old plan and then corrected.
The height of the content comes from its intrinsic height, so the content of a step must not contain `BoxWithConstraints` or a lazy list.
The plan reaches the scrolling part through a state that only the layout reads; nothing recomposes because of it.
The activity handles a change of size and orientation itself, so the composition, the text field, and its focus survive a turn, a resize, and a fold.
In a low window the keyboard covers the buttons when less than 120 dp would stay for the content; iOS has no such case, because its phones do not turn.
Use `androidx.window` 1.5.1 to read a partly folded screen; it is the latest stable version in Google Maven on 2026-12-23.
Navigation 3 already brings this library in version 1.5.0, so only the newer patch was downloaded, with the approval of the person.

### D23 - Screens in design 5.0

Every screen names components and tokens only; BOUND-6 in `scripts/check-boundaries.mjs` reports a raw color, size, or distance in a feature module.
The visible Back control sends the existing previous-step request, so it follows the same guards as every other navigation.
The words, the inputs, and the test identifiers did not change; the bullet and the separators between the choices gave way to icons.
Fixed buttons are no longer part of the scrolling content, so the device tests scroll to a node only when something around it scrolls.

### D24 - Icon and launch screen

The launcher icon has three layers: the parcel of the design in the circle of 66 dp that every launcher shape shows, the `launchBackground` color, and one plain shape for themed icons.
Since Android 12 the system draws the launch screen from two theme attributes, with the same parcel on the same color, so no library is needed.
On older versions there is no launch screen: the window shows the plain background of the first screen while the application starts.
The compatibility library that would show it there is TD8.

### D25 - Polish

These are the differences from the design that the check of every screen in every window led to.
Over a scene the circle of Back takes `sceneBubble`, the color of the circles in the sky, because `card` is almost the color of the dark sky; the circle now has 1.85:1 and the arrow 6.6:1.
A screen reader reads Back first, although the scrolling part starts at the same height.
The rows of an information card keep 4 dp above and below their text, because in large text they ran into one another.
On the capacity card the caption wraps beside the parcel, because on a phone 360 dp wide it touched the picture.
Below a fold two buttons share a line, because in two lines they left 28 dp for the content.
From 150 percent text the one column of the design crosses a fold, because the part below it is too low for such text; it scrolls, so everything can be reached.
Changing the theme keeps the step, the answers, and the typed text, but not the focus of the field, because Android creates the activity again.

## 2. Contradiction resolution register

Every contradiction accepted during the kickoff review is resolved here, consistent with brief section 16.

- Draft `v0.0.1` and B1 to B18 references become iOS `v0.0.2` and B1 to B19.
- Draft Hilt acceptance becomes manual composition in `:composition`, with no Hilt or KSP dependency.
- The open fixture-injection shape becomes debug-only Base64 intent extras feeding the real pipeline.
- "Browser-equivalent Android behavior" and "no Android behavior invented" are replaced by the recorded Android platform differences in D8 and section 16.
- The draft block table is replaced by the brief blocks 0a, 0b, and 1 to 9, with Blocks 5, 6, and 8 changed by section 16.4.
- Missing Android-only rows, threat model, review backlog, scripts, and AI workspace are tracked as later work rather than claimed as present.
- The prototype targetSdk 36 and inline versions are replaced by targetSdk 37 and the pinned catalog.
- The absent `.gitignore` and untracked local state are replaced by the ignore policy and the staged four-document first commit.
- The draft DoD's fixed 5 to 60 hours becomes configured weekly-hour bounds, matching iOS and `config-narrow-hours.json`.
- The draft statement that Appium is a local layer becomes the external shared suite with only Maestro smoke in this repository.
- The draft `:appium-tests` module and TestNG/Cucumber/Allure dependencies are removed from this repository.
- The local Appium skill and test-writer agent are replaced by the Maestro equivalents and the shared-suite contract in `docs/TESTING.md`.
- Section 11's Appium workspace references are superseded by section 16.2 and this decision record.
- The brief's old "16 Appium journeys" wording is resolved as 15 shared-suite journeys plus the native B19 audit.
- The logs and reports of the shared suite belong to its own repository; this repository publishes native JUnit XML and the debug APK.
- The draft's "network other than loading bundled configuration" wording is removed; there is no runtime network call.
- The B19 ATF claim is limited to ATF plus the B15 native tests; truncation and TalkBack are manual.
- `compileSdk 37` and draft `compileSdk 37.2` become the explicit `compileSdk 37.2`, `targetSdk 37`, `minSdk 26` setting.
- The `gradle/gradle-daemon-jvm.properties` file requesting JDK 25 is removed; the daemon and Gradle toolchain use JDK 17.
- The prototype's hard-coded flow, ` :)` title, `allowBackup="true"`, missing test tags, manual `BackHandler`, and `remember`-owned state are not ported.
- The approved `prototype/` move keeps the throwaway source outside Gradle until Block 0b deletes it.
- The missing `server-driven-app-contracts` is a deferred trigger, not a Block 0a artifact.
- "Later iOS commits are not the specification" now covers behavior, copy, and identifiers only; D16 names one later commit for the appearance.
- The web port's B1 to B18 wording and its D21 axe exemption do not override the Android B1 to B19 contract.

## 3. Version verification

All checks below were performed on 2026-12-21 against official repositories or the installed toolchain.
No candidate version was called current from a local cache alone.
The Gradle build then verified the selected set together.

| Dependency or tool | Selected | Official source checked on 2026-12-21 |
|---|---|---|
| Gradle | 9.9.4 | <https://services.gradle.org/versions/current> reports 9.9.4, built 2026-12-10; the wrapper ran it successfully. |
| Android Gradle Plugin | 9.5.3 | Google Maven metadata listed 9.5.3 as the latest stable, above 9.6 alphas. |
| Kotlin JVM, Compose, and serialization plugins | 2.5.0 | Gradle Plugin Portal metadata for each marker reported 2.5.0 as the latest stable. |
| Compose BOM | 2026.12.00 | Google Maven metadata reports it as latest; its POM maps UI to 1.13.1 and Material 3 to 1.5.0. |
| Activity Compose | 1.13.1 | Google Maven metadata latest stable. |
| Core KTX | 1.20.0 | Google Maven metadata latest stable. |
| Lifecycle | 2.11.1 | Google Maven metadata latest stable, excluding 2.12 release candidates. |
| Navigation 3 | 1.2.2 | Google Maven metadata latest stable; source JAR at that coordinate contains gesture-back progress and cancel handling. |
| kotlinx.serialization-json | 1.13.0 | Maven Central metadata latest. |
| kotlinx.coroutines | 1.11.0 | Maven Central metadata latest stable, excluding 1.12 release candidates. |
| JUnit Jupiter and Platform Launcher | 6.1.3 | Maven Central metadata latest stable, excluding 6.2.0-M1; therefore this is JUnit 6, not JUnit 5. |
| AndroidX Test core/core-ktx | 1.7.0 | Google Maven metadata latest stable, excluding 1.8 alphas. |
| AndroidX Test ext-junit | 1.3.0 | Google Maven metadata latest stable, excluding 1.4 alphas. |
| AndroidX Test runner | 1.7.0 | Google Maven metadata latest stable, excluding 1.8 alphas. |
| Espresso core | 3.7.0 | Google Maven metadata latest stable, excluding 3.8 alphas. |
| JUnit 4 | 4.13.2 | Maven Central metadata latest. |
| Accessibility Test Framework | 4.1.1 | Google Maven metadata latest. |
| ktlint CLI | 1.8.0 | Maven Central metadata latest. |
| ktlint Gradle plugin | 15.0.1 | Gradle Plugin Portal metadata latest. |
| Android SDK / JDK / Node used locally | SDK 37.2, JDK 17.0.18, Node 24.24.0 | Local toolchain checks; `.nvmrc` pins Node and the JDK toolchain is 17. |
| Nunito variable font | 3.602 | Checked on 2026-12-23: `ofl/nunito` in <https://github.com/google/fonts> at commit `8b0a1d0f5983c89bc2b93f1b5fb55f9e252744b5`, SHA-256 `bb55a5ca5c2042335b3991af27c4d0705d0ef41cac6164ac737fd8f2a1e85207`. |
| GitHub Actions pins | checkout v7, setup-node v6, upload-artifact v7 | GitHub API tag-to-commit lookups on 2026-12-21 matched the pinned commit SHAs. |
| Emulator job actions | cache v6.1.0, android-emulator-runner v2.38.0 | GitHub API tag-to-commit lookups on 2026-12-21 gave `55cc8345863c7cc4c66a329aec7e433d2d1c52a9` and `a421e43855164a8197daf9d8d40fe71c6996bb0d`; the action declares the API-level, target, arch, cache, and script inputs used. |

The Google Maven metadata base is `https://dl.google.com/dl/android/maven2/`; Maven Central metadata is at `https://repo.maven.apache.org/maven2/`; plugin metadata is at `https://plugins.gradle.org/m2/`.
The lockstep compatibility was proved by a successful local `scripts/verify.sh` run with Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0, and the selected Compose and JUnit set.

## 4. Work blocks

"Green in CI" refers to [run 51112751045](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/runs/51112751045) of 2026-12-22, which tested blocks 0a to 9 together.

| Block | Scope | Status |
|---|---|---|
| 0a | Repository, toolchain, module skeleton, guard, hooks, reconciled docs, CI fast gate | Implemented; fast gate green in CI |
| 0b | One-screen smoke instrumented test, emulator CI job, prototype removal | Implemented; emulator smoke green in CI |
| 1 | Domain: flow, validation, session, BigDecimal estimate, weekly-hours parsing | Implemented; green in CI |
| 2 | Data: iOS fixtures, lossless JSON, mapping, fallback, debug intent-extras reader | Implemented; green in CI |
| 3 | Navigation seam, back-stack adapter, coordinator, stale callbacks, completion | Implemented; green in CI |
| 4 | Design system, screens, loading and completion screens, view models, composition, test tags | Implemented; green in CI |
| 5 | Maestro foundation: pinned CLI, flows, `scripts/smoke.sh`, CI smoke step, JUnit output | Implemented; green in CI |
| 6 | Remaining unit and Compose coverage, Android-only rows, Maestro fixture flow | Implemented; green in CI |
| 7 | Accessibility and resilience: font scale, display size, ATF, dark theme, landscape, tablet, predictive back | Partly done: predictive back, tablet, landscape, and large text on every screen have no test |
| 8 | Release workflow, debug APK asset, provenance attestation, Dependabot, threat model | Implemented; the release job runs with the first version tag |
| 9 | Documentation pass, README showcase, CHANGELOG, review backlog, release check | Documentation done; the first release is `v0.0.3` |
| 10 | Design 5.0: tokens, artwork, components, scene, adaptive layout, screens, icon and launch screen | Implemented |
| 11 | Polish of design 5.0: every screen in every window size, theme, and text size, compared with the pictures of the design | Implemented |

## 5. Deferred work and triggers

| ID | Deferred item | Revisit trigger |
|---|---|---|
| TD1 | HTTP configuration source | A versioned server endpoint and ownership policy exist. |
| TD2 | Caching and offline expiry | Remote configuration is introduced. |
| TD3 | Localization | A second supported locale or copy-management workflow exists. |
| TD4 | Analytics | Events, consent, and data-retention requirements are defined. |
| TD6 | Production forecasting | Historical operational data and an accuracy target exist. |
| TD7 | Compose Styles API for the design system components; it is experimental in Compose 1.13 | The API is stable and Material 3 components adopt it. |
| TD8 | One launch screen on every version from Android 8, with `androidx.core:core-splashscreen`; 1.2.0 is the latest stable version on 2026-12-23, takes 42 KB, and brings `appcompat-resources` 1.7.0 | The launch on Android 8 to 11 matters enough for one more dependency. |
| Spec parity | `spec.lock`, `docs/behavior-coverage.json`, identifier parity check, fixture checksums | This app moves to version 2 of the flow in `server-driven-app-contracts`. |

TD5, end-to-end UI automation, was implemented on iOS and is represented here by external shared Appium coverage plus local Maestro smoke.
IDs are not reused.

## 6. Product assumptions

| ID | Working assumption |
|---|---|
| P1 | Weekly availability means actively accepting and completing deliveries, not total logged-in time. |
| P2 | A stop is one completed pickup or drop-off location used only for planning. |
| P3 | Every configured equipment item must be confirmed before continuing. |
| P4 | The service-area choice represents the expected majority of weekly work. |
| P5 | The capacity estimate is informative and does not promise available orders or earnings. |

## 7. Notes for the next port of design 5.0

These notes come from the Android port and include its polish, Block 11.
A partly folded screen was checked on an emulator of a folding device, with the hinge across the window and along it.

### Where the design documents needed a decision

The files are in `docs/design` of the iOS commit that D16 names.
The rows of Back in dark, the rows, the caption, the reading order, and the fold come from the polish.

| File and section | What was unclear, incomplete, or wrong | What Android does |
|---|---|---|
| `DESIGN-SYSTEM.md` 5 and 6, `PORTING.md` 3 | Back is not in the component tables, and no document says where its circle stands, because on iOS it belongs to the system bar | The position was read from the pictures: the circle of 44 starts 16 from the leading safe edge and 2 below the upper one |
| `DESIGN-SYSTEM.md` 2 and 9 | In dark, the circle of Back in `card` on `sceneSky` has a contrast of 1.01:1, so over every scene only its arrow is visible | Over a scene the circle takes `sceneBubble`, see D25 |
| `DESIGN-SYSTEM.md` 6 | The text of a button may shrink to 75%, but nothing says what happens when it still does not fit | See D19 |
| `DESIGN-SYSTEM.md` 6, `FeatureRow` and `SummaryRow` | The rows have a lowest height but no distance between them, so in large text they read as one paragraph; the iOS picture of large text shows it too | 4 above and below the text, see D25 |
| `DESIGN-SYSTEM.md` 6, `HighlightCard` | In a window 360 wide the caption touches the parcel, and the narrowest width of the design is 375 | The caption wraps beside the parcel, and the card keeps its height |
| `DESIGN-SYSTEM.md` 9 | The order in which a screen reader reads a screen is not described | Back, title, description, content, buttons |
| `ADAPTIVE-LAYOUT.md` 6 | Below a fold two stacked buttons leave almost no room for the content | The two buttons share a line there |
| `DESIGN-SYSTEM.md` 7 | The table gives `parcel` as 124 × 124, while its SVG file is 200 × 200 | The number of the table wins, see D18 |
| `ADAPTIVE-LAYOUT.md` 3 | The side margins do not say whether an inset on that side is added to them | As in the iOS `ScreenLayout.swift`: the inset counts as a part of the margin, and only the rest is added |
| `ADAPTIVE-LAYOUT.md` 5, steps 3 and 6 | The buttons always stay above the keyboard, but in a low window that leaves no room for the field | See D22 |
| `PORTING.md` 2, step 7, and 6 | The behavior tests are said to pass without a change, but the buttons leave the scrolling content, and a test that scrolls to a button then fails | One test helper scrolls only where something scrolls; inputs, assertions, and identifiers are unchanged |
| `PORTING.md` 5 | The parcel has one file, and its dark wheels almost disappear on the dark `launchBackground`, at 1.15:1; nothing describes the shape of a single-color icon in layers | The dark icon takes the wheel color `#2F6F67` from `scene-parcel-dark.svg`; the single-color shape was drawn from the parcel |
| `DESIGN-SYSTEM.md` 10 against `SCREENS.md` 2, Equipment | The first says four bicycle items scroll on a phone 390 wide, the second says they fit on "this phone"; its picture is 390 × 848, which is not the 390 × 844 of the design | Neither is written into the code: the plan decides from the measured heights |
| `PORTING.md` 4 | The web section does not say what counts as text above the default size and as accessibility sizes, although the arrangement, the pictures, and the icon circles depend on both | Nothing, because section 3 gives the limits for Android; the web port has to choose its own |

### Which decisions to repeat

| Decision | Any port | Android only |
|---|---|---|
| D16 | All of it | — |
| D17 | The names of the tokens, one source for the appearance of colors and pictures, Nunito with its license | Material roles, dynamic color, the ripple |
| D18 | The size of the parcel | The conversion, `drawable-night`, the lint limit, the cache |
| D19 | The two kinds of selection, the field that owns its label and message, the label that wraps | The touch area of 48 dp, the font scale of 1.5 |
| D20 | All of it | — |
| D21 | All of it; the upper inset covers Back wherever the screen draws Back itself | — |
| D22 | One plan before anything is drawn, a field that keeps its text and focus, the keyboard in a low window | Intrinsic heights, the activity that handles a resize, `androidx.window` |
| D23 | All of it; only the script that reports a raw value differs | — |
| D24 | — | All of it |
| D25 | The color of Back over a scene, the reading order, the distance between rows, the caption that wraps, the buttons below a fold where the platform reports one | The focus after a change of theme |

### What cost the most time

- **The scaffold** took the most work of the layout.
  The first idea followed iOS: draw, measure, store the heights in a state, and draw again.
  It was dropped before any code, because a picture would appear one frame late and move the content.
  Decide first how the platform measures the text and the buttons before the first paint, and write the scaffold around that.
- **Text that shrinks** made the measured height uncertain, and it had to be checked in the source of Compose.
  Check early which height the platform reports for a shrinking label, because the whole plan depends on it.
- **Back** stopped the scaffold until its place was read from the pictures.
  Take the numbers from the first table instead.
- **The device checks of the screens** took longer than writing the screens.
  The tests of the plan, ported from the iOS `ScreenPlanTests`, passed on the first run and needed no device, so write them first.
  Then draw all screens in light and dark in one temporary run, and run the whole flows once at the end.
- **One new test failed by chance**, and later once more on `main`, because the keyboard had scrolled the title away before the test looked for it.
  Scrolling to the title first was not enough: on a slow machine the keyboard comes between the scroll and the check.
  Keep the keyboard out of a test that is not about it, as `OnboardingScaffoldTest` does, and with a real keyboard check the field, which always stays visible.
