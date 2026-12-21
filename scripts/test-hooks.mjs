#!/usr/bin/env node
/**
 * Proves every Claude Code hook, setting, and guard rule against known-outcome scratch files.
 */

import {
  chmodSync,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { spawnSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const hooks = join(root, '.claude', 'hooks');
const guard = join(hooks, 'guard-bash.mjs');
const lintHook = join(hooks, 'lint-changed-file.mjs');
const stopHook = join(hooks, 'check-boundaries-on-stop.mjs');

let checks = 0;
let failures = 0;

function expect(description, condition, details = '') {
  checks += 1;
  if (!condition) {
    failures += 1;
    console.error(`FAIL: ${description}${details ? ` (${details})` : ''}`);
  }
}

function run(script, payload, environment = {}) {
  return spawnSync(process.execPath, [script], {
    input: JSON.stringify(payload),
    encoding: 'utf8',
    env: { ...process.env, ...environment },
  });
}

function hookOutput(result) {
  try {
    return JSON.parse(result.stdout).hookSpecificOutput;
  } catch {
    return null;
  }
}

const scratch = mkdtempSync(join(tmpdir(), 'routeready-hooks-'));

try {
  const settings = JSON.parse(
    readFileSync(join(root, '.claude', 'settings.json'), 'utf8'),
  );
  for (const [event, file] of [
    ['PreToolUse', 'guard-bash.mjs'],
    ['PostToolUse', 'lint-changed-file.mjs'],
    ['Stop', 'check-boundaries-on-stop.mjs'],
  ]) {
    const wired = JSON.stringify(settings.hooks?.[event] ?? null);
    expect(
      `settings wires ${event} to ${file}`,
      wired.includes(file) && existsSync(join(hooks, file)),
      wired,
    );
  }

  const sandbox = settings.sandbox ?? {};
  const network = sandbox.network ?? {};
  expect('sandbox is enabled', sandbox.enabled === true);
  expect('sandbox forbids unsandboxed retries', sandbox.allowUnsandboxedCommands === false);
  expect('sandbox availability is required', sandbox.failIfUnavailable === true);
  expect(
    'network hosts are the approved repositories',
    JSON.stringify(network.allowedDomains) ===
      JSON.stringify([
        'dl.google.com',
        'maven.google.com',
        'repo.maven.apache.org',
        'plugins.gradle.org',
        'services.gradle.org',
        'registry.npmjs.org',
      ]),
    JSON.stringify(network.allowedDomains),
  );
  expect('network allow list refuses unknown hosts', network.strictAllowlist === true);
  expect('local binding is allowed for local emulator tools', network.allowLocalBinding === true);
  expect(
    'the Gradle cache is the only workspace-external write exception',
    JSON.stringify(sandbox.filesystem?.allowWrite) === JSON.stringify(['~/.gradle']),
    JSON.stringify(sandbox.filesystem?.allowWrite),
  );
  expect(
    'only the emulator script is excluded from the sandbox',
    JSON.stringify(sandbox.excludedCommands) === JSON.stringify(['scripts/instrumented.sh *']),
    JSON.stringify(sandbox.excludedCommands),
  );
  expect(
    'local.properties reads are denied',
    settings.permissions?.deny?.includes('Read(./local.properties)') === true,
  );

  const guardSelfTest = spawnSync(process.execPath, [guard, '--self-test'], {
    encoding: 'utf8',
  });
  expect('the Bash guard self-test passes', guardSelfTest.status === 0, guardSelfTest.stderr);

  const chainedCommit = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: 'git status && git commit -m x' },
  });
  expect(
    'the guard denies a chained commit',
    hookOutput(chainedCommit)?.permissionDecision === 'deny',
    chainedCommit.stdout,
  );

  const onlineGradle = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: './gradlew test' },
  });
  expect(
    'the guard asks before online Gradle',
    hookOutput(onlineGradle)?.permissionDecision === 'ask',
    onlineGradle.stdout,
  );

  const offlineGradle = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: './gradlew --offline test' },
  });
  expect('the guard allows offline Gradle', offlineGradle.stdout === '', offlineGradle.stdout);

  const sdkManager = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: 'sdkmanager --list' },
  });
  expect(
    'the guard asks before sdkmanager',
    hookOutput(sdkManager)?.permissionDecision === 'ask',
    sdkManager.stdout,
  );

  const avdManager = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: 'avdmanager list avd' },
  });
  expect(
    'the guard asks before avdmanager',
    hookOutput(avdManager)?.permissionDecision === 'ask',
    avdManager.stdout,
  );

  const npmInstall = run(guard, {
    tool_name: 'Bash',
    tool_input: { command: 'npm install' },
  });
  expect(
    'the guard asks before npm installs',
    hookOutput(npmInstall)?.permissionDecision === 'ask',
    npmInstall.stdout,
  );

  const readTool = run(guard, {
    tool_name: 'Read',
    tool_input: { file_path: 'AGENTS.md' },
  });
  expect('the guard ignores tools other than Bash', readTool.stdout === '', readTool.stdout);

  const lintRoot = join(scratch, 'lint');
  mkdirSync(lintRoot, { recursive: true });
  const lintFile = join(lintRoot, 'Example.kt');
  const notes = join(lintRoot, 'notes.md');
  writeFileSync(lintFile, 'package example\n');
  writeFileSync(notes, 'not Kotlin\n');
  writeFileSync(
    join(lintRoot, 'gradlew'),
    '#!/bin/sh\necho "ktlint test failure" >&2\nexit 1\n',
  );
  chmodSync(join(lintRoot, 'gradlew'), 0o755);

  const violating = run(
    lintHook,
    { tool_name: 'Write', tool_input: { file_path: lintFile } },
    { CLAUDE_PROJECT_DIR: lintRoot },
  );
  expect(
    'a Kotlin violation returns the file to the agent',
    violating.status === 2 && violating.stderr.includes('ktlint violations'),
    `${violating.status}: ${violating.stderr}`,
  );

  writeFileSync(join(lintRoot, 'gradlew'), '#!/bin/sh\nexit 0\n');
  chmodSync(join(lintRoot, 'gradlew'), 0o755);
  const clean = run(
    lintHook,
    { tool_name: 'Write', tool_input: { file_path: lintFile } },
    { CLAUDE_PROJECT_DIR: lintRoot },
  );
  expect('a clean Kotlin file passes', clean.status === 0, clean.stderr);

  const nonKotlin = run(
    lintHook,
    { tool_name: 'Write', tool_input: { file_path: notes } },
    { CLAUDE_PROJECT_DIR: lintRoot },
  );
  expect('a non-Kotlin file is ignored', nonKotlin.status === 0);

  const missingRoot = join(scratch, 'missing');
  mkdirSync(missingRoot, { recursive: true });
  const missingFile = join(missingRoot, 'Example.kt');
  writeFileSync(missingFile, 'package example\n');
  const missing = run(
    lintHook,
    { tool_name: 'Write', tool_input: { file_path: missingFile } },
    { CLAUDE_PROJECT_DIR: missingRoot },
  );
  expect(
    'a missing Gradle wrapper is reported instead of passing silently',
    missing.status === 0 && hookOutput(missing)?.additionalContext?.includes('Gradle wrapper is missing') === true,
    missing.stdout,
  );

  const stopRoot = join(scratch, 'stop');
  mkdirSync(join(stopRoot, 'scripts'), { recursive: true });
  const stubGuard = join(stopRoot, 'scripts', 'check-boundaries.mjs');
  writeFileSync(
    stubGuard,
    "console.error('src/x.kt:1: error: [BOUND-1] stub violation');\nprocess.exit(1);\n",
  );
  const brokenStop = run(
    stopHook,
    { stop_hook_active: false },
    { CLAUDE_PROJECT_DIR: stopRoot },
  );
  expect(
    'a violated boundary blocks the stop',
    brokenStop.status === 2 && brokenStop.stderr.includes('[BOUND-1]'),
    brokenStop.stderr,
  );
  const activeStop = run(
    stopHook,
    { stop_hook_active: true },
    { CLAUDE_PROJECT_DIR: stopRoot },
  );
  expect('an already continuing stop is not blocked again', activeStop.status === 0);
  writeFileSync(stubGuard, "console.log('Architecture boundaries: OK');\nprocess.exit(0);\n");
  const cleanStop = run(
    stopHook,
    { stop_hook_active: false },
    { CLAUDE_PROJECT_DIR: stopRoot },
  );
  expect('a clean boundary guard lets the stop through', cleanStop.status === 0, cleanStop.stderr);
} finally {
  rmSync(scratch, { recursive: true, force: true });
}

if (failures > 0) {
  console.error(`Hook self-test failed: ${failures} of ${checks} checks.`);
  process.exitCode = 1;
} else {
  console.log(`Hook self-test passed: ${checks} checks.`);
}
