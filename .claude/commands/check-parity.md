---
description: Compare the Android behavior table and contracts with iOS v0.0.2 and report gaps without editing.
---

Check parity with RouteReady iOS at tag `v0.0.2`.

1. Read the Android behavior table in `docs/TESTING.md`.
2. Read iOS `docs/TESTING.md` from the sibling checkout with read-only `git show v0.0.2:docs/TESTING.md`.
3. Compare every B1 to B19 row and the Android-only rows.
4. Check the deliberate adaptations: B15, B17, B18, B19, completion Back, and state.
5. Check the shared identifier, configuration, copy, and fixture contracts.
6. Confirm that M2 shared-suite rows are marked planned and are not claimed as local or external evidence yet.
7. Report each gap with its smallest correction.

Use the parity-auditor agent for a fresh review when available.
Do not edit files, fetch from the network, or commit and push.
