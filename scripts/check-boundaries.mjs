#!/usr/bin/env node
/**
 * Checks the Android module boundaries that Gradle dependencies alone cannot express.
 *
 * Rule codes:
 * - BOUND-1: a project import crosses the allowed module graph;
 * - BOUND-2: a pure JVM module imports Android, Compose, I/O, or another module;
 * - BOUND-3: a raw configuration identifier appears outside :core:data;
 * - BOUND-4: a view model references navigation, a coordinator, a flow, a session, or a repository;
 * - BOUND-5: the :app module declares Compose UI instead of remaining lifecycle-only;
 * - BOUND-6: a feature states its own color, size, or distance instead of using a design token.
 *
 * Run `node scripts/check-boundaries.mjs --self-test` to prove that every rule is detected.
 */

import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, relative, resolve, sep } from 'node:path';
import { fileURLToPath } from 'node:url';

const projectRoot = resolve(dirname(fileURLToPath(import.meta.url)), '..');

const MODULES = [
  {
    id: ':app',
    directory: 'app',
    packagePrefix: 'io.routeready.android',
    allowed: [':app', ':composition'],
  },
  {
    id: ':composition',
    directory: 'composition',
    packagePrefix: 'io.routeready.composition',
    allowed: [':composition', ':feature:onboarding', ':core:data', ':core:domain', ':core:navigation'],
  },
  {
    id: ':core:domain',
    directory: 'core/domain',
    packagePrefix: 'io.routeready.domain',
    allowed: [':core:domain'],
  },
  {
    id: ':core:data',
    directory: 'core/data',
    packagePrefix: 'io.routeready.data',
    allowed: [':core:data', ':core:domain'],
  },
  {
    id: ':core:designsystem',
    directory: 'core/designsystem',
    packagePrefix: 'io.routeready.designsystem',
    allowed: [':core:designsystem'],
  },
  {
    id: ':core:navigation',
    directory: 'core/navigation',
    packagePrefix: 'io.routeready.navigation',
    allowed: [':core:navigation'],
  },
  {
    id: ':core:testtags',
    directory: 'core/testtags',
    packagePrefix: 'io.routeready.testtags',
    allowed: [':core:testtags'],
  },
  {
    id: ':feature:onboarding',
    directory: 'feature/onboarding',
    packagePrefix: 'io.routeready.feature.onboarding',
    allowed: [':feature:onboarding', ':core:domain', ':core:designsystem', ':core:navigation', ':core:testtags'],
  },
];

const PURE_MODULES = new Set([':core:domain', ':core:testtags']);

const FORBIDDEN_PURE_IMPORT_PREFIXES = [
  'android.',
  'androidx.',
  'java.io.',
  'java.net.',
  'java.nio.',
  'javax.',
  'kotlinx.coroutines.',
  'kotlinx.serialization.',
  'org.json.',
  'org.xml.',
];

const WIRE_IDENTIFIERS = new Set([
  'welcome',
  'transport_mode',
  'equipment_readiness',
  'service_area',
  'weekly_hours',
  'capacity_summary',
  'bicycle',
  'scooter',
  'car',
  'city_center',
  'residential',
  'mixed',
  'insulated_delivery_bag',
  'phone_mount',
  'protective_helmet',
  'reflective_gear',
  'vehicle_documents',
]);

const VIEW_MODEL_FORBIDDEN = new RegExp(
  String.raw`\b(?:Navigation\w*Router|\w*Coordinator|OnboardingFlow|OnboardingSession|\w*Repository|OnboardingDefinitionProviding|LoadOnboardingUseCase)\b`,
);

