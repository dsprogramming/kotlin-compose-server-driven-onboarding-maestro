# AGENTS.md — RouteReady for Android

These are the rules for every coding agent working in this repository, whichever tool runs it.
Claude Code reads them through [CLAUDE.md](CLAUDE.md), which imports this file and adds only what is specific to Claude Code.
The local `PORTING-BRIEF.md` is the kickoff record for Block 0 and is ignored by Git.
After Block 0, the tracked documents below are authoritative.

## Product and source of truth

RouteReady for Android is a one-to-one Kotlin and Jetpack Compose port of RouteReady iOS.
It is a six-step, configuration-driven onboarding flow for independent couriers, followed by a completion screen that estimates weekly delivery stops.
It has no backend, accounts, analytics, persistence, or network calls.

- The behavioral specification is the iOS repository at tag `v0.0.2`, commit `928daea36764587d212706dd91d17451ac7dbf2e`.
- Read iOS only with `git -C ../RouteReady show <tag or commit>:<path>`, and never change that repository or switch its branch.
- Behavior, copy, validation, and test identifiers come only from `v0.0.2`; later iOS commits are not their specification.
- Appearance and layout come from design 5.0 at iOS commit `ee457a22bb0d49bc995907800dbf8112efa4bbe0`, in `docs/design` and `LocalPackages/DesignSystem`.
- When a design picture and a number disagree, the number wins.
- The web port is a worked example, not the product specification.
- The cross-platform roadmap supplies only the decisions that apply to Android.
- The iOS, web, and roadmap folders are read-only references and are never modified from this repository.
- `server-driven-app-contracts` has version 2 of the flow; this app still reads version 1, which only iOS `v0.0.2` describes.
- Until this app moves to version 2, implement iOS `v0.0.2` directly and defer `spec.lock`, `docs/behavior-coverage.json`, the identifier parity check, and fixture checksums.
- With the move to version 2, add those artifacts and verify the Kotlin identifier constants and vendored fixtures against a tag of `server-driven-app-contracts`.

## Language and documentation

- All code, comments, identifiers, documentation, and commit messages are written in English.
- In Markdown, comments, and commit messages, put one sentence per line and never break a line inside a sentence.
- Documentation changes belong in the same commit as the code they describe.
- A changed product behavior updates its row in `docs/TESTING.md`.
- A green claim requires a real run whose result can be shown.

## Data and secrets

- Never read, copy, print, or commit secrets, keystores, signing material, or credentials.
- `local.properties` is local SDK state: ignore it and never read it aloud, print it, or commit it.
- Do not read `.env`, `*.jks`, `*.keystore`, `*.p8`, `*.p12`, `*.pem`, `*.key`, or private key directories.
- If a secret is discovered, stop, tell the person, and treat it as compromised and rotated.
- Test data is synthetic and lives in the repository.
- Fixtures come from the iOS `v0.0.2` specification and, after the move to version 2 of the flow, from `server-driven-app-contracts`.

## Sandbox and network

- Bash runs in a sandbox; the expected mode is workspace-write with no network access by default.
- Never fetch from the network without the person's explicit approval for that action.
- Approved hosts are limited to the Gradle distribution, Google Maven, Maven Central, the Gradle Plugin Portal, and npm where an approved task needs them.
- The hook asks before a Gradle command without `--offline`, a Gradle command using `--refresh-dependencies`, `sdkmanager`, `avdmanager`, or an npm install, update, or registry query.
- It must not ask before every Gradle invocation.
- After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
- Local emulator, `adb`, Gradle daemon, and port requirements must be recorded in `docs/AI-WORKFLOW.md`.
- A hook or permission is defense in depth for a cooperative agent, not a security boundary.

## Product constraints

