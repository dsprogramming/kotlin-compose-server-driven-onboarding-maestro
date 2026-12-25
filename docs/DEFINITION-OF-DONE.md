# Definition of Done

This document records the acceptance criteria for each block before its work starts.
Block 0a is defined here first; later block checklists are added before those blocks begin.

## Global criteria

- [x] All code, comments, identifiers, documentation, and commit messages are in English.
- [x] Markdown, comments, and commit messages put one sentence per line and never break a line inside a sentence.
- [x] The change follows the recorded decisions and the module boundaries in `AGENTS.md`.
- [x] No secret, keystore, signing material, `local.properties`, or local user state is read, printed, or committed.
- [x] No dependency is added without a recorded decision and the person's approval.
- [x] Runtime dependencies remain limited to AndroidX, Compose, Kotlin, and kotlinx.
- [x] Documentation changes land in the same change as the behavior or contract they describe.
- [x] Changed behavior updates its row in `docs/TESTING.md`; planned evidence is never shown as current evidence.
- [x] The relevant checks have a real run whose output can be shown.
- [x] A block is not called green, complete, or working while any required check has not run.
- [x] No agent runs `git commit`, `git push`, or a history-rewriting command.
- [x] The agent prints one ready-to-paste commit command with a single ANSI-C quoted `-m` and no AI attribution.
- [x] Every GitHub change is printed as one command per change for the person to run.

## Block 0a — Foundation

### Repository and policy

- [x] Git is initialized in the project folder.
- [x] `.gitignore` excludes `PORTING-BRIEF.md`, `local.properties`, `.gradle/`, `.kotlin/`, build output, `.idea/` except shared run configurations, signing material, prototype output, and Maestro, Appium, and Allure output.
- [x] `PORTING-BRIEF.md` is unchanged, ignored, and untracked.
- [x] The current prototype sources, manifest, and resources are moved from `app/src/main/**` into an ignored `prototype/` folder outside the Gradle build.
- [x] The prototype is not committed, compiled, or extended in Block 0a.
- [x] The generated `gradle/gradle-daemon-jvm.properties` that requests JDK 25 is removed or regenerated for JDK 17.
- [x] No product screen, hard-coded flow, configuration rule, or estimate exists in the new modules.

### Toolchain and dependencies

- [x] The Gradle wrapper is pinned and verified against the official compatibility matrix.
- [x] `gradle/libs.versions.toml` pins every direct build, runtime, and test dependency with no floating range.
- [x] Every candidate version is checked against its official source before pinning.
- [x] `docs/PLAN.md` records the official source and verification date for each version claim.
- [x] AGP, Gradle, Kotlin, Compose BOM, AndroidX Test, JUnit, navigation, ktlint, and the Android SDK levels form a verified compatible set.
- [x] `compileSdk 37.2`, `targetSdk 37`, `minSdk 26`, and the JDK 17 toolchain are configured centrally.
- [x] Manual composition in `:composition` is used; Hilt and KSP are absent.
- [x] Dependencies follow the accepted runtime and test-source-set rules.
- [x] Appium, TestNG, Cucumber, Allure, and Maestro dependencies are absent from the Gradle build.
- [x] The Maestro CLI is not installed or pinned until Block 5.

### Build and modules

- [x] `build-logic` is an included build with convention plugins for the Android application, Android libraries, Compose, and pure JVM libraries.
- [x] The empty modules are `:app`, `:composition`, `:core:domain`, `:core:data`, `:core:designsystem`, `:core:navigation`, `:core:testtags`, and `:feature:onboarding`.
- [x] There is no `:appium-tests` module.
- [x] `:core:domain` and `:core:testtags` are pure Kotlin/JVM modules.
- [x] The dependency edges match `AGENTS.md` and Gradle enforces them at compile time.
- [x] The minimal manifest sets `allowBackup="false"` and declares no `INTERNET` permission.
- [x] A JVM test asserts no `INTERNET` permission, `allowBackup="false"`, and that the only exported activity is the launcher activity.
- [x] The Gradle test tasks resolve and pass without claiming product-test coverage that does not exist yet.
- [x] The Android Lint configuration treats warnings as errors.
- [x] Debug and release application builds succeed.

