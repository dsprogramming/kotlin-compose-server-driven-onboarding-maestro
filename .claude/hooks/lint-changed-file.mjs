#!/usr/bin/env node
/**
 * Runs the pinned ktlint checks for an edited Kotlin file through the repository wrapper.
 *
 * The hook uses --offline after the dependency sync and returns violations to the agent.
 * Missing wrapper or failed Gradle invocation is reported instead of passing silently.
 */

import { existsSync, readFileSync, statSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { isAbsolute, join, resolve } from 'node:path';

function readPayload() {
  try {
    return JSON.parse(readFileSync(0, 'utf8'));
  } catch {
    return null;
  }
}

function reportToAgent(message) {
  console.log(
    JSON.stringify({
      hookSpecificOutput: {
        hookEventName: 'PostToolUse',
        additionalContext: message,
      },
    }),
  );
}

function main() {
  const payload = readPayload();
  if (!payload) {
    return 0;
  }
  const rawPath = payload.tool_input?.file_path;
  if (typeof rawPath !== 'string' || !rawPath.endsWith('.kt')) {
    return 0;
  }
  const root = resolve(process.env.CLAUDE_PROJECT_DIR ?? process.cwd());
  const file = isAbsolute(rawPath) ? rawPath : resolve(root, rawPath);
  if (!existsSync(file) || !statSync(file).isFile()) {
    return 0;
  }
  const wrapper = join(root, process.platform === 'win32' ? 'gradlew.bat' : 'gradlew');
  if (!existsSync(wrapper)) {
    reportToAgent(
      'The Gradle wrapper is missing, so the edited Kotlin file was not linted with ktlint.',
    );
    return 0;
  }
  const command = process.platform === 'win32' ? wrapper : './gradlew';
  const result = spawnSync(command, ['--offline', '--quiet', 'ktlintCheck'], {
    cwd: root,
    encoding: 'utf8',
  });
  if (result.error) {
    reportToAgent(`ktlint could not run: ${result.error.message}`);
    return 0;
  }
  if (result.status !== 0) {
    const output = [result.stdout, result.stderr].filter(Boolean).join('\n').trim();
    process.stderr.write(
      `ktlint violations in ${file} — fix them before continuing:\n${output}\n`,
    );
    return 2;
  }
  return 0;
}

process.exitCode = main();
