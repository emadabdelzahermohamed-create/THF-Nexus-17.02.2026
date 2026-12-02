# TopHeroFit — Integrator Leases and PR Ownership (2026-12-02)

Canonical branch: `agent/codex/fitness-recovery/20261023`.
Canonical application source head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`.

## Canonical writer authority

Only the canonical integrator writes release/versionCode allocation, release workflows, signing, GCP signing-key use, Google Play tracks/listing/promotions/readbacks and canonical ReleaseOps pointer/checkpoint files.

## Merged handoffs

| PR | Tested source SHA | Exact-head run | Merge SHA | Scope |
|---|---|---|---|---|
| #316 | afe98fbeee504ff9c94f6f0f50aed63777c95d69 | 46169901306 | 152187d67de6a1e8f267f6e9b15145b34f1f2009 | GPS/activity engine |
| #317 | 71c7b74afa0464c214914a9fc9f17240f9f53d70 | 46149251292 | 4cce302db81adbea75f8b9d454c59e0168f0fea2 | Health provenance |
| #318 | cea4cb15b02c535b271a03feb29f0d225dc16075 | 46233078157 | a7f249e26099dcc216c6f2f5b3737fb6093bbb25 | Notification Finish durability |
| #320 | 9a0ff65830dd9ccd28075ba69738bdcc384605a7 | 46292742713 | 841b0424f666d2a767af5676ad574ce9325cda52 | Health reader-scope guard |
| #322 | 3a305ca7a25e1da2833dcb85fb856a125b4f40be | 46589911893 | b0820f5a60fc1e409003a5c1a9df7da708ef6d46 | Fail-closed in-app Stop |
| #323 | 248c316d4358cf26c94cd38ffe1ce7d399b952a6 | 46661201929 | d7d82588c78948c0ae7d246efd0427e2677f1fd0 | Health writer/device metadata tests |
| #325 | 6972fdebe5aa9c572b73981dffc3a367ad5ff979 | 46896403690 | 02e5799f254aeb6d2cc52ab6240f1e0552a5d43b | Exact Health writer identity |
| #324 | 23dcfb821f4767a212124737ccde74b927aca699 | 46823802752 | 218c9c78cdc17e9b4c622fe9f0204be6c93a7b05 | Two-phase finished-activity acknowledgement |

#324 and #325 changed disjoint files. Both exact PR heads passed deterministic Android API 36 CI; post-merge readback verified all eleven changed file blobs. The merged combined tree has not yet produced a single combined-tree CI run or release candidate.

## Active ownership / holds

| Surface | PR / issue | Current state | Rule |
|---|---|---|---|
| MainActivity.kt, AndroidManifest.xml, native Health/settings bridge | #93 | Draft; base is stale; requested Health scopes exceed the five canonical permissions | Do not edit concurrently or merge broad scope; least-privilege and policy/privacy reconciliation first |
| Physical P0 snapshot tooling | #118 | Open; not mergeable; device offline | Evidence tooling only; no device PASS |
| Legacy Health permission guard | #137 | Closed unmerged as superseded by #320/#323/#325 | Keep the merged canonical guard only |
| Workout resume / stale-state protection | #216/#217 | Draft stacked pair; no exact-head CI | Never merge #216 alone; rebase pair and test combined head |
| Offline active-workout demo motion | #224 | Draft; shared WebView files; physical offline acceptance incomplete | Reconcile with #216/#217 |
| GPS route display smoothing | #248 | Draft; display-only, no verified production call site | Never use as a distance/metric source |
| GPS map / settings fallback | #284 | Draft; head 274155eafdfff381009ef5814a621f32b225f1a8; 19 ahead / 219 behind; 13 files; no exact-head CI | Do not merge wholesale; canonical map already exists; unique settings bridge blocked by #93 lease |
| Activity finish physical acceptance | #321 | Open issue; source implementation merged via #324 | Keep open until process-death/ack retry QA on target phone |

#324 and #325 are merged. Their CI artifacts are validation candidates only; AABs are unsigned and use versionCode 51019 for QA identity.

## Release/device gates

- Last completed Play readback: 2026-12-01T17:21:11Z; Internal 51019 Completed, Alpha 51007 Draft, Production not verified/listed.
- 2026-12-02 probe attempt 4 is queued with no job/artifact yet; no new readback.
- Repository owner collaborator permission: Admin. Google Play/API write prerequisites remain unverified.
- GCP signing-key access remains unverified.
- Desktop Commander localhost Offline, last seen 368 hours ago; Samsung SM-A217F session unknown.
- Physical P0 BLOCKED_NOT_RUN.
- Next versionCode 51020 UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head CI and physical P0 PASS.
- Production requires separate policy/privacy, Data Safety/listing and physical acceptance.
