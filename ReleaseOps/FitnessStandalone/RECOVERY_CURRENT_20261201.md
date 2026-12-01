# TopHeroFit — Canonical Recovery Checkpoint (2026-12-01)

Observed: 2026-12-01 19:19 Africa/Cairo.
Canonical branch: agent/codex/fitness-recovery/20261023.
Canonical application head before this ReleaseOps-only checkpoint: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.
Package: com.topherofit.thf.pulse.
Scope: TopHeroFit only.

## Integrated exact-head-tested handoffs

### PR #322 — fail-closed in-app Activity Stop

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/322
- Exact source SHA: 3a305ca7a25e1da2833dcb85fb856a125b4f40be.
- Exact-head CI: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46589911893 — SUCCESS.
- Product 85/85; Source Contract 42/42; Backend 29/29; Android Unit 365/365; failures 0; ignored 0.
- Android API 36; lint, debug APK and unsigned validation AAB tasks completed; BUILD SUCCESSFUL.
- Artifact 15459062334 ZIP SHA-256: 9e99c2a4fe36cfb765227d5445e355b2f8834ad37e2d86ff40c17912af80160e.
- QA APK SHA-256: e90f85a34332165949d59803cf7e4c81d96cfb25411e11cfc2a2f043c5369472.
- Unsigned validation AAB SHA-256: 492976ebe9fe2bff78e7be5431e108d5177858e3066dc5a5c300a60ce7844ea4.
- Downloaded artifact ZIP and independently rehashed; candidate source SHA matches the exact PR head. Jarsigner reports the AAB is unsigned.
- Squash merge SHA: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.
- Post-merge readback verified the ActivityTrackingService.kt and test_activity_session_recovery.py blob SHAs exactly match the tested PR head.

The in-app Stop path now checks the synchronous SharedPreferences checkpoint-clear result before publishing the final snapshot or tearing down the service. If clearing fails, it forces a checkpoint rewrite, throws a controlled error and leaves the session/sensors/foreground notification active for retry.

This is a source/CI fix only. It does not solve the successful-clear native-to-WebView acknowledgement race in Issue #321, and it is not physical process-death QA.

### PR #323 — Health source and swimming device provenance tests

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/323
- Exact source SHA: 248c316d4358cf26c94cd38ffe1ce7d399b952a6.
- Exact-head CI: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46661201929 — SUCCESS.
- Product 85/85; Source Contract 42/42; Backend 29/29; Android Unit 369/369; failures 0; ignored 0.
- Android API 36; lint, debug APK and unsigned validation AAB tasks completed; BUILD SUCCESSFUL.
- Artifact 15494008997 ZIP SHA-256: 17baba5213521fb3beef2ab99cd0869eb99695dd5973ab0ff5fbc66384845c49.
- QA APK SHA-256: 3d6e7644d5bd68e9e99a13efef20d5ecae85eda7f75d8eb7e0651bf8fe4325e4.
- Unsigned validation AAB SHA-256: fdb1783714022f08cf35f2ec3eae91ed0e2a0dd56a0c35ca5a4b27731013cb37. This is byte-identical to the earlier #318/#320 validation AAB; it was not signed or uploaded.
- Downloaded artifact ZIP and independently rehashed; candidate source SHA matches the exact PR head.
- Squash merge SHA: d7d82588c78948c0ae7d246efd0427e2677f1fd0.
- Post-merge readback verified the HealthSourceTrustPolicyTest.kt blob exactly matches the tested PR head.

The new tests cover the reviewed Health Connect writer allowlist, malformed/suffix-spoofed packages, device metadata classes and swimming eligibility limited to watch/fitness-band metadata. This is metadata policy coverage, not hardware attestation or physical watch/swimming acceptance.

## Combined canonical tree and release boundary

The current application tree is b0820f5a60fc1e409003a5c1a9df7da708ef6d46 and contains both merged handoffs. The two PRs each passed exact-head CI and their changed files are disjoint. The combined merge SHA itself has not yet produced a new release candidate or signed AAB. Do not infer a release build from the two PR artifacts.

No versionCode was allocated, no AAB was signed, and no Play upload or promotion occurred.

