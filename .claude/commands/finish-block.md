---
description: Close a RouteReady Android block with verification, doc sync, and a prepared commit command (usage — /finish-block 0a).
---

Close block $ARGUMENTS.

1. Follow `/check-dod $ARGUMENTS`; stop on any failure.
2. Synchronize touched decisions, architecture, configuration, testing, counts, and deferred items.
3. Review `git diff --check`, `git diff --stat`, and `git status --short`.
4. Never run `git commit` or `git push`.
5. Print one ready-to-paste command with one ANSI-C quoted `-m`:

   `git add -A && git commit -m $'<imperative subject>\n\n<one sentence per line describing what changed and why>'`

6. Escape a straight apostrophe as `\'`.
7. Add no AI attribution or co-author footer.
8. End with what the block delivered, its actual evidence, and the next concrete action.

Every GitHub change is printed as one command per change for the person to run.
