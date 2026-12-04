# TopHeroFit — Integrator Leases and PR Ownership (2026-12-04)

Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
Canonical application source head: `4828d93650ccb8ab334dcd39e159d057ac8896ca`  
ReleaseOps branch head before this checkpoint update: `02ca7a751a36b70297a0a0e82aafb10831bc0dab`.

## Canonical writer authority

Only the canonical integrator writes release/version allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks, and canonical ReleaseOps pointer/checkpoint files. No paid infrastructure and no other project scope.

## Merged, exact-head-tested handoffs

| PR | Tested source SHA | Exact-head CI | Merge SHA | Scope |
|---|---|---:|---|---|
| #316 | `afe98fbeee504ff9c94f6f0f50aed63777c95d69` | 46169901306 | `152187d67de6a1e8f267f6e9b15145b34f1f2009` | GPS/activity engine |
| #317 | `71c7b74afa0464c214914a9fc9f17240f9f53d70` | 46149251292 | `4cce302db81adbea75f8b9d454c59e0168f0fea2` | Health provenance |
| #318 | `cea4cb15b02c535b271a03feb29f0d225dc16075` | 46233078157 | `a7f249e26099dcc216c6f2f5b3737fb6093bbb25` | Notification Finish durability |
| #320 | `9a0ff65830dd9ccd28075ba69738bdcc384605a7` | 46292742713 | `841b0424f666d2a767af5676ad574ce9325cda52` | Health reader-scope guard |
| #322 | `3a305ca7a25e1da2833dcb85fb856a125b4f40be` | 46589911893 | `b0820f5a60fc1e409003a5c1a9df7da708ef6d46` | Fail-closed in-app Stop persistence guard |
| #323 | `248c316d4358cf26c94cd38ffe1ce7d399b952a6` | 46661201929 | `d7d82588c78948c0ae7d246efd0427e2677f1fd0` | Health writer/device metadata tests |
| #324 | `23dcfb821f4767a212124737ccde74b927aca699` | 46823802752 | `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05` | Two-phase finished-activity acknowledgement |
| #325 | `6972fdebe5aa9c572b73981dffc3a367ad5ff979` | 46896403690 | `02e5799f254aeb6d2cc52ab6240f1e0552a5d43b` | Exact Health writer identity |
| #326 | `e7a82fbc90e7a942f67eb8d935206bd735f32c05` | 47049744670 | `628316b30b13a3ec6bd6b3ff5135d2f7e2df3080` | Previous GPS anchor validation |
| #327 | `604c0e3ed95ade65a4e4199668fcf423f39d1995` | 47120943677 | `6942d6480c0dd978420761a220dbdc9da67e8359` | Raw Health recording-method gate |
| #328 | `5b2130f7b770e158066b047b763d58d1050c47a0` | 47121543411 | `195cc7838d7b6fceabc74772b3f3ef1875e47edc` | Exact Health writer key identity |
| #329 | `a47ca7d9d67678d01cc61d00cec93d3e083013c4` | 47279154633 | `c24c18287ce9ce6f1490f452309b1938e12a4301` | Sport-specific restored GPS anchor accuracy |
| #330 | `1d2cc2ae4167a52aa711cfd2fca8a1808e158920` | 47342458634 | `4828d93650ccb8ab334dcd39e159d057ac8896ca` | Health provenance presentation allowlist |

#329 and #330 were based on the same ReleaseOps tip `6a8011e627ed0c004fe74ec095f98b3c11f6cf66`, changed disjoint files, and passed exact-head Android CI. Their five changed source/test blobs were fetched from the final canonical branch and all matched the tested PR blobs.

Canonical push run [47391793715](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47391793715) on `4828d93650ccb8ab334dcd39e159d057ac8896ca` completed SUCCESS. `changed-app` passed; `deterministic-build` and `competition-backend` were skipped. This is not a combined-tree Android build or signed release.

## Active ownership / holds

