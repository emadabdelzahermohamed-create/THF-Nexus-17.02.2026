# TopHeroFit — Canonical Recovery Checkpoint

**Observed:** 2026-11-28T17:24:48Z  
**Repository:** emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
**Canonical branch:** agent/codex/fitness-recovery/20261023  
**Canonical application head:** 152187d67de6a1e8f267f6e9b15145b34f1f2009

## Executive state

- TopHeroFit only. This repository and branch remain the sole canonical application, release/version, signing and Google Play writer.
- PR #317 (Health Connect raw-type provenance guard) is merged at 4cce302db81adbea75f8b9d454c59e0168f0fea2.
- PR #316 (GPS/activity engine and recoverable foreground-service start) is merged at 152187d67de6a1e8f267f6e9b15145b34f1f2009.
- Both integrations were exact-head CI tested. PR #316 was rebased onto the merged #317 tree and the combined tree passed CI before merge.
- The six #316 source/test blobs and two #317 source/test blobs were independently read back from the canonical merge commit and match the tested heads.
- No production versionCode was allocated, no AAB was signed, and no Google Play upload, edit commit, track change or Production promotion occurred.
- PR #284 remains Draft; its current head has no exact-head CI and is 189 commits behind the canonical head.
- Physical P0 remains BLOCKED_NOT_RUN because Desktop Commander localhost is Offline; the Samsung SM-A217F state is unknown. No ADB or phone mutation was performed.
- No paid infrastructure was used.

## Merged Health provenance / anti-cheat guard — PR #317

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/317
- Exact head: 71c7b74afa0464c214914a9fc9f17240f9f53d70
- Exact-head workflow: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46149251292
- Result: Product 84/84; Source Contract 35/35; Backend 29/29; Android Unit 355/355; failures 0; ignored 0.
- Artifact 15264854000 ZIP SHA-256: 0302215f121a127dfadc99f6fe656dd23e1bad1142bfc3a545da9bbf2c26baa1; downloaded and independently rehashed.
- QA APK SHA-256: 573d0776f702cc6ffbc8052c5939a2b4e4b732ba767470e2c1ec5048785e4548.
- Validation AAB SHA-256: 17b39e41d68be8d5e47c97bb9765baa831ec8117dd70aca88a8f258fe91caef0; jarsigner confirms unsigned.
- Merge SHA: 4cce302db81adbea75f8b9d454c59e0168f0fea2.
- Behaviour: raw Health Connect exerciseType is re-mapped at reconciliation; unknown types fail closed as UNSUPPORTED_EXERCISE_TYPE; mismatched raw/canonical activity kinds fail closed as EXERCISE_TYPE_KIND_MISMATCH; unverified evidence remains preserved but is not reward-verified.
- Only HealthExerciseSessionReconciliationPolicy.kt and its unit test changed. No manifest, permission, Health reader or GPS source changed.

## Merged GPS/activity engine — PR #316

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/316
- Rebased exact head: afe98fbeee504ff9c94f6f0f50aed63777c95d69
- Exact base: 4cce302db81adbea75f8b9d454c59e0168f0fea2
- Exact-head workflow: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46169901306
- Result: Product 84/84; Source Contract 42/42; Backend 29/29; Android Unit 365/365; failures 0; ignored 0.
- Android API 36 / Kotlin / Gradle / debug APK / unsigned AAB validation PASS; Gradle BUILD SUCCESSFUL in 2m 21s.
- Lint: 0 errors, 13 warnings, 1 hint.
- Artifact 15272889135, 63,108,564 bytes; ZIP SHA-256 6ccbd7b0a180a17032c313858211980e7f8deda74968b490fa90c4efddecf3ec, independently downloaded and rehashed.
- Embedded SOURCE_SHA: afe98fbeee504ff9c94f6f0f50aed63777c95d69.
- QA APK SHA-256: 61c2e72d97df1c72c3d8eda9f6fa2fb4d3aef6b86d8aca38ccdee97226895fea.
- Validation AAB SHA-256: 57d6252231c3a9ba13ad280d69bd44e76cfb248d4f2bb686f289d375e125cafc; jarsigner confirms unsigned.
- QA identity: com.topherofit.thf.pulse.qa, versionCode 51019, versionName 5.0.0-v2-alpha19-debug. This is not a production release candidate.
- Merge SHA: 152187d67de6a1e8f267f6e9b15145b34f1f2009.
- New behaviour: Fused/framework source arbitration, monotonic cross-provider transitions, permission revoke/downgrade cleanup and same-session re-registration, conservative stationary re-anchoring, 30-second continuity cap / 120-second stable movement anchor, Android 14+ LOCATION/HEALTH foreground-service type selection, and recoverable foreground-promotion denial handling.
- If process-death restore cannot promote the service, the durable activity checkpoint is retained for a later eligible retry. A new activity that cannot start is refused and does not claim to be tracking.
- Six source/test files only; no manifest/permission, release, signing or Play change.