### Boundary guard and hooks

- [x] `scripts/check-boundaries.mjs` enforces module direction, domain purity, raw-wire containment, view-model ownership, and lifecycle-only `:app` code.
- [x] `node scripts/check-boundaries.mjs --self-test` proves that each forbidden rule class is detected and a clean tree passes.
- [x] The real boundary check passes with no findings.
- [x] The guard has no rule for a nonexistent `:appium-tests` module.
- [x] `.claude/settings.json` wires the Bash guard, changed-file Kotlin lint hook, and stop-time boundary hook.
- [x] The Bash guard refuses commits, pushes, history rewrites, secret reads, network clients, and GitHub writes, including chained and wrapped forms.
- [x] The Bash guard asks before a Gradle command without `--offline`, a command using `--refresh-dependencies`, `sdkmanager`, `avdmanager`, or an npm install, update, or registry query.
- [x] The Bash guard does not ask before every ordinary Gradle invocation.
- [x] The Kotlin lint hook checks an edited `.kt` file and reports missing lint tooling instead of passing silently.
- [x] The stop hook blocks on a violated boundary and returns only when the guard passes.
- [x] `node scripts/test-hooks.mjs` proves every hook, setting, and guard rule with a known-outcome scratch tree.

### Scripts and fast CI gate

- [x] `scripts/verify.sh` runs the hook self-test, boundary self-test and check, Android Lint, ktlint, JVM test tasks, debug build, and release build.
- [x] After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
- [x] `scripts/verify.sh` exits successfully in a local run whose output is shown.
- [x] `.github/workflows/ci.yml` runs `scripts/verify.sh` on push to `main`, pull requests, and manual dispatch.
- [x] Workflow actions are pinned to full commit SHAs with a version comment and checked against official releases.
- [x] The fast-gate job is green in a real GitHub Actions run on the pushed commit before Block 0a is called complete.
- [x] The release-APK override check is not faked before the override exists; it lands with that feature in its recorded block.

### Documentation and AI workspace

- [x] `AGENTS.md` and `CLAUDE.md` exist and agree with the accepted decisions.
- [x] `README.md`, `docs/README.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/CONFIGURATION.md`, `docs/TYPE-GRAPH.md`, `docs/TESTING.md`, `docs/AI-WORKFLOW.md`, and `docs/DELIVERY.md` agree with the brief and its section 16.
- [x] The documentation records no `:appium-tests` module and no Appium, TestNG, Cucumber, or Allure dependency in this repository.
- [x] The 15 shared-suite journeys are marked as planned for roadmap milestone M2 and are not claimed as current evidence.
- [x] B19 claims Accessibility Test Framework coverage plus the B15 font-scale and display-size tests.
- [x] Truncation inspection and TalkBack spoken output are recorded as manual checks.
- [x] `docs/PLAN.md` records the chosen specification wording, manual composition, navigation choice and source, ktlint, version numbering, repository name, and emulator image.
- [x] `docs/PLAN.md` resolves every accepted contradiction between the brief, section 16, drafts, prototype, roadmap, and iOS `v0.0.2`.
- [x] `docs/PLAN.md` records the deferral of `spec.lock`, `docs/behavior-coverage.json`, the identifier parity check, and fixture checksums with the `server-driven-app-contracts` 1.0.0 trigger.
- [x] The six skills are `architecture-rules`, `gradle-modules`, `kotlin-testing-style`, `compose-ui-testing`, `maestro-testing`, and `ci-delivery`.
- [x] The reporting agents are `architecture-guard`, `decision-auditor`, and `parity-auditor`; the writing agents are `unit-test-writer`, `compose-test-writer`, and `maestro-test-writer`.
- [x] The eight commands are present under `.claude/commands/`.
- [x] No local Appium skill, agent, module, or dependency remains.

### Handoff

- [x] No commit or push is executed.
- [x] The single ready-to-paste commit command is printed only after the local gate passes.
- [x] The repository creation command is printed after the local gate is green, for the person to run.
- [x] No emulator or Maestro result is claimed in Block 0a.
- [x] Block 0b starts only after Block 0a is accepted, and only after its own Definition of Done is recorded.

