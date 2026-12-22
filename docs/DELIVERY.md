# Delivery

## Current scope

Block 0a provides the fast gate.
Block 0b adds the emulator smoke job, the one-screen instrumented smoke test, and prototype deletion.
The emulator job is green in GitHub Actions run `50767504249`: the fast gate and emulator smoke both passed.

The GitHub repository is public and named `kotlin-compose-server-driven-onboarding-maestro`.
No GitHub write is performed by an agent.
The repository creation command is printed for the person after the local gate is green.
The preferred history is one branch and one pull request per block.

## Fast gate

`.github/workflows/ci.yml` runs on every push to `main`, every pull request, and manual dispatch.
It has one job, `fast-gate`, on `ubuntu-latest` with a 45-minute timeout.
Its steps are:

1. checkout with a full-SHA-pinned `actions/checkout`;
2. install Node from `.nvmrc` with a full-SHA-pinned `actions/setup-node`;
3. select the runner's JDK 17 through `JAVA_HOME_17_X64`;
4. print Java, Node, and Gradle versions;
5. run the approved online Gradle dependency sync;
6. run `scripts/verify.sh`, whose Gradle step is offline;
7. upload `app/build/reports` and `app/build/test-results` whatever the result.

The workflow calls the repository script, so the local and CI definitions of green come from the same command.
`scripts/verify.sh` runs the hook self-test, boundary self-test and check, ktlint, Android Lint with warnings as errors, JVM tests, and debug and release builds.

The workflow selects the JDK 17 supplied by the `ubuntu-latest` runner image.
If the runner image removes that variable, the job fails clearly instead of running on another JDK.

## Emulator smoke job

The `emulator-smoke` job needs the fast gate and runs on `ubuntu-latest` with a 60-minute timeout.
It selects JDK 17 and Node, enables KVM, and builds the debug and `androidTest` APKs from the approved Gradle repositories.
`actions/cache` v6.1.0 caches the AVD files; the first run creates and snapshots the AVD, and later runs reuse it.
`ReactiveCircus/android-emulator-runner` v2.38.0 starts API 36.1 with the `google_apis` target and `x86_64` architecture.
The job runs `./scripts/instrumented.sh` on the running emulator, which executes the connected debug test.
The connected test uses normal Gradle resolution because AGP's connected-test work-action jars are not part of the offline fast-gate configuration.
Only `scripts/verify.sh` is forced to run Gradle with `--offline`.
It uploads `app/build/reports/androidTests`, `app/build/outputs/androidTest-results`, and any failure screenshot/logcat from `build/emulator-artifacts` as `emulator-smoke-reports` whatever the result.
The action pins are verified against their official release tags in [PLAN.md](PLAN.md).

## CI artifact

The `block-0a-reports` artifact keeps `app/build/reports` and `app/build/test-results` for 14 days.
It contains JUnit XML, lint reports, and ktlint reports.
It does not contain an emulator result, Maestro result, or Allure report.
Emulator results use the separate `emulator-smoke-reports` artifact.

## Later delivery

API 37.0 is added as a second target after that job is green.
Block 5 adds the pinned Maestro CLI, `scripts/smoke.sh`, and the CI Maestro step with JUnit output beside the connected tests.
Block 8 adds a tag-triggered `release` job that needs both CI jobs.
The fast gate publishes the debug APK and debug-signed release APK as artifacts for 14 days.
The release job downloads both APKs, attests their build provenance, verifies the attestation, and publishes both assets in a GitHub release.
Release notes come from the matching `CHANGELOG.md` section through `scripts/release-notes.sh`.
The release APK uses the debug signing key and is a demo artifact, not a production-signed distribution.
Dependabot checks `github-actions` and `gradle` weekly.
All action references remain pinned by full commit SHA.

Allure reporting stays in `routeready-mobile-e2e`.
The Android repository does not install Appium, TestNG, Cucumber, or Allure.

## Local operation

Run `scripts/verify.sh` for the fast gate.
The first dependency sync is a separate online Gradle invocation with the same tasks; after it succeeds, the script always runs Gradle with `--offline`.
The development machine uses JDK 17 and Node 24.24.0.
The local Android SDK has `adb` and `emulator` installed but not on `PATH`; `scripts/instrumented.sh` finds `adb` through the SDK environment or its macOS fallback.
