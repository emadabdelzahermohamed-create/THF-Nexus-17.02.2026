# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-23)

Observed: 2026-12-23 08:06 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023

## Recovery source

- Requested ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md is absent on the canonical branch (GitHub 404).
- Latest canonical GPS report before this run: GPS_MAP_QUALITY_20261208.md, blob b7637e6940794bd16d96b148a39b8086cea64452.
- Latest canonical recovery checkpoint before this run: RECOVERY_CURRENT_20261208.md, blob 0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba.
- Canonical base used by the GPS candidate: c123fd9e0907af08dd7d67fa64c45216c7024a03.

## GPS PR #356 — merged after exact-head CI

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/356
- Exact tested PR head: 8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9.
- Exact-head Workflow #50994683894: SUCCESS; GitHub reports the workflow completed on that exact SHA.
- Product regression 100/100, Source Contract 45/45 and Backend regression 29/29: PASS.
- Android testDebugUnitTest, lintDebug, assembleDebug and unsigned bundleRelease validation: PASS.
- changed-app and deterministic-build: SUCCESS; competition-backend: SKIPPED.
- Candidate artifact ID 17519663993; GitHub artifact digest sha256:5ab812ba40821796b06abe1495f5296c54d1a8e936b20a20ff35f72d50bba975.
- QA package identity com.topherofit.thf.pulse.qa, versionCode 51019. The AAB validation is unsigned; this is not a release build, signed artifact or Play upload.
- Merge SHA: 6d352475b3dce0617fc4e3653b5fa281937f250d.
- PR changed exactly eight files: GpsDistanceAccumulator.kt, GpsFixPresentationPolicy.kt, their two unit-test files, and four ReleaseOps reports/checkpoints. No Health/anti-cheat, exercise-catalog, release, workflow, signing or Play file was in PR #356's changed-file list.
- A post-merge compare from the prior canonical base also shows a separate HealthRecordEvidencePolicyTest.kt addition not present in PR #356's file list. This run did not create or edit that file; it is not part of the GPS PR.

## Merged GPS behavior

### Slow-walking distance integrity

- Keep combined speed-plus-accuracy stationary confidence bound at 0.35 m/s.
- Add a separate reported-speed cap of 0.15 m/s before classifying a valid speed-accuracy observation as confidently stationary.
- Regression preserves 10 m of continuous 0.25 m/s walking with 0.10 m/s speed accuracy over 40 seconds.
- Existing stationary-drift, mock, invalid, stale, jump, provider-transition and path-to-net guards remain in place.
- This is a source regression result, not a field-measured distance result.

### Truthful location freshness

- GpsFixPresentationPolicy Ready-state observation threshold now references ActivityLocationFallbackPolicy.ACCEPTED_FIX_STALE_TIMEOUT_MS (12,000 ms).
- At exactly 12,000 ms, a fresh accepted observation remains Ready; at 12,001 ms it becomes Stale.
- GpsFixGate route/distance ingestion remains independently capped at 30,000 ms.
- A raw observation that is fresh but not accepted remains Filtered; it is not described as a weak or accepted fix.
- Accepted accuracy is displayed only for a Ready state; paused, stale and filtered states do not show accepted accuracy.

## Existing location acquisition policy — unchanged in this merge

- Fused Location Provider remains the preferred source with HIGH_ACCURACY request policy and a one-second target cadence.
- First accepted-fix watchdog: 8 seconds.
- No-new-accepted-fix fallback trigger: 12 seconds.
- Route-fix maximum age: 30 seconds.
- Existing walk/run accuracy envelope: 25 m; cycling: 40 m.
- Existing generation, pause and provider guards remain source-level controls. They do not prove real device performance.

## Google Maps — current evidence and owner gate

