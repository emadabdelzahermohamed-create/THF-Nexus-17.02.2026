# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-26)

Observed: 2026-12-26 08:06 Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Canonical HEAD before evidence update: bdd0465c0d9edf0101b2261bdcf0ae2201d2139f

## Recovery lookup

- Requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md`: absent on Canonical (GitHub 404).
- Newest prior GPS report: `GPS_MAP_QUALITY_20261225.md`, blob `081a376c43b214c37ce8e00db00ae746f020def0`.
- Newest prior recovery checkpoint: `RECOVERY_CURRENT_20261225.md`, blob `b878f8f43e3042314b8c5bf42f7802694ad10256`.

## Activity Engine PR #350 — exact-head CI SUCCESS

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Exact PR HEAD: `eb1dea45c58920cce0763c92240c6e0848b9ee89`.
- Canonical base: `bdd0465c0d9edf0101b2261bdcf0ae2201d2139f`.
- Exact comparison: 1 ahead / 0 behind.
- Exactly three files changed: `ActivityRestoreDispatch.kt`, `ActivityTrackingService.kt`, `ActivityRestoreDispatchTest.kt` under `fitness-v2/android/app/src/{main,test}/java/com/topherofit/thf/pulse/`.
- PR remains OPEN / DRAFT / NOT MERGED.

### Workflow #51739547171

- Completed SUCCESS on exact HEAD `eb1dea45c58920cce0763c92240c6e0848b9ee89`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/51739547171
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Logs confirm Product regression, Android API 36 setup, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:bundleRelease`, QA package identity validation and artifact upload completed.
- Gradle: `BUILD SUCCESSFUL in 2m 18s`.
- QA package: `com.topherofit.thf.pulse.qa`; versionCode `51019`; versionName `5.0.0-v2-alpha19-debug`; compile SDK 36.
- Artifact ID: `17830763101`; name: `fitness-activity-candidate-51019-eb1dea45c58920cce0763c92240c6e0848b9ee89`.
- Artifact ZIP SHA-256: `38d60aa062d9fae171202c039a29feb6978fc611a2283c0380a975ef5dfa1632`; size 63,137,129 bytes; expires 2027-01-08 06:32:06 UTC.
- Unsigned QA validation only; not a signed production build, physical-device PASS, Play upload or Play acceptance.

### Source review

- Notification Pause/Resume/Stop restores the durable checkpoint before dispatch after process recreation.
- New activity Start and Workout Start restore an existing checkpoint first; a retained checkpoint blocks replacement if restoration fails.
- Restore rebuilds session timing, distance, steps and historical route; only a fresh checkpoint fix can be a live speed-gate anchor.
- Foreground-promotion rejection retains the durable checkpoint.
- The ongoing notification provides Pause/Resume toggle and Stop.
- Source review and CI do not prove physical process-death, screen-off or background behavior.

## GPS — merged evidence unchanged

- PR #356 merge SHA: `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Stationary classification requires reported speed <= 0.15 m/s and speed + speed accuracy <= 0.35 m/s.
- Regression preserves 10 m of continuous 0.25 m/s walking with 0.10 m/s speed accuracy over 40 seconds.
- UI Ready freshness 12 seconds; route ingestion maximum age 30 seconds.
- Fused HIGH_ACCURACY cadence 1 second; first-fix watchdog 8 seconds; fallback 12 seconds; walk/run envelope 25 m; cycling 40 m.
- Mock, stale, invalid-accuracy and jump guards are source/CI evidence only, not field GPS measurements.

## Google Maps — public documentation and owner gate

Historical Cloud evidence:
- Key Preflight Workflow #41351176796 (2026-11-01) confirmed `maps-android-backend.googleapis.com` and `apikeys.googleapis.com` ENABLED at that time.
- The same run was denied `apikeys.keys.list` / `serviceusage.apiKeys.list` for the release-builder service account.
- Secret `thf-google-maps-android-api-key` was `MISSING_OR_NOT_VISIBLE_TO_BUILDER`; that cannot distinguish absent from inaccessible.
- Billing was not read. No connected Google Cloud action is available in this run for an owner-authorized current-state read.
- Current key inventory, Billing linkage, Secret Manager visibility and actual Play App Signing SHA-1 remain unverified.

Official docs reviewed 2026-12-26:
- Maps SDK setup page last updated 2026-12-16 UTC: Billing-enabled Cloud project, SDK enablement and restricted API key are prerequisites. https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Android key restriction requires exact package name and full 20-byte SHA-1; also apply API restriction. https://cloud.google.com/docs/authentication/api-keys
- GoogleMap exposes NORMAL, SATELLITE, HYBRID, TERRAIN and NONE, plus Traffic, Transit, 3D buildings and indoor controls; data availability applies. https://developers.google.com/android/reference/com/google/android/gms/maps/GoogleMap
- FusedLocationProviderClient requires coarse/fine permission; coarse-only is obfuscated/throttled; background updates require ACCESS_BACKGROUND_LOCATION or a foreground location service. https://developers.google.com/android/reference/com/google/android/gms/location/FusedLocationProviderClient
- Android `Location.isMock()` identifies mock locations on API 31+; reject mocks only where real-location integrity is essential. https://developer.android.com/reference/android/location/Location#isMock()

Implementation status:
- Native Google Maps SDK, Google basemap types, Traffic, Transit, 3D buildings and indoor layers: NOT_IMPLEMENTED.
- Existing map remains Leaflet/WebView with its existing attributed tile sources.

Owner prerequisites:
1. API Keys Admin plus Service Usage Viewer (or equivalent least-privilege access).
2. Owner-authorized read-only confirmation of existing Billing; do not create/enable Billing.
3. Current API-key inventory and Secret Manager visibility.
4. Production package identity and actual Play App Signing SHA-1.
5. Owner-approved secure secret delivery.

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory at 2026-12-26 08:06 Africa/Cairo:
- localhost Offline.
- Device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen 932 hours ago; registered app version 0.3.3.
- No ADB, install, app stop or device-setting mutation attempted.
- Existing blocker remains recorded once in Issue #321 comment 7981770737; no duplicate comment added.

First-fix latency, stationary drift, measured routes, provider transitions, map loading, notification controls, screen-off/background and process-death remain NOT_RUN. No phone or field-GPS PASS is claimed.

## Scope and next actions

- This Canonical update changes ReleaseOps evidence only. No Health/anti-cheat, exercise-catalog, release-version, workflow, signing, Play or Cloud resource is changed.
- Keep PR #350 OPEN / DRAFT / HOLD despite exact-head CI success.
- When device is Online, perform read-only inventory then controlled same-session navigation, background, screen-off, process-death and notification Pause/Resume/Stop tests.
- Obtain owner-authorized Billing/key inventory evidence and actual Play App Signing SHA-1 before provisioning a package/SHA-1/API-restricted Maps key.
- Integrate native basemap types and supported Traffic/Transit only after owner prerequisites; require exact CI and device evidence.
