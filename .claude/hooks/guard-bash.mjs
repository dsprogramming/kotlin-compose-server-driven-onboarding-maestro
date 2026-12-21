#!/usr/bin/env node
/**
 * PreToolUse guard for Bash.
 *
 * The permission list in settings.json matches command prefixes only.
 * This hook reads the whole command line and refuses forbidden commands in chains and wrappers.
 * It asks the person before Gradle dependency resolution, SDK management, or npm registry access.
 */

import { readFileSync } from 'node:fs';

const START = String.raw`(?:^|[;&|(\`{]|\$\(|\b(?:bash|sh|zsh)\s+-c\s+['"])\s*`;
const WRAPPERS = String.raw`(?:(?:env(?:\s+-\S+)*(?:\s+\w+=\S*)*|command|exec|nohup|time|xargs(?:\s+-\S+)*)\s+)*`;
const GIT = `${START}${WRAPPERS}${String.raw`git(?:\s+(?:-C|-c)\s+\S+|\s+--?[\w-]+(?:=\S+)?)*\s+`}`;
const PACKAGE_MANAGER = `${START}${WRAPPERS}${String.raw`(?:npm|pnpm|yarn|bun)(?:\s+--?[\w-]+(?:=\S+)?)*\s+`}`;
const PACKAGE_RUNNER = `${START}${WRAPPERS}${String.raw`(?:npx|pnpx|bunx)\b`}`;

