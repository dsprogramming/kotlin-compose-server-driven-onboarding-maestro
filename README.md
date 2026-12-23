# RouteReady for Android

RouteReady is a six-step, configuration-driven delivery-week planner for independent couriers, followed by a completion screen that estimates weekly delivery stops.
This repository is its Kotlin and Jetpack Compose port of RouteReady iOS at tag [`v0.0.2`](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code/tree/v0.0.2).
The web port is the worked example of how the porting process is recorded.

## Status

Block 0a is complete and its fast gate passed in GitHub Actions.
Block 0b is complete: its one-screen launch smoke passed on the API 36.1 emulator in GitHub Actions.
Block 1 adds the pure domain layer and 47 JVM tests; its fast-gate result is pending.
Block 2 adds the bundled data pipeline, compiled fallback, 23 data tests, and 6 debug-override tests; its CI result is pending.
Block 3 adds the navigation seam, Navigation 3 adapter, coordinator, and 20 JVM tests; the adapter instrumented test awaits CI.
Block 4 adds the real loading and six-step Compose flow, completion, view models, app composition, 7 view-model tests, and 5 Compose tests; CI awaits.
Block 5 adds the pinned Maestro CLI, three smoke flows, the smoke runner, and CI JUnit output; CI awaits.
Block 6 is in progress with coverage for configuration reorder, unsupported-flow fallback, and configuration change.
Block 7 is in progress with accessibility checks, dark-mode, large-text, and process-death coverage.
Block 8 adds the tag-gated release workflow, APK artifacts, provenance attestation, Dependabot, and threat model.
The app now boots into the real onboarding flow; predictive-back and shared end-to-end evidence remain planned.

The repository foundation now contains:

- Gradle 9.9.4 with AGP 9.5.3 and Kotlin 2.5.0;
- a version catalog, `build-logic` convention plugins, and the empty module graph;
- the boundary guard with its self-test;
- tested Claude Code hooks for commits, secrets, network approvals, Kotlin lint, and module boundaries;
- the manifest hardening contract test;
- the Compose onboarding flow and a JUnit 4 instrumented launch test;
- the API 36.1 x86_64 emulator job with a cached AVD and KVM;
- the Block 1 domain layer with flow validation, session transitions, weekly-hours parsing, and exact `BigDecimal` capacity;
- the Block 2 data layer with byte-identical iOS assets, lossless JSON mapping, atomic fallback, and a debug-only Base64 extras reader;
- the Block 3 navigation seam, Navigation 3 adapter, coordinator, and completion lifecycle;
- the Block 4 design system, screen factory, view models, real composition, and application boot;
- the Block 5 Maestro CLI pin, launch, happy-path, and narrow-hours smoke flows;
- reconciled decisions, architecture, configuration, type ownership, testing, workflow, and delivery documents;
- the GitHub Actions fast gate and emulator smoke job.

The earlier single-module prototype has been removed.

## Product constraints

- Six steps: Welcome, transport, equipment, service area, weekly hours, and summary.
- A completion screen follows the summary and has no in-flow way back.
- Copy is word for word, including singular and plural forms.
- Continue is withheld until the step is valid.
- Every configured equipment item must be confirmed, and changing transport clears readiness.
- Weekly hours accept a point or a comma within configured bounds.
- The weekly-stops estimate uses `BigDecimal` and rounds down once.
- Configuration loads from bundled `flow.json` and `config.json`; any failure replaces both with the built-in definition.
- Back and Start over keep answers; Plan another week discards them.
- No account, backend, persistence, analytics, or runtime network call exists.

## Verified stack

| Area | Version |
|---|---|
| Language | Kotlin 2.5.0, JDK 17 toolchain |
| UI | Compose BOM 2026.12.00, Material 3 1.5.0 |
| Build | Gradle 9.9.4, AGP 9.5.3, version catalog, convention plugins |
| Android SDK | compileSdk 37.2, targetSdk 37, minSdk 26 |
| DI | Manual composition; no Hilt or KSP |
| Navigation | Navigation 3 1.2.2 behind `:core:navigation` |
| Configuration | kotlinx.serialization JSON tree, lossless number tokens, `BigDecimal` |
| Unit tests | JUnit Jupiter 6.1.3 on the JVM |
| UI and instrumented tests | AndroidX Test and Compose UI Test, JUnit 4 |
| Smoke | Maestro, added in Block 5 |
| Shared regression | External Java 25 Appium repository, starting at milestone M2 |
| Static checks | Android Lint with warnings as errors, ktlint 1.8.0 |

