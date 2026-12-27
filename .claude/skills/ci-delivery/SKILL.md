---
name: ci-delivery
description: Load before changing GitHub Actions, reports, or release delivery.
---

# CI and delivery

The workflows call the repository scripts, so a green CI run means the same thing as the local fast gate.
Decision D13 and `docs/DELIVERY.md` are authoritative.

## Fast gate

- `ci.yml` runs on pushes to main, pull requests, and manual dispatch.
- The job is `fast-gate` on `ubuntu-latest`.
- It selects the runner JDK 17 from `JAVA_HOME_17_X64`.
- It installs Node from `.nvmrc`.
- It runs the approved online Gradle dependency sync, then `scripts/verify.sh`, which is offline.
- It uploads report artifacts whatever the result.

## Action policy

Pin every action by full commit SHA with a version comment.
The current pins are `actions/checkout` v7, `actions/setup-node` v6, `actions/upload-artifact` v7, `actions/cache` v6.1.0, and `ReactiveCircus/android-emulator-runner` v2.38.0.
Their commit SHAs were checked against the official tags on 2026-12-21.
Resolve and record any new pin from its official release before adding it.

## Later blocks

- Block 0b adds the API 36.1 Google APIs x86_64 emulator job with KVM and a cached AVD, the one-screen instrumented test, and prototype deletion.
- Block 5 adds pinned Maestro CLI, flows, `scripts/smoke.sh`, and JUnit output.
- Block 8 adds the tag release, debug APK asset, provenance attestation, and Dependabot.

Do not claim an emulator job is working until a real GitHub Actions run is green.
Never commit, push, tag, dispatch, or make a GitHub change from an agent session; print the exact command for the person.
The reports of the shared Appium suite belong in `appium-multiplatform-e2e`, not this repository.
