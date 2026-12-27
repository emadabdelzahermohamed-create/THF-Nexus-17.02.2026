# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-27)

Observed: 2026-12-27, Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
Canonical HEAD before this evidence update: `0285ad12fc3b075a8fcd6aa9126b1f4b308d6e20`

## Recovery lookup

- Requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md`: absent on Canonical (GitHub 404).
- Latest prior report read: `GPS_MAP_QUALITY_20261226.md`, blob `7050ec298709bf39f97a9a793260379596aec308`.
- Latest prior checkpoint read: `RECOVERY_CURRENT_20261226.md`, blob `ad3a02dc13e7242a0f7267e2c7cc75f2de89c8cc`.
- This update adds only ReleaseOps evidence files to Canonical. It does not change app source, workflows, release version, signing, Play, Health/anti-cheat or exercise-catalog files.

## Activity Engine — PR #350

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Current exact PR HEAD: `35b03b2539a1c84be0ff22ee0945138a907a5ee0`.
- Current Canonical base before this report update: `2f2d918e81dbc6e3c577be0cc7e1f5277d6e9067`.
- Compare to current Canonical: 4 commits ahead / 2 behind; merge base `d30e05d8dbb93ba112dce6ec6e2d245f42051284`. The two behind commits are ReleaseOps evidence-only; the source diff remains exactly three Activity Engine files.
- PR remains OPEN / DRAFT / NOT MERGED.

### Newly fixed failure-classification defect

Source review found that `ActivityRestoreDispatch.attempt` caught every `RuntimeException` and converted it into an ordinary rejected restore. This contradicted `ActivityForegroundServiceStartFailurePolicy`, which intentionally classifies only:
- `SecurityException` as recoverable;
- `android.app.ForegroundServiceStartNotAllowedException` as recoverable on API 31+.

The helper now receives the classifier and rethrows unexpected runtime/programming failures. The production restore call passes the existing Android-version-aware policy.

New/updated tests:
- Recoverable `SecurityException` is rejected without publishing pending state.
- Unexpected `IllegalStateException` propagates unchanged and does not call accepted/rejected callbacks.
- Existing policy tests cover Android 30 vs 31+ handling of `ForegroundServiceStartNotAllowedException` and reject invalid service types / unexpected runtime failures.

Exact commit: `35b03b2539a1c84be0ff22ee0945138a907a5ee0`  
Changed files (three only):
- `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityRestoreDispatch.kt`
- `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt`
- `fitness-v2/android/app/src/test/java/com/topherofit/thf/pulse/ActivityRestoreDispatchTest.kt`

### Exact-head CI evidence

Previous exact PR head:
- `e03fec191e0c665cf01a1af5fc710c3f3d4f3a55`.
- Workflow #51907455301: SUCCESS on this exact SHA.
- changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source-contract/backend regression, Android API 36 setup, Android unit tests, lint, debug assembly, unsigned AAB validation and artifact upload completed.
- Gradle log: `BUILD SUCCESSFUL in 2m 41s`.
- Artifact ID `17896750407`; digest `sha256:9e4f4c1b199934f77d1bf689bbe156b46e02dc8ca940301f07de17dc21c15169`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/51907455301

Failed intermediate head:
- `35b03b2539a1c84be0ff22ee0945138a907a5ee0`.
- Workflow #52070799309 FAILED at `compileDebugUnitTestKotlin` because `ActivityRestoreDispatchTest.kt:68` omitted the required classifier argument.
- Diagnostic artifact ID `17960652086`; digest `sha256:d990ab4bfb7f413bab7fb4dce7ae38c85e0c7c6d145c96cbb0f32ae099ad2eb1`.
- Corrective commit `3b559da00e9193cb80146710c7401f023ac37fca` supplies the classifier to all three test call sites.

Current tested PR head:
- `3b559da00e9193cb80146710c7401f023ac37fca`.
- Workflow #52071153906: SUCCESS on this exact SHA.
- changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source-contract/backend regression, Android API 36 setup, Android Unit Tests, lint, debug APK assembly, unsigned AAB validation, QA identity check and artifact upload all passed.
- Gradle: `BUILD SUCCESSFUL in 2m 42s`.
- QA package `com.topherofit.thf.pulse.qa`; versionCode `51019`; versionName `5.0.0-v2-alpha19-debug`.
- Artifact ID `17960533511`; ZIP SHA-256 `351a40533b7578e762cbcebeeebde86a5d7c990af762eadedcca156fefa18b8f`.
- APK SHA-256 `a678f73a2849f59161110a7112fb6e06433bbffe0d9ae33775da0f1018a19438`.
- Unsigned AAB SHA-256 `e543e90833736bf9a19c7469fc4389cb00bdc87c5bdbdbc480f28f21f8abe022`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/52071153906
- This is exact-head CI/build validation only; it is not physical-device QA or Play acceptance.

### Existing Activity Engine behavior retained

- Notification Pause/Resume/Stop restores the durable checkpoint before dispatch after process recreation.
- New Start and Workout Start restore an existing checkpoint first; a retained checkpoint blocks replacement when restore fails.
- Restore rebuilds session timing, distance, steps and historical route; only a fresh checkpoint fix is eligible as a live speed-gate anchor.
- Foreground-promotion rejection retains the checkpoint.
- `MainActivity.onResume` invokes persisted-activity restore; host motion-engine resume is suppressed while the tracking service is active.
- The ongoing notification exposes Pause/Resume and Stop.
- Source review and CI do not prove physical process-death or screen-off behavior.

## GPS — merged baseline unchanged

- PR #356 merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Slow-walk regression preserves 10 m of continuous 0.25 m/s movement with 0.10 m/s speed accuracy over 40 seconds.
- Stationary classification requires reported speed <= 0.15 m/s and speed + speed accuracy <= 0.35 m/s.
- UI freshness: 12 seconds; route-ingestion maximum age: 30 seconds.
- Fused HIGH_ACCURACY request: 1-second interval/minimum interval; first-fix watchdog: 8 seconds; fallback: 12 seconds; walk/run accuracy envelope: 25 m; cycling: 40 m.
- Mock, invalid-accuracy, stale/future, non-monotonic and implausible-jump filters are source/CI evidence only, not field acceptance.

## Google Maps — current public evidence and owner gate

Historical Cloud evidence:
- Key Preflight Workflow #41351176796 (2026-11-01) confirmed `maps-android-backend.googleapis.com` and `apikeys.googleapis.com` ENABLED at that time.
- The same run was denied `apikeys.keys.list` / `serviceusage.apiKeys.list`.
- Secret `thf-google-maps-android-api-key` was `MISSING_OR_NOT_VISIBLE_TO_BUILDER`; this cannot distinguish absent from inaccessible.
- Billing was not read. No owner-authorized current Cloud read is available in this run.
- Current key inventory, Billing linkage, Secret Manager visibility and actual Play App Signing SHA-1 remain unverified.

Current official documentation reviewed 2026-12-27:
- Maps SDK setup still requires a Billing-enabled Cloud project and an API key: https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Maps SDK for Android latest release listed: `com.google.android.gms:play-services-maps:20.1.0` (2026-10-12): https://developers.google.com/maps/documentation/android-sdk/release-notes
- Google global pricing list currently shows the Maps SDK SKU free usage cap as Unlimited; Billing is still a setup prerequisite, and other Maps SKUs/services can be billable: https://developers.google.com/maps/billing-and-pricing/pricing
- Android application restriction must use the exact package name and full 20-byte SHA-1 fingerprint, plus an API restriction: https://developers.google.com/maps/api-security-best-practices
- Google Play services lists `play-services-location:21.4.0` (2026-06-25); its documented change adjusts `IMPLICIT_MIN_UPDATE_INTERVAL` to half the requested interval. The app explicitly sets `setMinUpdateIntervalMillis(1_000L)`, so no demonstrated benefit justifies a blind dependency bump: https://developers.google.com/android/guides/releases
- `com.google.maps.android:maps-rx` is deprecated and archived; standard Maps SDK callbacks or supported coroutine/Compose integrations are preferred: https://developers.google.com/maps/documentation/android-sdk/quick-reference

Current app source:
- `play-services-location:21.3.0` is present.
- `play-services-maps` is absent.
- Native Google Maps, NORMAL/SATELLITE/HYBRID/TERRAIN basemaps, Traffic, Transit, 3D buildings and indoor layers remain NOT_IMPLEMENTED.
- Existing map remains Leaflet/WebView with its current attributed tile sources.
- No API key, Billing setting, paid resource or Cloud configuration was created or changed.

Owner prerequisites:
1. Least-privilege API Keys Admin and Service Usage Viewer (or equivalent).
2. Owner-authorized read-only confirmation of existing Billing; do not create or enable Billing.
3. Current API-key inventory and Secret Manager visibility.
4. Exact production package identity and actual Play App Signing SHA-1.
5. Owner-approved secure secret delivery.

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory on 2026-12-27:
- localhost Offline.
- Device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen 957 hours ago; registered app version 0.3.3.
- No ADB, install, app stop or device-setting mutation attempted.
- Existing blocker remains recorded once in Issue #321 comment 7981770737; no duplicate comment added.
- Same-session navigation, background, screen-off, process-death, notification controls and measured GPS walk/run/cycle/stationary acceptance remain NOT_RUN.

## Recovery sequence

1. Keep PR #350 OPEN / DRAFT / HOLD until Workflow #52070799309 completes on exact HEAD `35b03b2`.
2. After that run, rebase the three-file Activity PR onto the newest Canonical evidence head and rerun exact-head CI.
3. When the registered device is Online, perform read-only inventory first, then controlled same-session navigation, background, screen-off, process-death and notification Pause/Resume/Stop tests.
4. Obtain owner-authorized read-only confirmation of existing Billing, key inventory/Secret Manager visibility, production package and Play App Signing SHA-1.
5. Only after the owner gate, provision a package/SHA-1/API-restricted Maps key through the approved secret path; then integrate and test native basemap types and supported Traffic/Transit layers.


### No-cost Maps Demo Key — Web prototype only

- Google documents a no-cost Maps Demo Key (last updated 2026-12-10) with 100 requests/day per supported API, available to eligible personal Google Accounts without entering billing information.
- It supports the Maps JavaScript API, including 2D/3D rendering, satellite and terrain views, markers and styling. It is explicitly for testing/prototyping and not production.
- It does **not** replace the native Maps SDK for Android key or its package/SHA-1 app restriction. Traffic/Transit support is not listed for the Demo Key; do not assume those layers are available.
- TopHeroFit currently loads a local HTML asset in WebView, so this could be a temporary WebView-only prototype if the owner obtains a Demo Key. No Demo Key was requested, generated, stored or used in this run.
- Official instructions: https://developers.google.com/maps/billing-and-pricing/demo-key-setup
