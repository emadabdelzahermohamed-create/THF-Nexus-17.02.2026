# TopHeroFit — Canonical Recovery Checkpoint (2026-11-29)

Observed: 2026-11-29 (automation recheck).
Canonical branch: `agent/codex/fitness-recovery/20261023`.
Canonical application/repository head after the tested merges: `841b0424f666d2a767af5676ad574ce9325cda52`.
Package: `com.topherofit.thf.pulse`.

This checkpoint is TopHeroFit-only. No other project is in scope.

## Canonical changes integrated in this run

### PR #318 — notification Finish durability

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/318
- Exact tested source SHA: `cea4cb15b02c535b271a03feb29f0d225dc16075`
- Exact-head workflow: [46233078157](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46233078157), SUCCESS.
- Product 84/84, Source Contract 42/42, Backend 29/29; Android API 36 unit-test, lint, debug APK and unsigned release-AAB validation tasks completed successfully.
- Artifact 15298936592 ZIP SHA-256: `00bb8a690ac1e4296e5ae6c46520c20645223aa9c2a0e9d9f552f461d43b6118`.
- QA APK SHA-256: `a2c4968a6cdb97360a69896755e2d3f68bd7e34d08275455d16a0199ca4c5310`.
- Unsigned validation AAB SHA-256: `fdb1783714022f08cf35f2ec3eae91ed0e2a0dd56a0c35ca5a4b27731013cb37`.
- Squash merge SHA: `a7f249e26099dcc216c6f2f5b3737fb6093bbb25`.
- Post-merge readback verified the `ActivityTrackingService.kt` and `test_activity_session_recovery.py` blobs exactly match the tested PR head.

The notification Stop path now synchronously commits the finished snapshot and removes the active checkpoint/paused marker as one SharedPreferences transaction. If persistence is not acknowledged, it restores the prior pending-finish value, re-saves the active checkpoint, refreshes the notification and leaves the session running for retry. This is source/CI validation, not physical process-death QA.

### PR #320 — Health Connect reader-scope guard

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/320
- Exact tested source SHA: `9a0ff65830dd9ccd28075ba69738bdcc384605a7`
- Exact-head workflow: [46292742713](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46292742713), SUCCESS.
- Product 85/85; Source Contract 42/42; Backend 29/29; Android Unit 365/365; failures 0; ignored 0.
- Android API 36 build, lint, assembleDebug and bundleRelease validation: PASS. Lint: 0 errors, 13 warnings, 1 hint.
- Artifact 15323161235 ZIP SHA-256: `993146a34c3fc5a5d56f344edb74ce0cce6da8f7722e318fa3407e983b7e217f`; downloaded and independently rehashed.
- QA APK SHA-256: `65a8ac5c610db13289813dfbf6b5e936a6876b250fe439fd4a19fed39e79d50f`.
- Unsigned validation AAB SHA-256: `fdb1783714022f08cf35f2ec3eae91ed0e2a0dd56a0c35ca5a4b27731013cb37`; jarsigner reported “jar is unsigned”.
- The #320 validation AAB is byte-identical to #318's validation AAB. It is not a new release and was not signed or uploaded.
- Squash merge SHA: `841b0424f666d2a767af5676ad574ce9325cda52`.
- Post-merge readback verified the test-file blob equals the exact tested blob `1d910a0eb698dbc293a735cf55c9bc00e0182798`.

The guard locks Health reads to STEPS, EXERCISE_SESSIONS, DISTANCE and ACTIVE_CALORIES; verifies their four native record mappings; and prevents a HeartRateRecord reader or READ_HEART_RATE / READ_RESTING_HEART_RATE permission from appearing without a separate feature/consent/policy gate. No Health permission expansion or heart-rate integration occurred.

PR #319 was closed unmerged after its base moved; #320 reapplied the same single-file guard on the current canonical base and passed exact-head CI.

