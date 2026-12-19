# TopHeroFit — Canonical Recovery Checkpoint (2026-12-19)

Observed: 2026-12-19 08:45 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: `agent/codex/fitness-recovery/20261023`

## Canonical source readback

- Requested `GPS_MAP_QUALITY_20261101.md`: absent.
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.
- PR #350 base SHA: `c123fd9e0907af08dd7d67fa64c45216c7024a03`; tree `2469e2c7c18ea4a790b66fd628fa86e405782512`.
- Prior PR head before this handoff: `61ddf06cad36366244bcff95195d86c4cbe6362f`.

## Merged GPS baseline

- PR #348 merge SHA: `7b8979559d7a625f74b7bcf6d65185aabd36e43d`.
- Tested head: `9f36039603260fee5cf3f8498c0c107f168c14b5`.
- Exact-head Workflow #49479216106 — SUCCESS: Product/Source/Backend regression, Android unit tests, lint, assembleDebug and unsigned bundleRelease validation passed.
- Missing-speed-accuracy stationary fallback requires at least three fixes spanning six seconds at or below 0.15 m/s. Regression preserves 10 m at 0.25 m/s and rejects 0.05 m/s drift.

## Activity notification recovery — PR #350

- Prior exact head `61ddf06cad36366244bcff95195d86c4cbe6362f` passed Workflow #50238785068 — SUCCESS.
- The workflow checked out that exact SHA. Product regression 100/100, source-contract 45/45, backend regression 29/29; Android unit tests, lint, assembleDebug and bundleRelease all passed.
- Candidate artifact ID `17200751889`, ZIP SHA-256 `a49c0c3fdc46114a2079daf7fba30d4eb316302bb6ae40c7f82e8a5a89d21b0a`.
- QA APK SHA-256 `5943a7c6ecc75c82d1db029cb6c2b0b0b8db2dc7a8c59f1daac75d530cd0c28d`; unsigned validation AAB SHA-256 `45b205c100a982c1aec5bff37fd914c4a70f24a56770e468dcefb8ee51095cbd`.
- The new Activity Start checkpoint guard is committed with this checkpoint: when the service has no live activity but a durable checkpoint exists, restore is attempted before accepting a new Start. Successful restore keeps the same activity; failed restore with checkpoint retained blocks replacement; an invalid checkpoint cleared during restore permits a new start.
- Notification Pause/Resume/Stop restore-before-dispatch remains unchanged.
- The current commit (this checkpoint plus source/tests) must receive its own exact-head Android CI. Previous success does not transfer to the new SHA.
- PR #350 remains Draft until exact-head CI and the separate physical acceptance gate pass.

## Device and Google Maps gates

- 2026-12-19 08:45 Cairo read-only inventory: Desktop Commander localhost Offline; device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 765 hours; app version 0.3.3.
- No ADB, installation, app stop or device-setting mutation was attempted. Physical GPS, screen-off and process-death acceptance remain BLOCKED_NOT_RUN.
- Google Cloud project/API enablement, billing, key-management permission and Play App Signing SHA-1 are unverified. No billing or key was created. Native Google Maps, Traffic and Transit remain unimplemented.

## Next execution order

1. Run exact-head Android CI on this checkpoint commit. If it passes, review the source diff and keep PR #350 Draft until device acceptance.
2. When Desktop Commander is online, begin with read-only device/session discovery, then physical process-death and notification control acceptance before GPS route measurements.
3. Implement native Google Maps only after owner-authorized Cloud prerequisites and a package/SHA-1/API-restricted key are verified.
4. Keep Issue #321 open until process-death, acknowledgement retry, duplicate delivery, Stop-source and history reconciliation pass on the target phone.

## Protected scope

No Health/anti-anti-cheat or exercise-catalog files changed. No release version, workflow, signing, Play state or paid infrastructure changed.
