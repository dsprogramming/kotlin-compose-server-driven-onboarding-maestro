---
name: kotlin-testing-style
description: Load before writing or changing JUnit tests in RouteReady for Android.
---

# Kotlin testing style

Use JUnit Jupiter 6.1.3 on the JUnit Platform for JVM unit tests.
Do not add a mocking, assertion, or BDD library without approval; use fakes and JUnit assertions.

## Shape

- Name the test as a behavior in English using backticks for a descriptive method name.
- Use Arrange, Act, Assert only when it makes a multi-stage test clearer.
- Assert typed values and exact results, not presentation strings.
- Use parameterized or table-driven cases for parsing and boundary rules.
- Keep fakes in the consuming module's test source set.
- Drive view models through public intent methods and capture callbacks.
- Use a fake router and a fake resource source.

## Priority

1. Flow completeness, order, uniqueness, and prerequisites.
2. Equipment completeness and transport-change invalidation.
3. Weekly-hours parsing under configured bounds.
4. Configuration version, unknown options, mapping, and atomic fallback.
5. BigDecimal capacity, the single floor, and the floating-point trap.
6. Coordinator cancellation, stale callbacks, and completion.
7. Router seam, view models, counted copy, and composition.

No test sleeps.
A rejected value test is followed by an accepted value.
Shared Appium coverage is external and tests a release; do not name it as evidence of this repository.
Update the matching row in `docs/TESTING.md` in the same change.