## GPS map checkpoint — PR #284

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: `agent/codex/gps-open-source-stack-20261109`
- Current head: `274155eafdfff381009ef5814a621f32b225f1a8`
- Current canonical head: `841b0424f666d2a767af5676ad574ce9325cda52`
- Compare: 19 ahead / 193 behind; diverged; 13 changed files.
- Exact-head CI for the current PR head: none. Keep Draft/unmerged.

Historical evidence:
- Run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) succeeded only on historical source `3fcbe6acbb4dc660284c74c8392818996e1de7ee`. Its artifact ID was 13707718861 and recorded ZIP SHA-256 was `ee28619b54c910d640928d9a560e980b00f522782603f4ead109686f25379a1c`; the current artifact-list API no longer returns that artifact.
- Run [42694199295](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694199295) failed the source contract because the uploaded `MainActivity.kt` was truncated before `motionSnapshot`.
- Current PR #284 MainActivity source readback is complete when fetched in chunks; blob `9d92bc47dfe317e1739b1d952f22ac00b10c00f6` contains both `motionSnapshot` and `openLocationSettings`. This is source integrity only, not CI or device QA.

Important reconciliation:
- Canonical `app.js` already has Leaflet with OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 imagery. It also has the truthful “Location ready” / “Tracking paused” status and accepted-accuracy display guard.
- PR #284's old `app.js` hunk is not a net map implementation. It reintroduces the older “GPS · Xm” ready label/older metric rendering while adding the Location Settings button.
- The unique native delta `PulseBridge.openLocationSettings()` is in #284 MainActivity, but canonical MainActivity does not contain it; PR #93 still owns the shared native bridge/Manifest area.
- #284's `ActivityTrackingService.kt` and provider policy overlap already-merged #316 GPS/activity engine and #318 notification-finish durability. Do not transplant its stale service hunks.
- Keep the existing Leaflet/OSM-derived stack. Do not add archived Google Maps Rx, Google Maps SDK billing, a key or a paid basemap.

## Current technical truth

- Canonical `ActivityTrackingService.kt` blob: `0add159a2f2dbf20e5ff354fb7658fa1816db743`.
- It contains `GpsFixGate` and `GpsDistanceAccumulator`; the accumulator remains the distance-credit path.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains unwired in the canonical service. Do not claim full GPS anti-cheat integration or reward eligibility.
- Canonical Health permission allowlist remains five scopes; the actual read surface remains four metric families. No HeartRateRecord reader is present.
- PR #269's provisional strength metric remains separate; GPS leaderboard rewards/payouts remain disabled (`rewardEligible=false`).
- Finished GPS route history remains WebView localStorage. Authenticated backend route sync is not implemented. Route-sync work remains separate until #284 is validated and account/backend consent, retention and deletion contracts are reviewed. No precise-location cloud upload by default.

## Google Play readback

Latest available live Play observation is still 2026-11-27 17:51:42 UTC:
- Read-only probe run [45872277536, attempt 2](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/45872277536).
- Internal: versionCode 51019, Completed.
- Alpha: 51007, Draft.
- Production: null / not listed / not verified.
- Artifact 15222725086 ZIP SHA-256: `79b0718acfbf63d60324011832c11ac69b578c4894203d621998b86efb3577ef`.
- Embedded JSON SHA-256: `09e7a346e5e1c893d4323d20105d8f4d63`.
- Both hashes were downloaded and independently rehashed again on 2026-11-29.
- `uploadAttempted=false`; `commitAttempted=false`.
- No fresh Play API readback was available on 2026-11-29. The rehash confirms the stored 2026-11-27 evidence, not a new live Play observation.

## Device / release gates

