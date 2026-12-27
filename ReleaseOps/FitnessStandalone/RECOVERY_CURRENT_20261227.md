# TopHeroFit — Canonical Recovery Checkpoint (2026-12-27)

Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
Canonical HEAD before this evidence update: `0285ad12fc3b075a8fcd6aa9126b1f4b308d6e20`

## Canonical evidence update

- Requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md` remains absent (GitHub 404).
- Prior GPS report: `GPS_MAP_QUALITY_20261226.md`, blob `7050ec298709bf39f97a9a793260379596aec308`.
- Prior recovery checkpoint: `RECOVERY_CURRENT_20261226.md`, blob `ad3a02dc13e7242a0f7267e2c7cc75f2de89c8cc`.
- New report: `GPS_MAP_QUALITY_20261227.md`.
- This commit adds two ReleaseOps evidence files only; no app source, workflow, release version, signing, Play, Health/anti-cheat or exercise-catalog file is changed.

## Activity Engine — PR #350

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Current exact PR HEAD: `35b03b2539a1c84be0ff22ee0945138a907a5ee0`.
- Current Canonical base before this update: `2f2d918e81dbc6e3c577be0cc7e1f5277d6e9067`.
- Compare: 4 ahead / 2 behind; merge base `d30e05d8dbb93ba112dce6ec6e2d245f42051284`. The two behind commits are documentation-only ReleaseOps evidence.
- PR source diff is exactly three Activity Engine files; PR is OPEN / DRAFT / NOT MERGED.

### New committed fix

- Commit: `35b03b2539a1c84be0ff22ee0945138a907a5ee0`.
- `ActivityRestoreDispatch.attempt` previously swallowed every RuntimeException.
- It now catches only failures accepted by `ActivityForegroundServiceStartFailurePolicy`; unexpected runtime failures propagate.
- Tests now distinguish recoverable SecurityException from unexpected IllegalStateException and assert no accepted/rejected callbacks occur for the unexpected failure.
- Exact changed files:
  - `ActivityRestoreDispatch.kt`
  - `ActivityTrackingService.kt`
  - `ActivityRestoreDispatchTest.kt`

### Exact-head workflow evidence

Previous PR head:
- `e03fec191e0c665cf01a1af5fc710c3f3d4f3a55`.
- Workflow #51907455301 SUCCESS on exact SHA.
- changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source-contract/backend regression, Android API 36 setup, Android unit tests, lint, debug assembly, unsigned AAB validation and artifact upload passed.
- Gradle: `BUILD SUCCESSFUL in 2m 41s`.
- Artifact ID `17896750407`; digest `sha256:9e4f4c1b199934f77d1bf689bbe156b46e02dc8ca940301f07de17dc21c15169`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/51907455301

Failed intermediate head:
- `35b03b2539a1c84be0ff22ee0945138a907a5ee0`.
- Workflow #52070799309 FAILED at `compileDebugUnitTestKotlin`: `ActivityRestoreDispatchTest.kt:68` omitted required `isRecoverableFailure`.
- Product/source/backend regression and Android API 36 setup passed; failure was a test call-site compile error.
- Diagnostic artifact `17960652086`; digest `sha256:d990ab4bfb7f413bab7fb4dce7ae38c85e0c7c6d145c96cbb0f32ae099ad2eb1`.
- Corrective commit: `3b559da00e9193cb80146710c7401f023ac37fca`, supplying the classifier to all three test call sites.

Current tested PR head:
- `3b559da00e9193cb80146710c7401f023ac37fca`.
- Workflow #52071153906 SUCCESS on exact SHA; changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source-contract/backend regression, Android API 36, Android Unit Tests, lint, debug assembly, unsigned AAB validation and artifact upload passed.
- Gradle: `BUILD SUCCESSFUL in 2m 42s`.
- QA artifact `17960533511`; ZIP SHA-256 `351a40533b7578e762cbcebeeebde86a5d7c990af762eadedcca156fefa18b8f`.
- APK SHA-256 `a678f73a2849f59161110a7112fb6e06433bbffe0d9ae33775da0f1018a19438`.
- Unsigned AAB SHA-256 `e543e90833736bf9a19c7469fc4389cb00bdc87c5bdbdbc480f28f21f8abe022`.
- QA package `com.topherofit.thf.pulse.qa`, versionCode `51019`, versionName `5.0.0-v2-alpha19-debug`.
- Run: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/52071153906.
- Exact-head CI/build validation only; no physical-device or Play acceptance is claimed.

## GPS — merged baseline

- PR #356 merge SHA: `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Slow-walk preservation, stationary drift threshold and 12-second UI freshness are covered by source tests and exact-head CI.
- GPS field measurements remain NOT_RUN.

