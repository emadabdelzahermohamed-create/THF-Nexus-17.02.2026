# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-28)

Observed: 2026-12-28, Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Canonical base before this evidence update: `729056dbaeef13caab922be1edadcbbdb5aa33b1`

## Recovery lookup

- Requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md`: absent on Canonical (GitHub 404).
- Latest prior GPS report read: `GPS_MAP_QUALITY_20261227.md`, blob `b284c9c35831cd434fe4ceb49b59dff2f2b4067d`.
- Latest prior recovery checkpoint read: `RECOVERY_CURRENT_20261227.md`, blob `c8b1f9c7b8d35a1022474094a00616d0d09fbe5c`.
- This update is ReleaseOps evidence only. No application source, workflow, release version, signing, Play, Health/anti-cheat or exercise-catalog file is changed.

## Activity Engine — PR #350

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Base SHA: `729056dbaeef13caab922be1edadcbbdb5aa33b1`.
- Exact PR HEAD: `c58d14d3825f99eaa9e0c220579e42983e3d665d`.
- GitHub compare: 1 ahead / 0 behind; merge base equals Canonical base.
- Changed files: exactly three Activity Engine files:
  - `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityRestoreDispatch.kt`
  - `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt`
  - `fitness-v2/android/app/src/test/java/com/topherofit/thf/pulse/ActivityRestoreDispatchTest.kt`
- PR metadata was refreshed on 2026-12-28 to record the exact-head CI result. PR remains OPEN / DRAFT / NOT MERGED / HOLD.

### Exact-head CI — current rebased candidate

- Workflow #52071736321: SUCCESS on exact SHA `c58d14d3825f99eaa9e0c220579e42983e3d665d`.
- changed-app: SUCCESS.
- deterministic-build: SUCCESS.
- competition-backend: SKIPPED.
- Product/source-contract/backend regression: PASS.
- Android API 36 setup: PASS.
- Android Unit Tests: PASS.
- Lint: PASS.
- Debug APK assembly: PASS.
- Unsigned AAB validation: PASS.
- QA artifact upload: PASS.
- Artifact ID: `17960717165`.
- Artifact size: 63,137,866 bytes.
- Artifact ZIP SHA-256: `fd28d030655ac420a25989666785a9590581ea7a87e4e4a0873e8d7807e8c853`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/52071736321
- Artifact: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/52071736321/artifacts/17960717165
- This is exact-head CI/build validation only; not physical-device QA, signed release or Play acceptance.

Previous exact-head candidate `3b559da00e9193cb80146710c7401f023ac37fca` also passed Workflow #52071153906, but is superseded by the rebased candidate above.

### Activity source review

Verified in the exact PR branch:

- `ActivityRestoreDispatch.attempt` classifies only recoverable OS foreground-start denials; unexpected runtime/programming failures propagate.
- Tests distinguish `SecurityException` from unexpected `IllegalStateException` and assert unexpected failures do not invoke accepted/rejected callbacks.
- Notification Pause/Resume/Stop restores the durable checkpoint before dispatch after process recreation.
- New activity/workout starts restore an existing activity first; a retained valid checkpoint blocks replacement if restoration is denied.
- `onTaskRemoved` force-saves the activity checkpoint and deliberately leaves the foreground session running.
- `onDestroy` force-saves an active checkpoint before unregistering sources.
- Restored route points are historical display data; only a sufficiently fresh checkpoint fix can seed the live speed gate.
- Foreground-promotion failure retains the durable checkpoint.
- Notification exposes Pause/Resume and Stop controls.

Source review and CI do not prove actual process-death, screen-off or notification behavior on a physical device.

## GPS — merged baseline and current source readback

- GPS PR #356 merge SHA: `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested PR head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`.
- Workflow #50994683894: SUCCESS on that exact head.
- Slow-walk regression: preserves 10 m of continuous 0.25 m/s movement with 0.10 m/s speed accuracy over 40 seconds.
- Stationary classification: reported speed <= 0.15 m/s and speed + speed accuracy <= 0.35 m/s.
- UI freshness: 12 seconds; route-ingestion maximum age: 30 seconds.
- Fused request read from `ActivityTrackingService.kt`: HIGH_ACCURACY; 1,000 ms interval and minimum interval; max initial age 0 ms; minimum distance 1 m; max update delay 0 ms; permission-level granularity; wait-for-accurate when fine permission is granted.
- During framework fallback, Fused candidates are checked for source-transition monotonicity and sport-specific displacement/speed before promotion.
- A stale accepted-fix gap resets the live distance accumulator and speed; route history and the same activity are retained, and no distance is bridged across the gap.
- Mock conversion uses `Location.isMock` on API 31+ and the deprecated compatibility method on older Android.
- Weak/stale observations may remain visible as observed signal, but do not enter accepted route/distance.
- These are source/CI findings only. No field GPS measurement was performed in this run.

## Google Maps — exact current source and public documentation

### Current app implementation

Read directly from Canonical:

- `fitness-v2/android/app/build.gradle` contains `com.google.android.gms:play-services-location:21.3.0`.
- `play-services-maps` is absent.
- `AndroidManifest.xml` has no `com.google.android.geo.API_KEY` metadata.
- The activity map remains Leaflet in the local WebView asset:
  - OpenStreetMap street tiles;
  - OpenTopoMap terrain tiles;
  - EOX Sentinel-derived satellite tiles;
  - EOX street overlay combined with satellite for the current hybrid option.
- Native Google Maps SDK, NORMAL/SATELLITE/HYBRID/TERRAIN basemaps, Google Traffic and Transit layers remain NOT_IMPLEMENTED.

### Current official Google evidence reviewed 2026-12-28

- Maps SDK for Android release notes list version `20.1.0`, announced 2026-10-12: https://developers.google.com/maps/documentation/android-sdk/release-notes
- Setup requires enabling `maps-android-backend.googleapis.com` and configuring an API key: https://developers.google.com/maps/documentation/android-sdk/get-api-key
- Google requires/strongly recommends API restrictions and Android app restrictions using the exact package name plus the full SHA-1 signing-certificate fingerprint: https://developers.google.com/maps/api-security-best-practices
- Google recommends keeping API keys out of version control and using the Secrets Gradle Plugin with a local `secrets.properties` file: https://developers.google.com/maps/documentation/android-sdk/config
- The quick reference identifies `com.google.android.gms:play-services-maps` as the native Maven package and marks `com.google.maps.android:maps-rx` deprecated/archived: https://developers.google.com/maps/documentation/android-sdk/quick-reference
- Fused Location documentation states that location accuracy depends on available providers, permissions and request options: https://developer.android.com/develop/sensors-and-location/location/request-updates

### Owner-only Cloud gate — unchanged, not retried

Historical Key Preflight Workflow #41351176796 (2026-11-01):
- `maps-android-backend.googleapis.com`: ENABLED at that time.
- `apikeys.googleapis.com`: ENABLED at that time.
- API-key listing: `apikeys.keys.list` / `serviceusage.apiKeys.list` PERMISSION_DENIED.
- Secret `thf-google-maps-android-api-key`: `MISSING_OR_NOT_VISIBLE_TO_BUILDER`; absent vs inaccessible was not distinguishable.
- Billing was not read.
- No owner-authorized current Cloud inventory is available in this run. Current SDK enablement, key inventory, Billing linkage, Secret Manager visibility and Play App Signing SHA-1 remain unverified.
- No key, Billing setting or paid resource was created or changed.

Provisioning prerequisites:
1. Least-privilege API Keys Admin and Service Usage Viewer (or equivalent).
2. Owner-authorized read-only confirmation of existing Billing; do not create or enable Billing.
3. Current API-key inventory and Secret Manager visibility.
4. Exact production package identity and actual Play App Signing SHA-1.
5. Owner-approved secret delivery; never commit the key.
6. Restrict the key to the production package/SHA-1 and Maps SDK for Android only. Use a separate QA restriction only if a real QA signing certificate is established.

## Physical-device acceptance — BLOCKED_NOT_RUN

Read-only Desktop Commander inventory on 2026-12-28:
- `localhost`: OFFLINE.
- Device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 980 hours ago.
- Registered app version: 0.3.3.
- No ADB, install, app stop or device-setting mutation was attempted.
- Existing blocker is already recorded in Issue #321 comment 7981770737; no duplicate comment was added.
- Physical same-session navigation, background, screen-off, process-death, notification Pause/Resume/Stop and measured GPS walk/run/cycle/stationary acceptance remain NOT_RUN.

Official Desktop Commander recovery instructions: https://desktopcommander.app/help/troubleshooting/remote-cant-find-computer
- Ensure the computer is on and online.
- Reopen the existing terminal agent or rerun the same setup command.
- Wait for `Device ready` and keep the terminal agent running.
- If still offline, check VPN/network and firewall/antivirus before considering device removal/re-registration.

## Recovery order

1. Keep PR #350 OPEN / DRAFT / HOLD. Exact-head CI is now PASS on `c58d14d`; physical acceptance is still outstanding.
2. Do not repeat ADB/connection attempts while Desktop Commander reports OFFLINE. Once Online, start with read-only inventory, then controlled same-session navigation, background, screen-off, process-death and notification-control tests.
3. Obtain owner-authorized read-only Cloud confirmation and exact production package/Play App Signing SHA-1.
4. Only after those prerequisites, provision a package/SHA-1/API-restricted key through the approved secret path.
5. Then add and test native Google Maps SDK basemaps and supported Traffic/Transit layers, preserving an explicit fallback if the key or network is unavailable.

## Scope guard

Do not edit Health/anti-cheat, exercise catalog, release version, workflows, signing or Google Play. No paid infrastructure or unrelated projects.