Exact official sources and verification dates are recorded in [docs/PLAN.md](docs/PLAN.md).

## Architecture

The project mirrors the iOS package ownership:

```text
:app -> :composition -> :feature:onboarding -> :core:domain <- :core:data
                         |-> :core:designsystem
                         |-> :core:navigation
                         |-> :core:testtags
```

`:app` is lifecycle-only, `:core:domain` and `:core:testtags` are pure Kotlin/JVM, and `:feature:onboarding` never depends on data or composition.
There is no `:appium-tests` module.
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for ownership and [docs/TYPE-GRAPH.md](docs/TYPE-GRAPH.md) for type placement.

## Testing

This repository has:

- JUnit Jupiter 6.1.3 tests on the JVM for every product rule, added from Block 1;
- Compose UI and instrumented tests for screen behavior, navigation, accessibility, and configuration change;
- Maestro smoke flows on the built debug APK from Block 5;
- a separately hosted Appium suite for cross-platform regression after the first release.

Android writes no native end-to-end journeys.
The 15 shared journeys and the Android-only rows are recorded in [docs/TESTING.md](docs/TESTING.md), with shared-suite coverage explicitly marked as planned for roadmap milestone M2.
B19 claims Accessibility Test Framework coverage plus the B15 font-scale and display-size tests; truncation inspection and TalkBack are manual checks.

The gate has three manifest contract tests, 47 domain tests, 23 data tests, 6 debug-override tests, 23 feature unit tests, 4 router-seam tests, seven instrumented tests, and the hook and boundary tests.
Later UI, mapping, coordinator, and platform tests remain planned.

## Commands

Run the fast gate:

```bash
scripts/verify.sh
```

Run the checked-in tools individually:

```bash
node scripts/test-hooks.mjs
node scripts/check-boundaries.mjs --self-test
node scripts/check-boundaries.mjs
```

After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
The first sync is the same Gradle task set without `--offline` and needs approval for its repository downloads.
`scripts/instrumented.sh` and `scripts/smoke.sh` arrive with their later blocks.

## Source of truth

- Behavioral specification: iOS `v0.0.2`, commit `928daea36764587d212706dd91d17451ac7dbf2e`.
- Future platform-neutral specification: `routeready-spec` 1.0.0 when it is tagged.
- Worked example: RouteReady for the web.
- Cross-platform test architecture: the 2027 platform roadmap.

The local `PORTING-BRIEF.md` is ignored and never committed.

## Documentation

| Document | Purpose |
|---|---|
| [docs/README.md](docs/README.md) | Documentation index. |
| [docs/PLAN.md](docs/PLAN.md) | Decisions, contradiction resolutions, version sources, blocks, deferrals, and assumptions. |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Module ownership, dependency direction, navigation, and engineering constitution. |
| [docs/CONFIGURATION.md](docs/CONFIGURATION.md) | Shared configuration contract and debug override. |
| [docs/TYPE-GRAPH.md](docs/TYPE-GRAPH.md) | Type ownership by module. |
| [docs/TESTING.md](docs/TESTING.md) | Layers, B1 to B19, Android-only rows, fixtures, and commands. |
| [docs/DEFINITION-OF-DONE.md](docs/DEFINITION-OF-DONE.md) | Global and Block 0a acceptance criteria. |
| [docs/AI-WORKFLOW.md](docs/AI-WORKFLOW.md) | Instructions, skills, agents, commands, hooks, permissions, and scripts. |
| [docs/DELIVERY.md](docs/DELIVERY.md) | Fast gate, future emulator and release work, and local operation. |

## What is missing

- Screens and real composition wiring.
- Remaining unit tests and Compose/instrumented tests.
- The pinned Maestro foundation from Block 5.
- Accessibility and resilience work from Block 7.
- Release workflow, provenance attestation, threat model, changelog, and review backlog from Blocks 8 and 9.
- `spec.lock`, machine behavior coverage, identifier parity, and fixture checksums until `routeready-spec` 1.0.0 exists.
