# TopHeroFit — Canonical Recovery Checkpoint (2026-12-04)

Observed: 2026-12-04 17:54:31Z (Africa/Cairo 19:54:31).  
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
Canonical application source head: `4828d93650ccb8ab334dcd39e159d057ac8896ca`  
ReleaseOps branch head before this checkpoint update: `02ca7a751a36b70297a0a0e82aafb10831bc0dab`  
Package: `com.topherofit.thf.pulse`  
Scope: TopHeroFit only.

## Integrations completed on 2026-12-04

Two disjoint source handoffs were merged only after their exact PR heads completed Android CI successfully.

### PR #329 — validate restored GPS checkpoint anchors against sport accuracy limits

- Tested source SHA: `a47ca7d9d67678d01cc61d00cec93d3e083013c4`.
- Exact-head CI: [47279154633](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47279154633) — SUCCESS.
- Product tests: 85/85; source-contract tests: 45/45; backend tests: 29/29.
- Android API 36 setup, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, and `:app:bundleRelease` — SUCCESS.
- Candidate artifact: 15814916099; ZIP digest reported by Actions: `bfda9cb022ec7b9dbc39c2be16cc7f0aa7d073393870449dcc3f48766216efef`.
- QA APK SHA-256: `9d8d6782a0b8273de4cb61e8287bbdca961da12108932f97226d50d64cd5bb4e`.
- Unsigned validation AAB SHA-256: `452ec0483243f0289b94835d0ae1bf5f4f02fcb9e2fc58a97da536ef540733eb`.
- Squash merge SHA: `c24c18287ce9ce6f1490f452309b1938e12a4301`.
- Changed files: `GpsFixGate.kt`, `ActivitySessionCheckpoint.kt`, and `ActivitySessionCheckpointTest.kt`.

The mode-specific accepted horizontal accuracy limit is now centralized: walk/run <=25m and cycling <=40m. A restored live anchor requires both the checkpoint's saved last accuracy and final route-point accuracy to satisfy the current sport threshold. If not, the historical route remains visible but the live anchor is discarded; the next accepted fix begins a new measurement window, preventing distance bridging. Tests cover exact boundaries and values immediately above them. This is source-policy hardening, not physical GPS accuracy evidence.

### PR #330 — reject unmapped exercise types at Health provenance presentation

- Tested source SHA: `1d2cc2ae4167a52aa711cfd2fca8a1808e158920`.
- Exact-head CI: [47342458634](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47342458634) — SUCCESS.
- Product tests: 85/85; source-contract tests: 45/45; backend tests: 29/29.
- Android API 36 setup, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, and `:app:bundleRelease` — SUCCESS.
- Candidate artifact: 15846916364; ZIP digest reported by Actions: `4fc0183bcac756ebe2500957e7f80a9d9f5b60d24f1f7f9656eaf87643756ce9`.
- QA APK SHA-256: `971fb76a2f163b841cc8b1f9160845878be1dab2208c803458c8f9cc3e7a3c70`.
- Unsigned validation AAB SHA-256: `239c2a270d95ca51492722b8bf5189441f8ada94c52b7d5daf7e15e4bbeae64e`.
- Squash merge SHA / final application source head: `4828d93650ccb8ab334dcd39e159d057ac8896ca`.
- Changed files: `HealthRecordProvenancePresentationPolicy.kt` and its test.

The presentation boundary now independently rejects exercise-session types not recognized by the reviewed mapper/reconciliation allowlist, while retaining supported `OTHER` strength-training evidence. This prevents an unmapped future type from being displayed as reward-eligible based on stale upstream flags.

### Post-merge verification

- The five changed source/test files were fetched from both PR heads and the canonical branch. All five canonical blob SHAs exactly matched their tested PR blob SHAs.
- The two handoffs were disjoint: three GPS checkpoint files and two Health presentation files.
- Canonical push run [47391793715](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47391793715) completed SUCCESS on exact merged head `4828d93650ccb8ab334dcd39e159d057ac8896ca`.
- Jobs: `changed-app` SUCCESS; `competition-backend` SKIPPED; `deterministic-build` SKIPPED by the canonical-branch workflow guard.
- This is not a combined-tree Android build. No signed release AAB was produced.
- Both PR candidate AABs are unsigned validation outputs using QA package `com.topherofit.thf.pulse.qa` and validation versionCode 51019. They are not Play artifacts.

## GPS / Maps status

- Canonical in-app map remains Leaflet in the local WebView with attributed OpenStreetMap streets, OpenTopoMap terrain, and EOX Sentinel-2 imagery.
- No Google Maps SDK, archived Google Maps Rx, Maps billing, or Maps API key is needed for this open-source stack.
- `GpsFixGate` admits eligible fixes; `GpsDistanceAccumulator` remains the only distance-credit source.
- PR #329 hardens restoration of old anchors. It does not establish physical GPS accuracy, stationary drift, or background reliability.

### PR #284 — HOLD, Draft, unmerged

- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Actual current PR head: `274155eafdfff381009ef5814a621f32b225f1a8` (not the originally supplied `3fcbe6ac...`).
- Current PR base SHA: `f596bcf722d5fac810538907ad6180999774bfc3`; original handoff base was `9b5db58e809fa7d5e639bc4ee55df03d100467e8`.
- Against current canonical source: 19 ahead / 237 behind, diverged; 13 changed files.
- No exact-head CI exists for current head `274155e...`.
- Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) passed only for historical SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; its artifact is no longer listed.
- Historical run 42694199295 failed after an API upload truncated `MainActivity.kt` at the 1,000-line read limit. The 1,146-line file was restored and `motionSnapshot` verified at the historical candidate; that does not validate today's PR head.
- Current #284 overlaps canonical code in `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt`, and `test_source_contract.py`. The old `app.js` hunk regresses canonical status/metric presentation; provider/service hunks are stale against merged activity work.
- The only plausible unique delta is a minimal Android Location Settings bridge/button when device-wide location is off. PR #93 still owns `MainActivity.kt` and `AndroidManifest.xml`; do not extract it until that lease is released.
- Keep #284 Draft. Do not merge or cherry-pick wholesale. No Google Maps SDK/Rx, billing, key, or paid basemap.

