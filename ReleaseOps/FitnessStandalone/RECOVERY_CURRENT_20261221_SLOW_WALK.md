# TopHeroFit — GPS Recovery Checkpoint (2026-12-21)

Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch/base: `agent/codex/fitness-recovery/20261023` / `c123fd9e0907af08dd7d67fa64c45216c7024a03`

## Baseline

- Requested `GPS_MAP_QUALITY_20261101.md` is absent from the canonical branch.
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.

## GPS regression in this branch

- Source finding: the valid-speed-accuracy stationary threshold of 0.35 m/s could classify 0.25 m/s slow walking with 0.10 m/s speed accuracy as stationary and repeatedly re-anchor.
- Change: keep the combined `STATIONARY_SPEED_UPPER_BOUND_MPS` at 0.35 m/s and add `STATIONARY_REPORTED_SPEED_UPPER_BOUND_MPS = 0.15` so valid slow walking is not treated as stationary.
- New regression: 0.25 m/s walking with 0.10 m/s speed accuracy must preserve 10 m over 40 seconds.
- Changed source/test files:
  - `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/GpsDistanceAccumulator.kt`
  - `fitness-v2/android/app/src/test/java/com/topherofit/thf/pulse/GpsDistanceAccumulatorTest.kt`
- Exact-head Android CI is required before merge. No test PASS is claimed yet.

## Separate acceptance gates

- Physical device: BLOCKED_NOT_RUN; no new ADB/device attempt in this run.
- Google Maps: owner prerequisites remain unverified; no billing or API key was created.
- No physical GPS, Google Maps, signed release or Play PASS is claimed.

## Protected scope

No Health/anti-cheat or exercise-catalog files; no release-version, workflow, signing or Play files changed. No paid infrastructure enabled.
