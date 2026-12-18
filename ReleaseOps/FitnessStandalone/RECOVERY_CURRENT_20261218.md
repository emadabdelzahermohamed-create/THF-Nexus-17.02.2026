# TopHeroFit — Canonical Recovery Checkpoint (2026-12-18)

Observed: 2026-12-18 08:15 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: `agent/codex/fitness-recovery/20261023`

## Canonical source readback

- Requested `GPS_MAP_QUALITY_20261101.md`: absent.
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.
- Canonical base for this handoff: `c123fd9e0907af08dd7d67fa64c45216c7024a03`, tree `2469e2c7c18ea4a790b66fd628fa86e405782512`.
- New Activity Engine code commit: `92a8674801e96d4e1818e9d0a6a8d6afc3ce37e4`, parent `c123fd9e0907af08dd7d67fa64c45216c7024a03`.
- PR #350 remains Draft until exact-head Android CI passes and the separate physical acceptance gate is satisfied.

## Merged GPS baseline

- PR #348 merge SHA: `7b8979559d7a625f74b7bcf6d65185aabd36e43d`.
- Tested head: `9f36039603260fee5cf3f8498c0c107f168c14b5`.
- Exact-head Workflow #49479216106 — SUCCESS: Product/Source/Backend regression, Android unit tests, lint, assembleDebug and unsigned bundleRelease validation passed.
- The missing-speed-accuracy stationary fallback requires at least three fixes spanning six seconds at or below 0.15 m/s. Regression preserves 10 m at 0.25 m/s and rejects 0.05 m/s drift.
- Current accepted-fix and presentation age windows are 30 seconds. The 12-second timeout is a fallback trigger, not the accepted-fix maximum age.

## Activity notification restore — PR #350

- Original rebased PR head `1c990666ee5ba14299e1df2065083dbcd9f6bd31` passed exact-head Workflow #49991476022 — SUCCESS.
- The log confirms `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:bundleRelease` and `BUILD SUCCESSFUL in 2m 33s`.
- Artifact ID `17087741369`; ZIP SHA-256 `6061bff10021bafbe1036735d0ab6ccb1f2b8a575c5dfc9897470670ee7ec228`; QA-only identity 51019; AAB unsigned.
- Canonical advanced one commit to `c123fd9e0907af08dd7d67fa64c45216c7024a03` through the offline motion-manifest integrity test merge. The current handoff is rebased onto this canonical head.
- Code commit `92a8674801e96d4e1818e9d0a6a8d6afc3ce37e4` centralizes the restore-before-dispatch gate. Pause/Resume/Stop dispatch is allowed after a required restore only when the callback succeeds. New deterministic tests cover successful single restore, restore failure blocking and bypass cases.
- Exact-head CI for the rebased PR head is required; the previous success does not transfer to the new SHA.

## Device and Google Maps gates

- 2026-12-18 08:15 Cairo read-only inventory: Desktop Commander localhost Offline; device ID `1405add5-2d27-4ea5-9362-6cdd2034edf3`; last seen 740 hours; app version 0.3.3.
- No ADB, installation, app stop or device-setting mutation was attempted. Physical GPS, screen-off, process-death and notification controls remain BLOCKED_NOT_RUN.
- Google Cloud project/API enablement, billing, key-management permission and Play App Signing SHA-1 are unverified. No billing or key was created. Native Google Maps, Traffic and Transit remain unimplemented.

## Next execution order

1. Verify the updated PR #350 head is 2 commits ahead / 0 behind this canonical head and only the three Activity Engine source/test files plus two checkpoint docs differ.
2. Wait for exact-head Android CI. If it passes, review and merge only the exact tested head; if a transient dependency rate limit occurs, record it once and do not retry-loop.
3. Keep Issue #321 open until target-device process-death, notification controls, finished-snapshot acknowledgement/retry, duplicate delivery and history reconciliation pass.
4. Resume physical GPS P0 only after the registered Desktop Commander device is online; begin with read-only discovery.
5. Implement native Google Maps only after owner-authorized Cloud prerequisites and a package/SHA-1/API-restricted key are verified.

## Protected scope

No Health/anti-cheat or exercise-catalog files changed. No release version, workflow, signing, Play state or paid infrastructure changed.
