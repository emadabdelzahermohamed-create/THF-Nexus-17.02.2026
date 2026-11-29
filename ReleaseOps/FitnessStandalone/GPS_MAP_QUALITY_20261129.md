# TopHeroFit — GPS / Maps Quality Checkpoint (2026-11-29)

Canonical branch: `agent/codex/fitness-recovery/20261023`.
Canonical application head after the 2026-11-29 merges: `841b0424f666d2a767af5676ad574ce9325cda52`.

## Canonical GPS engine

PR #316 is merged at `152187d67de6a1e8f267f6e9b15145b34f1f2009`.
- Tested PR head: `afe98fbeee504ff9c94f6f0f50aed63777c95d69`.
- Exact-head run: [46169901306](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/46169901306), success.
- Product 84/84, Source Contract 42/42, Backend 29/29, Android Unit 365/365; failures 0, ignored 0.
- Android API 36; lint 0 errors, 13 warnings, 1 hint.
- Artifact 15272889135 ZIP SHA-256: `6ccbd7b0a180a17032c313858211980e7f8deda74968b490fa90c4efddecf3ec`.
- QA APK SHA-256: `61c2e72d97df1c72c3d8eda9f6fa2fb4d3aef6b86d8aca38ccdee97226895fea`.
- Unsigned validation AAB SHA-256: `57d6252231c3a9ba13ad280d69bd44e76cfb248d4f2bb686f289d375e125cafc`.
- Post-merge source readback verified all six changed file blobs against the exact tested PR head.

The merged engine includes bounded GPS fix admission, distance accumulation, provider/fallback handling, session checkpoint recovery and truthful location accuracy. PR #318 subsequently added atomic notification-Finish durability; it is separately exact-head tested and merged. Neither merge is physical GPS or process-death acceptance.

## Current canonical map implementation

Canonical `fitness-v2/android/app/src/main/assets/pulse/app.js`:
- Blob: `e2d362b8860b7e9f789d28f1b3bc5fa2d131ac4e`.
- Leaflet map is already present.
- Street tiles: OpenStreetMap.
- Terrain: OpenTopoMap.
- Satellite imagery: EOX Sentinel-2 Cloudless.
- The canonical status copy distinguishes “Location ready” and “Tracking paused”, displays accepted accuracy and does not label every location fix as GPS.
- Canonical UI has the map and truthful location-state presentation; it does not yet expose the #284 Location Settings bridge/button.

This is not a full offline map pack. WebView/HTTP caching does not imply pre-downloaded offline coverage. Continue respecting each tile provider's attribution, caching and usage policy.

## PR #284 — current state and exact reconciliation

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: `agent/codex/gps-open-source-stack-20261109`
- Current branch head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Current canonical head: `841b0424f666d2a767af5676ad574ce9325cda52`.
- Compare: 19 ahead / 193 behind; diverged; 13 changed files.
- No exact-head CI exists for the current #284 head. Draft/unmerged.