- The steps are Welcome, transport, equipment, service area, weekly hours, and summary, followed by a non-configurable completion screen.
- Welcome is first and the summary is last.
- Configuration may reorder the middle steps, but the client validates unique step IDs, one instance of every supported kind, lifecycle positions, and the `requires`/`produces` contract.
- Copy is word for word, including singular and plural forms.
- Continue stays disabled until the step is valid.
- Equipment readiness requires transport selection and is cleared when the selected transport changes.
- Weekly hours accept a point or comma and must be within the configured bounds.
- The estimate is weekly hours × base stops per hour × transport multiplier × area multiplier, computed with `BigDecimal` and rounded down once.
- Flow and product configuration become one validated definition; any loading, decoding, mapping, or validation failure replaces both sections with the built-in definition.
- Back rewinds to the visible step and keeps every answer.
- Start over revisits the flow from Welcome with every answer kept.
- Finish setup replaces the whole back stack with the completion screen and reports completion once.
- Plan another week starts at Welcome with no answers.
- The completion screen has no in-flow way back into the steps; Android system Back there leaves the app.
- Android adds configuration-change retention, process-death reset, predictive-back preview, and manifest hardening as recorded decisions.
- The manifest sets `allowBackup="false"`, declares no `INTERNET` permission, and exports only the launcher activity.
- The no-`INTERNET` permission, backup setting, and launcher-only export rules each need a test.

## Test identifier contract

- Every iOS accessibility identifier becomes the same string in Android Compose `testTag`.
- The strings are declared once in the pure Kotlin/JVM `:core:testtags` module.
- The Compose root sets `semantics { testTagsAsResourceId = true }`.
- Every element the shared suite needs carries a tag from `:core:testtags`.
- The external shared Appium suite matches these tags with UiAutomator2 id lookup and enables `disableIdLocatorAutocompletion`.
- No test uses coordinates, XPath by index, or copy text where an identifier exists.
- The identifiers remain part of the product contract after Appium moves out of this repository.

## Technical frame

- Use Kotlin with Jetpack Compose and Material 3.
- Use a JDK 17 toolchain.
- Use compileSdk 37.2, targetSdk 37, and minSdk 26.
- Use manual composition in `:composition`; Hilt and KSP are not dependencies of this repository.
- Use Navigation 3 1.2.2 behind `:core:navigation`; its stable published UI sources include predictive-back gesture tracking, verified from Google Maven on 2026-12-21.
- Use coroutines for loading; flow progression remains synchronous and platform-independent.
- Load the iOS `flow.json` and `config.json` from assets as a `JsonElement` tree, keep number tokens lossless, and convert them to `BigDecimal`.
- Runtime dependencies may come only from AndroidX, Compose, Kotlin, and kotlinx.
- Third-party libraries are allowed only in test source sets and only with a recorded decision and the person's approval.
- No dependency is added without approval, and no version is floating.

## Modules and dependency direction

- `:app` is the Android application shell and contains lifecycle code only.
- `:composition` is the only concrete assembly point.
- `:feature:onboarding` owns screens, view models, and the coordinator.
- `:core:domain` is pure Kotlin/JVM and owns product rules.
- `:core:data` owns assets, lossless JSON, mapping, loading, fallback, and the override port.
- `:core:designsystem` owns the design tokens, their Material 3 roles, the artwork, and shared presentation primitives.
- `:core:navigation` owns the navigation seam and back-stack contract.
- `:core:testtags` is pure Kotlin/JVM and owns the identifier constants.
- `build-logic` is an included build of convention plugins.
- There is no `:appium-tests` module.

Allowed module edges are:

- `:app` → `:composition`.
- `:composition` → `:feature:onboarding`, `:core:data`, `:core:domain`, `:core:navigation`.
- `:feature:onboarding` → `:core:domain`, `:core:designsystem`, `:core:navigation`, `:core:testtags`.
- `:core:data` → `:core:domain`.
- `:core:domain`, `:core:designsystem`, `:core:navigation`, and `:core:testtags` depend on no other project module.
- `:feature:onboarding` never depends on `:core:data` or `:composition`.

Gradle makes the module graph compiler-visible.
`node scripts/check-boundaries.mjs` and its self-test enforce the rules Gradle cannot express.

## Engineering constitution

