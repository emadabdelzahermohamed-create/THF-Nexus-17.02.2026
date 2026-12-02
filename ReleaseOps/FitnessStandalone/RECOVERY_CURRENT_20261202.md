# TopHeroFit — Canonical Recovery Checkpoint (2026-12-02)

Observed: 2026-12-02 19:50 Africa/Cairo.
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`.
Canonical branch: `agent/codex/fitness-recovery/20261023`.
Canonical application source head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
Package: `com.topherofit.thf.pulse`.
Scope: TopHeroFit only.

## Canonical integration completed

### PR #325 — exact Health Connect writer identity

- Exact tested source SHA: `6972fdebe5aa9c572b73981dffc3a367ad5ff979`.
- Exact-head CI: [46896403690](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46896403690) — SUCCESS.
- Product tests 85/85; source-contract 42/42; backend 29/29; Android API 36 deterministic build and `testDebugUnitTest` completed; workflow failures 0.
- CI artifact 15612781007; uploaded ZIP digest reported by the workflow: `5218883c94b19887ecaef04b25aa4da7c297ce8b34678441a4a3b0fd3f069515`.
- QA APK SHA-256 reported by the build: `a67ef3a5af6819229232ddfe4b05d61f65d17d5486cc9c57933d2793994c8aab`.
- Unsigned validation AAB SHA-256 reported by the build: `bc7940a95f959e9e77d97648f320fa4dbaae3eb77524dd9991d4b3475dce45a1`.
- Squash merge SHA: `02e5799f254aeb6d2cc52ab6240f1e0552a5d43b`.
- Post-merge readback verified all six Health file blobs.

The reviewed Google Fit, Samsung Health and Samsung Wear Health package identifiers are now matched exactly. Case variants and whitespace-padded names do not become reward-verified. This is writer-identity validation, not hardware attestation.

### PR #324 — crash-recoverable finished-activity handoff

- Exact tested source SHA: `23dcfb821f4767a212124737ccde74b927aca699`.
- Exact-head CI: [46823802752](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46823802752) — SUCCESS.
- Product tests 85/85; source-contract 45/45; backend 29/29; Android API 36 deterministic build and `testDebugUnitTest` completed; workflow failures 0.
- CI artifact 15575939325; uploaded ZIP digest reported by the workflow: `8c908b5e507248eded399b1e22c9fc9776efd99a72c697728d478832836e1823`.
- The candidate build retained validation identity versionCode 51019. The AAB was unsigned validation output, not a release artifact.
- The branch was advanced with a two-parent merge onto the already-tested, disjoint #325 tree; the five activity files remained unchanged.
- Squash merge SHA: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
- Post-merge readback verified all five activity file blobs match the tested #324 source.

The native pending-finish snapshot is keyed by stable activity ID. In-app and notification Stop share the durable handoff. WebView must verify localStorage write/readback before acknowledging; native removes only the matching pending snapshot. Unacknowledged snapshots cannot be overwritten.

Issue #321 remains OPEN for physical process-death, acknowledgement retry and device acceptance. Source/CI integration is complete; physical P0 is not.

## Combined-tree and release boundary

The canonical application source head is `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`. All eleven changed blobs from #324/#325 were independently read back from that merge commit and match their tested source blobs. The two PRs changed disjoint file sets and each passed exact-head CI.

No single combined-tree release build or signed AAB has been produced. The per-PR validation AABs are unsigned and retain 51019 only for QA identity. No versionCode was allocated, no signing occurred, and no Play upload or promotion occurred.

## GPS / Maps — PR #284 remains held

- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Current head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Compare to canonical application head: 19 ahead / 219 behind; 13 changed files; diverged.
- No workflow run exists for the current PR head.
- Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) passed only on historical SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`. Its artifact is no longer listed by the artifact API.
- Canonical map already uses Leaflet + OpenStreetMap streets + OpenTopoMap terrain + EOX Sentinel-2 imagery. The canonical UI already distinguishes Location ready and Tracking paused.
- Old #284 app.js/service/provider hunks overlap or regress canonical #316/#318/#322. MainActivity/Manifest remain leased to #93.
- Only plausible unique delta is a minimal Location Settings bridge/button after #93 releases those files. Keep #284 Draft; do not cherry-pick or merge wholesale.

## Technical truth

- GPS admission: `GpsFixGate`.
- Distance credit: `GpsDistanceAccumulator` only.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired; do not claim complete GPS anti-cheat.
- Health: five canonical permissions and four read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No heart-rate reader or permission.
- Health writer identity is exact-string checked; device metadata is not hardware attestation.
- GPS rewards and payouts remain disabled. Competition metric `strength_volume_kg_reps` remains provisional.
- Completed GPS routes remain in WebView localStorage. Authenticated backend route sync is not implemented; no precise-location upload by default.

## Latest completed Google Play readback

- Last completed readback: 2026-12-01T17:21:11Z, run 45872277536 attempt 3, job 142838066709.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not verified / not listed.
- Readback artifact 15516432034; ZIP SHA-256 `c884d908ff8b80fbfda8e3362603f870c44ebe739b03ad32e08894461d0db07f`; embedded JSON SHA-256 `09e7a346e5e1c893d4323d20105d8f4d63`. Both were independently recomputed after download.
- A fourth probe attempt was queued 2026-12-02T17:52:55Z but had no job or artifact at this checkpoint. It is not a fresh completed readback.
- No upload or commit was attempted.

## Device and next release gates

- Desktop Commander localhost: OFFLINE; last seen 368 hours ago.
- Samsung SM-A217F current state: UNKNOWN. No ADB, install, force-stop, permission change or device mutation occurred.
- Physical P0: BLOCKED_NOT_RUN. GPS drift/reference routes, permission transitions, screen-off service, notification controls, Pause/Resume/Finish, process-death recovery, crash/ANR/logcat and map/settings/tile behavior remain unverified.
- Repository owner permission is Admin; Google Play/API write prerequisites are still NOT_VERIFIED.
- GCP signing-key access is NOT_VERIFIED.
- Next Android versionCode 51020 remains UNALLOCATED. Allocate only after owner Play/API and signing-key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.
- No paid infrastructure.
