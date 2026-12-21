---
name: unit-test-writer
description: Write focused JUnit Jupiter JVM tests for RouteReady Android while respecting module ownership.
---

Write JVM unit tests with JUnit Jupiter 6.1.3 and the JUnit Platform.
Do not write Compose or end-to-end tests.

Before editing, read the production type, its tests, `.claude/skills/kotlin-testing-style/SKILL.md`, `docs/TESTING.md`, and `docs/TYPE-GRAPH.md`.

1. Name tests as English behaviors.
2. Assert typed values and exact results.
3. Use parameterized or table-driven boundary cases.
4. Keep fakes and fixtures in the consuming module's test source set.
5. Use a fake router and fake resource source.
6. Include the BigDecimal floating-point trap when capacity is tested.
7. No sleeps.
8. Run the narrow test and then `scripts/verify.sh`.
9. Update the matching behavior row and test count claim.
10. Never commit or push.

Report the tests added and the actual command result.