## Block 0b — Emulator smoke

- [x] The prototype archive under `prototype/` is deleted and is not referenced by the Gradle build.
- [x] A temporary one-screen Compose smoke surface lives below `:composition`; `:app` remains lifecycle-only.
- [x] The app instrumentation runner is configured and uses only catalog-pinned AndroidX and Compose test artifacts.
- [x] One JUnit 4 Compose instrumented test launches `MainActivity` and asserts the visible smoke screen.
- [x] The test is a one-screen launch smoke, not a product behavior or native end-to-end journey.
- [x] `scripts/instrumented.sh` runs the connected debug test and reports a missing `adb` or device clearly.
- [x] On failure, the instrumented script captures a screenshot and logcat before returning the failing status.
- [x] The CI workflow adds an emulator job that needs the fast gate and runs on a Linux runner with KVM enabled.
- [x] The emulator job uses API 36.1, the `google_apis` target, and the x86_64 architecture.
- [x] The AVD is cached and reused, with an explicit first-run creation path.
- [x] The emulator job runs `scripts/instrumented.sh`; it does not add Appium or Maestro yet.
- [x] The emulator job uploads its JUnit report and any failure artifacts whatever the result.
- [x] The existing offline fast gate still passes locally and in CI.
- [x] The emulator job is green in a real GitHub Actions run on the pushed commit.
- [x] README, PLAN, TESTING, DELIVERY, ARCHITECTURE, and type ownership reflect Block 0b honestly.
- [x] No Maestro result, product behavior, or Appium evidence is claimed in Block 0b.
- [x] No agent commits, pushes, or merges; the person receives the ready commands.

## Block 1 — Domain

- [ ] `:core:domain` remains pure Kotlin/JVM with no Android, Compose, I/O, or project dependency.
- [ ] Transport, service-area, equipment, session-key, step-ID, step-kind, step-output, and warning types are ported from iOS `v0.0.2`.
- [ ] `OnboardingFlowValidator` rejects empty, wrong-count, duplicate-ID, duplicate-kind, wrong-first, wrong-last, and unsatisfied-requirement flows with typed errors.
- [ ] The validator accepts reordered middle steps and enforces the summary's complete prerequisite set.
- [ ] `OnboardingFlow` applies outputs, advances only within the stack, rewinds with clamping while keeping answers, and restarts with an empty session.
- [ ] Applying a different transport clears equipment readiness; applying the same transport keeps it.
- [ ] Equipment requirements cover every transport, with non-empty unique items, and readiness must equal the configured requirement set.
- [ ] Weekly-hour bounds require a positive ordered range, and values require inclusive configured bounds.
- [ ] `WeeklyHoursParser` trims, accepts a point or comma and the locale separator, rejects empty, partial, repeated-separator, and non-numeric input, and throws typed errors.
- [ ] Capacity configuration requires a positive base, all transport and area keys, and positive multipliers.
- [ ] Capacity uses `BigDecimal`, multiplies without intermediate rounding, rounds down exactly once, and includes the 0.29 x 100 floating-point trap.
- [ ] `CapacityInput` is built only when transport, area, and weekly hours exist; `LoadOnboardingUseCase` and its provider port are present.
- [ ] Every iOS Domain test rule is ported to JUnit Jupiter and passes on the JVM.
- [ ] The behavior table in `docs/TESTING.md` names the current Block 1 unit evidence without overstating later mapping or UI coverage.
- [ ] `scripts/check-boundaries.mjs`, `scripts/verify.sh`, ktlint, Android Lint, JVM tests, and both builds are green locally.
- [ ] The relevant fast gate is green in CI before Block 1 is called complete.
- [ ] No Maestro, Appium, data, UI, or product screen evidence is claimed in Block 1.

## Block 2 — Data

