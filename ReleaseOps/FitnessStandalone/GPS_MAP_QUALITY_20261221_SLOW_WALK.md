# TopHeroFit — GPS Slow-Walking Regression (2026-12-21)

Observed: 2026-12-21 08:43 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical base: `c123fd9e0907af08dd7d67fa64c45216c7024a03`

## Verified source finding

- Canonical `GpsDistanceAccumulator.kt` used `STATIONARY_SPEED_UPPER_BOUND_MPS = 0.35`.
- `isConfidentlyStationary` classified a fix as stationary when `speedMps + speedAccuracyMps <= 0.35`.
- A legitimate slow walk at 0.25 m/s with a valid 0.10 m/s speed-accuracy estimate therefore met the stationary predicate. The two-fix / three-second stationary confirmation could repeatedly re-anchor and discard real movement.
- Existing slow-walking regression covered missing speed accuracy only; it did not cover valid speed accuracy. This is a source-level false-negative gap, not a field measurement.

## Change

- Kept the combined speed-plus-accuracy confidence bound at 0.35 m/s, and added a separate reported-speed cap of 0.15 m/s. This preserves the existing 0.05 + 0.10 m/s stationary case while preventing 0.25 m/s walking with 0.10 m/s speed accuracy from being classified as stationary.
- Existing stationary regression uses 0.05 m/s + 0.10 m/s accuracy = 0.15 m/s and remains within the stationary bound.
- Added a regression with 0.25 m/s walking and 0.10 m/s speed accuracy; it requires preservation of 10 metres over 40 seconds.
- Existing mock, invalid, stale, jump, source-transition and route-distance guards are unchanged.

## Acceptance

- Source/test contract only until the exact-head Android workflow completes.
- Physical stationary drift and measured-route tests remain BLOCKED_NOT_RUN because the previously recorded device connection is offline. No ADB retry or device mutation was performed.
- Google Maps remains behind owner-authorized Cloud SDK enablement, billing/key permissions and actual Play App Signing SHA-1. No key or billing change was made.

## Protected scope

Only `GpsDistanceAccumulator.kt`, its unit test, and this ReleaseOps evidence are changed. No Health/anti-cheat, exercise-catalog, release-version, workflow, signing or Play files are modified.
