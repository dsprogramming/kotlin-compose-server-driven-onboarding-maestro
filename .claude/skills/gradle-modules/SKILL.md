---
name: gradle-modules
description: Load before editing build files, adding modules, changing convention plugins, or changing the dependency catalog.
---

# Gradle modules

The build uses Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0, a version catalog, and an included `build-logic` build.
`gradle/libs.versions.toml` is the single version catalog.
Every direct dependency is pinned there.

## Module layout

```text
:app
:composition
:core:domain       pure Kotlin/JVM
:core:data         Android library
:core:designsystem Android library, Compose
:core:navigation   Android library, Compose and Navigation 3
:core:testtags     pure Kotlin/JVM
:feature:onboarding Android library, Compose
build-logic        included build
```

There is no `:appium-tests` module.

## Convention plugins

- `routeready.android.application` sets compileSdk 37.2, targetSdk 37, minSdk 26, Java 17, lint warnings-as-errors, and JUnit Platform.
- `routeready.android.library` sets the shared Android library configuration.
- `routeready.android.application.compose` and `routeready.android.library.compose` add the Compose compiler and build feature.
- `routeready.kotlin.jvm` sets the Kotlin/JVM toolchain and JUnit Platform.

## Rules

- Use `compileSdk = 37`, `compileSdkMinor = 2`, `targetSdk = 37`, `minSdk = 26`.
- Use JDK 17; never add a JDK 25 daemon override here.
- Never add Hilt or KSP.
- Never add Appium, TestNG, Cucumber, or Allure to this Gradle build.
- Use `implementation(project(...))` only along the allowed graph.
- The feature never depends on data or composition.
- The pure modules stay Android-free.
- New dependency needs a recorded decision and the person's approval.
- Use `./gradlew --offline ...` after the first successful sync.
- A Gradle invocation without `--offline` needs the person's approval.

## Checks

```bash
node scripts/check-boundaries.mjs
node scripts/check-boundaries.mjs --self-test
./scripts/verify.sh
```