- [ ] The bundled `flow.json` and `config.json` are byte-for-byte copies of the iOS `v0.0.2` resources.
- [ ] The three iOS fixture files are vendored byte for byte into test resources.
- [ ] JSON documents are decoded from a `JsonElement` tree and number tokens are read directly as `BigDecimal`.
- [ ] DTOs cover flow steps, config bounds, equipment requirements, and capacity maps.
- [ ] Flow mapping validates the contract version, drops unknown step types with warnings, ignores unknown options, deduplicates recognized options, and drops empty selection steps with warnings.
- [ ] Config mapping validates the contract version, bounds, equipment identifiers, equipment coverage, and capacity coverage.
- [ ] Unknown equipment identifiers fail mapping and never silently shorten requirements.
- [ ] Duplicate wire keys that collapse onto one domain key fail instead of overwriting.
- [ ] The built-in definition matches the bundled default definition and includes every default requirement and coefficient.
- [ ] The repository loads flow and config concurrently and returns the complete built-in definition on any failure.
- [ ] Cancellation is not swallowed by the repository fallback.
- [ ] A debug source-set reader accepts standard Base64 text from `routeready.flow` and `routeready.config` intent extras and feeds the real repository.
- [ ] Missing extras continue to the bundled source, malformed overrides fall back atomically, and invalid Base64 is rejected.
- [ ] The release source set returns the bundled loader only and contains no debug override key.
- [ ] The release APK check fails if `routeready.flow` is in the release DEX and proves it is present in the debug DEX.
- [ ] All iOS data mapping, loading, wire-mapping, and override rules are ported to JVM tests and pass.
- [ ] ktlint, Android Lint, boundary checks, all JVM tests, the debug override check, and both builds pass locally.
- [ ] The relevant fast gate is green in CI before Block 2 is called complete.
- [ ] No API, UI, coordinator, Maestro, or Appium evidence is claimed in Block 2.

## Block 3 — Navigation and coordinator

- [ ] `:core:navigation` exposes a router seam with set-root, push, pop, pop-to-root, and top-index reporting.
- [ ] `NavigationScreen` hides Navigation 3 types from the feature while remaining a `NavKey`.
- [ ] `Navigation3Router` renders the stack through `NavDisplay`, delegates Back, and reports indices after each mutation.
- [ ] The router seam is tested without Android, and the Navigation 3 adapter has a Compose instrumented test.
- [ ] The coordinator owns the loading task, definition, flow, configuration, screen identities, and screen stack.
- [ ] A completed load replaces loading with Welcome; a stale load after a second start cannot install its screen.
- [ ] Stale screen callbacks, stale navigation requests, and repeated finish callbacks are inert.
- [ ] A router top-index report rewinds the flow cursor and trims the screen stack while keeping answers.
- [ ] Requested previous-step and first-step navigation converge on the router report path.
- [ ] Finishing the summary replaces the stack with completion and calls `onFinish` once.
- [ ] Plan another week starts one fresh plan from Welcome and discards every answer.
- [ ] Stopping the coordinator cancels its load and disarms completion and screen callbacks.
- [ ] All 16 coordinator/completion tests and 4 router-seam tests pass on the JVM.
- [ ] The Navigation 3 adapter instrumented test compiles and runs through `scripts/instrumented.sh` on the emulator.
- [ ] ktlint, Android Lint, boundary checks, all JVM tests, override check, and both builds pass locally.
- [ ] The relevant fast gate and emulator job are green in CI before Block 3 is called complete.
- [ ] No screen UI, view-model, Maestro, or Appium evidence is claimed in Block 3.

## Block 4 — Screens and composition