## Canonical post-merge verification

- Canonical branch head is 152187d67de6a1e8f267f6e9b15145b34f1f2009.
- Post-merge workflow 46170321244 completed SUCCESS, but deterministic-build was SKIPPED and no artifact was produced. Do not describe this as a post-merge Android build.
- The exact combined PR #316 head above was built and tested on base 4cce302db81adbea75f8b9d454c59e0168f0fea2 before merge.
- All eight merged source/test blob SHAs were fetched from the canonical merge commit and matched the tested source blobs.

## PR #284 — OSM map/settings handoff

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: agent/codex/gps-open-source-stack-20261109
- Current head: 274155eafdfff381009ef5814a621f32b225f1a8
- Current compare to canonical head: 19 ahead / 189 behind; diverged; 13 files.
- Historical run 42694452852 succeeded only for historical SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee. Current head 274155e... has no exact-head CI. Historical artifact 13707718861 is no longer returned by GitHub.
- The earlier truncated MainActivity upload was repaired: current MainActivity is 1,146 lines, blob SHA-1 9d92bc47dfe317e1739b1d952f22ac00b10c00f6; motionSnapshot() and openLocationSettings() are present. This is source integrity only.
- app.js blob SHA-1 4dc443a4d24a84b88e2256338e17d8000a2c93a8; it contains the location-settings button and calls the native bridge.
- The 13-file diff overlaps merged #316 GPS/service files, #93 MainActivity/Manifest ownership, and #216/#224 WebView app.js/index.html ownership.
- Keep Draft. Do not merge or cherry-pick wholesale. Extract only a truly disjoint map/settings delta after shared owners release those files, then exact-head CI and physical map/location P0.
- Do not add archived Google Maps Rx, Google Maps SDK billing, a Maps key or Google basemap.

## Map, GPS and metric boundaries

- Map remains Leaflet in Android WebView with OpenStreetMap-derived raster tiles; OpenTopoMap and EOX Sentinel-2 are optional layers.
- HTTP tile cache headers are respected; this is not offline tile-pack storage, bulk prefetch or guaranteed offline maps.
- GpsFixGate is the signal-admission gate. GpsDistanceAccumulator is the only distance-credit path.
- Display smoothing must not alter distance, pace, speed or rewards.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains tested but unwired; do not stack it as a second per-fix filter without one unified false-positive policy.
- GPS reward eligibility remains false; no THF GPS payouts are authorized.

## Health and competitions

- #317 now verifies raw Health exerciseType against canonical activity kind.
- #314 HealthSportMapper specific-ID priority is merged; #312 unknown Health types fail closed; #310 non-transitive Health session-window quarantine is merged.
- #93 Health Services remains Draft: 19 declared scopes versus the canonical five; hold for scope minimization and privacy/Play Data Safety reconciliation.
- #269 competition backend is merged but provisional strength_volume_kg_reps only. No independently verified GPS leaderboard; rewardEligible=false; no THF payouts.

## Session persistence and offline exercise work

