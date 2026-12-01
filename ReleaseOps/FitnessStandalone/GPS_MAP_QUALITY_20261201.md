# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-01)

Canonical branch: agent/codex/fitness-recovery/20261023.
Canonical application head before this ReleaseOps-only checkpoint: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.

## Canonical map implementation

Canonical app.js blob: e2d362b8860b7e9f789d28f1b3bc5fa2d131ac4e.

- Leaflet map.
- OpenStreetMap street tiles.
- OpenTopoMap terrain tiles.
- EOX Sentinel-2 Cloudless imagery.
- Truthful Location ready / Tracking paused copy.
- Accepted-accuracy display guard; a fused/network fix is not automatically labelled GPS.

The current map is online-layer based with caching. This is not a full pre-downloaded offline map pack. Continue to respect each tile provider's attribution, caching and usage policy. Do not add archived Google Maps Rx, Google Maps SDK billing, a key or a paid basemap.

## PR #284 — exact current reconciliation

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: agent/codex/gps-open-source-stack-20261109.
- Current head: 274155eafdfff381009ef5814a621f32b225f1a8.
- Canonical head: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.
- Compare: 19 ahead / 211 behind; diverged; 13 changed files.
- Current-head CI: NONE. Draft/unmerged.
- Historical run 42694452852 is successful only for SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee, not the current branch head. Historical artifact 13707718861 is no longer returned by the artifact-list API.
- Run 42694199295 failed because the uploaded MainActivity source was truncated before motionSnapshot. The current PR branch MainActivity blob 9d92bc47dfe317e1739b1d952f22ac00b10c00f6 was restored and contains motionSnapshot() and openLocationSettings(); this is source integrity only, not CI/device QA.

### Why #284 must remain Draft

1. The map stack already exists in canonical app.js. The old #284 map hunk is not a net map implementation.
2. The old #284 app.js hunk regresses the canonical Location ready / Tracking paused wording and accepted metric presentation.
3. The unique Location Settings bridge/button lives in #284 MainActivity, but canonical MainActivity blob b97e08756d5aba515c30f2d1a05517f56631ebf0 does not contain openLocationSettings(). Open Draft PR #93 still owns MainActivity, Manifest and native Health/location bridges.
4. #284's ActivityTrackingService/provider hunks are stale against merged #316 GPS engine, #318 notification Finish durability and #322 in-app Stop persistence guard.
5. #284 app.js/index.html hunks overlap the stacked #216/#217 workout-resume lane and #224 offline-demo lane.

Only consider a minimal Location Settings bridge/button extraction after #93 releases MainActivity ownership, preserving the canonical location wording and metric guards. Rebase the minimal extraction onto the then-current canonical head, run exact-head CI and pass physical location-settings/map P0. Never cherry-pick or merge #284 wholesale.

## Accuracy and anti-cheat boundaries

- GpsFixGate is the location-fix admission boundary.
- GpsDistanceAccumulator is the only distance-credit path.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains unwired in canonical ActivityTrackingService.
- Display-only route smoothing must never feed distance, pace, calories, competition ranking or rewards.
- GPS reward eligibility remains false; no GPS leaderboard payouts are authorized.

## Physical map/location P0 — BLOCKED_NOT_RUN

Device host Desktop Commander localhost is Offline (last seen 343 hours ago); Samsung SM-A217F session state is unknown. No ADB/device mutation occurred.

Required checks:
- Stationary 60-second drift and false-distance checks.
- Reference walk/run/cycle distances and speed/pace comparison.
- Precise vs approximate permission, revoke/regrant and location-mode behavior.
- Screen-off/background notification continuity.
- Pause/resume/finish and process-death recovery.
- Map pan/recenter, location settings deep link, tile attribution, network failure and cache behavior.
- Crash/ANR/logcat.

No phone GPS PASS, full offline map PASS, signed AAB, Play upload or Production PASS is claimed.
