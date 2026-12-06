# TopHeroFit — Canonical Recovery Checkpoint (2026-12-06)

Observed: 2026-12-06 17:59:00Z (19:59:00 Africa/Cairo), latest publication-state artifact creation time.
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Application source head after PR #334: d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0
ReleaseOps tip at latest read-only Play probe trigger: 6562dc9a4f33069aeb20613e2ab04080fe2c8c7d
Package: com.topherofit.thf.pulse
Scope: TopHeroFit only.

## Integrations completed on 2026-12-06

### PR #333 — permission-aware Fused Location contract is now exercised by CI

- Tested PR head: 8b42693db83468781a5ac16dd3e3417e71b88e24.
- Exact-head candidate CI: [47620166558](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47620166558) — SUCCESS.
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED (not part of this change).
- Two changed files only: product-discovered GPS Fused contract test and corrected standalone Fused contract test.
- The contract now checks HIGH_ACCURACY, 1-second cadence, zero cached age/batching, permission-level granularity, fine-permission-gated waitForAccurateLocation, weak-fix rejection before route/distance advancement, and mock/missing-accuracy/speed-accuracy provenance.
- Candidate artifact: 15974829416; GitHub artifact digest sha256:8f5f55bbd97712aae315cc3bdca129b840e6dff4c12ff4a07cf2a509e5ae2390.
- Squash merge SHA: 14d0922d649447c50f74a935afb68e4539c3aec2.
- Both changed file blobs were re-read from the canonical branch and exactly matched the tested PR-head blobs.

This adds CI coverage only. It does not change GPS production behavior or establish physical GPS accuracy.

Post-merge push run [47680895716](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47680895716) on merge SHA 14d0922d649447c50f74a935afb68e4539c3aec2: changed-app SUCCESS; deterministic-build SKIPPED; competition-backend SKIPPED. After #334, canonical push run [47682130022](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47682130022) on merge SHA d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0: changed-app SUCCESS; deterministic-build SKIPPED; competition-backend SKIPPED. No combined-tree Android build or signed release AAB exists for the current source head.

### PR #334 — exact Health Connect swimming device labels (merged)

- Original handoff head: f2776ee160e2d79993386b064ee3be69941f296e; its first exact-head CI passed, but the base advanced.
- Rebased head: cc32182b6de6c15056914b8c50cb3f504e6c72b4, parented directly on canonical base 3ec457f7f7467ea17b5c0616fea36bae8f98304e.
- Rebased exact-head candidate CI: [47681690264](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47681690264) — SUCCESS. Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Candidate artifact: 16001760827; GitHub digest and independently recomputed downloaded ZIP SHA-256: 390f08e857ed7c7ed3a7297d67f221da7eab5110f00be6ea20665e63856028c6. Archive contains debug APK, unsigned release AAB and test/lint reports. AAB has no META-INF signature entries; this is QA evidence, not a signed release artifact.
- The tested PR-head Git tree b9f86016abcc7aeb621dce9f5b1f8c1cb8c2417b exactly equals the merge commit tree.
- Squash merge SHA: d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0.
- Two changed file blobs were re-read from the canonical branch and exactly matched the tested PR-head blobs.
- It restricts swimming metadata to exact mapper labels watch and fitness_band; aliases, case/whitespace variants and missing device metadata fail closed.
- This is a metadata policy guard, not physical watch attestation or proof that a swim occurred.
## GPS / Maps checkpoint

- Canonical map remains Leaflet in Android WebView with attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 imagery.
- Display smoothing is presentation-only. GpsDistanceAccumulator remains the sole distance-credit source.
- PR #329 merged sport-specific restored-anchor checks: walk/run <=25m; cycling <=40m. Source-policy only.
- PR #331 added stationary-speed regression tests only; it did not change production GPS behavior.
- PR #333 now makes the actual permission-aware Fused contract discoverable in the candidate Product suite. It is test coverage, not a new GPS algorithm.
- PR #284 remains Draft/HOLD. Live head 274155eafdfff381009ef5814a621f32b225f1a8; PR base SHA f596bcf722d5fac810538907ad6180999774bfc3. Compared with the pre-checkpoint canonical tip f70c768073a1010aeb514a188f9d16601a3d92a0: 19 ahead / 252 behind, diverged; 13 files. Subsequent PR #334 merge and checkpoint commits move the base further forward. No workflow run exists for the live head.
- Historical run 42694452852: changed-app SUCCESS, deterministic-build SUCCESS, competition-backend SKIPPED, but no artifacts are currently listed. It validates only old SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee.
- Historical run 42694199295: deterministic-build FAILURE after the MainActivity upload was truncated at the 1,000-line read limit; no artifacts are listed. The earlier 1,146-line restoration and motionSnapshot check are not current-head evidence.
- #284 overlaps canonical app.js, ActivityTrackingService.kt, MainActivity.kt and test_source_contract.py. Its old app.js presentation and service/provider hunks are stale against the canonical GPS and finish work. #93 still owns MainActivity.kt and AndroidManifest.xml.
- Do not merge or cherry-pick #284 wholesale. Only candidate unique delta is a minimal Location Settings bridge/button after #93 releases shared native files, followed by exact-head CI and physical location/map P0.
- Latest explicitly reported SM-A217F GPS checkpoint had app fine/coarse permission granted but device-wide location_mode=0. This was not rechecked in this run and no device setting was changed.


### Current GPS UI gap

