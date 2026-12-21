# CLAUDE.md — RouteReady for Android

The rules for every agent live in AGENTS.md, imported here so Claude Code and other tools read one source:

@AGENTS.md

## Claude workspace

This section adds what exists only in Claude Code.

- Commands: `/status`, `/next-block`, `/start-block N`, `/check-dod N`, `/finish-block N`, `/check-parity`, `/fix-review`, and `/release-check`.
- Reporting agents: `architecture-guard`, `decision-auditor`, and `parity-auditor`.
- Writing agents: `unit-test-writer`, `compose-test-writer`, and `maestro-test-writer`.
- Skills: `architecture-rules`, `gradle-modules`, `kotlin-testing-style`, `compose-ui-testing`, `maestro-testing`, and `ci-delivery`.
- `PreToolUse` hook: `guard-bash.mjs` refuses commits, pushes, history rewrites, secret reads, network clients, and GitHub writes anywhere in a command chain.
- The Bash guard asks before a Gradle command without `--offline`, a Gradle command using `--refresh-dependencies`, `sdkmanager`, `avdmanager`, or an npm install, update, or registry query.
- It does not ask before every ordinary Gradle invocation.
- After the first successful dependency sync, `scripts/verify.sh` runs Gradle with `--offline`.
- `PostToolUse` hook: `lint-changed-file.mjs` applies ktlint and checks an edited Kotlin file, and reports missing lint tooling rather than passing silently.
- `Stop` hook: `check-boundaries-on-stop.mjs` runs the cross-file architecture guard before a task ends.
- `node scripts/test-hooks.mjs` proves every hook and guard rule against scratch files.
- The hook test runs first in `scripts/verify.sh`.
- Permissions deny commits, pushes, destructive Git, privilege escalation, network clients, web fetches and searches, secret reads, and signing-material reads.
- The shared settings hold the sandbox switches, write exceptions, host allow list, and hook wiring.
- Hooks and permissions run only inside Claude Code; under another agent, `scripts/verify.sh` remains the binding gate.
- Appium lives in the shared repository, so this workspace has no `appium-testing` skill and no `appium-test-writer` agent.
