# TopHeroFit — Canonical Recovery Checkpoint (2026-12-03)

Observed during the 2026-12-03 integrator run (Africa/Cairo).
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`
Canonical branch: `agent/codex/fitness-recovery/20261023`
Canonical application source head: `195cc7838d7b6fceabc74772b3f3ef1875e47edc`
Package: `com.topherofit.thf.pulse`
Scope: TopHeroFit only.

## Integrations completed on 2026-12-03

Three disjoint handoffs were integrated only after successful CI on each exact PR head. All three branches were based on canonical application SHA `9c03e59cb505599a7f8e618512c8978c323ac4c6`.

### PR #326 — reject malformed previous GPS anchors

- Tested source SHA: `e7a82fbc90e7a942f67eb8d935206bd735f32c05`.
- Exact-head CI: [47049744670](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47049744670) — SUCCESS.
- Tests: Product 85/85; source-contract 45/45; backend 29/29; Android API 36 unit/lint/debug APK/unsigned AAB validation — SUCCESS.
- CI artifact: 15692394027; ZIP SHA-256 `1aca232d615a9801edb426b42f651758b513b5008092b1e7c17c8984e306c443`.
- Scope: `GpsFixGate.kt`, `GpsFixGateTest.kt` only.
- Squash merge SHA: `628316b30b13a3ec6bd6b3ff5135d2f7e2df3080`.

The previous anchor is now required to be non-mock, finite and in-range for latitude/longitude, and to have positive finite horizontal accuracy. The same predicate is applied to ordinary admission and provider transitions. This closes a NaN-anchor fall-through and mock-anchor transition gap. It does not establish physical GPS accuracy.

### PR #327 — require raw Health Connect recording method

- Tested source SHA: `604c0e3ed95ade65a4e4199668fcf423f39d1995`.
- Exact-head CI: [47120943677](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47120943677) — SUCCESS.
- Tests: Product 85/85; source-contract 45/45; backend 29/29; Android API 36 unit/lint/debug APK/unsigned AAB validation — SUCCESS.
- CI artifact: 15730891760; ZIP SHA-256 `06d49a331e2ccf9a6685c00b1cccf90c14798d0941720ced46ae573baebc2e91`.
- Scope: `HealthRecordEvidencePolicy.kt` and two Health policy test files only.
- Squash merge SHA: `6942d6480c0dd978420761a220dbdc9da67e8359`.

The policy now requires the caller's trusted classification to agree with raw Health Connect metadata: only actively or automatically recorded methods can be reward-verified. Manual, unknown, null or inconsistent method metadata stays non-verified. The canonical repository path already derived the Boolean from raw metadata; this hardens the policy boundary against stale or misclassified callers.

### PR #328 — preserve exact Health writer identity in record keys

- Tested source SHA: `5b2130f7b770e158066b047b763d58d1050c47a0`.
- Exact-head CI: [47121543411](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47121543411) — SUCCESS.
- Tests: Product 85/85; source-contract 45/45; backend 29/29; Android API 36 unit/lint/debug APK/unsigned AAB validation — SUCCESS.
- CI artifact: 15731436773; ZIP SHA-256 `94b470e0987ac6aab889f57c40be37489b1b83ce48f7626d0b679e1fd1ca5531`.
- Scope: `WorkoutIdentity.kt` and its new Health record-key test only.
- Squash merge SHA: `195cc7838d7b6fceabc74772b3f3ef1875e47edc`.

The raw `DataOrigin.packageName` is preserved in stable Health record keys. Case or whitespace normalization can no longer collapse an unreviewed origin into a reviewed writer key before version deduplication. The regression test verifies that a higher-version unreviewed origin remains separate rather than superseding the reviewed source.

## Post-merge verification

- All seven changed source/test blobs were fetched again from final application head `195cc7838d7b6fceabc74772b3f3ef1875e47edc`.
- Each of the seven post-merge blob SHAs matched the corresponding PR file blob SHA.
- The three handoffs were disjoint: 2 GPS files, 3 Health evidence files, 2 Health identity files.
- Final canonical push run [47158681529](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47158681529) completed SUCCESS on `195cc7838d7b6fceabc74772b3f3ef1875e47edc`. Its `changed-app` job passed, but the workflow deliberately skipped `deterministic-build` on a push to the canonical branch. Therefore this is not a combined-tree Android build or release validation.

The per-PR AABs are unsigned validation artifacts using QA package `com.topherofit.thf.pulse.qa` and validation identity versionCode 51019. They are not release AABs. No versionCode was allocated, no signing was run, and no Play upload occurred.

## Latest completed Google Play readback

- Read-only probe: [run 45872277536, attempt 5](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/45872277536), completed 2026-12-02 18:10:16Z.
- Probe job: 143657975704 — SUCCESS.
- Readback artifact: 15635383895.
- Independently recomputed ZIP SHA-256: `9a4cbc27ef439a9cf6a5b73aa805078d3dd99764f586e5cefc4cf8a460ba5639`.
- Independently recomputed embedded JSON SHA-256: `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not listed / not verified.
- `uploadAttempted=false`; `commitAttempted=false`.