/** A number in dp or sp other than zero, and a color that is not a token. */
const RAW_STYLE = /(?<![\w.])(?!0\.(?:dp|sp)\b)\d[\d.]*f?\.(?:dp|sp)\b|\bColor\s*\(|\bColor\.(?!Transparent\b|Unspecified\b)[A-Z]\w*/g;

function displayPath(root, file) {
  return relative(root, file).split(sep).join('/');
}

function sourceDirectories(root) {
  return MODULES.map((module) => join(root, module.directory, 'src', 'main', 'kotlin'));
}

function kotlinFiles(directory) {
  const files = [];
  const visit = (current) => {
    for (const entry of readdirSync(current, { withFileTypes: true })) {
      const path = join(current, entry.name);
      if (entry.isDirectory()) {
        visit(path);
      } else if (entry.isFile() && entry.name.endsWith('.kt')) {
        files.push(path);
      }
    }
  };
  visit(directory);
  return files;
}

function moduleForFile(root, file) {
  const path = displayPath(root, file);
  return MODULES.find((module) => path.startsWith(`${module.directory}/src/main/kotlin/`) || path === `${module.directory}/src/main/kotlin`);
}

function moduleForImport(imported) {
  return [...MODULES]
    .sort((left, right) => right.packagePrefix.length - left.packagePrefix.length)
    .find(
      (module) =>
        imported === module.packagePrefix || imported.startsWith(`${module.packagePrefix}.`),
    );
}

function stripComments(text) {
  return text.replace(/\/\*[\s\S]*?\*\//g, ' ').replace(/\/\/.*$/gm, '');
}

function lineOf(text, index) {
  return text.slice(0, index).split('\n').length;
}

function collectFindings(root) {
  const findings = [];

  for (const directory of sourceDirectories(root)) {
    if (!existsSync(directory)) {
      findings.push({
        code: 'BOUND-0',
        file: displayPath(root, directory),
        line: 1,
        message: 'Expected module source directory is missing.',
      });
    }
  }
  if (findings.length > 0) {
    return findings;
  }

  for (const directory of sourceDirectories(root)) {
    for (const file of kotlinFiles(directory)) {
      const relativePath = displayPath(root, file);
      const text = readFileSync(file, 'utf8');
      const code = stripComments(text);
      const module = moduleForFile(root, file);
      const report = (rule, index, message) => {
        findings.push({ code: rule, file: relativePath, line: lineOf(text, index), message });
      };

      const importPattern = /^\s*import\s+([A-Za-z_][\w.]*)/gm;
      for (const match of code.matchAll(importPattern)) {
        const imported = match[1];
        const target = moduleForImport(imported);
        if (target !== undefined && !module.allowed.includes(target.id)) {
          report(
            'BOUND-1',
            match.index,
            `${module.id} may not import ${imported}; allowed project modules are ${module.allowed.join(', ')}.`,
          );
        }
        if (
          PURE_MODULES.has(module.id) &&
          FORBIDDEN_PURE_IMPORT_PREFIXES.some((prefix) => imported.startsWith(prefix))
        ) {
          report('BOUND-2', match.index, `${module.id} must remain pure Kotlin/JVM; forbidden import ${imported}.`);
        }
      }

      if (module.id !== ':core:data') {
        for (const match of code.matchAll(/"((?:\\.|[^"\\])*)"/g)) {
          if (WIRE_IDENTIFIERS.has(match[1])) {
            report('BOUND-3', match.index, `Raw configuration identifier "${match[1]}" belongs in :core:data.`);
          }
        }
      }

      const isViewModel = /(?:^|\/)viewmodels?\/|[^/]*ViewModels?\.kt$/i.test(relativePath);
      if (isViewModel) {
        const forbidden = VIEW_MODEL_FORBIDDEN.exec(code);
        if (forbidden !== null) {
          report(
            'BOUND-4',
            forbidden.index,
            `A view model may not reference "${forbidden[0]}"; receive values and callbacks instead.`,
          );
        }
      }

      if (module.id.startsWith(':feature:')) {
        for (const match of code.matchAll(RAW_STYLE)) {
          report('BOUND-6', match.index, `"${match[0].trim()}" is a raw style value; name it in :core:designsystem.`);
        }
      }

      if (module.id === ':app' && /@Composable\b/.test(code)) {
        report('BOUND-5', code.search(/@Composable\b/), ':app must remain lifecycle-only; Compose UI belongs in :composition and lower modules.');
      }
    }
  }

  return findings;
}

function writeTree(root, files) {
  for (const [path, text] of Object.entries(files)) {
    const absolute = join(root, path);
    mkdirSync(dirname(absolute), { recursive: true });
    writeFileSync(absolute, text);
  }
}

