# Delivery

## Current scope

Block 0a provides the fast gate only.
The emulator job, one-screen smoke test, and prototype deletion belong to Block 0b.
The emulator job is not claimed until a real GitHub Actions run is green.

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

## CI artifact

The `block-0a-reports` artifact keeps `app/build/reports` and `app/build/test-results` for 14 days.
It contains JUnit XML, lint reports, and ktlint reports.
It does not contain an emulator result, Maestro result, or Allure report.

## Later delivery

Block 0b adds the API 36.1 Google APIs x86_64 emulator CI job, the one-screen instrumented smoke test, and deletion of the prototype archive.
API 37.0 is added as a second target after that job is green.
Block 5 adds the pinned Maestro CLI, `scripts/smoke.sh`, and the CI smoke step with JUnit output.
Block 8 adds the release workflow: tag-gated APK release, debug APK asset for the shared suite, provenance attestation, and Dependabot.
All action references remain pinned by full commit SHA when those workflows are added.

Allure reporting stays in `routeready-mobile-e2e`.
The Android repository does not install Appium, TestNG, Cucumber, or Allure.

## Local operation

Run `scripts/verify.sh` for the fast gate.
The first dependency sync is a separate online Gradle invocation with the same tasks; after it succeeds, the script always runs Gradle with `--offline`.
The development machine uses JDK 17 and Node 24.24.0.
The local Android SDK has `adb` and `emulator` installed but not on `PATH`; they are not needed for Block 0a.
