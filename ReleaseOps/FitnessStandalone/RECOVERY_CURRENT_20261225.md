# TopHeroFit — Canonical Recovery Checkpoint (2026-12-25)

Observed: 2026-12-25 08:24 Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023

## Canonical evidence update

- Previous Canonical HEAD: `6a0434cdaef9369f89cfccc99546319d744158d6`.
- New GPS report commit: `54503764c216a4e2446c78d05d7fb0afb0f42883`.
- New GPS report blob: `081a376c43b214c37ce8e00db00ae746f020def0`.
- New report: `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261225.md`.
- This checkpoint is a documentation-only evidence update. It does not alter app source, workflows, release version, signing, Play, Health/anti-cheat or exercise catalog.
- The requested `GPS_MAP_QUALITY_20261101.md` remains absent (404). The 2026-12-24 GPS report and recovery checkpoint were read directly before creating this update.

## Exact Activity Engine state

- PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Exact PR HEAD: `9d6afbceb568a17177310077cb0c3101b436fd6c`.
- Base before this checkpoint update: `6a0434cdaef9369f89cfccc99546319d744158d6`.
- Compare: 1 ahead / 0 behind; exactly three changed Activity Engine files.
- Workflow #51529277815: SUCCESS on that exact SHA.
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Android unit tests, lint, debug APK assembly, unsigned release AAB validation, and artifact upload completed successfully.
- Artifact ID `17744887864`; artifact ZIP SHA-256 `e2f51692a80f1535e8c8cdc02ce6ffd89418538298d3355fea75d309d778ae28`.
- QA package `com.topherofit.thf.pulse.qa`, versionCode `51019`; artifact is unsigned QA validation only.
- Keep PR #350 OPEN / DRAFT / HOLD. Exact-head CI is now green, but process-death, screen-off, background and notification behavior have not been accepted on a physical device. Do not merge based on CI alone.

## GPS state

- PR #356 merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Slow walking with valid speed accuracy is preserved; stationary classification requires reported speed <= 0.15 m/s and combined speed plus speed accuracy <= 0.35 m/s.
- UI freshness is 12 seconds; route ingestion maximum age remains 30 seconds.
- Fused HIGH_ACCURACY target cadence 1 second; first-fix watchdog 8 seconds; fallback trigger 12 seconds; walk/run accuracy envelope 25 m; cycling 40 m.
- All values above are source/CI evidence, not physical GPS measurements.

## Physical device gate

- Read-only Desktop Commander inventory at 2026-12-25 08:24: localhost Offline.
- Registered device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 908 hours ago; registered app version 0.3.3.
- No ADB, install, app stop or device-setting mutation was attempted.
- Prior blocker remains recorded once in Issue #321 comment 7981770737. Do not add duplicate comments or retry-loop while Offline.
- Physical GPS and Activity Engine acceptance remains BLOCKED_NOT_RUN.

## Google Maps owner gate

- Historical main-branch preflight #41351176796 (2026-11-01) confirmed Maps SDK for Android and API Keys API enabled at that time.
- The same preflight could not list API keys due `apikeys.keys.list` / `serviceusage.apiKeys.list` permission denial. Secret `thf-google-maps-android-api-key` was MISSING_OR_NOT_VISIBLE_TO_BUILDER. Billing was not read.
- Current API-key inventory, billing linkage, Secret Manager visibility and actual Play App Signing SHA-1 remain unverified.
- Official docs reviewed 2026-12-25: Google requires an enabled Maps SDK in a billing-enabled project; secure Android key configuration uses API restriction plus exact package name and complete 20-byte SHA-1 certificate fingerprint. GoogleMap exposes NORMAL, SATELLITE, HYBRID, TERRAIN and NONE, and Traffic/Transit/3D buildings/indoor controls where data is available.
- No key, billing setting, paid resource or Cloud configuration was created or changed. Native Google Maps, basemap types, Traffic and Transit remain NOT_IMPLEMENTED.

## Recovery sequence

1. Preserve PR #350 Draft / HOLD; its exact-head CI is now green.
2. When the registered device becomes Online, perform read-only inventory first, then controlled physical acceptance for same-session navigation, background, screen-off, process death, notification Pause/Resume/Stop, and GPS walk/run/cycle/stationary cases.
3. Obtain owner-authorized read-only confirmation of existing Billing, API-key inventory/Secret Manager visibility, production package identity and Play App Signing SHA-1.
4. Only after the owner gate, provision a package/SHA-1/API-restricted Maps SDK key and store it through the approved secret path.
5. Integrate and test Google native basemap types and supported Traffic/Transit layers; do not claim completion until exact CI and device evidence exists.
