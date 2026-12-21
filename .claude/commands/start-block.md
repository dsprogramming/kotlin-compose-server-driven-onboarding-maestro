---
description: Start a RouteReady Android work block from the recorded plan (usage — /start-block 1).
---

Start block $ARGUMENTS.

1. Verify the previous block criteria against the repository and report missing prerequisites.
2. Read the block in `docs/PLAN.md`, its checklist, and the relevant architecture, configuration, and testing sections.
3. Load the matching skill before editing:
   - `architecture-rules` for Kotlin ownership or imports;
   - `gradle-modules` for build files or modules;
   - `kotlin-testing-style` for JVM tests;
   - `compose-ui-testing` for Compose or instrumented tests;
   - `maestro-testing` for Maestro smoke flows;
   - `ci-delivery` for workflows or delivery.
4. Create a task list from the block scope.
5. Implement the smallest complete change while preserving the module graph.
6. Run narrow checks, then the full applicable gate.
7. Update the behavior table and documentation and finish with `/check-dod $ARGUMENTS`.

Never commit or push; print the ready-to-paste commit command instead.
