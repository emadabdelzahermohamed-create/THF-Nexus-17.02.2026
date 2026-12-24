# TopHeroFit — Canonical Recovery Checkpoint (2026-12-24)

Observed: 2026-12-24 08:36 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
Canonical base: 40fb80e55a62bc65645dfa7b2ebb360901d8d942  
Canonical base tree: 048de72366953e836d327a9eb1f07197ec4027f6

## Required source lookup

- Requested GPS_MAP_QUALITY_20261101.md: absent (GitHub 404).
- Latest canonical GPS report before this run: GPS_MAP_QUALITY_20261223.md, blob d828870e4b26227aa9d27bb0aac05a572aed1618.
- Latest canonical recovery checkpoint before this run: RECOVERY_CURRENT_20261223.md, blob eea3405bc30f34bbc7fbac12d183200fcb86f9c6.

## Canonical GPS state

- GPS PR #356 merged at 6d352475b3dce0617fc4e3653b5fa281937f250d.
- Exact tested head 8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9; Workflow #50994683894 SUCCESS.
- Slow-walk and UI freshness regressions passed source and Android CI.
- UI Ready freshness 12 seconds; route ingestion maximum age 30 seconds.
- Fused HIGH_ACCURACY target cadence 1 second; first-fix watchdog 8 seconds; fallback trigger 12 seconds; walk/run accuracy envelope 25 m; cycling 40 m.
- No field GPS acceptance is established.

## Activity Engine recovery candidate

- PR #350 remains Draft / HOLD: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350.
- Previous exact PR head 9ec13a099c3330cabfe88a0a0e7234eda632adf5 passed Workflow #50746354134; that result does not transfer to the rebased candidate.
- PR #350 is rebased onto the latest Canonical checkpoint; current exact head is tracked in PR metadata and the diff is limited to three Activity Engine files.
- Notification Pause/Resume/Stop restore-before-dispatch, new Start checkpoint protection and workout-start restore-before-dispatch remain the intended source behavior.
- The current rebased head requires its own exact-head Android CI.
- Do not merge until exact-head CI and physical acceptance pass.

## Physical-device gate

Read-only inventory on 2026-12-24 08:36 Africa/Cairo:
- Desktop Commander localhost: Offline.
- Device ID: 1405add5-2d27-4ea5-9362-6cdd2034edf3.
- Last seen: 884 hours ago; app version 0.3.3.
- No ADB, install, app stop or device-setting mutation was attempted.
- Prior blocker remains recorded once in Issue #321 comment 7981770737; no duplicate comment was added.
- Process-death, screen-off, background, notification and measured GPS field acceptance remain BLOCKED_NOT_RUN.

## Google Maps — owner/key gate

- Main-branch workflow #41351176796 (2026-11-01) successfully authenticated to the existing THF Cloud project and verified maps-android-backend.googleapis.com ENABLED and apikeys.googleapis.com ENABLED at that time.
- The same preflight could not list existing API keys: permission apikeys.keys.list was denied to thf-release-builder@project-b5e10d7e-8ce8-4aa4-a15.iam.gserviceaccount.com (log metadata also identifies serviceusage.apiKeys.list).
- Secret thf-google-maps-android-api-key was reported MISSING_OR_NOT_VISIBLE_TO_BUILDER; the preflight cannot distinguish absence from insufficient visibility.
- Billing configuration was explicitly NOT READ by the preflight. The 2026-11-01 result is historical and does not prove the current billing state on 2026-12-24.
- Canonical branch lacks the Maps enablement and key-preflight workflows; those workflows exist on main only. No key-bootstrap workflow is present on Canonical, and the previously reverted candidate contained an incomplete SHA-1 fingerprint. Do not reuse it.
- Actual Play App Signing SHA-1, current key inventory, API-key management permissions and Secret Manager visibility remain unverified. No API key was created and no billing setting changed.
- Current map remains Leaflet / OpenStreetMap / OpenTopoMap / EOX satellite-hybrid. Google Native, Traffic and Transit are not integrated.
- Google official setup requires a Cloud project with billing enabled and SDK enablement; the Android key should be restricted to the exact package, complete SHA-1 certificate fingerprint and Maps SDK for Android API.
- Reference: https://developers.google.com/maps/documentation/android-sdk/get-api-key

## Exact candidate scope

Only three Activity Engine files and two ReleaseOps evidence files are changed by this rebase candidate. No Health/anti-cheat or exercise-catalog file is edited. No release version, workflow, signing, Play track or upload is changed. No paid infrastructure is enabled.

## Recovery sequence

1. Verify the new PR #350 head and exact-head Android CI.
2. Keep PR #350 Draft / HOLD pending physical device acceptance.
3. Do not retry device access while the registered device is Offline.
4. Obtain owner-authorized read-only Cloud and signing prerequisites.
5. Only after the owner gate passes, provision the restricted Maps key and implement the native basemap/layers.
