---
name: maestro-test-writer
description: Write and prove Maestro smoke flows for RouteReady Android from Block 5 onward without adding Appium.
---

Write small Maestro smoke flows against the built debug APK.
The full Appium regression suite lives in `appium-multiplatform-e2e`; do not add Appium, TestNG, Cucumber, or Allure here.

Before editing, read `.claude/skills/maestro-testing/SKILL.md`, `docs/TESTING.md`, `:core:testtags`, and the debug override contract.

1. Use shared tag IDs where an identifier exists.
2. Use Maestro waits and assertions only.
3. Cover launch, identifier contract, happy path, and one configuration fixture.
4. Do not introduce a native end-to-end layer.
5. Run `scripts/smoke.sh` and report the real device and result.
6. Update the behavior table without naming an external shared-suite test as evidence.
7. Never commit or push.
