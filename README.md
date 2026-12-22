# RouteReady for Android

RouteReady is a six-step, configuration-driven delivery-week planner for independent couriers, followed by a completion screen that estimates weekly delivery stops.
This repository is its Kotlin and Jetpack Compose port of RouteReady iOS at tag [`v0.0.2`](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code/tree/v0.0.2).
The web port is the worked example of how the porting process is recorded.

## Status

Block 0a is complete and its fast gate passed in GitHub Actions.
Block 0b is complete: its one-screen launch smoke passed on the API 36.1 emulator in GitHub Actions.
Blocks 1–8 are implemented in stacked pull requests.
Block 2's fast gate and emulator smoke are green in GitHub Actions.
The remaining stack is still being cleared through CI.
Block 9 is the documentation and release-readiness pass; the first version tag has not been created.

The repository now contains:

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
- the Block 6 configuration reorder/fallback flows and configuration-change test;
- the Block 7 accessibility checks, dark-mode journey, large-text check, and process-death flow;
- the Block 8 tag-gated release workflow, attestation, Dependabot configuration, threat model, and review backlog;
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

The JVM gate has 106 tests: 3 manifest contract, 47 domain, 23 data, 6 debug-override, 23 feature unit, and 4 router-seam tests.
The Android test sources contain 10 instrumented tests, and six Maestro flows cover the debug APK.
Shared Appium evidence and the predictive-back preview test remain planned.
See [docs/TESTING.md](docs/TESTING.md) for the beginner-friendly runbook for terminal and Android Studio use.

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
`scripts/instrumented.sh` runs the connected tests and `scripts/smoke.sh` runs the pinned Maestro flows.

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
| [docs/DEFINITION-OF-DONE.md](docs/DEFINITION-OF-DONE.md) | Global and per-block acceptance criteria. |
| [docs/AI-WORKFLOW.md](docs/AI-WORKFLOW.md) | Instructions, skills, agents, commands, hooks, permissions, and scripts. |
| [docs/DELIVERY.md](docs/DELIVERY.md) | Fast gate, emulator, releases, reports, and local operation. |
| [docs/RELEASE-CHECK.md](docs/RELEASE-CHECK.md) | The manual first-release and tag-readiness checklist. |
| [docs/THREAT-MODEL.md](docs/THREAT-MODEL.md) | Assets, trust boundaries, mitigations, and residual risks. |
| [docs/REVIEW-TODO.md](docs/REVIEW-TODO.md) | Open review items before a production release. |

## What is missing

- A green CI pass for every stacked PR and a real first tag/release.
- The predictive-back preview and cancellation test.
- Full font-scale/display-size coverage of every screen, plus every B and A row's final evidence link.
- Shared Appium regression evidence; that suite starts after the first release at milestone M2.
- `spec.lock`, machine behavior coverage, identifier parity, and fixture checksums until `routeready-spec` 1.0.0 exists.
