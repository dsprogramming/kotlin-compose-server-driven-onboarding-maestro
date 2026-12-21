---
name: architecture-rules
description: Load before creating or moving a Kotlin type, changing imports, or altering a module boundary.
---

# RouteReady Android architecture rules

Full rationale: `AGENTS.md`, `docs/ARCHITECTURE.md`, and `docs/PLAN.md`.

## Allowed imports

| Module | May depend on |
|---|---|
| `:app` | `:composition` and Android lifecycle libraries. |
| `:composition` | `:feature:onboarding`, `:core:data`, `:core:domain`, `:core:navigation`. |
| `:feature:onboarding` | `:core:domain`, `:core:designsystem`, `:core:navigation`, `:core:testtags`. |
| `:core:data` | `:core:domain`. |
| `:core:domain` | Kotlin and `java.math` only; no Android, Compose, I/O, or project module. |
| `:core:designsystem` | Compose and AndroidX UI only; no feature, data, or domain. |
| `:core:navigation` | Compose and Navigation 3 behind the seam; no feature or data. |
| `:core:testtags` | Kotlin only; no Android, Compose, or project module. |

`:feature:onboarding` never imports `:core:data` or `:composition`.
There is no `:appium-tests` module.

## Code rules

1. Domain values validate at construction and use closed enums, not wire strings.
2. Fractional hours, rates, and multipliers use `BigDecimal` until the final floor.
3. `OnboardingFlow` is synchronous and owns no Android or loading dependency.
4. The coordinator owns flow, session, screen identity, and navigation progress.
5. A view model receives values, prefill, and callbacks; it never receives a router, coordinator, flow, session, or repository.
6. A screen reports an output or navigation request and never calls a router itself.
7. DTOs, versions, JSON keys, and wire identifiers remain inside `:core:data`.
8. A definition is either complete or the complete built-in fallback, never a mixed pair.
9. Equipment requirements cover every transport with non-empty unique items.
10. Changing transport clears readiness, and summary requires every session value.
11. Test identifiers come from `:core:testtags` and match the iOS strings.
12. Runtime dependencies are first-party only; test-only dependencies need approval.

## New-type checklist

- Correct module from `docs/TYPE-GRAPH.md`.
- Immutable value object unless identity requires a class.
- No raw wire identifier outside `:core:data`.
- No forbidden import for a pure module.
- Validation at construction or a factory that cannot return invalid data.
- No existing owner for the responsibility.

Run `node scripts/check-boundaries.mjs` after changing imports or ownership.
