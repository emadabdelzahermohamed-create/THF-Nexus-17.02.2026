# TopHeroFit — Canonical Recovery Checkpoint (2026-12-23)

Observed: 2026-12-23 08:06 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
GPS quality merge SHA: 6d352475b3dce0617fc4e3653b5fa281937f250d

## Canonical recovery source

- Requested ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md is absent (GitHub 404).
- Previous latest canonical GPS report: GPS_MAP_QUALITY_20261208.md, blob b7637e6940794bd16d96b148a39b8086cea64452.
- Previous latest canonical recovery checkpoint: RECOVERY_CURRENT_20261208.md, blob 0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba.
- New GPS evidence: GPS_MAP_QUALITY_20261223.md.

## GPS PR #356 — merged and exact-head tested

- PR #356: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/356
- Exact tested head: 8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9.
- Workflow #50994683894 completed SUCCESS on that exact SHA.
- Product 100/100, Source Contract 45/45, Backend 29/29; Android unit tests, lint, debug assembly and unsigned bundle validation all passed.
- Artifact ID 17519663993; artifact digest sha256:5ab812ba40821796b06abe1495f5296c54d1a8e936b20a20ff35f72d50bba975.
- QA identity: com.topherofit.thf.pulse.qa, versionCode 51019; unsigned validation only, not release or Play.
- Merge SHA: 6d352475b3dce0617fc4e3653b5fa281937f250d.
- PR #356 changed exactly eight GPS/ReleaseOps files. A separate HealthRecordEvidencePolicyTest.kt addition appears in the post-merge canonical comparison but was not in PR #356's changed-file list and was not edited by this run.

## Merged GPS state

- Slow-walking regression now covers 0.25 m/s with 0.10 m/s speed accuracy and preserves 10 m over 40 s.
- Confident-stationary classification requires reported speed <= 0.15 m/s and combined speed plus speed accuracy <= 0.35 m/s.
- UI Ready freshness is 12 seconds; route ingestion remains 30 seconds.
- Boundary tests cover 12,000 ms Ready and 12,001 ms Stale.
- Existing mock, invalid-coordinate, stale, jump, provider and distance guards remain in place.
- These are source/CI results only, not field GPS acceptance.

## Activity Engine — keep PR #350 Draft

- PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350
- Exact tested head: 9ec13a099c3330cabfe88a0a0e7234eda632adf5.
- Workflow #50746354134: SUCCESS; Activity Engine unit tests, lint, debug assembly and unsigned bundle validation passed.
- Notification Pause/Resume/Stop restore-before-dispatch, new Start checkpoint protection and workout-start restore-before-dispatch are source-tested.
- Physical process-death, notification, screen-off and background acceptance is not demonstrated. Keep PR #350 Draft / HOLD.

## Physical-device gate — BLOCKED_NOT_RUN

- Read-only inventory 2026-12-23 08:06 Africa/Cairo: Desktop Commander localhost Offline.
- Device ID: 1405add5-2d27-4ea5-9362-6cdd2034edf3; last seen 860 hours ago; app version 0.3.3.
- No ADB, install, app stop or setting mutation was attempted.
- New observation recorded once in Issue #321, comment 7981770737.
- Physical GPS/session P0 remains BLOCKED_NOT_RUN.

## Google Maps owner gate

- The Maps SDK enablement and read-only API-key preflight workflows exist on default branch main only; both paths return 404 on canonical branch agent/codex/fitness-recovery/20261023. No workflow_dispatch run evidence was found for those workflow-related commits or current main head; actual Cloud SDK state remains unverified.
- The enablement workflow does not inspect billing. Google’s current setup guide requires a Cloud project with billing enabled before Maps SDK use. No billing change is authorized or performed.
- The key-bootstrap workflow was reverted on main in commit 25292d6a7b28258ca9174ac3c5e72cb133e8eb48; no bootstrap workflow exists on the canonical branch. The removed candidate hard-coded only 15 octets for the Android SHA-1 fingerprint; do not reuse it.
- Actual Play App Signing SHA-1, billing linkage, API-key management permission and key inventory remain unverified. No key was created.
- Current map remains Leaflet / OpenStreetMap / OpenTopoMap / EOX satellite-hybrid. Native Google map types, traffic and transit are not integrated.
- Official GoogleMap reference confirms NORMAL, SATELLITE, HYBRID, TERRAIN and NONE, plus traffic/transit toggles and buildings/indoor controls. Implementation waits for owner prerequisites.

## Protected scope

- This run did not edit Health/anti-cheat or exercise-catalog files.
- No release version, workflow, signing, Play track or upload changed.
- No paid infrastructure or billing change was made.
- PR #356 is merged; PR #350 remains Draft / HOLD.

## Next actions

1. Continue GPS source review and exact-head candidate validation on the canonical branch.
2. Keep PR #350 unmerged until physical process-death/background/screen-off acceptance passes.
3. Restore the authorized device connection only when it reports Online; perform read-only discovery first.
4. Verify existing Cloud billing and Maps SDK state through owner-authorized access without creating billing.
5. Obtain the actual Play App Signing SHA-1 and authorized key-management access, then provision a package/SHA/API-restricted Maps key.
6. Integrate Google basemap types, traffic, transit, buildings and indoor features only after the key gate passes.