| PR / issue | Current state | Ownership / rule |
|---|---|---|
| #93 | Draft; head `1cc08cef7dae7f432275fd23960f4390a49db14c`; base `a2000151de09adaf4344e8d2626b14cc0140aa0e`; 2 ahead / 540 behind; 12 files; no exact-head CI | Owns `MainActivity.kt`, `AndroidManifest.xml`, Health Services/settings bridge, strings and source-contract changes. Rebase and reconcile least-privilege Health scopes before any merge. |
| #284 | Draft; head `274155eafdfff381009ef5814a621f32b225f1a8`; base `f596bcf722d5fac810538907ad6180999774bfc3`; 19 ahead / 237 behind; 13 files; no exact-head CI | Stale GPS fallback handoff overlaps `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt`, `test_source_contract.py`. Do not merge wholesale. Only consider minimal settings bridge after #93 releases MainActivity/Manifest. |
| #118 | Open, not mergeable; head `1dee6b430ac63a344d1ca5bd2b8fd5901dd84d46`; base `a2000151de09adaf4344e8d2626b14cc0140aa0e`; 2 files | Physical P0 evidence tooling. Target device offline; no device PASS. |
| #216 | Draft; head `1ef915886fdac62c8fe1d5e50505fd354d989ee3`; base `c93f765099642976b908aa9a4dd81addda52752f`; 5 files | First half of stacked workout-resume/stale-state pair. Do not merge alone. |
| #217 | Draft; head `252febfc1d962ff7e1fe9310f0f355ac22f415bf`; base is #216 head; 15 files | Second half of stacked pair. Rebase/test the combined pair on canonical source; no exact-head CI. |
| #224 | Draft; head `cc703baa3cc0e1866e50aafb9a8caad26583fc0a`; base `51326dbf1b0a66062b82bc9a324bf7d31910b99c`; 4 files | Offline demo motion; shared WebView files; physical offline-media acceptance incomplete. |
| #248 | Draft, not mergeable; head `67d3b438815fe83ced301551aee43f5a6548c91d`; base `a2000151de09adaf4344e8d2626b14cc0140aa0e`; 2 files | Route smoothing is display-only; no verified production call site and never a distance/metric source. |
| #160 | Draft; 6 files | Arabic exercise-cue/catalog cleanup; outside current GPS/release gate. |
| #321 | Open issue | #324 source implementation uses native pending snapshot + idempotent WebView write/readback + matching native acknowledgement. Keep open for physical process-death, acknowledgement retry, duplicate-delivery and history-clear acceptance. |

## Release and device gates

- Latest completed live Play readback: 2026-12-04 17:54:31Z, run 47391985001 attempt 1. Internal 51019 Completed; Alpha 51007 Draft; Production not listed/not verified.
- Readback artifact 15870269028; ZIP SHA-256 `7d8debfb691f0098176e57247256a4adfa98bf1184baebfaa2dbeb1bedc483d4`; extracted JSON SHA-256 `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`; both independently recomputed after download.
- Probe used a temporary empty Play edit and deleted it. No persisted listing/track/release/version/upload/commit change; `uploadAttempted=false`, `commitAttempted=false`.
- Desktop Commander localhost OFFLINE (last seen 416h); Samsung SM-A217F state UNKNOWN; Physical P0 BLOCKED_NOT_RUN.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- No combined-tree Android build or signed AAB exists for current source head `4828d936...`.
- Per-PR validation AABs are unsigned and use QA package/version identity 51019; they are not release artifacts.
- Next versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.
- Completed GPS route history remains WebView localStorage; authenticated opt-in route sync is not implemented.

## Health / anti-cheat / competition truth

- Five canonical Health permissions; four read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No Heart Rate reader or permission.
- #325 exact writer identity, #327 raw recording-method consistency, #328 writer-key identity and #330 unmapped exercise-type presentation guard are metadata/policy checks, not hardware attestation.
- `GpsFixGate` is admission policy; `GpsDistanceAccumulator` is the sole distance-credit source.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired; do not stack uncalibrated gates.
- GPS rewards and payouts remain disabled. `strength_volume_kg_reps` remains provisional.