- [ ] The real app no longer shows the temporary smoke root; loading leads to the loaded flow's first step.
- [ ] `:core:testtags` owns the exact iOS screen, action, estimate, and option identifiers.
- [ ] `:core:designsystem` owns the Material 3 theme, spacing, action buttons, form field, and selection mark.
- [ ] All six flow screens port the iOS titles, subtitles, body copy, summary labels, and action labels.
- [ ] Welcome, transport, equipment, service area, weekly hours, summary, completion, and loading screen composables exist.
- [ ] Every screen uses one scrollable scaffold so actions stay reachable rather than compressing content.
- [ ] Choice selection, equipment confirmation, and weekly-hours validation are view-model state with Continue gating.
- [ ] Equipment prefill applies only when it belongs to the current transport.
- [ ] Weekly-hours errors carry the exact iOS messages and clear when the input changes.
- [ ] The step factory maps every step kind to a real screen with session prefill and callbacks.
- [ ] The step factory computes the summary and completion estimates once from the loaded configuration.
- [ ] A configuration-surviving view model owns a composition runtime that wires the loader, coordinator, router, and factory.
- [ ] The view model references no coordinator, flow, session, router, or repository, satisfying boundary rule BOUND-4.
- [ ] Application lifecycle cancels the runtime through `onCleared`, and the app still has no answer persistence.
- [ ] The launch test waits for the real Welcome screen instead of the removed smoke text.
- [ ] Seven view-model and copy unit tests pass locally.
- [ ] Four screen-level Compose tests and one full six-screen journey are added, including completion and Plan another week.
- [ ] ktlint, Android Lint, boundary checks, all JVM tests, override check, and both builds pass locally.
- [ ] The fast gate and emulator job are green in CI before Block 4 is called complete.
- [ ] No Maestro, configuration-change, accessibility-matrix, or shared Appium evidence is claimed in Block 4.

## Block 5 — Maestro foundation

- [ ] Maestro CLI 2.14.0 is pinned by version, release URL, release date, and SHA-256.
- [ ] The official Maestro source and retrieval date are recorded in `maestro/README.md`.
- [ ] The launch flow launches the debug APK and asserts the Welcome screen and primary-action tags.
- [ ] The happy-path flow completes every screen using shared tags, asserts `48 stops`, finishes, and starts another week.
- [ ] The narrow-hours flow passes the byte-identical fixture as a Base64 launch argument, verifies the reduced equipment list and `16 stops`, and reaches completion.
- [ ] No flow uses copy or coordinates where a shared identifier exists.
- [ ] `scripts/smoke.sh` installs the built debug APK, downloads the pinned CLI, verifies its checksum, isolates CLI home state, and runs all flows.
- [ ] The smoke runner writes JUnit XML and Maestro debug artifacts under `build/maestro-results`.
- [ ] The CI emulator job runs the Maestro flows after connected tests and uploads the Maestro artifacts.
- [ ] The CI emulator job caches the pinned Maestro CLI.
- [ ] The pinned CLI's `check-syntax` reports zero errors for all flows.
- [ ] Maestro has actually run on the emulator and its JUnit output is green before Block 5 is complete.
- [ ] No Appium, shared-suite, or Accessibility Test Framework evidence is claimed in Block 5.

## Block 6 — Remaining coverage and platform behavior

- [ ] Instrumented test methods that need DEX on minSdk 26 have space-free JVM names.
- [ ] The fast gate builds every debug AndroidTest APK before the emulator job runs.
- [ ] The release and debug override checks count matches without a `grep -q` SIGPIPE false negative.
- [ ] A Compose journey proves a reordered configuration changes the middle-step order.
- [ ] Maestro proves the area-first fixture order and the unsupported-flow fallback.
- [ ] An activity-recreation test keeps the current step, transport selection, and equipment confirmations.
- [ ] Remaining platform rows are filled: font scale, largest display size, ATF, dark theme, predictive back, and process death.
- [ ] Every behavior-table row names current evidence rather than a planned placeholder.
- [ ] The fast gate and emulator job with Maestro are green before Block 6 is complete.

## Block 7 — Accessibility and resilience

- [ ] Accessibility Test Framework checks are enabled on the screen and journey Compose tests.
- [ ] The full journey runs in dark mode with the same visible screen tags and capacity estimate.
- [ ] The summary keeps both actions reachable at 200 percent font scale and a compact window.
- [ ] A Maestro process-death flow stops the app mid-flow, relaunches without clearing data, and returns to Welcome.
- [ ] Predictive-back preview and cancellation are covered by an instrumented test.
- [ ] Every B and A row in the behavior table names current evidence rather than a planned placeholder.
- [ ] The relevant fast gate and emulator jobs are green before Block 7 is complete.

## Block 8 — Release and supply chain