## Google Maps

- Historical Key Preflight #41351176796 (2026-11-01) confirmed Maps SDK for Android and API Keys API enabled at that time.
- API-key listing was denied by `apikeys.keys.list`; secret `thf-google-maps-android-api-key` was MISSING_OR_NOT_VISIBLE_TO_BUILDER; Billing was not read.
- No owner-authorized current Cloud read is available.
- Current app has `play-services-location:21.3.0` but no `play-services-maps`.
- Official docs reviewed 2026-12-27 list Maps SDK 20.1.0 and a currently Unlimited free usage cap for the Maps SDK SKU; a Billing-enabled Cloud project is still a setup prerequisite. No Billing or paid resource was created.
- `play-services-location:21.4.0` is listed by Google; its documented implicit-min-interval change does not affect the app's explicit 1-second minimum interval. No blind upgrade made.
- `maps-rx` is deprecated and archived.
- Native Google basemaps, Traffic, Transit and other Google map layers remain NOT_IMPLEMENTED.
- Actual Play App Signing SHA-1, current key inventory, Billing linkage and Secret Manager visibility remain unverified.

## Physical device gate — BLOCKED_NOT_RUN

- One read-only Desktop Commander inventory on 2026-12-27: localhost Offline.
- Device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 957 hours ago; registered app version 0.3.3.
- No ADB, install, app stop or device-setting mutation attempted.
- Existing blocker remains recorded once in Issue #321 comment 7981770737; no duplicate comment.
- Physical process-death, screen-off, background, notification and GPS acceptance remain untested.

## Recovery order

1. Wait for Workflow #52070799309 on exact SHA `35b03b2`.
2. Rebase PR #350 onto the newest Canonical evidence head and rerun exact-head CI; keep Draft/HOLD.
3. When the device is Online, perform read-only inventory first, then same-session navigation/background/screen-off/process-death and notification controls.
4. Obtain owner-authorized read-only Billing/key inventory/Secret Manager confirmation and exact production package plus Play App Signing SHA-1.
5. Provision a restricted Maps key only after those prerequisites, then integrate and test Google Maps SDK 20.1.0 and supported map layers.

## Scope guard

Do not edit Health/anti-cheat, exercise catalog, release version, workflows, signing or Google Play. No paid infrastructure or unrelated projects.


### No-cost Maps Demo Key — Web prototype only

- Google documents a no-cost Maps Demo Key (last updated 2026-12-10) with 100 requests/day per supported API, available to eligible personal Google Accounts without entering billing information.
- It supports the Maps JavaScript API, including 2D/3D rendering, satellite and terrain views, markers and styling. It is explicitly for testing/prototyping and not production.
- It does **not** replace the native Maps SDK for Android key or its package/SHA-1 app restriction. Traffic/Transit support is not listed for the Demo Key; do not assume those layers are available.
- TopHeroFit currently loads a local HTML asset in WebView, so this could be a temporary WebView-only prototype if the owner obtains a Demo Key. No Demo Key was requested, generated, stored or used in this run.
- Official instructions: https://developers.google.com/maps/billing-and-pricing/demo-key-setup
