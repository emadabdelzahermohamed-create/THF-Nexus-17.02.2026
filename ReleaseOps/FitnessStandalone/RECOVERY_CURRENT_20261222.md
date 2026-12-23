# TopHeroFit — Recovery Checkpoint (2026-12-22)

Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch/base: `agent/codex/fitness-recovery/20261023` / `c123fd9e0907af08dd7d67fa64c45216c7024a03`  
Current GPS PR branch: `agent/codex/gps-slow-walk-speed-accuracy-20261221-r1`

## Recovery source

- Requested `GPS_MAP_QUALITY_20261101.md`: absent (GitHub 404).
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.

## Current GPS source changes

The GPS branch already contains the slow-walking fix at parent `c5eee305267472fc83fb3d5542a3dbed8724a01c`:

- A valid 0.10 m/s speed-accuracy estimate combined with 0.25 m/s walking no longer classifies that walk as stationary.
- Reported-speed stationary cap: 0.15 m/s; combined speed-plus-accuracy confidence bound remains 0.35 m/s.
- Regression preserves 10 m at 0.25 m/s over 40 seconds.
- Parent exact-head Workflow #50746500344 succeeded on the exact checkout SHA. The new presentation freshness change in this checkpoint requires a new exact-head workflow before it can be accepted.

The new presentation policy aligns UI freshness to the 12-second no-fix fallback timeout. The 30-second GpsFixGate route-ingestion limit remains separate. Regression tests cover the 12,000 ms Ready boundary, 12,001 ms Stale boundary and both constants.

## Activity Engine

PR #350 remains Draft / HOLD pending physical acceptance.

- Exact head: `9ec13a099c3330cabfe88a0a0e7234eda632adf5`.
- Workflow #50746354134 completed SUCCESS on that exact checkout; Android unit tests, lint, debug assembly and unsigned bundle validation passed.
- Notification action restore, Start checkpoint protection and workout-start restore-before-dispatch are source-tested. They are not yet physically accepted after process death.

## Physical device

- Read-only device inventory: localhost Offline, last seen 837 hours ago.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- ADB and all device mutations were not run.
- Physical GPS/session acceptance remains BLOCKED_NOT_RUN.

## Google Maps

Owner prerequisite remains unmet/unverified: SDK enablement, Cloud billing state, API-key management permission and actual Play App Signing SHA-1. No key or billing change was made. Native Maps, Traffic and Transit remain unimplemented.

## Next execution order

1. Wait for exact-head CI on this GPS PR update; fix any test/lint/build regression before merge.
2. Keep field GPS acceptance separate from source CI: first-fix, stationary drift, measured routes, provider transitions and truthful UI.
3. Restore the authorized device connection only when the registered Desktop Commander endpoint is online; perform read-only discovery before any device action.
4. Keep PR #350 Draft until physical process-death, notification, background and screen-off acceptance is demonstrated.
5. Implement Google Maps only after owner-authorized SDK enablement and a package/SHA-1/API-restricted key are available.

## Scope guard

No Health/anti-cheat or exercise-catalog changes. No release version, workflow, signing, Play track or upload changes. No paid infrastructure.
