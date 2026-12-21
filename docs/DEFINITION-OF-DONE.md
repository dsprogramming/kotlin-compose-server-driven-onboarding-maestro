# Definition of Done

This document records the acceptance criteria for each block before its work starts.
Block 0a is defined here first; later block checklists are added before those blocks begin.

## Global criteria

- [ ] All code, comments, identifiers, documentation, and commit messages are in English.
- [ ] Markdown, comments, and commit messages put one sentence per line and never break a line inside a sentence.
- [ ] The change follows the recorded decisions and the module boundaries in `AGENTS.md`.
- [ ] No secret, keystore, signing material, `local.properties`, or local user state is read, printed, or committed.
- [ ] No dependency is added without a recorded decision and the person's approval.
- [ ] Runtime dependencies remain limited to AndroidX, Compose, Kotlin, and kotlinx.
- [ ] Documentation changes land in the same change as the behavior or contract they describe.
- [ ] Changed behavior updates its row in `docs/TESTING.md`; planned evidence is never shown as current evidence.
- [ ] The relevant checks have a real run whose output can be shown.
- [ ] A block is not called green, complete, or working while any required check has not run.
- [ ] No agent runs `git commit`, `git push`, or a history-rewriting command.
- [ ] The agent prints one ready-to-paste commit command with a single ANSI-C quoted `-m` and no AI attribution.
- [ ] Every GitHub change is printed as one command per change for the person to run.

## Block 0a — Foundation

### Repository and policy

- [ ] Git is initialized in the project folder.
- [ ] `.gitignore` excludes `PORTING-BRIEF.md`, `local.properties`, `.gradle/`, `.kotlin/`, build output, `.idea/` except shared run configurations, signing material, prototype output, and Maestro, Appium, and Allure output.
- [ ] `PORTING-BRIEF.md` is unchanged, ignored, and untracked.
- [ ] The current prototype sources, manifest, and resources are moved from `app/src/main/**` into an ignored `prototype/` folder outside the Gradle build.
- [ ] The prototype is not committed, compiled, or extended in Block 0a.
- [ ] The generated `gradle/gradle-daemon-jvm.properties` that requests JDK 25 is removed or regenerated for JDK 17.
- [ ] No product screen, hard-coded flow, configuration rule, or estimate exists in the new modules.

### Toolchain and dependencies

- [ ] The Gradle wrapper is pinned and verified against the official compatibility matrix.
- [ ] `gradle/libs.versions.toml` pins every direct build, runtime, and test dependency with no floating range.
- [ ] Every candidate version is checked against its official source before pinning.
- [ ] `docs/PLAN.md` records the official source and verification date for each version claim.
- [ ] AGP, Gradle, Kotlin, Compose BOM, AndroidX Test, JUnit, navigation, ktlint, and the Android SDK levels form a verified compatible set.
- [ ] `compileSdk 37.2`, `targetSdk 37`, `minSdk 26`, and the JDK 17 toolchain are configured centrally.
- [ ] Manual composition in `:composition` is used; Hilt and KSP are absent.
- [ ] Dependencies follow the accepted runtime and test-source-set rules.
- [ ] Appium, TestNG, Cucumber, Allure, and Maestro dependencies are absent from the Gradle build.
- [ ] The Maestro CLI is not installed or pinned until Block 5.

### Build and modules

- [ ] `build-logic` is an included build with convention plugins for the Android application, Android libraries, Compose, and pure JVM libraries.
- [ ] The empty modules are `:app`, `:composition`, `:core:domain`, `:core:data`, `:core:designsystem`, `:core:navigation`, `:core:testtags`, and `:feature:onboarding`.
- [ ] There is no `:appium-tests` module.
- [ ] `:core:domain` and `:core:testtags` are pure Kotlin/JVM modules.
- [ ] The dependency edges match `AGENTS.md` and Gradle enforces them at compile time.
- [ ] The minimal manifest sets `allowBackup="false"` and declares no `INTERNET` permission.
- [ ] A JVM test asserts no `INTERNET` permission, `allowBackup="false"`, and that the only exported activity is the launcher activity.
- [ ] The Gradle test tasks resolve and pass without claiming product-test coverage that does not exist yet.
- [ ] The Android Lint configuration treats warnings as errors.
- [ ] Debug and release application builds succeed.

