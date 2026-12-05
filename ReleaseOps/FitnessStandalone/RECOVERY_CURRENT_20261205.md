# TopHeroFit — Canonical Recovery Checkpoint (2026-12-05)

Observed: 2026-12-05 17:05:36Z (Africa/Cairo 19:05:36).  
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
Canonical application source head: `8d855b6d3c16ea09a9ab1574fdc55aa0cdf432d2`  
ReleaseOps branch tip before this checkpoint set: `230600bdd3db29f5b57586f95bda029ed88e3b10`  
Package: `com.topherofit.thf.pulse`  
Scope: TopHeroFit only.

## Integrations completed on 2026-12-05

Two disjoint source handoffs were merged only after their exact PR heads completed Android API 36 candidate CI successfully.

### PR #331 — stationary-speed evidence regression coverage

- Tested source SHA: `5d2bc55d49a03ea3db3f2c559b92ce006d6f1f1d`.
- Exact-head CI: [47492167191](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47492167191) — SUCCESS.
- Changed file: `GpsDistanceAccumulatorTest.kt` only.
- Four regression cases cover repeated confident stationary fixes discarding slow drift, one stationary observation not suppressing resumed movement, low reported speed without speed-accuracy evidence not being treated as stationary, and non-finite speed accuracy not confirming stationarity.
- Candidate artifact: 15921695354; uploaded ZIP digest `8d15403797fa252f15f828ca7130f356818b1d23ff21c57ba0ad039205445b95`.
- QA APK SHA-256: `4f0889a876e03f729faefdf813adf65a37a8860d7935b619149683d8ee70c56e`.
- Validation AAB SHA-256: `cbf5b46d96bd85430beae82a2c657f1d6f630b3a404118add6fbb61e4636d576`.
- Squash merge SHA: `8ce8ab60c892af1fa16cb31f0ee560a80ceea4d5`.

This is deterministic unit-test coverage, not physical GPS accuracy or stationary-drift acceptance.

### PR #332 — fail-closed Health Connect timestamp overflow guard

- Tested source SHA: `7d6e390df501afd91cc3e564221ade67cf6d1669`.
- Exact-head CI: [47526070086](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47526070086) — SUCCESS.
- Changed files: `HealthConnectRepository.kt`, new `HealthRecordTimePolicy.kt`, and `HealthRecordTimePolicyTest.kt`.
- `Instant.toEpochMilli()` overflow is caught only as `ArithmeticException`; unrepresentable session start/end becomes null and the existing evidence policy rejects it as `INVALID_EXERCISE_SESSION_TIME`.
- Tests cover Long.MIN/MAX, null, Instant.MIN/MAX and invalid start/end.
- Candidate artifact: 15935760313; uploaded ZIP digest `03c07436973f8f0f4b174237c0ab7e2573f0e954b4e07797fdeaa431c2e95009`.
- QA APK SHA-256: `95dba49c6613a33aa04bda4a698ae9df745a3374ab3179ecadfaeab7965b6616`.
- Validation AAB SHA-256: `a1ffc05bb09b6497259ef9a1775eb8004f34a593a052d86c1b13e7dc43c29978`.
- Squash merge SHA: `8d855b6d3c16ea09a9ab1574fdc55aa0cdf432d2`.

No Health permissions or read families were added. This is metadata/time-policy hardening, not physical Health Connect device evidence.

### Post-merge source verification

The four changed file blobs were fetched from the canonical branch and compared with the PR `files` API blob SHAs: **4/4 exact matches**.

Canonical push runs:
- [47545705893](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47545705893) on merge #331: `changed-app` SUCCESS; deterministic-build SKIPPED; competition-backend SKIPPED.
- [47545719454](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47545719454) on merge #332 / application head `8d855b6d...`: `changed-app` SUCCESS; deterministic-build SKIPPED; competition-backend SKIPPED.

The individual PR heads passed full candidate Android CI. There is **no combined-tree Android build or signed AAB** for the final merged source head.

## GPS / Maps checkpoint

- Canonical map: Leaflet in the Android WebView; attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 imagery.
- Display smoothing is presentation-only. `GpsDistanceAccumulator` remains the only distance-credit source.
- PR #329 merged sport-specific restored-anchor checks: walk/run <=25m; cycling <=40m. Source-policy only.
- PR #331 adds stationary-speed regression tests. It does not change production logic or prove physical GPS quality.
- PR #284 remains Draft/HOLD. Live head `274155eafdfff381009ef5814a621f32b225f1a8`; current ReleaseOps base tip `230600bdd3db29f5b57586f95bda029ed88e3b10`; 19 ahead / 246 behind, diverged, 13 files. No workflow run exists for the live head.
- Historical run 42694452852 validates only old SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; current artifact-list API returns no artifact. Historical run 42694199295 failed on the truncated MainActivity upload.
- #284's old `app.js` and `ActivityTrackingService.kt` hunks overlap/regress canonical source. #93 still owns `MainActivity.kt` and `AndroidManifest.xml`. Do not merge or cherry-pick #284 wholesale.
- Only candidate delta: a minimal Location Settings bridge/button after #93 releases shared native files, then fresh exact-head CI and physical map/location P0.

