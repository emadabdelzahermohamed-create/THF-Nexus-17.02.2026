# TopHeroFit — Integrator Leases and PR Ownership (2026-12-03)

Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`
Canonical branch: `agent/codex/fitness-recovery/20261023`
Canonical application source head: `195cc7838d7b6fceabc74772b3f3ef1875e47edc`.

## Canonical writer authority

Only the canonical integrator writes release/version allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks and canonical ReleaseOps pointer/checkpoint files. No paid infrastructure and no other project scope.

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

#326/#327/#328 were based on `9c03e59cb505599a7f8e618512c8978c323ac4c6`, changed disjoint files, each passed exact-head CI, and were squash-merged sequentially with expected-head checks. Seven changed blobs were fetched from final head and matched their tested PR blob SHAs.

## Active ownership / holds

| PR / issue | Current state | Ownership / rule |
|---|---|---|
| #93 | Draft; head `1cc08cef7dae7f432275fd23960f4390a49db14c`; base `a2000151de09adaf4344e8d2626b14cc0140aa0e`; 2 ahead / 533 behind canonical; 12 files; no exact-head CI | Owns `MainActivity.kt`, `AndroidManifest.xml`, Health Services/settings bridge, strings and source-contract changes. Rebase and reconcile least-privilege Health scopes before any merge. |
| #284 | Draft; head `274155eafdfff381009ef5814a621f32b225f1a8`; base `f596bcf722d5fac810538907ad6180999774bfc3`; 19 ahead / 230 behind canonical; 13 files; no exact-head CI | GPS fallback handoff overlaps `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt`, `test_source_contract.py`; do not merge wholesale. Only consider a minimal settings bridge after #93 releases MainActivity/Manifest. |
| #118 | Open | Physical P0 evidence tooling; target device offline; no device PASS. |
| #216 / #217 | Draft stacked pair | Workout resume/stale-state; no exact-head CI. Never merge #216 alone; rebase and test combined pair. |
| #224 | Draft | Offline demo motion; shared WebView surface and physical offline acceptance incomplete. |
| #248 | Draft | Route smoothing is display-only; no verified production call site and never a distance/metric source. |
| #321 | Open issue | #324 source implementation now uses native pending snapshot + idempotent WebView write/readback + matching native acknowledgement. Keep open for process-death, ack retry, duplicate-delivery and history-clear physical acceptance. |

PR #93 and #284 both have stale bases and no exact-head CI. #284's historical run 42694452852 passed only on `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; its artifact is no longer listed. #93's current head has no workflow run.

## Release and device gates

- Latest completed Play readback: 2026-12-02 18:10:16Z, run 45872277536 attempt 5. Internal 51019 Completed; Alpha 51007 Draft; Production not listed/not verified. Artifact 15635383895 ZIP SHA-256 `9a4cbc27ef439a9cf6a5b73aa805078d3dd99764f586e5cefc4cf8a460ba5639`; embedded JSON SHA-256 `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`; both independently recomputed. No upload/commit.
- Canonical push run 47158681529 on `195cc7838d7b6fceabc74772b3f3ef1875e47edc` completed SUCCESS; changed-app passed, deterministic Android build skipped by canonical-branch workflow guard. No combined-tree release AAB.
- Per-PR validation AABs are unsigned and use QA package/version identity 51019. They are not release artifacts.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Desktop Commander localhost: OFFLINE; Samsung SM-A217F state UNKNOWN; Physical P0 BLOCKED_NOT_RUN.
- Next versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.
- Completed GPS route history remains WebView localStorage; authenticated opt-in route sync is not implemented.

## Health / anti-cheat / competition truth

- Five canonical Health permissions; four read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No heart-rate reader or permission.
- PR #327 enforces raw Health Connect recording method at the evidence boundary. PR #328 preserves exact writer package identity in dedup keys. Neither is hardware attestation.
- `GpsFixGate` is admission only; `GpsDistanceAccumulator` is the sole distance-credit source.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired; do not claim complete GPS anti-cheat or stack it without a unified calibrated decision.
- GPS rewards and payouts remain disabled. `strength_volume_kg_reps` remains provisional.
