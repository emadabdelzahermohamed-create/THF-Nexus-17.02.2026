# TopHeroFit — Activity Finish Durability Gap (2026-12-01)

Issue: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/issues/321

## Current merged safeguards

- PR #318 makes the notification-side native finish transaction durable: it commits the finished snapshot and removes the active checkpoint/paused marker atomically, and restores the prior pending-finish state if persistence is not acknowledged.
- PR #322 makes the in-app Stop path fail closed if the synchronous native checkpoint-clear commit fails. It keeps the live service/sensors/foreground notification available for retry and does not return a false completed snapshot on that failure path.
- Both PRs passed exact-head CI before merge. PR #322 source SHA 3a305ca7a25e1da2833dcb85fb856a125b4f40be, run 46589911893, merge SHA b0820f5a60fc1e409003a5c1a9df7da708ef6d46.

## Remaining successful-clear acknowledgement race

The merged safeguards do not close the success-path gap:

1. Notification Stop currently exposes a destructive native read that removes the pending finished snapshot before WebView localStorage persistence is acknowledged.
2. In-app Stop can synchronously clear the native activity checkpoint and return a snapshot to JavaScript; JavaScript then writes the completed history to localStorage. A process death between native clear and successful localStorage write can lose the completed record.

PR #322 protects the native-clear-failure branch only. It does not make the successful-clear handoff durable end-to-end. Keep Issue #321 open.

## Required design

1. Replace destructive native read with peekPendingFinishedActivitySnapshot().
2. Return a stable activity/session ID with every pending finished snapshot.
3. JavaScript performs an idempotent localStorage write keyed by that ID.
4. Only after localStorage persistence succeeds does JavaScript call a native acknowledgement method.
5. Native acknowledgement synchronously removes only the matching pending snapshot; retry/duplicate delivery must be safe.
6. Route in-app Stop through the same durable pending-finish transaction before clearing the active checkpoint.
7. Add regression coverage for process death between native return and WebView write, acknowledgement failure/retry, duplicate delivery, mismatched session IDs and history-clear semantics.

## Ownership constraint

PR #93 remains open Draft and claims MainActivity.kt, AndroidManifest.xml and native Health/location bridge scope. Do not modify MainActivity concurrently. Implement the acknowledgement bridge only after #93 releases MainActivity ownership, as a narrowly scoped Activity Engine change with exact-head CI.

## Verification boundary

This is a source/control-flow finding, not a physical process-death test. Desktop Commander is offline and physical P0 remains BLOCKED_NOT_RUN. No phone or Play PASS is claimed.
