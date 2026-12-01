# TopHeroFit — Anti-Cheat and Competition Reconciliation (2026-12-01)

Canonical application head before this ReleaseOps-only checkpoint: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.

## GPS evidence pipeline

- GpsFixGate remains the location-fix admission boundary.
- GpsDistanceAccumulator remains the only distance-credit path.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains tested but unwired in canonical ActivityTrackingService.
- Do not stack the anomaly policy as a second independent distance filter. It has different segment thresholds and can reject legitimate short movement/provider transitions. Unify evidence decisions first and validate against stationary drift and measured reference routes.
- Display-only smoothing from PR #248 must never feed distance, pace, calories, rankings or rewards.

## Health provenance

- Canonical Health permissions remain five.
- Active read metric families remain STEPS, EXERCISE_SESSIONS, DISTANCE and ACTIVE_CALORIES.
- No HeartRateRecord reader or READ_HEART_RATE permission is enabled.
- PR #320 guards the minimal native reader/permission surface.
- PR #323 adds exact tests for the reviewed Health Connect writer allowlist and separates general device metadata from swimming eligibility. Swimming metadata accepts only watch and fitness-band device classes.
- The HealthSourceTrustPolicy tests are metadata-level checks, not hardware attestation. They do not prove a real Samsung/Garmin watch, Health record, swimming workout or physical sync.

## Competition and rewards

- PR #269 remains provisional for strength_volume_kg_reps only.
- GPS rewardEligible remains false.
- No GPS leaderboard payout or THF reward is authorized.
- Do not treat unverified manual/imported activities or untrusted Health writers as reward evidence.

## Required gates before GPS rewards

- Stationary drift and spoof/jump tests on physical devices.
- Measured walk/run/cycle route comparisons.
- Provider transition, approximate permission, revoke/regrant and background lifecycle tests.
- Source provenance and replay/nonce checks.
- Stable anti-cheat decision model that does not double-filter valid movement.
- Independent competition backend verification and payout authorization.
