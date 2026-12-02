# TopHeroFit — Anti-Cheat and Competition Evidence Reconciliation (2026-12-02)

Canonical application source head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.

## GPS evidence path

- `GpsFixGate`: admission only.
- `GpsDistanceAccumulator`: sole source of distance credit.
- `ActivityEvidenceAnomalyPolicy.assessSegment()`: tested but unwired.
- Do not stack the pairwise anomaly policy as a second distance gate; it can reject valid short movement fixes and source transitions until a unified decision policy is tested.
- GPS rewards and payouts remain disabled.

## Health Connect provenance

- Five canonical permissions.
- Four active read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES.
- No HeartRateRecord reader or READ_HEART_RATE permission.
- PR #325 exact-matches reviewed writer package IDs without case/whitespace normalization.
- Writer package identity and device-class metadata are not hardware attestation. Swimming eligibility is metadata-gated to watch/fitness-band classes; physical watch acceptance is not verified.

## Competitions

- Server-derived scores, authenticated sessions and pseudonymous leaderboards remain the intended trust boundary.
- `strength_volume_kg_reps` is provisional only.
- GPS reward eligibility is false; payouts are not authorized.
- No client-claimed GPS metric may be used to award rewards.

## Privacy and route sync

Completed GPS route history remains in WebView localStorage. No authenticated backend route-sync path is implemented or verified. Future backup must be opt-in, use explicit location consent, define retention/deletion, and avoid precise-location upload by default. Local map refresh is not route sync.
