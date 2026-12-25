# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-25)

Observed: 2026-12-25 08:24 Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Canonical HEAD before this evidence update: 6a0434cdaef9369f89cfccc99546319d744158d6

## Required recovery lookup

- Requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md`: absent on the Canonical branch (GitHub 404).
- Newest prior Canonical GPS report read directly: `GPS_MAP_QUALITY_20261224.md`, blob `1e85474622c7e1977d8b925eb77c4d8463b94ff0`.
- Newest prior Canonical recovery checkpoint read directly: `RECOVERY_CURRENT_20261224.md`, blob `bd1cc103a7f2d28e91a59fef98273d7ccd897b6e`.
- Prior Canonical HEAD: `6a0434cdaef9369f89cfccc99546319d744158d6`, tree `49a1ef3a2f9ae45bc07f70a297dde92e6f4fec45`.

## Activity Engine PR #350 — exact-head result is now known

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Current PR head: `9d6afbceb568a17177310077cb0c3101b436fd6c`.
- Base: `6a0434cdaef9369f89cfccc99546319d744158d6`.
- Exact comparison: 1 commit ahead / 0 behind.
- PR patch is exactly three files: `ActivityRestoreDispatch.kt`, `ActivityTrackingService.kt`, and `ActivityRestoreDispatchTest.kt`.
- PR remains OPEN, DRAFT, mergeable, and NOT MERGED.

### Exact-head Android CI

- Workflow #51529277815 completed `SUCCESS` on the exact current PR HEAD `9d6afbceb568a17177310077cb0c3101b436fd6c`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/51529277815
- Jobs: `changed-app=success`; `deterministic-build=success`; `competition-backend=skipped`.
- The deterministic-build job completed the combined Product / Source Contract / Backend regression step, Android API 36 setup, Gradle Android unit tests, lint, debug APK assembly, unsigned release AAB validation, and artifact upload successfully.
- Artifact ID: `17744887864`.
- Artifact name: `fitness-activity-candidate-51019-9d6afbceb568a17177310077cb0c3101b436fd6c`.
- Artifact ZIP SHA-256: `e2f51692a80f1535e8c8cdc02ce6ffd89418538298d3355fea75d309d778ae28`.
- Artifact size: 63,137,155 bytes; expires 2027-01-07 06:52:25 UTC.
- QA package: `com.topherofit.thf.pulse.qa`; versionCode `51019`; versionName `5.0.0-v2-alpha19-debug`; compile/target build platform API 36 as logged.
- Inner APK SHA-256: `fa13f9b7754988d7f05a18d36c4fb24a1a0c1d12407672196ad2f09121cafae6`.
- Inner AAB SHA-256: `f3e231fb614f7cad90c09131b0a60bf59bd3d9fbbea65c54848141663a9f44e1`.
- The AAB is unsigned QA validation only. This is not a signed production build, physical-device PASS, Play upload, or Play acceptance.

### Source review of restore path

- `onStartCommand` restores a durable checkpoint before notification Pause/Resume/Stop dispatch after process recreation.
- New Start restores an existing checkpoint first and blocks replacement when a valid checkpoint remains after a failed restore.
- Workout Start restores the outdoor activity before dispatch; the normal workout path then pauses the restored outdoor activity.
- `restorePersistedActivity` reconstructs the saved session and route, uses only a fresh checkpoint fix as a live anchor, attempts foreground promotion, preserves a valid checkpoint when promotion is rejected, re-registers location only for an unpaused session, and restarts notification updates.
- Source review and CI do not establish process-death behavior on a physical device.

## GPS — merged evidence remains unchanged

- GPS PR #356 merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested PR head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`.
- Exact-head Workflow #50994683894 completed SUCCESS.
- Confident-stationary classification requires reported speed <= 0.15 m/s and combined speed plus speed accuracy <= 0.35 m/s.
- Regression preserves 10 m of continuous 0.25 m/s walking with 0.10 m/s speed accuracy over 40 seconds.
- UI Ready freshness is 12 seconds; route ingestion maximum age remains 30 seconds.
- Fused HIGH_ACCURACY target cadence: 1 second; first-fix watchdog: 8 seconds; no-new-accepted-fix fallback: 12 seconds; walk/run accuracy envelope: 25 m; cycling: 40 m.
- These are source/CI values, not field-measured GPS acceptance.

