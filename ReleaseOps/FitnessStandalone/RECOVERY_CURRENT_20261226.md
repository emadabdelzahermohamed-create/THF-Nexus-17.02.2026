# TopHeroFit — Canonical Recovery Checkpoint (2026-12-26)

Observed: 2026-12-26 08:06 Africa/Cairo
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023

## Canonical evidence update

- Prior Canonical HEAD: `d30e05d8dbb93ba112dce6ec6e2d245f42051284`.
- GPS report refresh commit: `be6a13b2285034f9c2440d1cad70692f4640c923`.
- GPS report blob: `7050ec298709bf39f97a9a793260379596aec308`.
- Report: `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261226.md`.
- This checkpoint changes ReleaseOps evidence only; no app source, workflow, release version, signing, Play, Health/anti-cheat or exercise-catalog file is changed.
- Requested `GPS_MAP_QUALITY_20261101.md` remains absent (GitHub 404).

## Exact Activity Engine state

- PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Current exact PR HEAD: `e03fec191e0c665cf01a1af5fc710c3f3d4f3a55`.
- Canonical base before this evidence refresh: `d30e05d8dbb93ba112dce6ec6e2d245f42051284`.
- Comparison before this evidence refresh: 3 commits ahead / 0 behind.
- Exactly three Activity Engine files changed; the three source blobs were copied unchanged from the previously tested candidate.
- Previous exact head `eb1dea45c58920cce0763c92240c6e0848b9ee89` passed Workflow #51739547171 and produced artifact `17830763101`.
- Current rebased head `e03fec191e0c665cf01a1af5fc710c3f3d4f3a55` has Workflow #51907455301 IN_PROGRESS at the last check.
- For #51907455301: changed-app SUCCESS; Product/source-contract/backend regression SUCCESS; Android API 36 setup SUCCESS; deterministic Android test/lint/build step IN_PROGRESS; artifact upload pending.
- Previous-head PASS does not transfer to the current head.
- This checkpoint update adds two documentation-only commits to Canonical; the PR will then be 3 commits ahead / 2 commits behind, with the two behind commits limited to ReleaseOps evidence files.
- Keep PR #350 OPEN / DRAFT / HOLD; do not merge based on previous-head CI.

## Source review

- Notification Pause/Resume/Stop restores the durable checkpoint before dispatch after process recreation.
- New Start and Workout Start restore an existing checkpoint first; a retained checkpoint blocks replacement when restore fails.
- Restore rebuilds session timing, distance, steps and historical route; only a fresh checkpoint fix is eligible as a live speed-gate anchor.
- Foreground-promotion rejection retains the checkpoint.
- MainActivity.onResume invokes restorePersistedActivityIfAvailable; host motion-engine resume is suppressed while the tracking service is active. MainActivity.onPause pauses the host motion engine while the tracking service remains separate.
- The ongoing notification exposes a Pause/Resume toggle and Stop.
- Source review and CI do not establish physical process-death or screen-off behavior.

## GPS state

- PR #356 merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`; Workflow #50994683894 SUCCESS.
- Slow walking with valid speed accuracy is preserved; stationary classification requires reported speed <= 0.15 m/s and speed + speed accuracy <= 0.35 m/s.
- UI freshness 12 seconds; route ingestion maximum age 30 seconds.
- Fused HIGH_ACCURACY cadence 1 second; first-fix watchdog 8 seconds; fallback 12 seconds; walk/run envelope 25 m; cycling 40 m.
- Mock, stale, invalid-accuracy, non-monotonic and implausible-jump guards are source/CI evidence, not field acceptance.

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
- App Gradle has `play-services-location:21.3.0` but no `play-services-maps`; manifest declares ActivityTrackingService `foregroundServiceType="location|health"`.
- Native Google Maps, basemap types, Traffic and Transit remain NOT_IMPLEMENTED. No key, Billing setting, paid resource or Cloud configuration was created or changed.

## Recovery sequence

1. Preserve PR #350 OPEN / DRAFT / HOLD; current exact-head CI is running and physical acceptance is still required.
2. When the registered device is Online, perform read-only inventory first, then controlled same-session navigation, background, screen-off, process-death, notification Pause/Resume/Stop, and GPS walk/run/cycle/stationary acceptance.
3. Obtain owner-authorized read-only confirmation of existing Billing, API-key inventory/Secret Manager visibility, production package identity and Play App Signing SHA-1.
4. Only after the owner gate, provision a package/SHA-1/API-restricted Maps SDK key through the approved secret path.
5. Integrate and test Google native basemap types and supported Traffic/Transit layers; do not claim completion until exact CI and device evidence exists.
