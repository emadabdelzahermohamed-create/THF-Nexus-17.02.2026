# TopHeroFit — Integrator Leases and PR Ownership (2026-11-29)

Canonical branch: `agent/codex/fitness-recovery/20261023`.
Canonical application head after the 2026-11-29 merges: `841b0424f666d2a767af5676ad574ce9325cda52`.
Repository scope: TopHeroFit only.

## Canonical writer authority

The canonical integrator is the only writer for:
- release/versionCode allocation;
- GitHub release workflows and release signing;
- GCP signing-key use;
- Google Play tracks, listing, promotion and publication readbacks;
- canonical ReleaseOps recovery, lease and release-pointer files.

No other handoff may allocate a version, change release workflows/secrets, sign or upload an AAB, or mutate Play state.

## Merged and verified handoffs

| PR | Source SHA | Merge SHA | Exact-head evidence | Scope |
|---|---|---|---|---|
| #316 | `afe98fbeee504ff9c94f6f0f50aed63777c95d69` | `152187d67de6a1e8f267f6e9b15145b34f1f2009` | Run 46169901306; Product 84, Source 42, Backend 29, Android 365 | GPS/activity engine and service-start recovery |
| #317 | `71c7b74afa0464c214914a9fc9f17240f9f53d70` | `4cce302db81adbea75f8b9d454c59e0168f0fea2` | Run 46149251292 | Health exercise-type provenance / fail-closed reconciliation |
| #318 | `cea4cb15b02c535b271a03feb29f0d225dc16075` | `a7f249e26099dcc216c6f2f5b3737fb6093bbb25` | Run 46233078157 | Atomic notification Finish persistence and rollback |
| #320 | `9a0ff65830dd9ccd28075ba69738bdcc384605a7` | `841b0424f666d2a767af5676ad574ce9325cda52` | Run 46292742713; Product 85, Source 42, Backend 29, Android 365 | Test-only Health native-reader/permission-scope guard |

PR #320's artifact 15323161235 ZIP SHA-256 `993146a34c3fc5a5d56f344edb74ce0cce6da8f7722e318fa3407e983b7e217f` was downloaded and independently rehashed. Its unsigned validation AAB SHA-256 `fdb1783714022f08cf35f2ec3eae91ed0e2a0dd56a0c35ca5a4b27731013cb37` is identical to #318's AAB; do not sign, upload or promote this unchanged AAB.

PR #319 was closed unmerged because its branch became stale after #318. The same one-file test guard was rebased onto the current base in #320 and merged only after new exact-head CI.

## Active file-level holds

| Surface | Owner / PR | Current state | Integration rule |
|---|---|---|---|
| `ActivityTrackingService.kt`, GPS admission/accumulator/provider lifecycle | Canonical #316; Finish durability #318 | Merged and exact-head tested | New changes must rebase to current canonical, test exact head and pass physical P0 |
| `MainActivity.kt`, Manifest, native Health/location bridges | #93 | Draft; 19 requested Health scopes versus five canonical | Do not merge broad scope. Reduce to explicit four read metrics/five permissions; reconcile privacy/Play declarations and physical grant/revoke/no-data tests |
| `app.js`, `index.html` activity navigation / workout resume | #216/#217 | Draft, stacked and divergent; no exact-head CI | Never merge #216 alone. Isolate resume + stale-state preservation as one minimal delta, rebase, exact-head CI and physical WebView/session acceptance |
| `app.js`, offline motion/demo rendering | #224 | Draft, shared WebView files | Reconcile with #216; validate offline video/autoplay, lifecycle and WebView rendering on device |
| GPS map/settings UI | #284 | Draft; 19 ahead / 193 behind; 13-file diff; no exact-head CI | Canonical map already exists. Only consider Location Settings bridge/button after #93 releases MainActivity; preserve canonical Location-ready/paused copy. Never merge whole branch |
| GPS route display smoother | #248 | Draft; no verified production call site | Display-only only; never a metric source; do not merge unused helper |
| Health reader scope guard | #320 | Merged | Four implemented read metrics only; heart-rate remains deferred |
| Legacy Health permission guard | #137 | Open/unverified | Reconcile with merged #320; no permission expansion or duplicate stale test |
| Competition/rewards | #269 merged | Provisional strength-volume metric only | GPS rewards and payouts remain disabled until independent provenance/anti-cheat and physical acceptance |

PR #311 and #315 were superseded by #316; do not merge them separately.

## Current canonical ownership findings

