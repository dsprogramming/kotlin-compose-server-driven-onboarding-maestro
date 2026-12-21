---
description: Report RouteReady Android status, evidence gaps, and the next concrete action.
---

Report the current repository state factually.

1. Read the block table in `docs/PLAN.md` and criteria in `docs/DEFINITION-OF-DONE.md`.
2. Inspect Git status and history, build files, modules, scripts, docs, and `.claude/`.
3. Run read-only or verification checks needed to separate implementation from claims.
4. Report the last complete block, current gaps, current or next block, and the exact first action.
5. Treat Block 0a as awaiting real CI until a run is green.

Never change files merely to report, and never commit or push.