1. Dependencies follow the declared module graph, with no cycle or upward import.
2. `:core:domain` contains no Android, Compose, I/O, resource, persistence, navigation, or presentation dependency.
3. `:feature:onboarding` never imports `:core:data` or `:composition`.
4. `:app` owns lifecycle integration only and imports no feature implementation directly.
5. View models own screen state and intent methods, but never navigation, the coordinator, the flow, the session, or a repository.
6. Flow progression is synchronous and independent of Android and asynchronous loading.
7. Raw wire identifiers and JSON vocabulary remain inside `:core:data` and its resources.
8. Validated domain quantities use value objects; fractional hours, rates, and multipliers use `BigDecimal` until the final floor operation.
9. Invalid product states are unrepresentable at construction.
10. Equipment readiness requires transport; the summary requires every session value; changing transport clears stale equipment readiness.
11. The app has no third-party runtime dependency; any test-only dependency has a recorded decision and approval.
12. Test identifiers come from `:core:testtags`, and the root exposes them as resource IDs.
13. This repository contains unit tests, Compose UI and instrumented tests, and Maestro smoke flows, not native end-to-end journeys.

## Test architecture

- JUnit Jupiter 6.1.3 on the JVM covers every product rule at the lowest useful boundary.
- AndroidX Test and Compose UI Test on an emulator cover screen behavior, the back-stack adapter (B17), font scale and display size (B15), Accessibility Test Framework checks (B19), and configuration change.
- Maestro runs a few YAML flows on the built debug APK in every pull request: launch, the identifier contract, the happy path to completion, and one configuration fixture.
- Android writes no native end-to-end journeys.
- The full black-box Appium regression suite lives in the separate `appium-multiplatform-e2e` repository, in Java, Kotlin, Python, TypeScript, Ruby and C#.
- It runs the same 16 journeys on the released debug APK, today `v0.0.3`, not on the newest code.
- The behavior table therefore never names them as evidence of this repository.
- B19 claims Accessibility Test Framework coverage plus the B15 font-scale and display-size tests.
- Truncation inspection and TalkBack spoken output remain explicit manual checks, not automated evidence.
- No test uses fixed sleeps, and a rejected value is followed by an accepted one.
- An unavailable action is paired with the input that makes it available.
- Exact estimates appear with their arithmetic in a comment.

## Configuration override

- Only a debug source-set reader may take Base64-encoded `flow` and `config` JSON from launch intent extras.
- The replacement goes through the real decoding, mapping, validation, and atomic fallback pipeline.
- The release source set provides a reader that always returns nothing, and a release-APK check proves the debug reader is absent.
- The fixtures are the three iOS fixture files, copied byte for byte.
- The rejected alternative is a content provider or pushed file unless intent extras are proven insufficient.

## Dependencies and version records

- All direct versions are pinned in `gradle/libs.versions.toml`.
- Every version claim records its official source and the date it was verified in `docs/PLAN.md`.
- No version is called current without checking the official release or compatibility source.
- Kotlin, AGP, Gradle, compile SDK, and library versions are verified as one compatible set before pinning.
- Manual composition is the DI approach; do not add Hilt, KSP, or a service locator.
- Do not add Appium java-client, TestNG, Cucumber, or Allure dependencies to this repository.
- Maestro is pinned by version and SHA-256 in `maestro/cli.env`; change both together.

## Canonical commands

The scripts are the shared gate for every agent.

| Command | Purpose |
|---|---|
| `node scripts/test-hooks.mjs` | Prove every Claude Code hook and guard rule. |
| `node scripts/check-boundaries.mjs --self-test` | Prove the boundary guard detects every rule class. |
| `node scripts/check-boundaries.mjs` | Check the real module boundaries. |
| `scripts/verify.sh` | Fast gate: hooks, boundaries, Android Lint, ktlint, JVM tests, debug and release builds. |
| `scripts/instrumented.sh` | Compose and device tests of every module on a running emulator. |
| `scripts/smoke.sh` | Pinned Maestro smoke flows on the debug APK. |

After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
Run the narrowest relevant check while editing and the full fast gate before calling a block done.

## Handbook scripts

- `scripts/handbook` comes from the Mobile Team Handbook: do not edit it here, and take a newer version with `scripts/handbook/hb update`.
- `scripts/verify.sh`, `scripts/instrumented.sh`, and `scripts/smoke.sh` start the handbook scripts, and their settings are in `android-tools.config`.
- Before a new branch run `scripts/handbook/hb chain`: the branch starts from the tip, and its pull request targets the tip.
- Inside a chain write `Related: #N`, not `Closes #N`.
- Only a person merges the chain, with `scripts/handbook/hb merge`.
- To explain a failed CI run, use `scripts/handbook/hb ci --report`.

