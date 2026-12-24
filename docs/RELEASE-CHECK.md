# Release check

Use this checklist for every version tag.
The first one is `v0.0.3`.

- [ ] Merge the open PRs into `main` and wait for the fast gate and emulator smoke on the final `main` commit.
- [ ] Run `./scripts/verify.sh` locally and confirm the release APK passes the override check.
- [ ] Run `./scripts/instrumented.sh` and `./scripts/smoke.sh` on a running API 36.1 emulator.
- [ ] Confirm `versionName` and `versionCode` match the intended tag.
- [ ] Confirm the matching `CHANGELOG.md` section has no unfinished wording and carries the date of the tag.
- [ ] Push the version tag and wait for the fast gate, emulator smoke, and release job to pass.
- [ ] Confirm the GitHub release contains `app-release.apk` and `app-debug.apk`.
- [ ] Verify provenance with `gh attestation verify app-release.apk --repo dsprogramming/kotlin-compose-server-driven-onboarding-maestro`.
- [ ] Install the release APK and complete the six-step flow to the completion screen.
- [ ] Confirm the debug APK is attached for the shared Appium suite.
- [ ] Review [THREAT-MODEL.md](THREAT-MODEL.md) and [REVIEW-TODO.md](REVIEW-TODO.md).