The Arabic and English listing snapshot continues to describe derived calories as estimates and GPS quality as device/environment dependent. This is the latest completed live readback; it is dated 2026-12-02, not a new 2026-12-03 Play mutation.

## GPS / Maps status

- Canonical map: Leaflet + OpenStreetMap streets + OpenTopoMap terrain + EOX Sentinel-2 imagery.
- Canonical UI distinguishes Location ready and Tracking paused; accepted-accuracy gating remains in the GPS admission path.
- PR #284 remains Draft and must not be merged wholesale. Its current live head is `274155eafdfff381009ef5814a621f32b225f1a8`, not the older `3fcbe6ac...` handoff SHA. No Actions run exists for the current head.
- Historical run 42694452852 passed only on historical SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; artifact 13707718861 is no longer listed.
- Against current canonical application head, #284 is 19 ahead / 230 behind with 13 changed files. It overlaps `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt` and `test_source_contract.py`. PR #93 also leases MainActivity/Manifest and Health settings services.
- The canonical map already has the open-source layers; the only plausible unique #284 delta is a minimal Location Settings bridge/button after #93 releases MainActivity/Manifest.

## Session persistence, Health and anti-cheat truth

- PR #324 implemented native pending-finish snapshot + idempotent WebView localStorage write/readback + native acknowledgement keyed by stable activity ID. Issue #321 remains OPEN for physical process-death, acknowledgement retry, duplicate-delivery and history-clear acceptance.
- Health has five canonical permissions and four read families: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES. No heart-rate reader or permission exists.
- Writer identity and recording-method checks are source-policy validation, not hardware attestation.
- `GpsFixGate` is admission policy; `GpsDistanceAccumulator` is the only distance-credit source.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired. Do not claim complete GPS anti-cheat or combine uncalibrated gates.
- GPS rewards and payouts remain disabled. `strength_volume_kg_reps` remains provisional.

## Separate route-sync gap

Completed GPS route history remains in WebView localStorage. No authenticated backend route-sync path has been verified or implemented. After GPS behavior is physically validated, inspect existing account/backend contracts and design opt-in backup with explicit location consent, retention/deletion semantics, and no precise-location upload by default. This is separate from the 1-second local map refresh.

## Device and release gates

- Desktop Commander / localhost: OFFLINE at last verified check; Samsung SM-A217F state UNKNOWN.
- Physical P0: BLOCKED_NOT_RUN. Stationary drift, reference walk/run/cycle distance, permission transitions, screen-off tracking, notification controls, Pause/Resume/Finish, process-death recovery, map/settings/tile behavior, crash/ANR/logcat remain unverified.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- No combined-tree Android build or signed AAB exists for current source head `195cc7838d7b6fceabc74772b3f3ef1875e47edc`.
- Next versionCode 51020 remains UNALLOCATED. Allocate only after owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing and physical acceptance.

## Next actions

1. Rebase/reconcile PR #93 against current canonical source; keep Health scopes least-privilege and obtain exact-head CI before merge.
2. Keep #284 Draft; after #93 releases MainActivity/Manifest, extract only the minimal settings bridge and run exact-head CI plus physical GPS P0.
3. Restore authorized SM-A217F/Desktop Commander connection; read-only preflight first, then physical P0 without disturbing unknown active sessions.
4. After GPS acceptance, inspect account/backend sync contracts and document the opt-in route backup/deletion model.
5. Only after owner API/key, exact combined-tree CI and physical P0 gates pass, allocate 51020, sign a new AAB, and independently read back the exact artifact in Play Internal.