- Desktop Commander device `localhost`: OFFLINE; last seen about 296 hours before the 2026-11-29 check.
- Authorized Samsung SM-A217F: current app/session state UNKNOWN. No ADB command, install, force-stop, permission change or device mutation was performed.
- Physical P0: BLOCKED_NOT_RUN. GPS stationary drift, measured walk/run/cycle routes, precise/approximate permission changes, screen-off tracking, notification controls, process-death restore, crash/ANR/logcat and Health grant/revoke/no-data tests remain outstanding.
- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Next Android versionCode 51020: UNALLOCATED. Do not allocate until owner API/key prerequisites, exact final-head Android CI and physical P0 all pass.
- No signed AAB, Play upload, Internal promotion or Production release occurred in this run.

## Next canonical action

Restore the authorized phone connection and perform a read-only preflight before any device interaction. Keep #284 Draft; do not merge its 13-file branch. Continue only with a minimal settings-bridge extraction after #93 releases MainActivity ownership, then exact-head CI and physical map/location P0. Preserve the independent route-sync gap and do not upload precise location by default.


## Automation recheck — 2026-11-29 20:18 Africa/Cairo

- Canonical ReleaseOps branch tip observed: `0ece6f176b1fd1d13c6b9997d8e4b7a408a03fb5`; canonical application source head remains `841b0424f666d2a767af5676ad574ce9325cda52`. The latest push workflow `46293166308` completed successfully but both `deterministic-build` and `competition-backend` were skipped; it produced no artifact and is not a post-merge Android build.
- PR #284 remains Draft at `274155eafdfff381009ef5814a621f32b225f1a8`; compare against the current ReleaseOps branch tip is 19 ahead / 200 behind, diverged, 13 files. Exact-head CI remains absent. The old successful run `42694452852` is only for historical SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; its artifact is no longer returned by the artifact-list API.
- Canonical Leaflet/OSM/OpenTopoMap/EOX map and truthful location-ready/paused UI are already present. #284's old app.js hunk regresses that UI/metric presentation. Its only plausible unique delta is the Location Settings bridge/button, still blocked by #93 MainActivity/Manifest ownership; stale service hunks overlap #316/#318 and WebView hunks overlap #216/#217/#224. No code was transplanted.
- Latest available Play probe remains run `45872277536`, attempt 2, observed `2026-11-27T17:51:42Z`: Internal 51019 Completed, Alpha 51007 Draft, Production not listed/not verified. No newer Play probe appears in the latest repository workflow window; this is not a fresh Play readback on 2026-11-29. No upload or Play commit occurred.
- Desktop Commander localhost remains Offline (last seen 296 hours ago); SM-A217F session state is unknown. No ADB or device mutation occurred; physical P0 remains BLOCKED_NOT_RUN.
- VersionCode 51020 remains UNALLOCATED. Owner Play/API write prerequisites and GCP signing-key access remain NOT_VERIFIED. Route sync remains design-only; completed routes stay in WebView localStorage.


## Fresh read-only Google Play probe — 2026-11-29 20:23 Africa/Cairo

- Re-ran only the existing `probe` job (job `141446642280`) from workflow [45872277536](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/45872277536), attempt 3. The job's only publication operation is explicitly named “Read publication state without mutation”; the run completed SUCCESS at `2026-11-29T18:23:31Z`.
- Fresh Play readback: package `com.topherofit.thf.pulse`; Internal versionCode `51019` status `completed`; Alpha versionCode `51007` status `draft`; Production is absent from the returned track list and remains NOT_VERIFIED/NOT_LISTED.
- Artifact `15324030379`, 1,918 bytes, ZIP SHA-256 `a3a776ae2f8f98a51c06f36b8b9e6cf457b7acdb17ee54a0391d566db07fe7fc`; downloaded and independently rehashed in the container. Embedded `fitness-publication-state.json` SHA-256 `09e7a346e5e1c893d4323d20105d8f4d63`, independently recomputed. The JSON reports `uploadAttempted=false` and `commitAttempted=false`.
- This confirms the live Play state at the probe time only. It is not a new upload, promotion, signed AAB, device pass or Production release. Owner Play/API write permission and GCP signing-key access remain NOT_VERIFIED.
