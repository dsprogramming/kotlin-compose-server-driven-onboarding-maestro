# Architecture

## Principle

RouteReady Android mirrors the iOS target boundaries as Gradle modules.
The dependency direction is compiler-visible, and a boundary guard covers the text rules Gradle cannot express.
Runtime dependencies come only from AndroidX, Compose, Kotlin, and kotlinx.
The product has no backend, persistence, analytics, or runtime network call.

## Module mapping

| iOS package or target | Android module | Package |
|---|---|---|
| `AppComposition` | `:composition` | `io.routeready.composition` |
| iOS app target | `:app` | `io.routeready.android` |
| `DesignSystem` | `:core:designsystem` | `io.routeready.designsystem` |
| `AppNavigation` | `:core:navigation` | `io.routeready.navigation` |
| `CourierDomain` | `:core:domain` | `io.routeready.domain` |
| `CourierData` | `:core:data` | `io.routeready.data` |
| `CourierUI` | `:feature:onboarding` | `io.routeready.feature.onboarding` |
| Android test-identity addition | `:core:testtags` | `io.routeready.testtags` |
| Gradle support | `build-logic` included build | build scripts |

There is no `:appium-tests` module.
The shared Appium suite lives in [`appium-multiplatform-e2e`](https://github.com/dsprogramming/appium-multiplatform-e2e) and consumes the identifier contract without a Gradle dependency on this repository.

## Responsibilities

### `:app`

Android application shell.
Owns only lifecycle integration and the manifest.
Depends only on `:composition` among project modules.

### `:composition`

The only concrete assembly point.
Wires domain, data, feature, and navigation implementations and owns the configuration override port.
`RouteReadyRoot` renders the navigation stack, and `OnboardingRuntime` connects the loader, coordinator, router, and screen factory.

### `:feature:onboarding`

Owns screens, view models, presentation mappings, and the coordinator.
Depends on domain values and UI infrastructure, never on data or composition.

### `:core:domain`

Pure Kotlin/JVM.
Owns flow, session, validation, option values, `BigDecimal` quantities, capacity, and weekly-hours parsing.
It has no Android, Compose, I/O, resource, or project dependency.

### `:core:data`

Android library because it reads bundled assets.
Owns assets, DTOs, lossless JSON reading, wire-ID mapping, the built-in definition, and the definition repository.
Depends only on `:core:domain` among project modules.

### `:core:designsystem`

Android library with Compose and Material 3.
Owns the design tokens, the theme that provides them, the artwork, and the components of the screens.
Does not depend on domain, data, or navigation.

### `:core:navigation`

Owns the navigation seam, the app-owned back-stack contract, and the Navigation 3 adapter.
Uses the stable Navigation 3 1.2.2 runtime and UI artifacts behind the seam.
Does not depend on feature, data, or domain.

### `:core:testtags`

Pure Kotlin/JVM.
Owns the iOS-compatible identifier strings.
Has no Android or Compose import.

## Dependency direction

- `:app` depends on `:composition`.
- `:composition` depends on `:feature:onboarding`, `:core:data`, `:core:domain`, and `:core:navigation`.
- `:feature:onboarding` depends on `:core:domain`, `:core:designsystem`, `:core:navigation`, and `:core:testtags`.
- `:core:data` depends on `:core:domain`.
- `:core:domain`, `:core:designsystem`, `:core:navigation`, and `:core:testtags` depend on no other project module.

## Configuration loading

1. The coordinator shows a loading screen.
2. Flow and product configuration load through a resource port.
3. `:core:data` reads `flow.json` and `config.json` losslessly into a `JsonElement` tree.
4. Mappers translate wire strings into closed domain values.
5. The flow validator checks completeness, uniqueness, lifecycle positions, and step prerequisites.
6. A single `OnboardingDefinition` reaches the feature.
7. Any loading, decoding, mapping, or validation failure replaces both sections with the built-in definition.

## Navigation and state

The coordinator owns flow state, screen identity, and navigation progress.
It talks to a `Router`-style seam with replace, push, pop-to-index, and a top-index callback.
The adapter owns the back stack; system Back and predictive back pop it and report the new top index.
Every callback carries a screen identity, and a callback from a screen no longer active is ignored.
Finish setup replaces the whole stack with completion, and Plan another week starts a fresh session at Welcome.
A ViewModel survives configuration change; process death loses the session because nothing is persisted.

## Configuration override

The debug source set reads standard Base64 text from the `routeready.flow` and `routeready.config` launch intent extras.
The text enters the real loading pipeline and cannot bypass validation.
The release source-set reader always returns nothing, and a release-APK check proves the reader is absent.

## Test architecture

- JUnit 6.1.3 on the JVM covers every product rule.
- AndroidX Test and Compose UI Test on an emulator cover screen behavior, the back-stack adapter, B15, B19, and configuration change.
- Maestro runs six YAML smoke flows on the debug APK.
- Android writes no native end-to-end journeys.
- The external shared Appium suite runs 16 shared journeys on the released debug APK.
- B19 claims ATF plus the B15 tests; truncation inspection and TalkBack are manual.

## Engineering constitution

1. Dependencies follow the declared module graph with no cycle or upward import.
2. `:core:domain` contains no Android, Compose, I/O, resource, persistence, navigation, or presentation dependency.
3. `:feature:onboarding` never imports `:core:data` or `:composition`.
4. `:app` owns lifecycle integration only and imports no feature implementation directly.
5. View models own screen state and intent methods, never navigation, coordinator, flow, session, or repository.
6. Flow progression is synchronous and independent of Android or asynchronous loading.
7. Raw wire identifiers and JSON vocabulary remain inside `:core:data` and its resources.
8. Validated domain quantities are value objects; fractional values use `BigDecimal` until the final floor.
9. Invalid product states are unrepresentable at construction.
10. Equipment requires transport, the summary requires every session value, and a transport change clears stale readiness.
11. Runtime dependencies are first-party only; test-only dependencies have a recorded decision and approval.
12. Test identifiers come from `:core:testtags`, and the root exposes them as resource IDs.
13. This repository contains no native end-to-end journey layer.

`scripts/check-boundaries.mjs` checks these boundaries with BOUND-1 to BOUND-6 and has a self-test.
