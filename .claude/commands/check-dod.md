---
description: Verify a RouteReady Android block against its Definition of Done (usage — /check-dod 0a).
---

Verify block $ARGUMENTS against `docs/DEFINITION-OF-DONE.md`.

1. Run `scripts/verify.sh` and do not continue on a failure.
2. Run the relevant emulator, Maestro, or shared-suite evidence check when that layer exists.
3. Check every criterion against files and actual command output.
4. Confirm boundaries, documentation synchronization, and honest planned/current test labels.
5. Report `criterion | PASS/FAIL | evidence`.
6. Fix failures when authorized, then rerun the affected checks.

Never declare a block complete with a remaining failure, never fake CI, and never commit or push.
