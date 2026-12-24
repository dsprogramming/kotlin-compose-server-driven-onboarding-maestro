---
description: Check release readiness and print person-run tag commands without executing them (usage — /release-check 0.0.3).
---

Check release readiness for version $ARGUMENTS.

1. Run `scripts/verify.sh`; stop on failure.
2. Run the emulator, Maestro, and shared-suite checks that exist for this milestone.
3. Walk every release criterion in `docs/DEFINITION-OF-DONE.md` and mark manual items MANUAL.
4. Match README and TESTING counts and statuses to actual runs.
5. Confirm version code, changelog, license, and tag text agree.
6. Confirm CI is green on the exact commit and that the tag will run all gates.
7. Review status and diff.

When everything passes, print the person-run tag and push commands and say what they trigger.
Never commit, tag, push, dispatch a workflow, or publish a release.
