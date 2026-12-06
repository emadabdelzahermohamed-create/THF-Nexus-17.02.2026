# TopHeroFit — Integrator Leases and PR Ownership (2026-12-06)

Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026
Canonical branch: agent/codex/fitness-recovery/20261023
Application source head: d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0
ReleaseOps tip before this checkpoint set: f70c768073a1010aeb514a188f9d16601a3d92a0
Latest Play-probe tip used for current PR divergence: 6562dc9a4f33069aeb20613e2ab04080fe2c8c7d
Checkpoint commits: b263d1f0adb4ea24b4bde0d414c375406868f00f, 4e2d590cb913cce9ab93d989072861c76d5e6ed3.

## Canonical writer authority

Only the canonical integrator writes release/version allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks, and canonical ReleaseOps pointer/checkpoint files. No paid infrastructure and no other project scope.

## Merged, exact-head-tested handoffs

| PR | Tested source SHA | Exact-head CI | Merge SHA | Scope |
|---|---|---:|---|---|
| #316 | afe98fbeee504ff9c94f6f0f50aed63777c95d69 | 46169901306 | 152187d67de6a1e8f267f6e9b15145b34f1f2009 | GPS/activity engine |
| #317 | 71c7b74afa0464c214914a9fc9f17240f9f53d70 | 46149251292 | 4cce302db81adbea75f8b9d454c59e0168f0fea2 | Health provenance |
| #318 | cea4cb15b02c535b271a03feb29f0d225dc16075 | 46233078157 | a7f249e26099dcc216c6f2f5b3737fb6093bbb25 | Notification Finish durability |
| #320 | 9a0ff65830dd9ccd28075ba69738bdcc384605a7 | 46292742713 | 841b0424f666d2a767af5676ad574ce9325cda52 | Health reader-scope guard |
| #322 | 3a305ca7a25e1da2833dcb85fb856a125b4f40be | 46589911893 | b0820f5a60fc1e409003a5c1a9df7da708ef6d46 | Fail-closed in-app Stop persistence guard |
| #323 | 248c316d4358cf26c94cd38ffe1ce7d399b952a6 | 46661201929 | d7d82588c78948c0ae7d246efd0427e2677f1fd0 | Health writer/device metadata tests |
| #324 | 84c80b176527fbd066f2fbc94c04ab472b9bf3e6 | 46937732296 | 218c9c78cdc17e9b4c622fe9f0204be6c93a7b05 | Two-phase finished-activity acknowledgement |
| #325 | 6972fdebe5aa9c572b73981dffc3a367ad5ff979 | 46896403690 | 02e5799f254aeb6d2cc52ab6240f1e0552a5d43b | Exact Health writer identity |
| #326 | e7a82fbc90e7a942f67eb8d935206bd735f32c05 | 47049744670 | 628316b30b13a3ec6bd6b3ff5135d2f7e2df3080 | Previous GPS anchor validation |
| #327 | 604c0e3ed95ade65a4e4199668fcf423f39d1995 | 47120943677 | 6942d6480c0dd978420761a220dbdc9da67e8359 | Raw Health recording-method gate |
| #328 | 5b2130f7b770e158066b047b763d58d1050c47a0 | 47121543411 | 195cc7838d7b6fceabc74772b3f3ef1875e47edc | Exact Health writer key identity |
| #329 | a47ca7d9d67678d01cc61d00cec93d3e083013c4 | 47279154633 | c24c18287ce9ce6f1490f452309b1938e12a4301 | Sport-specific restored GPS anchor accuracy |
| #330 | 1d2cc2ae4167a52aa711cfd2fca8a1808e158920 | 47342458634 | 4828d93650ccb8ab334dcd39e159d057ac8896ca | Health provenance presentation allowlist |
| #331 | 5d2bc55d49a03ea3db3f2c559b92ce006d6f1f1d | 47492167191 | 8ce8ab60c892af1fa16cb31f0ee560a80ceea4d5 | GPS stationary-speed regression tests |
| #332 | 7d6e390df501afd91cc3e564221ade67cf6d1669 | 47526070086 | 8d855b6d3c16ea09a9ab1574fdc55aa0cdf432d2 | Health Connect timestamp overflow fail-closed guard |
| #333 | 8b42693db83468781a5ac16dd3e3417e71b88e24 | 47620166558 | 14d0922d649447c50f74a935afb68e4539c3aec2 | Permission-aware Fused Location contract CI coverage |
| #334 | cc32182b6de6c15056914b8c50cb3f504e6c72b4 | 47681690264 | d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0 | Exact Health Connect swimming device labels |

PR #333 changed only two test files. Exact-head CI passed changed-app and deterministic-build. The two canonical file blobs were re-read and exactly matched the tested PR-head blobs. The post-merge push run 47680895716 passed changed-app but skipped deterministic-build and competition-backend. After #334, push run 47682130022 passed changed-app and skipped deterministic-build/competition-backend by canonical-branch policy. Exact-head candidate CI 47681690264 did run deterministic-build successfully on the identical tree.


### Merged #334 evidence

- Rebased tested head cc32182b6de6c15056914b8c50cb3f504e6c72b4, based on canonical 3ec457f7f7467ea17b5c0616fea36bae8f98304e.
- Exact-head CI 47681690264: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Artifact 16001760827; GitHub digest and independently recomputed ZIP SHA-256 390f08e857ed7c7ed3a7297d67f221da7eab5110f00be6ea20665e63856028c6. QA-only, versionCode 51019, unsigned AAB; not a release artifact.
- Tested PR tree equals merge tree b9f86016abcc7aeb621dce9f5b1f8c1cb8c2417b. Merge SHA d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0. Canonical file blobs match both tested PR blobs.