The canonical ActivityTrackingService emits gpsFixState=paused, but current app.js does not render a paused label and falls through to the acquiring-location text. index.html has no Location Settings button and MainActivity has no openLocationSettings bridge. PR #284 contains this UI/bridge but is stale. Its older provider fallback removes Fused after framework registration; canonical service instead keeps Fused as a guarded recovery candidate and promotes only a fresh, at-least-as-accurate fix. Do not take #284's provider/service hunks. Extract only the minimal paused UI, Location Settings button/bridge and unique TopHeroFit User-Agent after #93 releases MainActivity ownership, then exact-head CI and physical P0.

## Activity session durability

PR #324 is merged and source-level two-phase finish is present:
- Tested PR head 84c80b176527fbd066f2fbc94c04ab472b9bf3e6.
- Exact-head CI [46937732296](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46937732296) — SUCCESS.
- Merge SHA 218c9c78cdc17e9b4c622fe9f0204be6c93a7b05.
- Native persists a stable-ID pending finish snapshot synchronously before clearing the active checkpoint and refuses to overwrite a different unacknowledged snapshot.
- WebView writes finished history, reads it back, then acknowledges the matching ID; Native commits acknowledgement before removing only that pending snapshot.
- In-app Stop and notification Stop share the same transaction.
- Issue #321 remains OPEN for physical process-death, acknowledgement retry, duplicate delivery, history-clear and relaunch acceptance. No phone PASS is claimed.

## Health, truthful metrics, anti-cheat and competitions

- Five canonical Health Connect permissions and four read families remain: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No Heart Rate reader or permission exists.
- #325 exact writer identity, #327 raw recording-method consistency, #328 writer-origin key identity, #330 unmapped exercise-type presentation guard, #332 timestamp overflow guard, and #334 exact swimming device labels are metadata/policy protections, not hardware attestation. #334 is still Draft and unmerged.
- GpsFixGate is admission policy; GpsDistanceAccumulator is the sole distance-credit source.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains tested but unwired. Do not stack uncalibrated gates.
- GPS rewards and payouts remain disabled; strength_volume_kg_reps remains provisional.
- competition-backend was skipped on the latest canonical push after #334. No competition leaderboard reward/payout authorization is established.

## Separate route-sync gap

Completed GPS route history remains in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After physical GPS acceptance, inspect existing account/backend contracts and design opt-in backup with explicit location consent, visible retention/deletion semantics, and no precise-location upload by default. This is separate from the 1-second local GPS-to-map refresh.

## Latest live Google Play readback

Fresh read-only probe [run 47682366774](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47682366774), completed successfully 2026-12-06 17:59:03Z after PR #334 merged. The probe read the Play state after the Health policy integration.

- Probe job 146186145423 — SUCCESS.
- Readback artifact 16001536517; GitHub digest sha256:5bf64a169f4ed0daf3c29c42f0dcbfd3060afc968d4ba857dbad6b45ff0d6db4.
- Downloaded artifact and independently recomputed ZIP SHA-256: 5bf64a169f4ed0daf3c29c42f0dcbfd3060afc968d4ba857dbad6b45ff0d6db4.
- Extracted fitness-publication-state.json SHA-256 independently recomputed: 09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8d4f63.
- Probe head: 6562dc9a4f33069aeb20613e2ab04080fe2c8c7d; artifact created 17:59:00Z.
- Package: com.topherofit.thf.pulse; support email: TopHeroFit@gmail.com.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not listed / not verified.
- uploadAttempted=false; commitAttempted=false. Probe created and deleted a temporary empty edit; no persisted listing, track, release, version, upload or commit change.
- Arabic title: Top Hero Fit: لياقة ونشاط; English title: Top Hero Fit: Fitness & GPS.
- Listing continues to describe GPS walk/run/cycle sessions, background sessions with ongoing notification, offline-ready exercise content and estimated calories/derived metrics. It states GPS quality depends on device, location and surroundings.

## Device and release gates

- Desktop Commander / ADB: no current device session available. Latest device preflight recorded in the prior checkpoint is 2026-11-01; Samsung SM-A217F current state is UNKNOWN.
- Physical GPS/session P0: BLOCKED_NOT_RUN. No ADB, app Stop, install, session action or device setting mutation was attempted in this run.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Exact-head Android candidate CI [47681690264](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47681690264) passed on PR head cc32182b6de6c15056914b8c50cb3f504e6c72b4; its Git tree b9f86016abcc7aeb621dce9f5b1f8c1cb8c2417b exactly matches merge source head d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0. Candidate artifact 16001760827 ZIP SHA-256 390f08e857ed7c7ed3a7297d67f221da7eab5110f00be6ea20665e63856028c6 contains QA APK and unsigned release AAB at versionCode 51019. No signed release AAB exists for this source tree.
- Next Android versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing reconciliation and physical acceptance.

## Next actions

1. Restore authorized Desktop Commander/ADB visibility; perform read-only device/session preflight first and do not stop an unknown active session.
2. Run physical GPS P0: stationary drift, measured walk/run/cycle routes, first-fix latency, accuracy/jump rejection, provider transitions, permissions, screen-off/background, map settings and crash/ANR/logcat.
3. Run physical session P0: pause/resume, notification Stop, in-app Stop, process death, acknowledgement retry, duplicate delivery and history clear.
4. Rebase/reconcile #93 on current canonical source; preserve Health scopes and run exact-head CI before merging.
5. Rebase #334 on the current canonical branch and rerun exact-head CI; merge only if still disjoint and all gates pass.
6. After #93 releases MainActivity/Manifest, extract only the minimal Location Settings bridge from #284, then exact-head CI and physical P0.
7. After GPS acceptance, inspect account/backend contracts and document opt-in route backup/deletion.
8. Only after owner API/key, exact final-head Android CI and physical P0 pass, allocate 51020, sign a new AAB, and independently read back that exact artifact in Play Internal.
