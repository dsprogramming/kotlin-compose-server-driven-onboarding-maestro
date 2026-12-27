<div align="center">

# RouteReady for Android

### A documentation-driven Kotlin and Jetpack Compose port, tested at three levels and built with a governed AI agent

RouteReady helps an independent courier plan a delivery week: six short steps, then an estimate of weekly stops.<br/>
This repository ports the [iOS app](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code/tree/v0.0.2) at tag `v0.0.2` to native Android.<br/>
Same rules, same copy, same test identifiers, same configuration files.

**[Quick start](#quick-start)** ·
**[Architecture](#architecture)** ·
**[Behavior → test map](docs/TESTING.md#2-behavior-coverage)** ·
**[AI workflow](#ai-assisted-engineering)** ·
**[Known gaps](#known-gaps)**

[![CI](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/workflows/ci.yml/badge.svg)](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](gradle/libs.versions.toml)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](#stack)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20%28API%2026%29-34A853?logo=android&logoColor=white)](#stack)
[![Tests](https://img.shields.io/badge/tests-157%20JVM%20%C2%B7%2017%20device%20%C2%B7%206%20Maestro-2EA44F)](#results)
[![iOS specification](https://img.shields.io/badge/iOS%20spec-v0.0.2-blue?logo=apple)](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code/tree/v0.0.2)
[![Claude Code](https://img.shields.io/badge/Claude%20Code-agent%20config%20in%20Git-D97757)](#ai-assisted-engineering)

</div>

<!-- product-map:start, written by product/map.mjs of server-driven-app-contracts -->
> 🌍 **One product on every platform:** [iOS](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code) · **Android (this repository)** · [Web](https://github.com/dsprogramming/typescript-server-driven-onboarding-playwright) · [macOS](https://github.com/dsprogramming/macos-cpp-appkit-server-driven-onboarding) 🚧 · Windows, Linux and a server 📋<br/>
> **What they share:** [one contract](https://github.com/dsprogramming/server-driven-app-contracts) · [one Appium suite](https://github.com/dsprogramming/appium-multiplatform-e2e) in Java, Kotlin, Python, TypeScript, Ruby and C# · [the Mobile Team Handbook](https://github.com/dsprogramming/mobile-team-handbook)<br/>
> **[See the whole product →](https://github.com/dsprogramming/server-driven-app-contracts#-the-whole-product)**
<!-- product-map:end -->

| Transport | Equipment | Weekly hours | The plan |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/transport.png" width="190" alt="Transport step with Bicycle selected and Continue enabled"> | <img src="docs/images/equipment.png" width="190" alt="Equipment step with all four bicycle items confirmed"> | <img src="docs/images/weekly-hours.png" width="190" alt="Weekly availability step with 20 hours entered"> | <img src="docs/images/summary.png" width="190" alt="Delivery plan showing an estimate of 48 stops for a bicycle in the city center"> |

## At a glance

- **One written specification.** Every behavior, B1 to B19, comes from the iOS documentation and [names the Android tests that prove it](docs/TESTING.md#2-behavior-coverage).
- **Configuration-driven.** Two bundled JSON files decide the step order, the limits and the coefficients; if either is broken, both are replaced by a built-in definition.
- **Exact arithmetic.** The estimate uses `BigDecimal` and rounds down once, never binary floating point.
- **Tests at the cheapest level that can prove the point.** Product rules run on the JVM, screens in Compose tests, and only six flows in Maestro.
- **Enforced boundaries.** Eight Gradle modules, plus a guard that proves it still catches every rule class.
- **AI under guardrails.** The agent's rules, permissions and hooks live in Git, and the hooks have their own tests.

This is a portfolio and learning project, not a product: it has no backend, account, analytics or stored data, and it does not ask for the `INTERNET` permission.

## Contents

- [Quick start](#quick-start)
- [What the app does](#what-the-app-does)
- [One specification, three platforms](#one-specification-three-platforms)
- [Architecture](#architecture)
- [Testing](#testing)
- [AI-assisted engineering](#ai-assisted-engineering)
- [Results](#results)
- [Documentation](#documentation)
- [Known gaps](#known-gaps)
- [Author](#author)
- [License](#license)

## Quick start

### What you need

| Tool | Version | Needed for |
|---|---|---|
| JDK | 17 | Every build; Gradle does not download one for you |
| Android SDK | Platform 37.2 | Every build; [Android Studio](https://developer.android.com/studio) installs it |
| Emulator or device | Android 8.0 or later; CI uses API 36.1 | Running the app, the device tests and Maestro |
| Node.js | The version in [`.nvmrc`](.nvmrc) | Only `scripts/verify.sh`, for the hook and boundary checks |

Gradle itself comes with the repository through `./gradlew`.

### Run the app

```bash
git clone https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro.git
```

```bash
cd kotlin-compose-server-driven-onboarding-maestro
```

**In Android Studio:** open this folder, wait for the Gradle sync, set the Gradle JDK to 17, choose a device and press Run.

**In a terminal:** set `ANDROID_HOME` to your SDK folder, start an emulator, then install and open the app.

```bash
./gradlew :app:installDebug
```

```bash
adb shell am start -n io.routeready.android/.MainActivity
```

### Run the checks

On a new clone, download the dependencies once.
The fast gate runs Gradle offline, so it fails before this step.

```bash
./gradlew test lint ktlintCheck assembleDebug assembleDebugAndroidTest assembleRelease
```

| Command | Emulator | What it proves |
|---|:---:|---|
| `./scripts/verify.sh` | No | The fast gate: hooks, module boundaries, ktlint, Android Lint, JVM tests, all builds, and no debug override in the release APK |
| `./scripts/instrumented.sh` | Yes | Compose screens, navigation, accessibility checks and activity recreation |
| `./scripts/smoke.sh` | Yes | Six Maestro flows on the debug APK, including the whole journey; the first run downloads the pinned Maestro CLI and checks its SHA-256 |

Run `verify.sh` first: it builds the debug APK that `smoke.sh` installs.
If something fails, start with [Common problems](docs/TESTING.md#common-problems).

## What the app does

The courier goes through Welcome, transport, equipment, service area, weekly hours and a summary, then reaches a completion screen.
The estimate is one multiplication, rounded down once:

| Weekly hours | Stops per hour | Bicycle | City center | Exact | Shown |
|:---:|:---:|:---:|:---:|:---:|:---:|
| 20 | × 2.4 | × 0.85 | × 1.2 | 48.96 | **48 stops** |

The rules that make it more than a form:

- Continue stays disabled until the step is valid.
- Every equipment item for the chosen transport must be confirmed, and changing the transport clears those confirmations.
- Hours accept a point or a comma and must be within the configured limits.
- Back and Start over keep the answers; Plan another week clears them.
- Rotation keeps the plan; when the system ends the process, the app starts again at Welcome, because nothing is stored.

The steps, limits and coefficients come from [`flow.json`](core/data/src/main/assets/flow.json) and [`config.json`](core/data/src/main/assets/config.json).
"Server-driven" describes that contract: today the files ship inside the app, and an HTTP source is [deferred work](docs/PLAN.md#5-deferred-work-and-triggers).

## One specification, three platforms

| | iOS | Web | Android |
|---|---|---|---|
| Repository | [Swift, SwiftUI and UIKit](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code) | [TypeScript](https://github.com/dsprogramming/typescript-server-driven-onboarding-playwright) | This one: Kotlin, Compose |
| Role | The specification, at `v0.0.2` | Port | Port |
| Whole-journey tests | XCUITest | Playwright | Maestro |

The Android copies of `flow.json` and `config.json` are byte-for-byte the iOS files, and the Compose test tags are the iOS accessibility identifiers.
Android adds only what the platform requires: activity recreation, process death, system Back and a hardened manifest.
Every such difference is a [recorded decision](docs/PLAN.md#1-decisions), not a silent choice.

## Architecture

```mermaid
flowchart TD
    app[":app<br/>lifecycle only"] --> composition[":composition<br/>the only place that wires concrete types"]
    composition --> feature[":feature:onboarding<br/>screens, view models, coordinator"]
    composition --> data[":core:data<br/>JSON, mapping, fallback"]
    composition --> navigation[":core:navigation<br/>router seam, Navigation 3"]
    composition --> domain[":core:domain<br/>pure Kotlin rules"]
    feature --> domain
    feature --> navigation
    feature --> design[":core:designsystem<br/>theme and controls"]
    feature --> tags[":core:testtags<br/>shared identifiers"]
    data --> domain
```

Four decisions carry the design:

1. **The domain is plain Kotlin.** It has no Android, Compose or I/O, so its rules are tested in milliseconds.
2. **Screens do not navigate.** They report a result, and one coordinator decides what happens; a late callback from a screen the courier has left is ignored.
3. **Configuration is accepted whole or not at all.** The app never runs on half of a valid configuration.
4. **Automation has no back door in production.** Tests can replace the configuration only in a debug build, through the same validation, and `verify.sh` checks that the release APK does not contain that code.

Gradle enforces the module graph, and [`check-boundaries.mjs`](scripts/check-boundaries.mjs) enforces what Gradle cannot see, such as a view model that starts to own navigation.
Details are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

### Stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.5.0, JDK 17 |
| UI | Jetpack Compose (BOM 2026.12.00), Material 3 |
| Navigation | Navigation 3 1.2.2 behind an own interface |
| Folding devices | Jetpack WindowManager 1.5.1 |
| Configuration | kotlinx.serialization 1.13.0, numbers read as `BigDecimal` |
| Dependency injection | Manual, in `:composition` |
| Android | `minSdk` 26, `targetSdk` 37, `compileSdk` 37.2 |
| Build | Gradle 9.9.4, AGP 9.5.3, version catalog, convention plugins |
| Tests | JUnit 6.1.3, Compose UI Test, Accessibility Test Framework 4.1.1, Maestro 2.14.0 |
| Static checks | ktlint 1.8.0, Android Lint with warnings as errors |

Runtime dependencies come only from AndroidX, Compose, Kotlin and kotlinx.
The source and the check date of every version are in [docs/PLAN.md](docs/PLAN.md#3-version-verification).

## Testing

| Level | Where | Proves |
|---|---|---|
| JVM unit tests | `src/test` in each module | Every product rule: validation, mapping, fallback, arithmetic, navigation decisions |
| Compose and device tests | `src/androidTest` in each module | What only Android can show: real screens, the back stack, large text, text contrast, accessibility checks |
| Maestro | [`maestro/flows`](maestro/flows) | The built APK works from launch to completion |

A Maestro flow finds elements by the shared identifiers and checks the exact number, not just that something appeared:

```yaml
- assertVisible:
    id: onboarding.capacityEstimate
    text: "48 stops"
```

Two flows replace the configuration to prove that a different step order and narrower limits reach the screen; a third proves that an unsupported file falls back to the built-in plan.

One [Appium suite](https://github.com/dsprogramming/appium-multiplatform-e2e), written in Java, Kotlin, Python, TypeScript, Ruby and C#, runs the same 16 user journeys on this app, on iOS and on the web; it lives in its own repository and tests the released debug APK.

[docs/TESTING.md](docs/TESTING.md) is written for a first-time reader: which command to use, how to run one test in Android Studio, where the reports are and what common errors mean.

## AI-assisted engineering

The repository was built with Claude Code, and the way of working is part of what it shows.

**The person decides, the agent works inside the decisions.**
The agent can read, edit and test, but it cannot commit, push or change GitHub; it prints the command for the person instead.

**Rules are programs, not reminders.**
"Do not commit" is a written rule, a denied permission, a hook that reads the whole command line, and a test that proves the hook still refuses.

**Review and repair are separate.**
Three agents only report; three others write tests.

| Piece | What it does |
|---|---|
| [`AGENTS.md`](AGENTS.md) | One contract for every coding agent; [`CLAUDE.md`](CLAUDE.md) imports it |
| [6 skills](.claude/skills) | Guides loaded only for the task they fit |
| [6 agents](.claude/agents) | Three reviewers and three test writers |
| [8 commands](.claude/commands) | The work cycle, from `/start-block` to `/release-check` |
| [3 hooks](.claude/hooks) | Refuse forbidden commands, lint edited Kotlin, check boundaries before finishing |

The hooks run only in Claude Code; `scripts/verify.sh` and CI apply the same project checks to everyone.
The app itself contains no AI model, SDK or key.
The full design is in [docs/AI-WORKFLOW.md](docs/AI-WORKFLOW.md).

## Results

| Check | Size | Result |
|---|---|---|
| JVM unit tests | 157 | Passed |
| Compose and device tests | 17 | Passed on an emulator |
| Maestro flows | 6 | Passed on the same emulator |
| Boundary guard | 6 rule classes, each proven by a self-test | Passed |
| Claude Code hooks | 27 checks | Passed |

Evidence: [CI run 51395898884](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/runs/51395898884) on 2026-12-23, commit `4464d18`.
The run has every JVM test, device test, and Maestro flow in the table.
On 2026-12-23 the device tests and the flows also passed on four local emulators: a phone with Android 8, the oldest supported version, a phone and a folding device with Android 16, and a tablet with Android 17.
CI runs the fast gate and then the emulator job on every pull request and every push to `main`.
Coverage percentage is not measured on purpose: the [behavior table](docs/TESTING.md#2-behavior-coverage) shows what is proven and what is not.

## Documentation

**New here?** Read this page, then [docs/TESTING.md](docs/TESTING.md), then [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

| Document | What it answers |
|---|---|
| [docs/TESTING.md](docs/TESTING.md) | How do I run each test, and which test proves which behavior? |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | What does each module own, and what may it depend on? |
| [docs/CONFIGURATION.md](docs/CONFIGURATION.md) | What do the JSON files mean, and what happens when they are wrong? |
| [docs/PLAN.md](docs/PLAN.md) | Why was it done this way, and what was postponed? |
| [docs/TYPE-GRAPH.md](docs/TYPE-GRAPH.md) | Which module owns a given type? |
| [docs/DELIVERY.md](docs/DELIVERY.md) | What does CI run, and how is a release made? |
| [docs/AI-WORKFLOW.md](docs/AI-WORKFLOW.md) | How are the agent's instructions, hooks and permissions set up? |
| [docs/THREAT-MODEL.md](docs/THREAT-MODEL.md) | What could be attacked, and what protects it? |
| [docs/DEFINITION-OF-DONE.md](docs/DEFINITION-OF-DONE.md) | When is a block of work finished? |
| [docs/RELEASE-CHECK.md](docs/RELEASE-CHECK.md) | What must be checked before a version tag? |
| [docs/REVIEW-TODO.md](docs/REVIEW-TODO.md) | What is still open for review? |
| [CHANGELOG.md](CHANGELOG.md) | What does each version contain? |

## Known gaps

| Gap | Effect and next step |
|---|---|
| The release APK is signed with the debug key | It is a demo to install and try, not a store build; [DELIVERY.md](docs/DELIVERY.md#release) describes the release |
| Predictive back is not tested | System Back is tested; the preview and cancel gestures are not |
| Large text is tested on the summary only | The other screens share its scrolling layout but have no test of their own at 200 percent |
| TalkBack and clipped labels are manual checks | Automated checks cannot hear speech or reliably see a cut-off label |
| English only | Localization is [deferred](docs/PLAN.md#5-deferred-work-and-triggers) until a second language is needed |

## Author

Built by [@dsprogramming](https://github.com/dsprogramming), who also built the [iOS original](https://github.com/dsprogramming/swiftui-uikit-server-driven-onboarding-claude-code) and the [web port](https://github.com/dsprogramming/typescript-server-driven-onboarding-playwright).
The approach behind all three is described in the [Mobile Team Handbook](https://github.com/dsprogramming/mobile-team-handbook).

## License

No license has been chosen yet, so all rights are reserved by default.
The bundled Nunito font is the exception: it has its own [SIL Open Font License 1.1](core/designsystem/licenses/Nunito-OFL.txt).