## Current PR ownership / holds

| PR / issue | Current state | Ownership / rule |
|---|---|---|
| #93 | Draft; head 1cc08cef7dae7f432275fd23960f4390a49db14c; 2 ahead / 565 behind as of Play-probe tip 6562dc9a4f33069aeb20613e2ab04080fe2c8c7d; 12 files; no exact-head CI | Owns MainActivity.kt, AndroidManifest.xml, Health Services/settings bridge, strings, source-contract tests and Health design docs. Rebase/reconcile recent Health hardening and least-privilege scopes before merge. |
| #284 | Draft; head 274155eafdfff381009ef5814a621f32b225f1a8; 19 ahead / 252 behind pre-checkpoint canonical tip; 13 files; no workflow run for live head | Stale GPS fallback handoff overlaps canonical app.js, ActivityTrackingService.kt, MainActivity.kt and test_source_contract.py. Do not merge/cherry-pick wholesale. Only consider minimal Location Settings bridge after #93 releases MainActivity/Manifest. |
| #118 | Open, not mergeable; head 1dee6b430ac63a344d1ca5bd2b8fd5901dd84d46; 2 files | Physical P0 evidence tooling. Target device unavailable; no device PASS. |
| #216 | Draft; head 1ef915886fdac62c8fe1d5e50505fd354d989ee3; 5 files | First half of stacked workout-resume/stale-state pair. Do not merge alone. |
| #217 | Draft; head 252febfc1d962ff7e1fe9310f0f355ac22f415bf; 15 files | Second half of stacked pair. Rebase/test the combined pair on canonical source; no exact-head CI. |
| #224 | Draft; head cc703baa3cc0e1866e50aafb9a8caad26583fc0a; 4 files | Offline demo motion; shared WebView files; physical offline-media acceptance incomplete. |
| #248 | Draft; head 67d3b438815fe83ced301551aee43f5a6548c91d; 2 files | Route smoothing is display-only; no verified production call site and never a distance/metric source. |
| #160 | Draft; 6 files | Arabic exercise-cue/catalog cleanup; outside current GPS/release gate. |
| #321 | Open issue | Source-level two-phase finish is merged through #324. Keep open for physical process-death, acknowledgement retry, duplicate-delivery, history-clear and relaunch acceptance only. |

## Activity session durability

- PR #324 exact-head source/CI/merge are recorded above.
- Native pending snapshot uses a stable activity ID and synchronous persistence; WebView localStorage write/readback precedes matching native acknowledgement.
- Notification Stop and in-app Stop use the same native transaction.
- Issue #321 remains open because physical process-death and retry acceptance on SM-A217F has not been run.

## Health / truthful metrics / anti-cheat / competitions

- Five canonical Health Connect permissions; four read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No Heart Rate reader or permission.
- #325 exact writer identity, #327 raw recording-method consistency, #328 writer-origin key identity, #330 unmapped exercise-type presentation guard, #332 timestamp overflow guard, and #334 exact swimming device-label guard are source metadata/policy protections, not hardware attestation. #334 remains Draft/unmerged pending rebase and exact-head CI.
- GpsFixGate is admission policy; GpsDistanceAccumulator is the sole distance-credit source.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains tested but unwired; do not stack uncalibrated gates.
- GPS rewards and payouts remain disabled; strength_volume_kg_reps remains provisional.
- competition-backend was skipped on the latest canonical push after #334; no GPS leaderboard reward/payout authorization is established.

## Latest live Google Play state readback

Fresh read-only probe [run 47682366774](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47682366774), completed 2026-12-06 17:59:03Z after PR #334 merged.

- Internal 51019 Completed; Alpha 51007 Draft; Production not listed/not verified.
- Artifact 16001536517; ZIP SHA-256 5bf64a169f4ed0daf3c29c42f0dcbfd3060afc968d4ba857dbad6b45ff0d6db4; extracted JSON SHA-256 09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8d4f63. Both independently recomputed after download.
- Probe head 6562dc9a4f33069aeb20613e2ab04080fe2c8c7d; job 146186145423 SUCCESS.
- uploadAttempted=false; commitAttempted=false; temporary empty edit created and deleted; no persisted Play mutation.
- Production not listed/not verified.


## Release and device gates

- Desktop Commander / ADB unavailable; SM-A217F current state UNKNOWN. Physical GPS/session P0 BLOCKED_NOT_RUN.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Exact-head Android candidate CI [47681690264](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47681690264) passed on PR head cc32182b6de6c15056914b8c50cb3f504e6c72b4; tested tree b9f86016abcc7aeb621dce9f5b1f8c1cb8c2417b exactly matches merge source head d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0. Candidate artifact 16001760827 ZIP SHA-256 390f08e857ed7c7ed3a7297d67f221da7eab5110f00be6ea20665e63856028c6 contains QA APK and unsigned release AAB at versionCode 51019. No signed release AAB exists for this source tree.
- Next versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.
- Completed GPS route history remains WebView localStorage; authenticated opt-in route sync is not implemented.

## Next actions

1. Restore authorized Desktop Commander/ADB visibility and perform read-only device/session preflight first.
2. Run physical GPS and session P0 on SM-A217F.
3. Rebase/reconcile #93 and run exact-head CI before merging; preserve Health scopes and privacy declarations.
4. Rebase #334 on current canonical source and rerun exact-head CI before any merge.
5. After #93 releases MainActivity/Manifest, extract only the minimal Location Settings bridge from #284 and require exact-head CI plus physical P0.
6. After GPS acceptance, inspect account/backend contracts and design opt-in route backup/deletion.
7. Allocate 51020, sign a new AAB and read back that exact artifact in Play Internal only after owner API/key, exact final-head Android CI and physical P0 gates pass.