Historical CI:
- [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) succeeded on historical SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`, not the current head. Artifact 13707718861, historical ZIP digest `ee28619b54c910d640928d9a560e980b00f522782603f4ead109686f25379a1c`; current GitHub artifact listing no longer returns the artifact.
- [42694199295](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694199295) failed because the uploaded MainActivity source was truncated before `motionSnapshot`.
- Current #284 MainActivity blob `9d92bc47dfe317e1739b1d952f22ac00b10c00f6` was read in two chunks; `motionSnapshot()` and `openLocationSettings()` are present. This is source integrity only.

### Why #284 is not mergeable as a whole

1. **Map duplication:** canonical `app.js` already contains Leaflet/OSM/OpenTopoMap/EOX. #284's map implementation is not a net-new map.
2. **Stale UI regression:** #284's old `app.js` hunk restores “GPS · Xm” status wording and older metric rendering. Canonical already uses Location-ready/paused copy and accepted-accuracy display.
3. **MainActivity overlap:** #284 adds `PulseBridge.openLocationSettings()` and the matching UI button. Canonical MainActivity does not contain that bridge; PR #93 still owns MainActivity/Manifest/Health bridge scope.
4. **Service overlap:** #284's ActivityTrackingService/provider hunks overlap merged #316 GPS engine and #318 atomic Finish durability. Do not transplant the stale service.
5. **WebView overlap:** `app.js` / `index.html` remain shared with workout-resume #216/#217 and offline-demo #224.

Only the small Location Settings bridge/button remains a plausible extraction, and only after #93 releases MainActivity ownership. Reconcile on the latest canonical base, preserve canonical location wording/metric guards, then run exact-head CI and physical map/location P0. Do not merge or cherry-pick #284 wholesale.

## Accuracy and anti-cheat boundaries

- Canonical service blob: `0add159a2f2dbf20e5ff354fb7658fa1816db743`.
- `GpsFixGate` is the location-fix admission boundary.
- `GpsDistanceAccumulator` is the distance-credit path.
- `ActivityEvidenceAnomalyPolicy.assessSegment()` remains unwired in the canonical service; anti-cheat is not complete.
- Display-only route smoothing must never feed distance, pace, calories, competition ranking or rewards.
- GPS reward eligibility remains disabled; no verified GPS competition payouts/leaderboards are claimed.

## Device gate

Desktop Commander `localhost` is OFFLINE (last seen about 296 hours before the 2026-11-29 check). Samsung SM-A217F app/session state is UNKNOWN. No ADB or device mutation was performed.

Physical P0 remains BLOCKED_NOT_RUN:
- stationary 60-second drift check;
- reference walk/run/cycle distances and speed;
- precise/approximate permission transitions and revoke/regrant;
- screen-off/background notification continuity;
- pause/resume/finish;
- process-death restore and no double-counting;
- crash/ANR/logcat;
- map pan/recenter, settings deep link and tile attribution/network behavior.

No GPS phone PASS, signed AAB, Play upload or Production PASS is claimed.

## Map stack decision

Keep Leaflet + OpenStreetMap-derived layers. No archived Google Maps Rx, no Google Maps SDK billing, no Maps key, and no paid basemap. Do not claim full offline map coverage from cache behavior alone.


## 2026-11-29 20:18 Cairo recheck

Canonical ReleaseOps tip is `0ece6f176b1fd1d13c6b9997d8e4b7a408a03fb5`; canonical application source remains `841b0424f666d2a767af5676ad574ce9325cda52`. PR #284 remains at `274155eafdfff381009ef5814a621f32b225f1a8`, 19 ahead / 200 behind and diverged, with 13 changed files. No workflow run exists for this exact PR head. Historical run 42694452852 and artifact SHA `ee28619b54c910d640928d9a560e980b00f522782603f4ead109686f25379a1c` apply only to historical source `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; the current artifact-list API returns none.

The canonical map is already Leaflet + OSM/OpenTopoMap/EOX with truthful location-ready/paused presentation. The stale #284 app.js hunk is not a net map feature and regresses canonical status/metric rendering. The Location Settings bridge/button remains blocked by #93 ownership of MainActivity/Manifest; #284 service hunks overlap merged #316/#318 and WebView hunks overlap #216/#217/#224. Keep Draft; no wholesale merge or cherry-pick.

The latest Play evidence remains the 2026-11-27 17:51:42Z readback (Internal 51019 Completed, Alpha 51007 Draft, Production not verified); no fresh 2026-11-29 Play readback exists. Physical P0 remains blocked because Desktop Commander is Offline and the SM-A217F session is unknown.


## Fresh Play evidence — 2026-11-29 20:23 Cairo

Read-only probe workflow 45872277536 attempt 3 completed SUCCESS at 18:23:31Z. Internal 51019 is Completed; Alpha 51007 is Draft; Production is absent/not verified. Artifact 15324030379 ZIP SHA-256 `a3a776ae2f8f98a51c06f36b8b9e6cf457b7acdb17ee54a0391d566db07fe7fc` was downloaded and independently rehashed; embedded JSON SHA-256 `09e7a346e5e1c893d4323d20105d8f4d63` was also recomputed. The probe reports no upload or Play edit commit. This is fresh Play evidence, not a release or phone QA.
