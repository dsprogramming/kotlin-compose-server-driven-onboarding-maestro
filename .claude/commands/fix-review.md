---
description: Work the next review-backlog item once docs/REVIEW-TODO.md exists (usage — /fix-review R1 or /fix-review all).
---

Read `docs/REVIEW-TODO.md` and implement the requested task.
If the file does not exist, report that the review backlog has not been created yet and stop.

1. Select the named task, the next open task by severity order, or all open tasks in the highest severity group.
2. Confirm the finding still exists before editing.
3. Read the relevant decisions and matching skill.
4. Make the smallest complete change satisfying every acceptance criterion.
5. Do not fold in neighboring findings.
6. Run the narrow check and then `scripts/verify.sh`; run emulator or Maestro checks when required.
7. Synchronize records and mark the task done only after it passes.

Stop on a product-decision question, an unexplained verification failure, or scope growth.
Never commit or push.
Print one commit command for the completed tasks.