## Activity session durability

PR #324 is merged and source-level two-phase finish is present:
- Tested PR head `84c80b176527fbd066f2fbc94c04ab472b9bf3e6`.
- Exact-head CI [46937732296](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46937732296) — SUCCESS.
- Merge SHA `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
- Native persists a stable-ID pending finish snapshot synchronously before clearing the active checkpoint; refuses to overwrite an unacknowledged snapshot.
- WebView writes and verifies localStorage before matching acknowledgement; native commits the acknowledgement before removing the pending snapshot.
- In-app Stop and notification Stop share the transaction.

Issue #321 remains OPEN for physical process-death, acknowledgement retry, duplicate-delivery, history-clear and relaunch acceptance. No phone PASS is claimed.

## Health, truthful metrics, anti-cheat and competitions

- Five canonical Health Connect permissions and four read families remain: STEPS, EXERCISE_SESSIONS, DISTANCE, ACTIVE_CALORIES.
- No Heart Rate reader/permission exists.
- #327 raw recording-method consistency, #328 exact writer-key identity, #330 unmapped exercise-type presentation guard and #332 timestamp overflow handling are source-policy protections, not hardware attestation.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains tested but unwired; do not stack uncalibrated gates or use pairwise distance as credited distance.
- `GpsFixGate` is admission; `GpsDistanceAccumulator` is the sole distance-credit source.
- GPS rewards and payouts remain disabled. `strength_volume_kg_reps` remains provisional.
- The competition-backend job was skipped on the two canonical push runs; no competition reward/payout authorization is established.

## Separate route-sync gap

Completed GPS route history remains in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After physical GPS acceptance, inspect existing account/backend contracts and design opt-in backup with explicit location consent, retention/deletion semantics, and no precise-location upload by default. This is separate from the 1-second local GPS-to-map refresh.

## Latest live Google Play readback

Fresh read-only API probe: [run 47545763079](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47545763079), completed 2026-12-05 17:05:36Z.

- Probe job 145753901197 — SUCCESS.
- Readback artifact 15943063604.
- ZIP SHA-256 independently recomputed after download: `b8ac8269ba016cf42ffcaab7fa684c99d5fcc713e594b152bf92659ba0b08e10`.
- Extracted `fitness-publication-state.json` SHA-256 independently recomputed: `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`.
- Package: `com.topherofit.thf.pulse`; contact: `TopHeroFit@gmail.com`.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not listed / not verified.
- `uploadAttempted=false`; `commitAttempted=false`. Probe created and deleted a temporary empty edit; no persisted listing, track, release, version, upload or commit change.
- Arabic title: `Top Hero Fit: لياقة ونشاط`; English title: `Top Hero Fit: Fitness & GPS`.
- Listing still describes GPS walk/run/cycle sessions, background sessions with ongoing notification, offline-ready exercise content and estimated calories/derived metrics. It says GPS quality depends on device, location and surroundings.

## Device and release gates

- Desktop Commander `localhost`: OFFLINE, last seen 439 hours ago. Samsung SM-A217F state UNKNOWN; no ADB device available.
- Physical GPS/session P0: BLOCKED_NOT_RUN. No ADB, app Stop, install, session action or device setting mutation was attempted.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- No combined-tree Android build or signed AAB exists for application source `8d855b6d...`.
- PR validation AABs are QA candidates (package suffix `.qa`, versionCode 51019), not signed release artifacts.
- Next Android versionCode 51020 remains UNALLOCATED. Do not allocate before owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production additionally requires policy/privacy, Data Safety/listing reconciliation and physical acceptance.

## Next actions

1. Restore authorized Desktop Commander/ADB visibility; do read-only device/session preflight first and do not stop an unknown active session.
2. Run physical GPS P0: stationary drift, measured walk/run/cycle routes, first-fix latency, accuracy/jump rejection, provider transitions, permissions, screen-off/background, map settings and crash/ANR/logcat.
3. Run physical session P0: pause/resume, notification Stop, in-app Stop, process death, acknowledgement retry, duplicate delivery and history clear.
4. Rebase/reconcile #93 on current canonical source; preserve Health scopes and run exact-head CI before merge.
5. After #93 releases MainActivity/Manifest, extract only the minimal Location Settings bridge from #284, then exact-head CI and physical P0.
6. After GPS acceptance, inspect account/backend contracts and document opt-in route backup/deletion.
7. Only after owner API/key, exact final-head Android CI and physical P0 pass, allocate 51020, sign a new AAB, and independently read back that exact artifact in Play Internal.
