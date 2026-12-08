# TopHeroFit — Integrator Leases and PR Ownership (2026-12-08)

Only the canonical integrator writes release/version allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks and canonical ReleaseOps pointer/checkpoint files. Scope is TopHeroFit only. No paid infrastructure.

Canonical application branch: agent/codex/fitness-recovery/20261023  
Canonical application source head: 2df201bfce44ce08eb6c7d0c988006483c30e5e5  
Canonical application tree: f5f9b8304931052ba3b6c40c28645cee65c0367b  
ReleaseOps parent before this checkpoint: d7fd5b2ea499d3c38fc6ccd52ceada9fd517c436

## Merged exact-head handoffs

| PR | Scope | Exact-head CI | Merge SHA | Status |
|---|---|---|---|---|
| #337 | Current accepted GPS fix freshness before Ready | 48002412407 SUCCESS on ad495f98e886ee7892da5d5f4870712e62a9e973 | 4b6d0cfd1cc790e39404555f473fc3db3a130823 | Merged; tree 8fe69d7e24829d953e98649a970d304ad3a78802 identical |
| #339 | Health read/write consent launcher source-contract test | 48116650022 SUCCESS on c8b1d34b3d878ec429a2f9ea186a4f77ae37bc76 | 2df201bfce44ce08eb6c7d0c988006483c30e5e5 | Merged; tree f5f9b8304931052ba3b6c40c28645cee65c0367b identical |

PR #339 candidate artifact 16194231276:
- ZIP SHA-256 357f4be269cbfe646d603dbe8acb065b776f02acaaedf9cf3ce2a61010d54189.
- QA APK SHA-256 8c6cc8b299c2caad63a213d352398666641158529d5902efba8891554da0a8e0.
- Validation AAB SHA-256 d93a71f2c1116336aa9d3da82cd01d53e74ae40de00acf3c643619e70db9e0e6; jarsigner confirms unsigned.
- QA identity only: com.topherofit.thf.pulse.qa, versionCode 51019, versionName 5.0.0-v2-alpha19-debug.

PR #338 was closed as superseded by #339. Canonical push run 48117433632 on #339 merge SHA succeeded; deterministic-build and competition-backend were skipped by the canonical push guard.

## Current open PR / file holds

| PR / issue | Current state | Ownership / rule |
|---|---|---|
| #284 | Draft / HOLD; head 274155eafdfff381009ef5814a621f32b225f1a8; 19 ahead / 280 behind; 13 files; diverged | Stale GPS handoff overlaps app.js, index.html, ActivityTrackingService.kt, MainActivity.kt, GPS policies and source-contract tests. Historical run 42694452852 validates only old SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee; no current-head CI or artifacts. Extract only minimal settings/UA delta after #93 releases native ownership and exact-head CI plus physical P0 pass. |
| #93 | Draft / HOLD; head 1cc08cef7dae7f432275fd23960f4390a49db14c; 2 ahead / 583 behind; 12 files | Owns MainActivity.kt, AndroidManifest.xml, optional Health Services/settings bridge, strings and source-contract tests. No current exact-head CI; rebase and reconcile least-privilege Health scopes before merge. |
| #118 | Open; head 1dee6b430ac63a344d1ca5bd2b8fd5901dd84d46; 2 ahead / 454 behind; 2 files | Physical P0 evidence tooling. No connected device; do not claim physical evidence. |
| #216 / #217 | Draft stacked pair | Unfinished workout resume/stale-session preservation. Do not merge #216 alone; both require current-base reconciliation and exact-head CI. |
| #321 | Open issue | Physical process-death, acknowledgement retry, duplicate delivery, Stop-source and history-clear acceptance after #324. Keep open until device evidence. |
| #224 | Draft / DEFERRED; head cc703baa3cc0e1866e50aafb9a8caad26583fc0a | Offline demo autoplay overlaps app.js/index.html; stale base, no current exact-head CI or physical offline-media acceptance. |
| #248 | Draft / DEFERRED; head 67d3b438815fe83ced301551aee43f5a6548c91d | Display-only GPS route smoothing; never a distance/pace/calorie/reward source. Stale base; no current exact-head CI. |
| #160 | Draft, outside current GPS/release gate | Arabic exercise cue/catalog cleanup; no integration in this checkpoint. |

## Shared resource rules

- #335 remains canonical for current accepted GPS accuracy presentation.
- #336 remains canonical for fail-closed Health Connect page-token handling.
- #337 adds the accepted-fix freshness guard and is merged.
- #339 protects separation of read/write consent launchers in source-contract tests; it does not change runtime permissions or add a Health data scope.
- #93 remains the active native ownership hold for MainActivity.kt and AndroidManifest.xml.
- #284 remains stale and overlapping; no provider/service hunks may be imported wholesale.
- #216/#217 and #224 remain WebView/session/demo stacks; do not merge isolated pieces without exact tree/test reconciliation.
- Canonical ReleaseOps/version/workflow/signing/Play ownership remains with the integrator only.

## Release and device gates

- Latest read-only Play probe: run 47882341710 attempt 2, SUCCESS; artifact 16194017420; ZIP SHA-256 7b3e6a6f46271a6a05b822019692bd266a3694d91358fa8c5ebfd73e27fe0e01; embedded JSON SHA-256 09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8d4f63.
- Internal 51019 Completed; Alpha 51007 Draft; no Production release listed.
- Play probe reported uploadAttempted=false and commitAttempted=false.
- Owner Play/API write prerequisites for a release upload: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Physical GPS/session/Health P0: BLOCKED_NOT_RUN; Desktop Commander localhost Offline, last seen 511 hours ago.
- Next versionCode 51020: UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- No signed release AAB exists for current source. Production policy/privacy/Data Safety gates remain open.
- Authenticated opt-in route sync is not implemented; no precise-location upload by default.