- #316 preserves the durable native activity checkpoint when process-death restore is blocked by an OS foreground-service denial. Exact-head CI passed; CI does not prove physical process-death, notification, background or screen-off behaviour.
- #216 active-workout resume remains Draft and is stacked on #214. Its parent chain is #211 → #212 → #213 → #214 → #216; the branch compares 201 commits ahead / 347 behind the current canonical head because it carries a large exercise-experience stack. Its five-file delta relative to #214 has local Node 5/5 and V8 harness 18/18, but GitHub Actions exact-head runs are 0.
- #216 must not be integrated alone: its stale-session render path could clear a persisted workout whose exercise is no longer in the catalog.
- #217 is the follow-up stacked on #216 (7 commits ahead / 0 behind; 15 files). It adds the stale-session render guard and offline/catalog/test-harness follow-ups. Local Node 42/42 and Python 50/50 pass; GitHub Actions exact-head runs are 0. Keep both #216 and #217 Draft until the relevant delta is isolated/rebased on canonical, exact-head CI passes, and physical WebView/session acceptance is complete.
- #224 offline active-workout demos remains Draft and stacked on #223; native WebView/device acceptance is incomplete. It also owns overlapping WebView surfaces; do not merge alongside #216/#284 without resolving file ownership.
- #248 route-display smoother remains Draft without a verified production call site; do not merge an unused or duplicate smoothing path.

## Latest Google Play readback

- Latest available fresh readback: 2026-11-27T17:51:42Z, run 45872277536 attempt 2.
- Internal 51019 Completed; Alpha 51007 Draft; Production not listed / not verified.
- Artifact 15222725086 ZIP SHA-256 79b0718acfbf63d60324011832c11ac69b578c4894203d621998b86efb3577ef; embedded JSON SHA-256 09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63. Both were downloaded and independently rehashed again on 2026-11-28.
- Package com.topherofit.thf.pulse; Arabic and English listings present; support email TopHeroFit@gmail.com; derived calories and metrics are described as estimates.
- uploadAttempted=false; commitAttempted=false. No listing, track, version, upload or commit mutation.
- No fresh live Play readback was available on 2026-11-28; retain 2026-11-27 as the latest verified state.

## Device / physical P0

- Desktop Commander localhost: OFFLINE; last seen about 271 hours before the 2026-11-28 check.
- Samsung SM-A217F current app/session state: UNKNOWN. Preserve a possible owner session. No ADB, install, launch, force-stop, notification, permission or location-setting action occurred.
- P0 remains BLOCKED_NOT_RUN:
  1. 60-second stationary drift.
  2. Measured walk/run/cycle routes.
  3. Precise/approximate downgrade, revoke and regrant.
  4. First-fix latency, accuracy, provider transitions and map marker truthfulness.
  5. In-app navigation, screen-off and background continuation.
  6. Persistent notification Pause/Resume/Finish.
  7. Process-death restore without stopped-time credit.
  8. Crash, ANR and Logcat.
- When the device reconnects, begin with read-only package/process/notification/location state; do not interrupt an active session.

## Release gates

- Last Play Internal versionCode: 51019.
- Next versionCode: 51020, UNALLOCATED.
- Owner Google Play/API write prerequisites and GCP Secret Manager signing-key access remain NOT_VERIFIED. GitHub repository admin permission does not prove Play API or signing-key access.
- Existing signed 51019 AAB record remains preserved, but its old artifact is no longer retrievable for fresh rehash. New #316 and #317 AABs are unsigned QA validation artifacts.
- Allocate 51020 only after owner API/key prerequisites, exact final-head Android CI and physical P0 pass.
- Production remains NOT_VERIFIED and blocked by physical P0 plus policy/privacy gates.

## Separate route-sync gap

- Finished GPS route history remains in WebView localStorage.
- No authenticated backend route-sync endpoint/table or precise-location upload path has been verified.
- After #284 is validated, inspect existing account/backend contracts and design opt-in backup/sync with explicit location consent, retention/deletion semantics and no precise-location upload by default.
- One-second local GPS-to-map refresh is not cloud route sync; no route-sync implementation or upload claim is made.