- Canonical map code is in `app.js`: Leaflet + OSM, OpenTopoMap and EOX layers. The old #284 app.js hunk regresses the status copy and metric guard.
- Canonical GPS distance uses `GpsFixGate` + `GpsDistanceAccumulator`.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` is still unwired in the canonical ActivityTrackingService. Anti-cheat is not complete.
- Health Connect reads remain four metric families; five permissions remain canonical. Heart-rate read permissions/readers are deferred.
- Finished GPS routes remain local WebView storage. Authenticated route backup/sync is not implemented.
- Do not infer that an old branch's ownership lease is released merely because its CI once passed. Compare every candidate to the latest canonical head and inspect exact file overlap.

## Release and device gates

- Latest available Play readback: 2026-11-27 17:51:42 UTC, run 45872277536 attempt 2. Internal 51019 Completed; Alpha 51007 Draft; Production not listed/not verified. Artifact ZIP SHA-256 `79b0718acfbf63d60324011832c11ac69b578c4894203d621998b86efb3577ef`; embedded JSON SHA-256 `09e7a346e5e1c893d4323d20105d8f4d63`. Both rehashed on 2026-11-29. No fresh live probe was available on 2026-11-29.
- Desktop Commander localhost is OFFLINE; last seen about 296 hours before the 2026-11-29 check. SM-A217F app/session state UNKNOWN; no ADB or device mutation.
- Physical P0 is BLOCKED_NOT_RUN.
- Owner Play/API write prerequisites and GCP signing-key access remain NOT_VERIFIED.
- Next versionCode 51020 remains UNALLOCATED. Allocate only after owner API/key prerequisites, exact final-head Android CI and physical P0 pass.
- Production requires separate policy/privacy, Data Safety/listing and physical gates.
- No paid infrastructure. No precise-location cloud upload by default.

## Integrator next actions

1. Keep #284 Draft; no whole-branch merge. Canonical map is already present; only a minimal settings bridge may be reconsidered after #93 releases MainActivity.
2. Reconcile #216/#217 as one small workout-resume/stale-state preservation change; do not merge either stale stack wholesale.
3. Reconcile #224 after shared WebView ownership is resolved and validate real offline media on device.
4. Wire/test GPS anomaly policy only as a separate evidence-gated change; keep display smoothing out of metrics.
5. Restore the authorized phone connection, read-only preflight first, then execute the physical P0 matrix without disturbing any unknown active workout.
6. Do not implement route sync until the GPS/map checkpoint is validated and account/backend consent, retention and deletion semantics are reviewed.


## Recheck — 2026-11-29 20:18 Africa/Cairo

- Canonical branch tip: `0ece6f176b1fd1d13c6b9997d8e4b7a408a03fb5`; canonical application SHA: `841b0424f666d2a767af5676ad574ce9325cda52`.
- #284: Draft, head `274155eafdfff381009ef5814a621f32b225f1a8`, 19 ahead / 200 behind, 13 files, exact-head CI none. MainActivity/Manifest remains leased to #93; app.js/index.html shared with #216/#217/#224; ActivityTrackingService/provider logic already owned by merged #316/#318. No owner lease was released by this recheck.
- #93 remains Draft and broad (19 requested Health scopes vs five canonical); #137 is legacy/unverified and must be reconciled with merged #320; #216/#217 remain a coupled Draft stack without exact-head CI; #224 remains Draft pending WebView/offline-media acceptance; #248 remains Draft with no verified production call site. #269 competition support remains provisional strength-volume only; GPS reward eligibility and payouts remain disabled.
- Latest repository push run `46293166308` on application SHA `841b0424f666d2a767af5676ad574ce9325cda52` completed successfully with deterministic build and competition backend skipped; no artifact was produced. It does not replace the exact-head PR evidence or physical P0.
- Latest Play probe remains `45872277536` attempt 2 (2026-11-27 17:51:42Z); no fresh 2026-11-29 readback. Desktop Commander remains Offline, P0 BLOCKED_NOT_RUN, owner Play/API and GCP signing-key prerequisites NOT_VERIFIED, and 51020 UNALLOCATED.


## Fresh publication-state readback — 2026-11-29 20:23 Africa/Cairo

The canonical integrator re-ran only the existing read-only Play `probe` job in workflow 45872277536 (attempt 3); it completed SUCCESS at 18:23:31Z. Internal 51019 = Completed; Alpha 51007 = Draft; Production absent/not verified. Artifact 15324030379 ZIP SHA-256 `a3a776ae2f8f98a51c06f36b8b9e6cf457b7acdb17ee54a0391d566db07fe7fc`; embedded JSON SHA-256 `09e7a346e5e1c893d4323d20105d8f4d63`; both independently rehashed. `uploadAttempted=false`, `commitAttempted=false`. This verifies read-only publication visibility only; Play write prerequisites and signing-key access remain NOT_VERIFIED.