function selfTest() {
  const scratch = mkdtempSync(join(tmpdir(), 'routeready-boundaries-'));
  const failures = [];
  try {
    const clean = join(scratch, 'clean');
    const cleanFiles = {
      'core/domain/src/main/kotlin/io/routeready/domain/Value.kt': [
        'package io.routeready.domain',
        'import java.math.BigDecimal',
        'val value = BigDecimal("1.0")',
        '',
      ].join('\n'),
      'core/testtags/src/main/kotlin/io/routeready/testtags/Ids.kt': [
        'package io.routeready.testtags',
        'const val id = "onboarding.primaryAction"',
        '',
      ].join('\n'),
      'core/data/src/main/kotlin/io/routeready/data/Mapper.kt': [
        'package io.routeready.data',
        'import io.routeready.domain.Value',
        'val mapped = "bicycle"',
        '',
      ].join('\n'),
      'core/designsystem/src/main/kotlin/io/routeready/designsystem/Theme.kt': [
        'package io.routeready.designsystem',
        'fun theme() = Unit',
        '',
      ].join('\n'),
      'core/navigation/src/main/kotlin/io/routeready/navigation/Router.kt': [
        'package io.routeready.navigation',
        'interface Router',
        '',
      ].join('\n'),
      'feature/onboarding/src/main/kotlin/io/routeready/feature/onboarding/Screen.kt': [
        'package io.routeready.feature.onboarding',
        'import io.routeready.domain.Value',
        'import io.routeready.designsystem.theme',
        'import io.routeready.navigation.Router',
        'import io.routeready.testtags.id',
        'val none = 0.dp',
        'fun screen() = Unit',
        '',
      ].join('\n'),
      'composition/src/main/kotlin/io/routeready/composition/App.kt': [
        'package io.routeready.composition',
        'import io.routeready.domain.Value',
        'import io.routeready.data.Mapper',
        'import io.routeready.navigation.Router',
        'import io.routeready.feature.onboarding.screen',
        'fun app() = Unit',
        '',
      ].join('\n'),
      'app/src/main/kotlin/io/routeready/android/MainActivity.kt': [
        'package io.routeready.android',
        'import io.routeready.composition.app',
        'class MainActivity { fun onCreate() = app() }',
        '',
      ].join('\n'),
    };
    for (const module of MODULES) {
      cleanFiles[`${module.directory}/src/main/kotlin/.keep`] = '';
    }
    writeTree(clean, cleanFiles);
    const cleanFindings = collectFindings(clean);
    if (cleanFindings.length > 0) {
      failures.push(`expected a clean tree, got ${cleanFindings.map((finding) => `${finding.code} ${finding.file}:${finding.line}`).join('; ')}`);
    }

    const broken = join(scratch, 'broken');
    writeTree(broken, {
      'core/domain/src/main/kotlin/Bad.kt': [
        'package io.routeready.domain',
        'import androidx.compose.runtime.State',
        'val value = "bicycle"',
        '',
      ].join('\n'),
      'core/testtags/src/main/kotlin/Ids.kt': [
        'package io.routeready.testtags',
        'import android.os.Build',
        'const val id = "onboarding.primaryAction"',
        '',
      ].join('\n'),
      'core/data/src/main/kotlin/Mapper.kt': 'package io.routeready.data\nval allowed = "bicycle"\n',
      'core/designsystem/src/main/kotlin/Theme.kt': 'package io.routeready.designsystem\nfun theme() = Unit\n',
      'core/navigation/src/main/kotlin/Router.kt': 'package io.routeready.navigation\ninterface Router\n',
      'feature/onboarding/src/main/kotlin/ViewModels.kt': [
        'package io.routeready.feature.onboarding',
        'class ChoiceViewModel(val coordinator: OnboardingCoordinator)',
        '',
      ].join('\n'),
      'feature/onboarding/src/main/kotlin/BadImport.kt': [
        'package io.routeready.feature.onboarding',
        'import io.routeready.data.Mapper',
        'fun bad() = Unit',
        '',
      ].join('\n'),
      'feature/onboarding/src/main/kotlin/RawSize.kt': 'package io.routeready.feature.onboarding\nval margin = 24.dp\n',
      'feature/onboarding/src/main/kotlin/RawColor.kt': 'package io.routeready.feature.onboarding\nval ink = Color(0xFF000000)\n',
      'composition/src/main/kotlin/App.kt': 'package io.routeready.composition\nfun app() = Unit\n',
      'app/src/main/kotlin/MainActivity.kt': [
        'package io.routeready.android',
        'import androidx.compose.runtime.Composable',
        '@Composable fun App() = Unit',
        '',
      ].join('\n'),
    });
    const brokenFindings = collectFindings(broken);
    const codes = new Set(brokenFindings.map((finding) => finding.code));
    for (const expected of ['BOUND-1', 'BOUND-2', 'BOUND-3', 'BOUND-4', 'BOUND-5', 'BOUND-6']) {
      if (!codes.has(expected)) {
        failures.push(`rule ${expected} was not detected in the deliberately broken tree`);
      }
    }
    for (const file of ['RawSize.kt', 'RawColor.kt']) {
      if (!brokenFindings.some((finding) => finding.code === 'BOUND-6' && finding.file.endsWith(file))) {
        failures.push(`BOUND-6 was not detected in ${file}`);
      }
    }
  } finally {
    rmSync(scratch, { recursive: true, force: true });
  }

  if (failures.length > 0) {
    console.error('Boundary self-test failed:');
    for (const failure of failures) {
      console.error(`  ${failure}`);
    }
    return 1;
  }
  console.log('Boundary self-test passed: six rule classes detected, clean tree clear.');
  return 0;
}

function main() {
  const args = process.argv.slice(2);
  if (args.length === 1 && args[0] === '--self-test') {
    return selfTest();
  }
  if (args.length > 0) {
    console.error(`Unknown argument(s): ${args.join(' ')}`);
    return 2;
  }

  const findings = collectFindings(projectRoot);
  if (findings.length > 0) {
    for (const finding of findings) {
      console.error(`${finding.file}:${finding.line}: error: [${finding.code}] ${finding.message}`);
    }
    return 1;
  }
  const files = sourceDirectories(projectRoot).flatMap((directory) =>
    existsSync(directory) ? kotlinFiles(directory) : [],
  );
  console.log(`Architecture boundaries: OK (${files.length} source files checked).`);
  return 0;
}

if (process.argv[1] !== undefined && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  process.exitCode = main();
}
