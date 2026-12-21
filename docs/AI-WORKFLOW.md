# AI-assisted development workflow

RouteReady includes an agent-neutral repository contract in `AGENTS.md`, a checked-in Claude Code workspace under `.claude/`, and `CLAUDE.md`, which imports the shared rules.
These files configure development assistance only.
The app contains no AI model, SDK, or API key.

## 1. Instructions and skills

`AGENTS.md` holds the rules that survive one session.
`CLAUDE.md` imports it and adds only Claude-specific wiring.
Six skills under `.claude/skills/` are loaded when relevant:

| Skill | Trigger |
|---|---|
| `architecture-rules` | Creating or moving Kotlin types, changing imports, or altering ownership. |
| `gradle-modules` | Editing build files, adding modules, or changing convention plugins. |
| `kotlin-testing-style` | Writing JVM unit tests. |
| `compose-ui-testing` | Writing Compose or instrumented tests and test tags. |
| `maestro-testing` | Writing Maestro smoke flows from Block 5 onward. |
| `ci-delivery` | Changing workflows, reports, or release delivery. |

Appium is not a local skill.
The shared Appium suite's contract is in `docs/TESTING.md`.

## 2. Agents

Reporting agents never edit:

- `architecture-guard` checks module direction, boundaries, and product invariants.
- `decision-auditor` compares a proposal with recorded decisions and deferred triggers.
- `parity-auditor` compares the Android behavior table with iOS `v0.0.2`.

Writing agents:

- `unit-test-writer` writes JUnit Jupiter tests.
- `compose-test-writer` writes Compose UI and instrumented tests.
- `maestro-test-writer` writes Maestro smoke flows and their fixtures.

There is no `appium-test-writer` agent in this repository.

## 3. Commands

The eight commands under `.claude/commands/` are:

- `/status`
- `/next-block`
- `/start-block N`
- `/check-dod N`
- `/finish-block N`
- `/check-parity`
- `/fix-review`
- `/release-check`

Commands inspect Git, files, tests, and checklists rather than trusting conversational memory.
They never commit, push, or make GitHub changes.
`/finish-block` prints one ready-to-paste commit command with a single ANSI-C quoted `-m`.

## 4. Hooks

`.claude/settings.json` wires three hooks.
The Bash guard runs before a command and reads the whole command line:

- it denies commits, pushes, history rewrites, skipped hooks, network clients, one-line network scripts, secret reads, GitHub writes, package publishing, and privilege escalation;
- it denies reads of `local.properties` and signing material;
- it asks before Gradle without `--offline`, Gradle with `--refresh-dependencies`, `sdkmanager`, `avdmanager`, and npm installs, updates, or registry queries;
- it does not ask before every Gradle invocation.

The PostToolUse hook runs ktlint through `./gradlew --offline --quiet ktlintCheck` for an edited `.kt` file.
A missing wrapper or failed lint invocation is reported rather than passing silently.
The Stop hook runs `scripts/check-boundaries.mjs` before a task ends.

`node scripts/test-hooks.mjs` proves the settings, sandbox policy, all guard rules, the lint hook, and the stop hook.
It runs first in `scripts/verify.sh`.
The Bash guard also has its own `--self-test`.

## 5. Permissions and sandbox

The shared Claude settings use:

- sandbox `enabled: true`;
- `allowUnsandboxedCommands: false`;
- `failIfUnavailable: true`;
- `scripts/instrumented.sh *` in `excludedCommands`, because the local emulator and adb need local ports and long-running processes outside the sandbox;
- strict network allow list: `dl.google.com`, `maven.google.com`, `repo.maven.apache.org`, `plugins.gradle.org`, `services.gradle.org`, and `registry.npmjs.org`.

The only additional writable root is `~/.gradle`, because Gradle needs its cache under workspace-write.
No Android SDK or home-directory write root is granted for the fast gate.
The hooks and permissions run only in Claude Code; under another agent, run the scripts yourself.

The DeepSeek Harness session has its own permission policy, separate from `.claude/settings.json`.
That profile also adds the user's Gradle cache directory to `additionalWritableRoots` and retains `workspace-write` and approval `ask`.
The DSH user confirmed that change in the active desktop profile.

Block 0b excludes `scripts/instrumented.sh *` from the Claude sandbox for that reason, while `scripts/verify.sh` remains inside it.
`scripts/smoke.sh`, when Block 5 adds it, needs its own recorded exception before use.

## 6. Scripts

| Script | Purpose |
|---|---|
| `node scripts/test-hooks.mjs` | Hook and settings self-test. |
| `node scripts/check-boundaries.mjs --self-test` | Prove every boundary rule class is detected. |
| `node scripts/check-boundaries.mjs` | Check the real module source. |
| `scripts/verify.sh` | Offline fast gate: hooks, boundaries, ktlint, Android Lint, JVM tests, debug and release builds. |

`scripts/verify.sh` runs Gradle with `--offline` after the first successful dependency sync.
The local first sync was performed on 2026-12-21 with explicit approval for the approved repositories.
CI has an explicit online dependency sync before calling the offline gate.

`scripts/instrumented.sh` arrives with the emulator adapter block.
`scripts/smoke.sh` arrives in Block 5 with the pinned Maestro CLI.
There is no `scripts/e2e.sh`; the shared Appium repository owns its runner.