const RULES = [
  {
    name: 'commit',
    decision: 'deny',
    pattern: new RegExp(`${GIT}commit(?![\\w-])`),
    reason: 'A person commits by hand: print the ready-to-paste commit command instead.',
  },
  {
    name: 'push',
    decision: 'deny',
    pattern: new RegExp(`${GIT}push(?![\\w-])`),
    reason: 'A person pushes by hand: nothing leaves this machine from an agent session.',
  },
  {
    name: 'history',
    decision: 'deny',
    pattern: new RegExp(
      `${GIT}(?:reset\\s+--hard|clean\\s+-\\w*f|rebase|filter-branch|filter-repo|update-ref|branch\\s+-D|stash\\s+(?:drop|clear)|checkout\\s+--\\s+\\.|restore\\s+(?:--staged\\s+)?\\.(?:\\s|$))`,
    ),
    reason: 'This rewrites history or discards work. Ask the person to run it explicitly.',
  },
  {
    name: 'skip-hooks',
    decision: 'deny',
    pattern: /\s--no-verify\b/,
    reason: 'Git hooks are never skipped.',
  },
  {
    name: 'network',
    decision: 'deny',
    pattern: new RegExp(
      `${START}${WRAPPERS}${String.raw`(?:curl|wget|nc|ncat|netcat|telnet|ssh|scp|sftp|ftp|rsync)\b`}`,
    ),
    reason: 'Network clients are not run from an agent session; use an approved repository command.',
  },
  {
    name: 'network-script',
    decision: 'deny',
    pattern:
      /\b(?:python3?|ruby|perl|node)\b[^;&|]*\s-[ce]\b[^;&|]*(?:urllib|http\.client|socket|requests|fetch\(|Net::HTTP|LWP|https?:\/\/)/,
    reason: 'A one-line script may not open a network connection.',
  },
  {
    name: 'secrets',
    decision: 'deny',
    pattern:
      /(?:^|[\s'"=/])(?:\.env(?!\.example\b)(?:\.[\w-]+)?|\.netrc|local\.properties|[\w.-]+\.(?:p8|p12|pem|key|jks|keystore))(?=$|[\s'";|&)])|(?:~|\$HOME|\$\{HOME\})\/\.(?:ssh|aws|gnupg)\b|\/\.(?:ssh|aws|gnupg)\//,
    reason: 'Secrets, signing material, and local.properties are never read, copied, or printed.',
  },
  {
    name: 'github-write',
    decision: 'deny',
    pattern: new RegExp(
      `${START}${WRAPPERS}${String.raw`gh\s+(?:\S+\s+(?:create|edit|merge|close|reopen|delete|comment|review|ready|lock|upload)\b|api\b[^;&|]*(?:-X|--method)\s*(?:POST|PATCH|PUT|DELETE))`}`,
      'i',
    ),
    reason: 'The person makes every GitHub change; print the exact command instead.',
  },
  {
    name: 'sudo',
    decision: 'deny',
    pattern: new RegExp(`${START}${WRAPPERS}sudo\\b`),
    reason: 'No privilege escalation in this project.',
  },
  {
    name: 'publish',
    decision: 'deny',
    pattern: new RegExp(`${PACKAGE_MANAGER}(?:publish|unpublish)(?![\\w-])`),
    reason: 'Publishing a package is the person\'s action; print the exact command instead.',
  },
  {
    name: 'package-install',
    decision: 'ask',
    pattern: new RegExp(
      `${PACKAGE_MANAGER}(?:install|i|ci|add|remove|rm|uninstall|update|upgrade|up|exec|dlx|x|create|view|info|audit|outdated|search|login|logout|token|owner|access|ping|whoami)(?![\\w-])|${PACKAGE_RUNNER}|${START}${WRAPPERS}${String.raw`corepack\b`}|${START}${WRAPPERS}${String.raw`(?:pnpm|yarn|bun)(?=\s|$)`}`,
    ),
    reason: 'The package manager is a network path and needs the person\'s approval.',
  },
];

function splitSegments(command) {
  return command.split(/\s*(?:&&|\|\||;|\n|\|)\s*/).filter(Boolean);
}

function gradleNeedsNetwork(command) {
  return splitSegments(command).some((segment) => {
    if (!/\bgradlew\b/.test(segment)) {
      return false;
    }
    return !/\s--offline(?:\s|$)/.test(segment) || /\s--refresh-dependencies(?:\s|$)/.test(segment);
  });
}

function sdkToolNeedsApproval(command) {
  return /(?:^|[\s;&|(\`{])(?:[^\s;&|]*\/)?(?:sdkmanager|avdmanager)\b/.test(command);
}

export function refusal(command) {
  if (gradleNeedsNetwork(command)) {
    return {
      name: 'gradle-network',
      decision: 'ask',
      reason:
        'Gradle may resolve dependencies over the network. Run with --offline after the first sync, or ask the person to approve this download.',
    };
  }
  if (sdkToolNeedsApproval(command)) {
    return {
      name: 'sdk-tool',
      decision: 'ask',
      reason: 'sdkmanager and avdmanager may download SDK packages and need the person\'s approval.',
    };
  }
  for (const rule of RULES) {
    if (rule.pattern.test(command)) {
      return rule;
    }
  }
  return null;
}

function readPayload() {
  try {
    return JSON.parse(readFileSync(0, 'utf8'));
  } catch {
    return null;
  }
}

function main() {
  const payload = readPayload();
  if (!payload || payload.tool_name !== 'Bash') {
    return 0;
  }
  const command = typeof payload.tool_input?.command === 'string' ? payload.tool_input.command : '';
  const blocked = refusal(command);
  if (blocked === null) {
    return 0;
  }
  console.log(
    JSON.stringify({
      hookSpecificOutput: {
        hookEventName: 'PreToolUse',
        permissionDecision: blocked.decision,
        permissionDecisionReason: `guard-bash [${blocked.name}]: ${blocked.reason}`,
      },
    }),
  );
  return 0;
}

function selfTest() {
  const failures = [];
  const cases = [
    ['deny', 'commit', "git commit -m 'Add the scaffold'"],
    ['deny', 'commit', 'git status && git commit -m x'],
    ['deny', 'commit', "bash -c 'git commit -m x'"],
    ['deny', 'commit', 'git -C . commit -m x'],
    ['deny', 'commit', 'env GIT_AUTHOR_NAME=x git commit -m x'],
    ['deny', 'commit', 'echo $(git commit -m x)'],
    ['deny', 'push', 'git push'],
    ['deny', 'push', 'git push origin main'],
    ['deny', 'history', 'git reset --hard HEAD~1'],
    ['deny', 'history', 'git clean -fdx'],
    ['deny', 'history', 'git rebase -i main'],
    ['deny', 'history', 'git checkout -- .'],
    ['deny', 'history', 'git restore .'],
    ['deny', 'skip-hooks', 'git merge feature --no-verify'],
    ['deny', 'network', 'curl https://example.com'],
    ['deny', 'network', 'npm run build && wget https://example.com/x'],
    ['deny', 'network-script', "node -e 'fetch(\"https://example.com\")'"],
    ['deny', 'network-script', "python3 -c 'import urllib.request'"],
    ['deny', 'secrets', 'cat .env'],
    ['deny', 'secrets', 'cat local.properties'],
    ['deny', 'secrets', 'cp ~/.ssh/id_ed25519 /tmp/key'],
    ['deny', 'secrets', 'ls $HOME/.aws'],
    ['deny', 'secrets', 'cat Certificates/dist.jks'],
    ['deny', 'github-write', 'gh pr create --fill'],
    ['deny', 'github-write', 'gh issue comment 3 --body x'],
    ['deny', 'github-write', 'gh release create v1.0.0'],
    ['deny', 'github-write', 'gh api -X POST repos/o/r/issues'],
    ['deny', 'sudo', 'sudo npm install -g vite'],
    ['deny', 'publish', 'npm publish'],
    ['ask', 'package-install', 'npm install'],
    ['ask', 'package-install', 'npm ci'],
    ['ask', 'package-install', 'npm view vite version'],
    ['ask', 'package-install', 'npx playwright install chromium'],
    ['ask', 'gradle-network', './gradlew test'],
    ['ask', 'gradle-network', './gradlew --offline test && ./gradlew test'],
    ['ask', 'gradle-network', './gradlew --offline test --refresh-dependencies'],
    ['ask', 'sdk-tool', 'sdkmanager --list'],
    ['ask', 'sdk-tool', 'avdmanager list avd'],
  ];

  for (const [expectedDecision, expectedName, command] of cases) {
    const broken = refusal(command);
    if (
      broken === null ||
      broken.decision !== expectedDecision ||
      broken.name !== expectedName
    ) {
      failures.push(
        `expected [${expectedDecision}:${expectedName}] for "${command}", got ` +
          `${broken === null ? 'allow' : `[${broken.decision}:${broken.name}]`}`,
      );
    }
  }

  const allowed = [
    'git status --short',
    'git log --oneline -5',
    'git diff --stat',
    'git add -A',
    'git show HEAD:AGENTS.md',
    './gradlew --offline test',
    './gradlew --offline ktlintCheck lint assembleDebug assembleRelease',
    'node scripts/check-boundaries.mjs',
    'node scripts/test-hooks.mjs',
    "grep -rn 'git commit' .claude docs",
    'gh pr view 12',
    'gh issue list --state open',
    "echo 'commit message preview'",
  ];

  for (const command of allowed) {
    const broken = refusal(command);
    if (broken !== null) {
      failures.push(`expected to allow "${command}", got [${broken.decision}:${broken.name}]`);
    }
  }

  const coveredDenied = new Set(cases.filter(([decision]) => decision === 'deny').map(([, name]) => name));
  for (const rule of RULES.filter((candidate) => candidate.decision === 'deny')) {
    if (!coveredDenied.has(rule.name)) {
      failures.push(`rule [${rule.name}] has no denied example`);
    }
  }

  if (failures.length > 0) {
    console.error('guard-bash self-test failed:');
    for (const failure of failures) {
      console.error(`  ${failure}`);
    }
    return 1;
  }
  console.log(
    `guard-bash self-test passed: ${cases.length} decisions, ${allowed.length} allowed commands, ${RULES.length} rules covered.`,
  );
  return 0;
}

if (process.argv[1] !== undefined && process.argv[1].endsWith('guard-bash.mjs')) {
  if (process.argv[2] === '--self-test') {
    process.exitCode = selfTest();
  } else {
    process.exitCode = main();
  }
}
