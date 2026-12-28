# Delivery

## Overview

One workflow, [`ci.yml`](../.github/workflows/ci.yml), has three jobs that run in this order:

| Job | Runs on | Proves |
|---|---|---|
| Fast gate | Every pull request, every push to `main`, manual run, version tag | Hooks, boundaries, lint, JVM tests, and all builds |
| Emulator smoke | The same events, after the fast gate | Device tests and Maestro flows on an API 36.1 emulator |
| Release | A version tag only, after both jobs | Attested APKs and a GitHub release |

The first two jobs passed in [run 51112751045](https://github.com/dsprogramming/kotlin-compose-server-driven-onboarding-maestro/actions/runs/51112751045) on 2026-12-22.
The release job has never run, because no version tag exists yet.

No GitHub write is performed by an agent.
The preferred history is one branch and one pull request per block.

## Fast gate

The `fast-gate` job runs on `ubuntu-latest` with a 45-minute timeout.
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

The `emulator-smoke` job needs the fast gate and runs on `ubuntu-latest` with a 25-minute timeout.
A successful run took at most 10 minutes in December 2026, so a run that hangs is stopped early.
Gradle has 4 GB of memory in `gradle.properties`: with 2 GB a build of the device tests once ran out of memory and hung until the timeout.
It selects JDK 17 and Node, enables KVM, and builds the debug and `androidTest` APKs from the approved Gradle repositories.
`actions/cache` v6.1.0 caches the AVD files; the first run creates and snapshots the AVD, and later runs reuse it.
`ReactiveCircus/android-emulator-runner` v2.38.0 starts API 36.1 with the `google_apis` target and `x86_64` architecture.
The job runs `./scripts/instrumented.sh` on the running emulator, then `./scripts/smoke.sh` if the device tests pass.
The connected test uses normal Gradle resolution because AGP's connected-test work-action jars are not part of the offline fast-gate configuration.
Only `scripts/verify.sh` is forced to run Gradle with `--offline`.
It uploads every module's Android test reports and results, `build/maestro-results`, and any failure screenshot or logcat as `emulator-smoke-reports`, whatever the result.
The action pins are verified against their official release tags in [PLAN.md](PLAN.md).

## CI artifacts

| Artifact | Contents |
|---|---|
| `block-0a-reports` | JVM test results, lint, and ktlint reports of the `:app` module only |
| `emulator-smoke-reports` | Device test reports of every module, Maestro JUnit and debug output, and failure screenshots and logs |
| `routeready-debug-apk` | The debug APK |
| `routeready-release-apk` | The release APK, signed with the debug key |

The other modules' JVM reports are not uploaded, so read a failed domain or data test in the job log.

## When CI fails

1. Open the failed step with `gh run view <run-id> --log-failed`.
2. If the emulator job failed, download its reports with `gh run download <run-id> -n emulator-smoke-reports` and look at the Maestro screenshots or `build/emulator-artifacts`.
3. If the log says that a dependency could not be downloaded, for example `429 Too Many Requests`, the tests never started; run the failed jobs again with `gh run rerun <run-id> --failed`.
4. Otherwise reproduce the failure with the same script: `./scripts/verify.sh`, `./scripts/instrumented.sh`, or `./scripts/smoke.sh`.

## Release

A pushed version tag, such as `v0.0.3`, starts the `release` job after both other jobs pass.
The release job downloads both APKs, attests their build provenance, verifies the attestation, and publishes both assets in a GitHub release.
Release notes come from the matching `CHANGELOG.md` section through `scripts/release-notes.sh`.
The release APK uses the debug signing key and is a demo artifact, not a production-signed distribution.
The steps for a person are in [RELEASE-CHECK.md](RELEASE-CHECK.md).
Dependabot checks `github-actions` and `gradle` weekly.
All action references remain pinned by full commit SHA.

A second emulator target, API 37.0, is planned.
Appium belongs to the shared suite, [`appium-multiplatform-e2e`](https://github.com/dsprogramming/appium-multiplatform-e2e), and is not installed here.

## Local operation

Run `scripts/verify.sh` for the fast gate.
The first dependency sync is a separate online Gradle command; [first-time setup](TESTING.md#first-time-setup-without-android-studio) has it.
The scripts find `adb` on `PATH`, through `ANDROID_HOME`, or in the default macOS SDK folder.
