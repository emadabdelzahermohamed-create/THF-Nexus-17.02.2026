# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-04)

Canonical application source head: `4828d93650ccb8ab334dcd39e159d057ac8896ca`.  
Canonical branch: `agent/codex/fitness-recovery/20261023`.  
Target device: Samsung SM-A217F; current connection UNKNOWN/OFFLINE.

## Canonical map stack

- Leaflet in the local Android WebView.
- OpenStreetMap street layer with attribution.
- OpenTopoMap terrain layer.
- EOX Sentinel-2 imagery layer.
- Location-ready and Tracking-paused states remain distinct.
- GPS admission and distance accumulation remain separate from map display smoothing.
- `GpsDistanceAccumulator` is the only distance-credit source.

No Google Maps SDK, archived Google Maps Rx, Maps billing dependency or Maps API key is required for this open-source in-app map. Google directions remain an optional external handoff.

## New source hardening — PR #329

- Tested source SHA: `a47ca7d9d67678d01cc61d00cec93d3e083013c4`.
- Exact-head CI: [47279154633](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47279154633) — SUCCESS.
- Merged at `c24c18287ce9ce6f1490f452309b1938e12a4301`.
- `GpsFixGate.maxAcceptedAccuracyMetres()` centralizes the mode-specific maximum: walk/run <=25m; cycling <=40m.
- Restored checkpoint anchor is accepted only if saved last-fix accuracy and final route-point accuracy both meet the active sport threshold.
- If not, keep the historical route visible but discard the live anchor. The next fresh accepted fix starts a new measurement window; no distance is bridged from the questionable checkpoint.
- Tests cover exact limits and just-above-limit rejection.

This is deterministic source-policy evidence. It does not establish physical GPS accuracy, stationary drift, route distance, or background reliability.

## PR #284 — stale GPS fallback handoff; HOLD

- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Live head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Live PR base SHA: `f596bcf722d5fac810538907ad6180999774bfc3`.
- Original handoff SHA: `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; original stated base `9b5db58e809fa7d5e639bc4ee55df03d100467e8`.
- Against canonical source: 19 ahead / 237 behind, diverged, 13 files.
- No exact-head CI for the live PR head. Historical run 42694452852 validates only the old 3fcbe6a SHA; its artifact is no longer listed.
- Historical run 42694199295 failed after a truncated API file upload at the 1,000-line read limit. The 1,146-line MainActivity file was restored and motionSnapshot checked at the old candidate; this is not current-head evidence.
- The PR's old app.js and ActivityTrackingService hunks overlap/regress canonical activity/map presentation; MainActivity/Manifest remain leased by #93.
- Keep Draft and do not merge/cherry-pick wholesale.

Only candidate delta: a minimal explicit Android Location Settings bridge/button when device-wide location is off. Wait until #93 releases MainActivity/Manifest, then extract the smallest independent change onto a fresh canonical base and require exact-head CI plus physical location/map P0.

## Physical GPS P0 — BLOCKED_NOT_RUN

Desktop Commander localhost is Offline (last seen 416 hours ago); SM-A217F state is Unknown. No ADB session or device mutation was attempted. The last historical device-wide location_mode=0 observation was not re-read.

Required:
- stationary walk/run/cycle drift and false-movement rejection;
- reference walk/run/cycle route distance and speed/pace sanity;
- first-fix latency, accepted horizontal accuracy, jump rejection;
- Fused/framework provider transitions and loss/recovery;
- precise/approximate permission changes and device-wide location off/on;
- screen-off/background tracking and persistent notification actions;
- Pause/Resume/Finish and process-death recovery;
- map tile cache, attribution, location-settings bridge;
- crash/ANR/logcat review.

No physical GPS PASS is claimed.

## Separate route-sync gap

Finished route history remains in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After physical GPS acceptance, inspect existing account/backend contracts and design opt-in route backup with explicit location consent, visible retention/deletion semantics, and no precise-location upload by default. Do not conflate this with the 1-second local GPS-to-map refresh.
