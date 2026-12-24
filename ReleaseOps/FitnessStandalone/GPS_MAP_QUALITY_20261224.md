# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-24)

Observed: 2026-12-24 08:36 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
Canonical checkpoint parent before the 2026-12-24 evidence update: 0141e3e016acae7495afce882a07c9cae6daeb1c

## Recovery source

- Requested ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md is absent on the canonical branch (GitHub 404).
- Latest canonical GPS report: GPS_MAP_QUALITY_20261223.md, blob d828870e4b26227aa9d27bb0aac05a572aed1618.
- Latest canonical recovery checkpoint: RECOVERY_CURRENT_20261223.md, blob eea3405bc30f34bbc7fbac12d183200fcb86f9c6.
- The two 2026-12-23 files were read directly from the canonical branch before this candidate was created.

## GPS PR #356 — merged and exact-head tested

- PR #356: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/356
- Exact tested head: 8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9.
- Exact-head Workflow #50994683894 completed SUCCESS on that SHA.
- Product 100/100, Source Contract 45/45, Backend 29/29; Android unit tests, lint, debug assembly and unsigned bundle validation passed.
- Artifact ID 17519663993; digest sha256:5ab812ba40821796b06abe1495f5296c54d1a8e936b20a20ff35f72d50bba975.
- QA package identity com.topherofit.thf.pulse.qa, versionCode 51019. Unsigned QA validation only; not a signed release or Play upload.
- Merge SHA: 6d352475b3dce0617fc4e3653b5fa281937f250d.

## Merged GPS behavior

- Confident-stationary classification requires reported speed <= 0.15 m/s and combined speed plus speed accuracy <= 0.35 m/s.
- Regression preserves 10 m of continuous 0.25 m/s walking with 0.10 m/s speed accuracy over 40 seconds.
- UI Ready freshness is 12 seconds; route ingestion remains 30 seconds.
- Boundary tests cover 12,000 ms Ready and 12,001 ms Stale.
- Existing mock, invalid-coordinate, stale, jump, provider-transition and path-to-net guards remain.
- These are source/CI results, not field-measured GPS acceptance.

## Current acquisition policy — source values

- Fused Location Provider remains preferred with HIGH_ACCURACY and a one-second target cadence.
- First accepted-fix watchdog: 8 seconds.
- No-new-accepted-fix fallback trigger: 12 seconds.
- Route-fix maximum age: 30 seconds.
- Walk/run accuracy envelope: 25 m; cycling: 40 m.
- These values are source policies, not measured phone performance.

## Activity Engine PR #350 — rebased candidate

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Previous exact-head CI on 9ec13a099c3330cabfe88a0a0e7234eda632adf5 passed Workflow #50746354134; that result does not transfer to the rebased head.
- PR #350 has been rebased onto the current Canonical checkpoint. Its current exact head and compare status are tracked in PR metadata; the PR diff is limited to three Activity Engine source/test files.
- Source changes preserve notification Pause/Resume/Stop restore-before-dispatch, durable-checkpoint Start protection, and workout-start restore-before-dispatch.
- The current rebased head requires its own exact-head Android workflow. No prior-head CI is reused as evidence.
- Keep PR #350 Draft / HOLD until exact-head CI and physical-device acceptance are both satisfied.

## Google Maps — last successful preflight evidence (2026-11-01)

- Current in-app map remains Leaflet in the local WebView with attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid. Native Google Maps, Google basemap types, Traffic and Transit are NOT_IMPLEMENTED.
- The main-branch workflow run THF Google Maps Key Preflight #41351176796 completed SUCCESS on 2026-11-01 at commit 25292d6a7b28258ca9174ac3c5e72cb133e8eb48: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/41351176796
- Its exact job log confirmed target project project-b5e10d7e-8ce8-4aa4-a15, Maps SDK for Android API (maps-android-backend.googleapis.com) ENABLED, and API Keys API (apikeys.googleapis.com) ENABLED at that time.
- The same run did NOT establish key readiness: gcloud services api-keys list returned PERMISSION_DENIED for apikeys.keys.list (the log's error metadata also names serviceusage.apiKeys.list) under thf-release-builder@project-b5e10d7e-8ce8-4aa4-a15.iam.gserviceaccount.com.
- MAPS_KEY_SECRET was reported MISSING_OR_NOT_VISIBLE_TO_BUILDER; the run cannot distinguish a missing secret from one not visible to that identity.
- The preflight explicitly did not read or change billing configuration. This is historical evidence from 2026-11-01, not a fresh Cloud read on 2026-12-24. No key was created in this run.
- The Maps SDK enablement and key-preflight workflows remain on main only; the canonical branch has neither workflow. No workflow_dispatch run for the SDK enablement workflow was found. The preflight itself nevertheless proves the SDK was enabled at the time of its successful check.
- Actual Play App Signing SHA-1 and current API-key inventory remain unverified.
- Google's current setup guide requires a Cloud project with billing enabled and Maps SDK for Android enabled. It recommends API restriction to Maps SDK for Android plus Android application restrictions using the exact package name and SHA-1 certificate fingerprint.
- Official setup: https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Official GoogleMap API: https://developers.google.com/android/reference/com/google/android/gms/maps/GoogleMap

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory on 2026-12-24 08:36 Africa/Cairo returned:
- localhost: Offline.
- Registered device ID: 1405add5-2d27-4ea5-9362-6cdd2034edf3.
- Last seen: 884 hours ago; registered app version 0.3.3.
- No ADB command, install, app stop or device-setting mutation was attempted in this run.
- Prior blocker evidence remains recorded once in Issue #321, comment 7981770737; this run does not create a duplicate issue comment.

First-fix latency, stationary drift, measured walk/run/cycle routes, provider transitions, map tile loading, notification controls, screen-off/background and process-death remain NOT_RUN. No phone or field-GPS PASS is claimed.

## Scope guard

The Canonical checkpoint commit updates only the two ReleaseOps Markdown files named above. PR #350 changes only ActivityRestoreDispatch.kt, ActivityTrackingService.kt and ActivityRestoreDispatchTest.kt. No Health/anti-cheat, exercise-catalog, release-version, workflow, signing, Play track or upload file is changed. No paid infrastructure or billing setting is enabled.

## Next actions

1. Require exact-head Android CI for the rebased PR #350 candidate.
2. Keep PR #350 Draft until device evidence demonstrates the same activity through notification actions, background, screen-off and process death.
3. Recheck device status only on a later run; do not retry-loop while Offline.
4. Obtain owner-authorized read-only proof of existing Cloud billing, Maps SDK state, key-management access and the actual Play App Signing SHA-1.
5. Only after those prerequisites, provision a package/SHA-1/API-restricted Maps key and integrate Google basemap types plus supported Traffic/Transit layers.
