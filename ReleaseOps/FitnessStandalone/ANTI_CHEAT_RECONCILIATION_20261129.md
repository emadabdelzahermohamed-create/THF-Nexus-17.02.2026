# TopHeroFit — GPS Anti-Cheat and Competition Evidence Reconciliation (2026-11-29)

Canonical application head: `841b0424f666d2a767af5676ad574ce9325cda52`.
Canonical branch: `agent/codex/fitness-recovery/20261023`.

## Decision

Do not wire `ActivityEvidenceAnomalyPolicy.assessSegment()` as a second independent distance-credit gate. The merged live path already uses `GpsFixGate` and `GpsDistanceAccumulator`. Their semantics overlap but are not interchangeable. Stacking all three would double-filter valid short updates and could undercount real movement.

The anomaly policy remains a tested, deterministic policy candidate, not a live anti-cheat enforcement path. Do not claim cheat-proof GPS, server-attested location, or GPS reward eligibility.

## Current live path

Canonical `ActivityTrackingService.kt` blob: `0add159a2f2dbf20e5ff354fb7658fa1816db743`.

`handleLocationChanged()`:
1. Converts the raw Android `Location` to `GpsFix`, retaining coordinates, horizontal accuracy, monotonic elapsed time, provider label, speed and mock flag.
2. Tracks observed signal state separately from accepted metric evidence.
3. Rejects a stale previous anchor and resets live distance evidence rather than bridging a long gap.
4. Applies `GpsFixGate.accepts()` before advancing the accepted anchor.
5. Sends ACTIVE accepted raw fixes to `GpsDistanceAccumulator.offer()`; ARMED fixes only seed the accumulator.
6. Adds distance only when the accumulator returns a multi-fix confirmed credit.
7. Stores raw accepted route points. Display-only route smoothing must not feed distance, pace, calories, ranking or rewards.

## Current gate semantics

| Gate | Current behavior |
|---|---|
| `GpsFixGate` | Rejects mock, invalid, stale/future and non-monotonic fixes; accuracy ceiling 25 m for walking/running and 40 m for cycling; speed ceilings 13/32/85 km/h; applies endpoint displacement deadband. |
| `GpsDistanceAccumulator` | Requires a valid same-source window; 120 s max anchor gap; accuracy ceiling 50 m; movement must exceed both endpoint uncertainty radii plus 3 m; requires at least 3 accepted fixes spanning 6 s; bounds credited path to 1.4x net displacement; uses speed-accuracy evidence for stationary re-anchoring when available. |
| `ActivityEvidenceAnomalyPolicy` | Pairwise mock/source/coordinate/time/gap/accuracy/speed assessment; accuracy ceiling 50 m; subtracts both accuracy radii per segment; requires at least 3 m per pair; speed ceilings 4.5/12.5/45 m/s for walking/running/cycling. |

A valid one-second walking fix can be shorter than 3 m yet still contribute to a later confirmed multi-fix window. Using `ActivityGpsSegmentAssessment.creditableDistanceMeters` as the incremental distance would discard these short segments and break the accumulator's path-length confirmation.

The anomaly policy's speed ceilings also differ from the live gate. Adding both without calibrated traces risks false exclusions, especially for cycling and fast running. The policy's provider-label equality is a useful diagnostic but must be reconciled with explicit Fused-to-framework provider transitions rather than treating every provider switch as a user anomaly.

## Safe next implementation

- Keep `GpsFixGate` as the accepted-fix admission boundary and `GpsDistanceAccumulator` as the sole distance-credit source until a unified policy is designed.
- Do not sum `creditableDistanceMeters` from the anomaly policy into activity totals.
- Refactor toward one shared decision result, not three independent gates. Separate hard-invalid evidence (mock, invalid coordinates, non-monotonic time, source discontinuity, impossible speed) from low-displacement observations that must remain available to the multi-fix accumulator.
- Add exact-head Android regressions for valid short updates accumulating, provider-switch callbacks not bridging distance, stale/long-gap re-anchoring, stationary drift, and plausible movement across all sports.
- Diagnostics, if added, must be bounded decision counts/status only; never log raw coordinates, route polylines, tokens or user identifiers.
- Calibrate with stationary and measured outdoor walk/run/cycle traces on the authorized phone before reward decisions.

## Competition boundary

PR #269 remains merged with the provisional server metric `strength_volume_kg_reps`. No independently verified GPS activity leaderboard or GPS reward path is enabled. Keep `rewardEligible=false` for GPS activity and do not authorize THF payouts from local GPS evidence.

A future GPS competition contract needs server-verifiable evidence: authenticated source/session binding, anti-replay protection, bounded monotonic timestamps, provider-transition handling, server-side plausibility checks, rate limits and physical P0 evidence. Android mock-location checks and local distance plausibility are not location attestation.

## Health anti-cheat boundary

PR #317 remains merged for raw Health exercise-type reconciliation. PR #320 adds a test-only guard confirming exactly four implemented read families (STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES), five canonical permissions, and no HeartRateRecord reader. Health data without valid provenance or matching raw/canonical exercise type remains ineligible for rewards. Heart-rate permissions/readers remain deferred.

## Release / physical boundary

PR #316 GPS/activity engine and #318 notification Finish durability are merged after exact-head CI. Physical GPS, background-notification, process-death, Health grant/revoke/no-data and competition acceptance remain BLOCKED_NOT_RUN while Desktop Commander is offline. No phone PASS, GPS reward eligibility, signed AAB, Play upload or Production PASS is claimed.


## 2026-11-29 20:18 source-level recheck

The exact canonical policy blobs remain unchanged: `ActivityEvidenceAnomalyPolicy.kt` = `5643da3f8999298193b39d55e1d6104a95daf746`; its unit test = `7606f4254b6cd1bd9bad2b64496ded3887019a73`; canonical service = `0add159a2f2dbf20e5ff354fb7658fa1816db743`.

Source audit confirms why the policy must not be wired as a second per-fix distance gate:
- It requires identical normalized provider labels, so a legitimate Fused-to-GPS/network transition is classified as EXCLUDE_SOURCE_CHANGE.
- It returns per-segment adjusted distance only after a 3 m threshold; the live GpsDistanceAccumulator deliberately retains shorter accepted fixes and confirms movement across at least three fixes / six seconds. Replacing or summing the policy's creditableDistanceMeters would discard valid short path segments or double-filter them.
- Its sport speed ceilings differ from the live GpsFixGate envelopes and are not yet calibrated against measured phone traces.
- It is a deterministic plausibility policy, not location attestation; a pass cannot prove genuine location.

Decision unchanged: keep GpsFixGate as the admission boundary and GpsDistanceAccumulator as the sole distance-credit path. Any future anti-cheat integration must produce one unified decision that preserves provider-transition semantics and multi-fix accumulation, with regression tests for short valid fixes, provider switches, stale gaps, stationary drift and measured walk/run/cycle traces. GPS rewards/payouts remain disabled.