- [ ] A version tag runs the fast gate, emulator smoke, and release job.
- [ ] The release job needs both CI jobs and therefore publishes only after they pass.
- [ ] The fast gate uploads a debug APK and a debug-signed release APK as artifacts.
- [ ] The release job downloads both APKs, attests build provenance, and verifies the attestation.
- [ ] The GitHub release contains the debug and release APK assets and notes from the tag's changelog section.
- [ ] Release notes come from `CHANGELOG.md` through `scripts/release-notes.sh`.
- [ ] Dependabot watches GitHub Actions and Gradle dependencies weekly.
- [ ] The threat model records assets, trust boundaries, mitigations, and residual risks.
- [ ] The review backlog records signing, permissions, accessibility, and release checks.
- [ ] A real version tag produces a green release before Block 8 is complete.
- [ ] No production signing key is read, printed, or committed.

## Block 9 — Documentation and release

- [ ] The README reflects implemented features, real test counts, current CI state, and remaining gaps.
- [ ] The documentation index links every record, including the release check, threat model, and review backlog.
- [ ] The changelog has a section for the intended first version.
- [ ] The release check names the local gate, emulator checks, tag, release assets, attestation, and installation.
- [ ] The first release is tagged after the gate passes, and its APK installs and completes the flow.
- [ ] Every remaining gap is recorded plainly rather than described as complete.

## Block 10 — Design 5.0

The source is D16, and each step is one commit.

- [x] `AGENTS.md` and D16 name the design commit and limit it to the appearance and the layout.
- [x] Every color, text style, distance, radius, and size has the name and value of the design, and a JVM test compares them in light and dark.
- [x] A JVM test keeps text at 4.5:1 and graphics at 3:1 in both appearances.
- [x] Every icon and illustration is a vector drawable, and a test finds each file in light and dark.
- [x] Every component has a preview of each state in light, dark, and large text.
- [x] Six scene subjects look right in a wide, a tall, and a low area.
- [x] The screen plan is a pure function, and JVM tests cover the four arrangements, the limits of every picture, and the fold.
- [x] The scaffold measures and places a screen in one layout pass, and a device test proves that no part moves after that.
- [x] A device test proves that a window that changes size keeps the step, the text, and the focus.
- [x] No screen states a raw color, size, or distance, and the boundary guard detects one that does.
- [x] The behavior tests keep their assertions, inputs, and identifiers; only the scroll helper changes.
- [x] A visible Back control sends the existing previous-step request, and a journey goes back and sees its answers.
- [x] The seven screens and the loading screen work and match the design on one phone, in light and dark; Block 11 checks the rest.
- [x] The app icon follows design 5.0, and since Android 12 the launch screen shows it in light and dark; older versions show a plain background.
- [x] `docs/TESTING.md`, `docs/TYPE-GRAPH.md`, the README screenshots, and the changelog describe the new design.
- [x] The fast gate and the tests of the changed parts are green before Block 10 is complete.

## Block 11 — Polish

This block starts when Block 10 works from the first screen to the last.

- [x] The seven screens are compared with the design in every arrangement in light, on a phone and a tablet in dark, and on a phone in large text; the loading screen has one arrangement.
- [x] The four arrangements are checked in the windows of a small phone, a phone on its side, a folding phone, and a tablet.
- [x] A partly folded device keeps every control clear of the fold; checked on an emulator of a Pixel Fold, in both directions of the hinge.
  From 150 percent text the design has one scrolling column without a picture, and that column does cross the fold.
- [x] Every option and every button can be reached at 130 and 200 percent text.
- [x] TalkBack moves through the screens in a sensible order and never stops at a picture; Service area shares its layout with Transport.
- [x] A right-to-left layout mirrors the scenes, the cards, and the Back control.
- [x] Resizing, turning, and changing the theme keep the step, the answers, and the text being typed.
- [x] The icon is checked round, square, and as the single color of a themed icon.
- [x] A start on Android 11 or older shows no white flash; checked frame by frame on Android 8, in light and dark.
- [x] The circle of Back stands out from the dark sky behind the title.
- [x] All device tests and the six Maestro flows are green on the finished design.
- [x] Every difference from the pictures is either fixed or recorded with its reason.