## GPS / Maps checkpoint — PR #284

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: agent/codex/gps-open-source-stack-20261109.
- Current head: 274155eafdfff381009ef5814a621f32b225f1a8.
- Canonical application head: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.
- Compare: 19 ahead / 211 behind; diverged; 13 changed files.
- Exact-head CI for the current PR head: none. Keep Draft/unmerged.
- Historical run 42694452852 succeeded only on historical SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee. Artifact 13707718861 and historical ZIP digest ee28619b54c910d640928d9a560e980b00f522782603f4ead109686f25379a1c are not currently returned by the artifact-list API.
- Run 42694199295 failed the source contract when MainActivity.kt was truncated before motionSnapshot. The current PR branch source was restored and its MainActivity blob 9d92bc47dfe317e1739b1d952f22ac00b10c00f6 contains motionSnapshot and openLocationSettings. This is source integrity only.
- Canonical app.js already contains Leaflet with OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 imagery, plus truthful Location ready / Tracking paused presentation and accepted-accuracy guard.
- PR #284's older app.js hunk regresses canonical status/metric wording. Its ActivityTrackingService/provider hunks are stale against #316/#318/#322. Its WebView hunks overlap #216/#217/#224.
- The only plausible unique delta is the Location Settings bridge/button, still blocked by PR #93 ownership of MainActivity/Manifest. Do not cherry-pick or merge #284 wholesale.

## Activity/session durability — Issue #321 remains open

Issue: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/issues/321

The successful-clear native-to-WebView acknowledgement race remains. The notification path can remove a pending finished snapshot before JavaScript localStorage persistence is acknowledged; the in-app Stop path can clear the native checkpoint before JavaScript history persistence completes. PR #322 only fails closed when the native checkpoint-clear commit itself fails. It does not fix the successful-clear loss window.

Required remediation remains a two-phase, idempotent handoff: native peek by stable activity/session ID; JavaScript persists the snapshot; JavaScript acknowledges only after successful localStorage write; native synchronously removes only the matching pending snapshot. Test process death, acknowledgement failure/retry, duplicate delivery and history-clear semantics. MainActivity remains owned by open Draft PR #93; do not edit the bridge concurrently.

## Current technical truth

- GPS admission: GpsFixGate.
- Distance credit: GpsDistanceAccumulator only.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains unwired. Do not claim complete GPS anti-cheat or GPS reward eligibility.
- Health permissions remain five; active read metric families remain STEPS, EXERCISE_SESSIONS, DISTANCE and ACTIVE_CALORIES. No HeartRateRecord reader or READ_HEART_RATE permission is enabled.
- PR #323 tests Health source/device metadata policy only; it does not prove a real watch, Health record, swimming session or hardware attestation.
- GPS reward eligibility and payouts remain disabled. Competition metric strength_volume_kg_reps remains provisional only.
- Completed GPS route history remains WebView localStorage. Authenticated backend route sync is not implemented; no precise-location upload by default.

## Latest live Google Play readback — 2026-12-01

- Workflow: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/45872277536
- Probe job: 142838066709, SUCCESS; publication-state artifact 15516432034.
- Observed from the Play API at 2026-12-01T17:21:11Z.
- Package: com.topherofit.thf.pulse.
- Internal: versionCode 51019, status completed.
- Alpha: versionCode 51007, status draft.
- Production: absent from returned track list; NOT_VERIFIED / NOT_LISTED.
- Artifact ZIP SHA-256: c884d908ff8b80fbfda8e3362603f870c44ebe739b03ad32e08894461d0db07f.
- Embedded JSON SHA-256: 09e7a346e5e1c893d4323d20105d8f4d63.
- Both hashes were independently recomputed after download.
- uploadAttempted=false; commitAttempted=false.
- The probe uses a temporary empty Play edit session to read details/listings/tracks and deletes that edit in a finally block. It did not mutate listing text, tracks, releases, version codes, uploads or commits.

## Device and release gates

- Desktop Commander localhost: OFFLINE; last seen 343 hours before this check.
- Authorized Samsung SM-A217F app/session state: UNKNOWN. No ADB, install, force-stop, permission change or device mutation occurred.
- Physical P0: BLOCKED_NOT_RUN. Stationary drift, reference walk/run/cycle distances, precise/approximate permission transitions, screen-off tracking, notification controls, pause/resume/finish, process-death restore, crash/ANR/logcat and map/settings/tile behavior remain unverified.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Next Android versionCode 51020: UNALLOCATED. Allocate only after owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.
- No paid infrastructure. No signed AAB, Play upload, Internal promotion or Production release occurred in this checkpoint.
