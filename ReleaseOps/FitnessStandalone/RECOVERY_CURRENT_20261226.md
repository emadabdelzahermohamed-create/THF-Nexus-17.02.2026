# TopHeroFit — Canonical Recovery Checkpoint (2026-12-26)

Observed: 2026-12-26 08:06 Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023

## Canonical evidence update

- Previous Canonical HEAD: `bdd0465c0d9edf0101b2261bdcf0ae2201d2139f`.
- GPS report commit: `a3a1ab544845e33ebe9a7a47073096ff64fa0521`.
- GPS report blob: `9456db96e330b75d82a06345a3cd88d3c8bb4f50`.
- New report: `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261226.md`.
- This update changes ReleaseOps evidence only; no app source, workflow, release version, signing, Play, Health/anti-cheat or exercise-catalog file is changed.
- Requested `GPS_MAP_QUALITY_20261101.md` remains absent (GitHub 404). The 2026-12-25 report and recovery checkpoint were read directly before this update.

## Exact Activity Engine state

- PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Exact PR HEAD: `eb1dea45c58920cce0763c92240c6e0848b9ee89`.
- Canonical base: `bdd0465c0d9edf0101b2261bdcf0ae2201d2139f`.
- Exact compare: 1 ahead / 0 behind; exactly three Activity Engine files changed.
- Workflow #51739547171 completed SUCCESS on the exact PR HEAD.
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product regression, Android API 36 setup, Android unit tests, lint, debug APK assembly, unsigned AAB validation, QA package identity check and artifact upload passed.
- Gradle log: `BUILD SUCCESSFUL in 2m 18s`.
- Artifact ID `17830763101`; ZIP SHA-256 `38d60aa062d9fae171202c039a29feb6978fc611a2283c0380a975ef5dfa1632`.
- QA package `com.topherofit.thf.pulse.qa`, versionCode `51019`; unsigned QA validation only.
- Keep PR #350 OPEN / DRAFT / HOLD. Exact-head CI is green, but physical process-death, screen-off, background and notification acceptance is still required.

## Source review

- Notification Pause/Resume/Stop restores the durable checkpoint before dispatch after process recreation.
- New Start and Workout Start restore an existing checkpoint first; a retained checkpoint blocks replacement when restore fails.
- Restore rebuilds session timing, distance, steps and historical route; only a fresh checkpoint fix is eligible as the live speed-gate anchor.
- Foreground-promotion rejection retains the checkpoint.
- The ongoing notification exposes a Pause/Resume toggle and Stop.
- Source review and CI do not establish physical process-death or screen-off behavior.

## GPS state

- PR #356 merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Slow walking with valid speed accuracy is preserved; stationary classification requires reported speed <= 0.15 m/s and speed + speed accuracy <= 0.35 m/s.
- UI freshness 12 seconds; route ingestion maximum age 30 seconds.
- Fused HIGH_ACCURACY cadence 1 second; first-fix watchdog 8 seconds; fallback 12 seconds; walk/run envelope 25 m; cycling 40 m.
- Mock, stale, invalid-accuracy and jump filters remain source/CI evidence, not field acceptance.

## Physical device gate

- Read-only Desktop Commander inventory on 2026-12-26 08:06: localhost Offline.
- Device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 932 hours ago; registered app version 0.3.3.
- No ADB, install, app stop or device-setting mutation was attempted.
- Prior blocker remains recorded once in Issue #321 comment 7981770737. Do not add duplicate comments or retry-loop while Offline.
- Physical GPS and Activity Engine acceptance remains BLOCKED_NOT_RUN.

## Google Maps owner gate

- Historical Key Preflight #41351176796 (2026-11-01) confirmed Maps SDK for Android and API Keys API enabled at that time.
- The same preflight could not list API keys due `apikeys.keys.list` / `serviceusage.apiKeys.list` permission denial. Secret `thf-google-maps-android-api-key` was MISSING_OR_NOT_VISIBLE_TO_BUILDER. Billing was not read.
- No connected Google Cloud action is available in this run for an owner-authorized current-state read.
- Current API-key inventory, Billing linkage, Secret Manager visibility and actual Play App Signing SHA-1 remain unverified.
- Official docs reviewed 2026-12-26: SDK setup requires a Billing-enabled project; Android key restriction requires exact package plus full 20-byte SHA-1 and API restriction. GoogleMap supports NORMAL, SATELLITE, HYBRID, TERRAIN, NONE, Traffic, Transit, 3D buildings and indoor controls where data is available.
- Native Google Maps, basemap types, Traffic and Transit remain NOT_IMPLEMENTED. No key, Billing setting, paid resource or Cloud configuration was created or changed.

## Recovery sequence

1. Preserve PR #350 OPEN / DRAFT / HOLD; exact-head CI is green but physical acceptance is not.
2. When the registered device is Online, perform read-only inventory first, then controlled same-session navigation, background, screen-off, process-death, notification Pause/Resume/Stop, and GPS walk/run/cycle/stationary acceptance.
3. Obtain owner-authorized read-only confirmation of existing Billing, API-key inventory/Secret Manager visibility, production package identity and Play App Signing SHA-1.
4. Only after the owner gate, provision a package/SHA-1/API-restricted Maps SDK key through the approved secret path.
5. Integrate and test Google native basemap types and supported Traffic/Transit layers; do not claim completion until exact CI and device evidence exists.