- Current in-app map remains Leaflet in the local WebView with attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid.
- The Maps SDK enablement and read-only key preflight workflows are present on the default main branch only; both paths return 404 on canonical branch agent/codex/fitness-recovery/20261023. The canonical branch therefore has no executable Maps enablement/preflight workflow. No workflow_dispatch run was found for the workflow-related commits or current main head; there is no repository CI evidence that the SDK is enabled in the Cloud project.
- The enablement workflow does not inspect billing; it explicitly records billing configuration as unchanged/not read. Do not treat it as proof that the billing prerequisite is satisfied.
- The key-bootstrap workflow was reverted on main in commit 25292d6a7b28258ca9174ac3c5e72cb133e8eb48; no bootstrap workflow exists on the canonical branch. Its removed candidate contained a hard-coded Android signing fingerprint with 15 octets, not a complete 20-octet SHA-1 fingerprint. Do not reuse it.
- Actual Play App Signing SHA-1, existing billing linkage, API-key management permission and key inventory remain unverified. No key was created and no billing setting was changed.
- Official Maps SDK setup requires a Cloud project with billing enabled and recommends restricting an Android key by package name, SHA-1 certificate fingerprint and allowed API.
- Official Android Maps SDK exposes NORMAL, SATELLITE, HYBRID, TERRAIN and NONE map types; traffic and transit toggles; and 3D buildings/indoor controls. These are verified implementation capabilities, not features currently integrated into TopHeroFit.
- Google Maps Native, traffic and transit remain NOT_IMPLEMENTED.

## Activity Engine

- PR #350 remains Draft / HOLD: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350.
- Exact PR head: 9ec13a099c3330cabfe88a0a0e7234eda632adf5.
- Exact-head Workflow #50746354134: SUCCESS; Android unit tests, lint, debug assembly and unsigned bundle validation passed.
- Source tests cover notification Pause/Resume/Stop restore-before-dispatch, durable-checkpoint Start protection and workout-start restore-before-dispatch.
- Physical background, screen-off and process-death acceptance remains separate and unverified. Keep PR #350 Draft until device evidence exists.

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory on 2026-12-23 08:06 Africa/Cairo returned:
- localhost: Offline.
- Registered device ID: 1405add5-2d27-4ea5-9362-6cdd2034edf3.
- Last seen: 860 hours ago; registered app version 0.3.3.
- No ADB command, install, app stop or device-setting mutation was attempted.
- Updated physical blocker recorded once in Issue #321, comment 7981770737.

First-fix latency, stationary drift, measured walk/run/cycle routes, provider transitions, map tile loading, notification controls, screen-off/background and process-death remain NOT_RUN. No phone or field-GPS PASS is claimed.

## Next execution order

1. Keep merged GPS policy changes and run the canonical candidate validation when the repository workflow produces it; do not treat the unsigned QA artifact as a release.
2. Keep PR #350 Draft until the registered device reconnects and physical process-death, notification, screen-off and background acceptance is demonstrated.
3. Obtain read-only proof of existing Cloud billing state and Maps SDK enablement. Do not create billing or paid infrastructure.
4. Obtain the actual Play App Signing SHA-1 and authorized API-key management access before creating a package/SHA/API-restricted Maps key.
5. After those prerequisites, integrate Google basemap types, traffic, transit, buildings and indoor controls with a documented fallback to the current map.

## Scope guard

This run merged only PR #356's GPS and ReleaseOps changes and added ReleaseOps checkpoint files. No Health/anti-cheat or exercise-catalog file was edited by this run. No release version, workflow, signing, Play track or upload was changed. No paid infrastructure was enabled.

## Official implementation references

- Maps SDK setup, billing prerequisite and Android package/SHA-1/API restrictions: https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Android map container and integration guide: https://developers.google.com/maps/documentation/android-sdk/map
- GoogleMap map types, traffic, transit, buildings and indoor API: https://developers.google.com/android/reference/com/google/android/gms/maps/GoogleMap
- FusedLocationProviderClient permissions and background behavior: https://developers.google.com/android/reference/com/google/android/gms/location/FusedLocationProviderClient
- Android current versus last-known location guidance: https://developer.android.com/develop/sensors-and-location/location/retrieve-current