## AI workspace

- `CLAUDE.md` imports this file and lists the Claude Code commands, agents, skills, hooks, permissions, and sandbox.
- Skills: `architecture-rules`, `gradle-modules`, `kotlin-testing-style`, `compose-ui-testing`, `maestro-testing`, and `ci-delivery`.
- Reporting agents: `architecture-guard`, `decision-auditor`, and `parity-auditor`.
- Writing agents: `unit-test-writer`, `compose-test-writer`, and `maestro-test-writer`.
- Commands: `/status`, `/next-block`, `/start-block N`, `/check-dod N`, `/finish-block N`, `/check-parity`, `/fix-review`, and `/release-check`.
- Appium is not a local skill, agent, module, dependency, or test layer in this repository.
- The shared Appium identifier and fixture contract is documented in `docs/TESTING.md`.

## Process rules

1. Read the relevant decisions in `docs/PLAN.md` before making a non-trivial choice.
2. Read the matching skill before changing types, modules, tests, or delivery.
3. Read a block's Definition of Done before starting it, and update the checklist before work starts.
4. Keep code, decisions, architecture, configuration, testing, type ownership, and workflow documentation synchronized.
5. Run narrow tests while editing and the full fast gate before declaring work complete.
6. Never run `git commit`, `git push`, or a history-rewriting command.
7. Print one ready-to-paste commit command with a single ANSI-C quoted `-m`; escape a straight apostrophe as `\'`.
8. Commit messages contain no AI attribution or `Co-Authored-By` footer.
9. Print every GitHub change as one command per change for the person to run.
10. Never reset, discard, or overwrite work merely to make a check pass.
11. Do not claim a behavior is tested when the row only names planned external evidence.
12. Under an agent without Claude hooks, run the repository scripts yourself; the absence of hooks does not relax a rule.

## Document map

| Document | Purpose |
|---|---|
| [README.md](README.md) | Project entry point, status, stack, commands, and known gaps. |
| [docs/README.md](docs/README.md) | Documentation index. |
| [docs/PLAN.md](docs/PLAN.md) | Recorded decisions, behavior contract, work blocks, deferred work, and assumptions. |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Modules, runtime flow, navigation, and engineering constitution. |
| [docs/CONFIGURATION.md](docs/CONFIGURATION.md) | Configuration contract, assets, fallback, and debug override. |
| [docs/TYPE-GRAPH.md](docs/TYPE-GRAPH.md) | Type ownership by module. |
| [docs/TESTING.md](docs/TESTING.md) | Test layers, B1 to B19 coverage, Android-only rows, fixtures, and commands. |
| [docs/DEFINITION-OF-DONE.md](docs/DEFINITION-OF-DONE.md) | Global and per-block acceptance criteria. |
| [docs/AI-WORKFLOW.md](docs/AI-WORKFLOW.md) | Instructions, skills, agents, commands, hooks, permissions, sandbox, and scripts. |
| [docs/DELIVERY.md](docs/DELIVERY.md) | CI, emulator, reports, releases, and troubleshooting. |
| [docs/RELEASE-CHECK.md](docs/RELEASE-CHECK.md) | Manual checks before a version tag. |
| [docs/THREAT-MODEL.md](docs/THREAT-MODEL.md) | Assets, trust boundaries, mitigations, and residual risks. |
| [docs/REVIEW-TODO.md](docs/REVIEW-TODO.md) | Open review items. |

## Reviewing this repository

1. Run `scripts/verify.sh`, then `scripts/instrumented.sh` and `scripts/smoke.sh` on an emulator.
2. Compare every count and status in `README.md` and `docs/TESTING.md` with the actual run output.
3. Pick behaviors from the B1 to B19 table and confirm that each named current test proves it.
4. Confirm that no shared-suite journey is claimed as evidence of this repository.
5. Check decisions in `docs/PLAN.md` against the module graph, code, tests, and workflows.
