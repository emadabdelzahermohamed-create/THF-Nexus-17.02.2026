# TopHeroFit — Integrator Leases and PR Ownership (2026-12-07)

Only the canonical integrator writes release/version allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks, and canonical ReleaseOps pointer/checkpoint files. Scope is TopHeroFit only. No paid infrastructure.

Canonical application branch: `agent/codex/fitness-recovery/20261023`  
Canonical application source head: `ba25de9bb33ab97d6ca4382285038542786a4fdc`  
ReleaseOps tip at latest Play readback: `f97b3872fbba12deb74d2e7dcfc1dca459478ceb`

## Merged exact-head handoffs

| PR | Scope | Exact-head CI | Merge SHA | Status |
|---|---|---|---|---|
| #335 | Current accepted GPS accuracy UI; app.js + GPS contract test | [47766727352](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47766727352) SUCCESS | `d9a0db127b39082d6f6a2fa3f95071f85a108813` | Merged; tested tree identical |
| #336 | Health Connect page-token cycle guard; HealthConnectRepository + policy + tests | [47881349262](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47881349262) SUCCESS on rebased head `ea6e736a7ebb7cdca77d07dfd9d8cceb02e6a362` | `ba25de9bb33ab97d6ca4382285038542786a4fdc` | Merged; tested tree identical |

#336 candidate artifact `16087686589`: ZIP SHA-256 `7c8d49789a8a691316ccf1f2759d68460163cd0ba8c193ea1d7431f1f3284ec2`; QA APK SHA-256 `d25ceab7de91ab2fab873488c5cad36b70110c0e9d933805b00eabec930b345e`; unsigned validation AAB SHA-256 `e9ac7651d598d76fc40c78a998c902d56cf38f30cc1aecbf9de220610f3baad2`. QA versionCode 51019 only; not a signed release artifact.

## Current open PR / file holds

| PR / issue | Current state | Ownership / rule |
|---|---|---|
| #284 | Draft / HOLD; head `274155eafdfff381009ef5814a621f32b225f1a8`; 19 ahead / 270 behind; 13 files; diverged | Stale GPS handoff overlaps `app.js`, `index.html`, `ActivityTrackingService.kt`, `MainActivity.kt`, GPS policies and source-contract tests. Historical run 42694452852 validates only old SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; no current-head CI/artifact. Do not merge/cherry-pick wholesale. Only extract minimal Location Settings/UA delta after #93 releases native ownership. |
| #93 | Draft / HOLD; head `1cc08cef7dae7f432275fd23960f4390a49db14c`; 2 ahead / 573 behind; 12 files; diverged | Owns `MainActivity.kt`, `AndroidManifest.xml`, Health Services/settings bridge, strings and source-contract tests. No exact-head CI; rebase and reconcile least-privilege Health scopes before merge. It does not currently provide the Location Settings bridge. |
| #118 | Open; head `1dee6b430ac63a344d1ca5bd2b8fd5901dd84d46`; 2 ahead / 444 behind; 2 files | Physical P0 evidence tooling. No connected device; do not claim physical evidence. Reconcile with current P0 workflow before use. |
| #216 / #217 | Draft stacked pair | Unfinished workout resume/stale-session preservation. Do not merge #216 alone; both require current-base reconciliation and exact-head CI. |
| #321 | Open issue | Physical process-death, acknowledgement retry, duplicate delivery, notification/in-app Stop, history-clear and relaunch acceptance after #324. Keep open until device evidence. |
| #224 | Draft / DEFERRED; head `cc703baa3cc0e1866e50aafb9a8caad26583fc0a` | Offline demo auto-animation in active workouts; overlaps `app.js`/`index.html`, stale base, no current exact-head CI or physical offline-media acceptance. Do not merge independently. |
| #248 | Draft / DEFERRED; head `67d3b438815fe83ced301551aee43f5a6548c91d` | Bounded GPS route display smoothing only; presentation data, never a distance/pace/calorie/reward source. Stale base; no current exact-head CI. |
| #160 | Draft, outside current GPS/release gate | Arabic exercise cue/catalog cleanup; no integration in this checkpoint. |

## Shared resource rules

- #335 is merged; its app.js accuracy change is canonical.
- #336 is merged; Health Connect page-token guard is canonical. PR #93 explicitly does not own `HealthConnectRepository.kt`.
- #93 remains the active native ownership hold for `MainActivity.kt` and `AndroidManifest.xml`.
- #284 remains a stale, overlapping GPS handoff; no provider/service hunks may be imported.
- #216/#217 and #224 remain WebView/session/demo stacks; do not merge isolated pieces without exact tree/test reconciliation.
- Canonical ReleaseOps/version/workflow/signing/Play ownership remains with the integrator only.

## Release and device gates

- Latest read-only Play probe: [47882341710](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47882341710), SUCCESS; artifact 16087253011, independently verified ZIP SHA-256 `43165e6063c99616582e61cc661f42f835d7ef37639d2dfbdf338b1319cf7111`.
- Internal 51019 Completed; Alpha 51007 Draft; no Production release listed.
- Owner Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Physical GPS/session/Health P0: BLOCKED_NOT_RUN; Desktop Commander localhost Offline, last seen 487 hours ago.
- Next versionCode 51020: UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- No signed release AAB exists for current source. Production policy/privacy/Data Safety gates remain open.