### Boundary guard and hooks

- [ ] `scripts/check-boundaries.mjs` enforces module direction, domain purity, raw-wire containment, view-model ownership, and lifecycle-only `:app` code.
- [ ] `node scripts/check-boundaries.mjs --self-test` proves that each forbidden rule class is detected and a clean tree passes.
- [ ] The real boundary check passes with no findings.
- [ ] The guard has no rule for a nonexistent `:appium-tests` module.
- [ ] `.claude/settings.json` wires the Bash guard, changed-file Kotlin lint hook, and stop-time boundary hook.
- [ ] The Bash guard refuses commits, pushes, history rewrites, secret reads, network clients, and GitHub writes, including chained and wrapped forms.
- [ ] The Bash guard asks before a Gradle command without `--offline`, a command using `--refresh-dependencies`, `sdkmanager`, `avdmanager`, or an npm install, update, or registry query.
- [ ] The Bash guard does not ask before every ordinary Gradle invocation.
- [ ] The Kotlin lint hook checks an edited `.kt` file and reports missing lint tooling instead of passing silently.
- [ ] The stop hook blocks on a violated boundary and returns only when the guard passes.
- [ ] `node scripts/test-hooks.mjs` proves every hook, setting, and guard rule with a known-outcome scratch tree.

### Scripts and fast CI gate

- [ ] `scripts/verify.sh` runs the hook self-test, boundary self-test and check, Android Lint, ktlint, JVM test tasks, debug build, and release build.
- [ ] After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
- [ ] `scripts/verify.sh` exits successfully in a local run whose output is shown.
- [ ] `.github/workflows/ci.yml` runs `scripts/verify.sh` on push to `main`, pull requests, and manual dispatch.
- [ ] Workflow actions are pinned to full commit SHAs with a version comment and checked against official releases.
- [ ] The fast-gate job is green in a real GitHub Actions run on the pushed commit before Block 0a is called complete.
- [ ] The release-APK override check is not faked before the override exists; it lands with that feature in its recorded block.

### Documentation and AI workspace

- [ ] `AGENTS.md` and `CLAUDE.md` exist and agree with the accepted decisions.
- [ ] `README.md`, `docs/README.md`, `docs/PLAN.md`, `docs/ARCHITECTURE.md`, `docs/CONFIGURATION.md`, `docs/TYPE-GRAPH.md`, `docs/TESTING.md`, `docs/AI-WORKFLOW.md`, and `docs/DELIVERY.md` agree with the brief and its section 16.
- [ ] The documentation records no `:appium-tests` module and no Appium, TestNG, Cucumber, or Allure dependency in this repository.
- [ ] The 15 shared-suite journeys are marked as planned for roadmap milestone M2 and are not claimed as current evidence.
- [ ] B19 claims Accessibility Test Framework coverage plus the B15 font-scale and display-size tests.
- [ ] Truncation inspection and TalkBack spoken output are recorded as manual checks.
- [ ] `docs/PLAN.md` records the chosen specification wording, manual composition, navigation choice and source, ktlint, version numbering, repository name, and emulator image.
- [ ] `docs/PLAN.md` resolves every accepted contradiction between the brief, section 16, drafts, prototype, roadmap, and iOS `v0.0.2`.
- [ ] `docs/PLAN.md` records the deferral of `spec.lock`, `docs/behavior-coverage.json`, the identifier parity check, and fixture checksums with the `routeready-spec` 1.0.0 trigger.
- [ ] The six skills are `architecture-rules`, `gradle-modules`, `kotlin-testing-style`, `compose-ui-testing`, `maestro-testing`, and `ci-delivery`.
- [ ] The reporting agents are `architecture-guard`, `decision-auditor`, and `parity-auditor`; the writing agents are `unit-test-writer`, `compose-test-writer`, and `maestro-test-writer`.
- [ ] The eight commands are present under `.claude/commands/`.
- [ ] No local Appium skill, agent, module, or dependency remains.

### Handoff

- [ ] No commit or push is executed.
- [ ] The single ready-to-paste commit command is printed only after the local gate passes.
- [ ] The repository creation command is printed after the local gate is green, for the person to run.
- [ ] No emulator or Maestro result is claimed in Block 0a.
- [ ] Block 0b starts only after Block 0a is accepted, and only after its own Definition of Done is recorded.
