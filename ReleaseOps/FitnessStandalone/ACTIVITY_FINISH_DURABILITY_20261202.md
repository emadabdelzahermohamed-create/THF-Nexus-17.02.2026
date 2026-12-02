# TopHeroFit — Activity Finish Durability (2026-12-02)

Canonical application source head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
Implementation: PR #324, merged.
Source tested: `23dcfb821f4767a212124737ccde74b927aca699`.
Exact-head CI: [46823802752](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46823802752) — success.
Merge SHA: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.

## Durable handoff

1. Native computes a stable activity ID from the positive session start timestamp.
2. Both in-app Stop and notification Stop call the same native finish transaction.
3. Native synchronously writes a pending finished snapshot and removes the active checkpoint in the same persistence transaction.
4. WebView refuses to acknowledge if localStorage is unavailable, writes the completed history entry idempotently, then reads back the exact serialized value.
5. Only after successful readback does WebView write the matching acknowledgement through the existing `PulseNative.setPref` bridge.
6. Native promotes that marker to a durable acknowledgement and removes only the matching pending snapshot.
7. If a previous snapshot remains unacknowledged, a new finish cannot overwrite it.

## Validation

- Product 85/85; source contract 45/45; backend 29/29.
- Android API 36 deterministic build and `testDebugUnitTest` completed successfully.
- Five new Kotlin policy tests cover stable identity, exact matching acknowledgement and refusal to overwrite an unacknowledged snapshot.
- Source-contract tests cover shared Stop transaction, native durable promotion and WebView write/readback-before-ack ordering.
- Post-merge readback verified the five activity files match the exact tested PR source blobs.

## Remaining physical acceptance

Issue #321 remains open. Required on Samsung SM-A217F: process death after native return but before WebView write; process death after WebView write but before ack; ack persistence/removal failure and retry; duplicate delivery idempotence; pending snapshot not overwritten; history clear semantics; in-app and notification Stop; restart and session recovery.

Desktop Commander is currently Offline (last seen 368 hours ago). No physical P0 or phone PASS is claimed.
