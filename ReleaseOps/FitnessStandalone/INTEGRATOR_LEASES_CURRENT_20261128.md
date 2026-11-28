# TopHeroFit — Current Integrator Leases

**Observed:** 2026-11-28T17:24:48Z  
**Repository:** emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
**Canonical branch:** agent/codex/fitness-recovery/20261023  
**Canonical application head:** 152187d67de6a1e8f267f6e9b15145b34f1f2009

## Exclusive canonical ownership

Only the canonical integrator writes:
- release/version allocation and RELEASE_CURRENT.json;
- release/publication workflow logic and triggers;
- signing and Google Play upload/commit/promotion;
- canonical recovery, GPS-quality and lease checkpoints.

No handoff PR may allocate versionCode, sign, upload, commit a Play release or promote a track.

## Current priority lanes

| Lane | PR / head | Evidence | Decision |
|---|---|---|---|
| GPS/activity engine + Android 14 FGS recovery | #316 merged at 152187d67de6a1e8f267f6e9b15145b34f1f2009; tested head afe98fbeee504ff9c94f6f0f50aed63777c95d69 | Exact-head run 46169901306 PASS: Product 84 / Source 42 / Backend 29 / Android 365; zero failures/ignored; artifact 15272889135 independently rehashed; unsigned AAB. Combined base includes #317. | Canonical GPS/activity source. Physical P0 still required before release. |
| Health raw-type provenance / anti-cheat | #317 merged at 4cce302db81adbea75f8b9d454c59e0168f0fea2; tested head 71c7b74afa0464c214914a9fc9f17240f9f53d70 | Exact-head run 46149251292 PASS: Product 84 / Source 35 / Backend 29 / Android 355; zero failures/ignored; artifact 15264854000 independently rehashed; unsigned AAB. | Canonical Health reconciliation guard. Physical Health and policy gates remain. |
| OSM map/settings fallback | #284 — agent/codex/gps-open-source-stack-20261109; head 274155eafdfff381009ef5814a621f32b225f1a8 | 13 files; 19 ahead / 189 behind; no exact-head CI. Historical run 42694452852 validates only 3fcbe6ac...; artifact unavailable. MainActivity integrity restored. | Draft; do not merge wholesale. Overlaps #316 GPS/service, #93 MainActivity/Manifest, #216/#224 WebView. Extract map-only delta after owners release and validate exact head + physical P0. |
| Health Connect services / permissions | #93 — agent/codex/health-services/20261025; head 1cc08cef7dae7f432275fd23960f4390a49db14c | Draft; 19 scopes vs canonical five; MainActivity/Manifest ownership; behind canonical base. | Hold for scope minimization and privacy / Play Data Safety reconciliation. |
| Active workout resume | #216 — agent/codex/active-workout-resume-protection-20261030; head 1ef915886fdac62c8fe1d5e50505fd354d989ee3 | Draft, parent #214; chain #211 → #212 → #213 → #214 → #216. Five-file delta vs #214 has local Node 5/5 and V8 18/18, but 0 GitHub Actions runs. Compared with canonical: 201 ahead / 347 behind because the branch carries the exercise stack. | Hold; isolate only resume delta, include stale-session guard #217, rebase on canonical and test exact final head. |
| Stale active-workout preservation / exercise follow-ups | #217 — agent/codex/active-workout-stale-session-preservation-20261030; head 252febfc1d962ff7e1fe9310f0f355ac22f415bf | Draft, stacked on #216; 7 ahead / 0 behind; 15 files. Local Node 42/42 and Python 50/50 pass; 0 exact-head GitHub Actions runs. Fixes a real data-loss path where renderActiveWorkout() could clear a stale saved workout; also includes offline-demo/catalog/test-harness follow-ups. | Do not merge #216 without this stale-session fix. Isolate/rebase both relevant deltas and run exact-head CI plus physical WebView acceptance. |
| Offline active-workout demos | #224 — agent/codex/active-workout-offline-frame-autoplay-20261031; head cc703baa3cc0e1866e50aafb9a8caad26583fc0a | Draft, stacked on #223; native WebView/device acceptance incomplete. | Hold; exact native product suite and physical offline acceptance required. |
| GPS route display smoother | #248 — head 67d3b438815fe83ced301551aee43f5a6548c91d | Draft; no verified production call site. | Do not merge unused/duplicate smoothing or alter metric credit. |
| Competitions | #269 merged | Provisional strength_volume_kg_reps only. | No independently verified GPS leaderboard; rewardEligible=false; no THF payouts. |

## Superseded / merged

- #315 closed unmerged; superseded by #316. Do not merge separately.
- #311 closed unmerged; superseded by canonicalized #316. Preserve its historical CI only.
- #314 HealthSportMapper specific-ID priority merged at 779df53146e23e76fe7b1faabffbc0e3540ee29a.
- #312 unknown Health types fail closed; merged.
- #310 non-transitive Health session-window quarantine; merged.
- #317 raw Health exercise type provenance guard; merged.
- #316 Activity/GPS engine and recoverable foreground-service start; merged.

## Release / Play / device gates

- Last verified Play Internal versionCode: 51019 (readback 2026-11-27T17:51:42Z).
- Alpha 51007 Draft; Production not listed / not verified.
- Next versionCode 51020 remains UNALLOCATED.
- Owner Play/API write prerequisites and GCP signing-key access remain NOT_VERIFIED.
- Desktop Commander localhost Offline; SM-A217F state UNKNOWN. No ADB/device mutation. Physical P0 is BLOCKED_NOT_RUN.
- Production requires physical P0 plus policy/privacy gates.

## Separate route-sync gap

Finished routes remain in WebView localStorage. No authenticated route-sync endpoint/table or precise-location upload is verified. After #284 validation, inspect existing account/backend contracts and design opt-in consent, retention/deletion and no precise-location upload by default. One-second map refresh is local UI only.