## Current PR ownership and leases

- #93 remains Draft and owns `MainActivity.kt`, `AndroidManifest.xml`, Health Services/settings bridge, strings and source-contract changes. Head `1cc08cef7dae7f432275fd23960f4390a49db14c`, base `a2000151de09adaf4344e8d2626b14cc0140aa0e`, 2 ahead / 540 behind canonical, 12 files, no exact-head CI.
- #284 remains Draft as detailed above.
- #118 remains open for physical P0 evidence tooling; target device is offline and no device PASS exists.
- #216/#217 remain a Draft stacked workout-resume/stale-state pair; do not merge #216 alone. No exact-head CI.
- #224 remains Draft for offline demo motion; shared WebView surface and physical offline acceptance are incomplete.
- #248 remains Draft for display-only GPS route smoothing; it has no verified production call site and must never feed distance or metrics.
- #160 remains Draft for exercise-catalog Arabic cue cleanup; outside this GPS/release gate.
- Issue #321 remains open for physical process-death, acknowledgement retry, duplicate delivery and history-clear acceptance after the #324 source implementation.

## Activity session durability

- PR #324 merged a two-phase finished-activity handoff: native pending snapshot with stable ID; idempotent WebView localStorage write/readback; native acknowledgement removes only the matching pending snapshot.
- Source implementation is merged; physical process-death and retry acceptance is not complete.
- Session persistence must still be tested through process kill/relaunch, repeated delivery, notification Stop, in-app Stop, pause/resume and history clear on the target device.

## Health, truthful metrics and anti-cheat

- Five canonical Health Connect permissions and four read families remain: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES.
- No Heart Rate reader or permission exists.
- #325 exact writer identity, #327 raw recording-method consistency, #328 writer-key identity and #330 unmapped exercise-type presentation guard are source-policy protections, not hardware attestation.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired. Do not stack uncalibrated gates or use its pairwise distance as credited distance.
- GPS rewards and payouts remain disabled. `strength_volume_kg_reps` remains provisional.

## Latest live Google Play state readback

Fresh read-only state probe: [run 47391985001, attempt 1](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47391985001), completed 2026-12-04 17:54:31Z.

- Probe job: 145247481172 — SUCCESS.
- Readback artifact: 15870269028.
- ZIP SHA-256 independently recomputed after download: `7d8debfb691f0098176e57247256a4adfa98bf1184baebfaa2dbeb1bedc483d4`.
- Extracted `fitness-publication-state.json` SHA-256 independently recomputed: `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`.
- Package: `com.topherofit.thf.pulse`; contact: `TopHeroFit@gmail.com`.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not listed / not verified.
- `uploadAttempted=false`; `commitAttempted=false`. The probe created and deleted a temporary empty Play edit to read details/listings/tracks; it made no persisted listing, track, release, version, upload or commit change.
- Current Arabic listing title: `Top Hero Fit: لياقة ونشاط`; English title: `Top Hero Fit: Fitness & GPS`.
- The listing describes GPS sessions for walking/running/cycling, background sessions with an ongoing notification, offline-ready exercise content and estimated calories/derived metrics. It explicitly says derived metrics are estimates and GPS quality depends on device, location and surroundings. No listing edit was made.

This is the latest independent Play readback as of this checkpoint. It is not evidence that the current source head is installed or that physical tracking works.

## Device and release gates

- Desktop Commander `localhost`: OFFLINE, last seen 416 hours ago. Samsung SM-A217F state is UNKNOWN; no ADB device was available.
- Last historical device-wide `location_mode=0` observation was not independently re-read. No device setting was changed.
- Physical P0: BLOCKED_NOT_RUN. Required: stationary drift, measured walk/run/cycle routes, first-fix latency, accuracy/jump review, provider transitions, permission changes, screen-off/background, persistent notification actions, Pause/Resume/Finish, process-death recovery, map tiles/settings behavior, crash/ANR/logcat.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- No combined-tree Android build or signed AAB exists for source head `4828d936...`.
- Next versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing reconciliation and physical acceptance.

## Separate route-sync gap

Completed GPS route history remains in WebView localStorage. No authenticated backend route-sync path has been verified or implemented. After GPS behavior is physically validated, inspect existing account/backend contracts and design opt-in backup with explicit location consent, retention/deletion semantics and no precise-location upload by default. This is separate from the 1-second local map refresh.

## Next actions

1. Restore authorized Desktop Commander/ADB visibility; perform read-only device/session preflight first and do not stop an unknown active session.
2. Run physical GPS and session P0 on SM-A217F and record exact evidence.
3. Rebase/reconcile #93, preserve least-privilege Health scopes and run exact-head CI before merging.
4. After #93 releases MainActivity/Manifest, extract only the minimal Location Settings bridge from #284, then exact-head CI and physical P0.
5. After GPS acceptance, inspect account/backend contracts and document the opt-in route backup/deletion model.
6. Only after owner API/key, exact final-head Android CI and physical P0 gates pass, allocate 51020, sign a new AAB, and independently read back that exact artifact in Play Internal.