## Google Maps — current official requirements and project evidence

Historical Cloud evidence:
- Main-branch Key Preflight Workflow #41351176796 completed SUCCESS on 2026-11-01 and confirmed `maps-android-backend.googleapis.com` ENABLED and `apikeys.googleapis.com` ENABLED at that time.
- The same run could not list keys: `apikeys.keys.list` / `serviceusage.apiKeys.list` permission denied for `thf-release-builder@project-b5e10d7e-8ce8-4aa4-a15.iam.gserviceaccount.com`.
- Secret `thf-google-maps-android-api-key` was reported `MISSING_OR_NOT_VISIBLE_TO_BUILDER`; that result cannot distinguish absence from insufficient visibility.
- Billing was not read. This is historical evidence, not a fresh Cloud-state check on 2026-12-25.
- Actual Play App Signing SHA-1 and current API-key inventory remain unverified. No key was created and no billing setting was changed.

Current public documentation reviewed on 2026-12-25:
- Google Maps SDK setup page last updated 2026-12-16 UTC: a Cloud project with billing enabled is a prerequisite; enable `maps-android-backend.googleapis.com`; use API restriction for Maps SDK for Android and Android application restriction with exact package name and full SHA-1 certificate fingerprint. https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Google Cloud API-key guide states Android restriction requires package name and the 20-byte SHA-1 fingerprint, and recommends both API and application restrictions. https://cloud.google.com/docs/authentication/api-keys
- GoogleMap API exposes NORMAL, SATELLITE, HYBRID, TERRAIN and NONE map types, plus Traffic, Transit, 3D buildings and indoor controls; traffic/transit drawing depends on data availability. https://developers.google.com/android/reference/com/google/android/gms/maps/GoogleMap
- Google Maps SDK Native, Google basemap types, Traffic and Transit remain NOT_IMPLEMENTED in TopHeroFit. The app map remains the existing Leaflet/WebView map with its current attributed tile sources.

Owner prerequisites still missing:
1. Authorized API Keys Admin plus Service Usage Viewer access (or equivalent least-privilege custom role) to inspect/create/restrict a key.
2. Owner-authorized read-only confirmation of existing Cloud Billing linkage; do not create or enable billing.
3. Current API-key inventory / Secret Manager visibility.
4. Actual production package identity and Play App Signing SHA-1.
5. Secure owner-approved secret delivery for the restricted key.

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory on 2026-12-25 08:24 Africa/Cairo returned:
- localhost: Offline.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 908 hours ago; registered app version 0.3.3.
- No ADB command, install, app stop or device-setting mutation was attempted.
- Existing blocker evidence remains recorded once in Issue #321 comment 7981770737; no duplicate comment was added.

First-fix latency, stationary drift, measured walk/run/cycle routes, provider transitions, map tile loading, notification controls, screen-off/background and process-death remain NOT_RUN. No phone or field-GPS PASS is claimed.

## Scope guard

- PR #350 changes only the three Activity Engine Kotlin files listed above.
- Canonical evidence update is documentation-only.
- No Health/anti-cheat, exercise-catalog, release-version, workflow, signing, Play track or upload file is changed.
- No billing setting, paid infrastructure, API key, or Cloud resource is created or changed.

## Next actions

1. Keep PR #350 Draft / HOLD even though exact-head Android CI now passes; physical acceptance is still required.
2. When the device is online, begin with read-only inventory, then execute a controlled screen-off/background/notification/process-death test matrix and capture logs.
3. Obtain owner-authorized read-only Billing/key inventory evidence and the actual Play App Signing SHA-1.
4. Only after all owner prerequisites, create or update a key with both Android app restriction (exact production package + complete SHA-1) and API restriction (Maps SDK for Android only), store it securely, then integrate native map types and supported layers.
