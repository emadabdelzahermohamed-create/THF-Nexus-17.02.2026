# TopHeroFit — Canonical Recovery Checkpoint (2026-12-28)

Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Canonical base before this evidence update: `729056dbaeef13caab922be1edadcbbdb5aa33b1`

## Evidence commits

- GPS / Maps quality report: `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261228.md`
- GPS report commit: `504b905cde55ffcd849b58d7e35c52895291fd5e`
- This checkpoint is the final evidence pointer for the 2026-12-28 run.
- Evidence-only changes; no app source, workflows, release version, signing, Play, Health/anti-cheat or exercise-catalog files changed.

## Activity Engine — current exact candidate

- PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Base: `729056dbaeef13caab922be1edadcbbdb5aa33b1`
- Exact PR head: `c58d14d3825f99eaa9e0c220579e42983e3d665d`
- Compare: 1 ahead / 0 behind; exactly three Activity Engine files.
- PR remains OPEN / DRAFT / HOLD; not merged.
- Exact-head Workflow #52071736321: SUCCESS.
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source/backend regression, Android API 36, Android Unit Tests, Lint, debug APK assembly, unsigned AAB validation and artifact upload: PASS.
- Artifact ID: `17960717165`; ZIP SHA-256: `fd28d030655ac420a25989666785a9590581ea7a87e4e4a0873e8d7807e8c853`.
- Workflow: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/52071736321
- PR description updated 2026-12-28 with exact-head evidence and current HOLD gate.
- CI/build pass does not equal physical-device acceptance or Play acceptance.

## GPS baseline

- PR #356 merged: `6d352475b3dce0617fc4e3653b5fa281937f250d`.
- Exact tested head: `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`.
- Workflow #50994683894: SUCCESS.
- Slow-walk, stationary drift threshold and 12-second UI freshness source/CI evidence remain valid.
- Fused request source review confirms HIGH_ACCURACY, 1-second interval/minimum, 0 ms initial cache age, 1 m min distance, no batching, permission-level granularity and wait-for-accurate with fine permission.
- Mock/stale/jump and source-transition gates are present in source; field GPS accuracy remains NOT_RUN.

## Google Maps

- Current source has `play-services-location:21.3.0`, but no `play-services-maps` dependency or `com.google.android.geo.API_KEY` manifest metadata.
- Current activity map remains Leaflet/WebView with OSM/OpenTopoMap/EOX sources.
- Native Google basemaps and Traffic/Transit are NOT_IMPLEMENTED.
- Historical preflight #41351176796 (2026-11-01) confirmed Maps SDK for Android and API Keys API enabled at that time, but key listing was PERMISSION_DENIED; key secret was MISSING_OR_NOT_VISIBLE_TO_BUILDER; Billing was not read.
- Current Cloud state, Billing linkage, key inventory, Secret Manager visibility and actual Play App Signing SHA-1 remain unverified.
- No API key, Billing setting or paid resource was created/changed.
- Current official docs reviewed 2026-12-28 list Maps SDK 20.1.0 (2026-10-12), recommend package/SHA-1 plus API restrictions and keeping keys outside version control; `maps-rx` is deprecated/archived.

## Physical device

- Desktop Commander read-only inventory 2026-12-28: localhost OFFLINE; device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 980 hours; registered app version 0.3.3.
- No ADB/install/app stop/device mutation attempted.
- Existing blocker remains recorded once in Issue #321 comment 7981770737; no duplicate comment.
- Process-death, screen-off, background, same-session navigation, notification controls and measured GPS acceptance remain NOT_RUN.
- Official reconnection guide: https://desktopcommander.app/help/troubleshooting/remote-cant-find-computer

## Recovery order

1. Keep PR #350 OPEN / DRAFT / HOLD until physical same-session and process-death/notification acceptance is demonstrated; exact-head CI is already PASS on `c58d14d`.
2. When Desktop Commander is Online, perform read-only inventory first, then safe controlled device tests.
3. Obtain owner-authorized read-only Cloud/Billing/key inventory and exact production package + Play App Signing SHA-1.
4. Provision a restricted Maps key only after the owner gate; never commit the key.
5. Implement and test native Maps SDK basemaps and supported Traffic/Transit layers after secure key delivery.

## Scope guard

No Health/anti-cheat, exercise catalog, release version, workflows, signing or Play edits. No paid infrastructure or unrelated projects.
