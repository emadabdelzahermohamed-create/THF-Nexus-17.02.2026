# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-05)

Canonical application source head: `8d855b6d3c16ea09a9ab1574fdc55aa0cdf432d2`.  
Canonical branch: `agent/codex/fitness-recovery/20261023`.  
Current ReleaseOps branch tip before this checkpoint set: `230600bdd3db29f5b57586f95bda029ed88e3b10`.  
Target device: Samsung SM-A217F; Desktop Commander OFFLINE; device state UNKNOWN.

## Canonical map stack

- Leaflet in the local Android WebView.
- OpenStreetMap street layer with attribution.
- OpenTopoMap terrain layer.
- EOX Sentinel-2 imagery layer and EOX street overlay.
- Location-ready and Tracking-paused states remain distinct.
- GPS admission and distance accumulation remain separate from map display smoothing.
- `GpsDistanceAccumulator` is the only distance-credit source.

No Google Maps SDK, archived Google Maps Rx, Maps billing dependency or Maps API key is required for this open-source in-app map. Google directions remain an optional external handoff.

## Source hardening

### PR #329 — restored checkpoint anchor accuracy

- Tested source SHA: `a47ca7d9d67678d01cc61d00cec93d3e083013c4`.
- Exact-head CI: [47279154633](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47279154633) — SUCCESS.
- Merge SHA: `c24c18287ce9ce6f1490f452309b1938e12a4301`.
- Walk/run accepted horizontal accuracy <=25m; cycling <=40m.
- Restored anchor requires both saved last-fix accuracy and final route-point accuracy to satisfy the active sport threshold. Otherwise keep historical route visible, discard live anchor, and start a fresh measurement window.
- Source-policy evidence only; not physical GPS accuracy.

### PR #331 — stationary-speed regression tests

- Tested source SHA: `5d2bc55d49a03ea3db3f2c559b92ce006d6f1f1d`.
- Exact-head CI: [47492167191](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47492167191) — SUCCESS.
- Merge SHA: `8ce8ab60c892af1fa16cb31f0ee560a80ceea4d5`.
- Tests cover repeated confidently stationary fixes discarding slow drift, a single stationary observation not suppressing resumed movement, low speed without speed-accuracy evidence not proving stationarity, and non-finite speed-accuracy not proving stationarity.
- Test-only change. No production algorithm change and no physical drift acceptance.

## PR #284 — HOLD / Draft

- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Live head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Current canonical ReleaseOps tip: `230600bdd3db29f5b57586f95bda029ed88e3b10`.
- Compare: 19 ahead / 246 behind, diverged; 13 changed files.
- Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) validates only old SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; current live head has no workflow run and historical artifact is no longer listed.
- Historical run 42694199295 failed after a truncated MainActivity upload at the 1,000-line API read limit. The old 1,146-line candidate was restored and motionSnapshot checked; that is not current-head evidence.
- The old PR hunks overlap canonical `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt` and `test_source_contract.py`. The old `app.js` presentation regresses current truthful ready/paused states. Activity service/provider policy is stale against canonical GPS and finish work.
- PR #93 still owns `MainActivity.kt` and `AndroidManifest.xml`.

Do not merge or cherry-pick #284 wholesale. The only plausible unique delta is a minimal Android Location Settings bridge/button when device-wide location is off. Extract it only after #93 releases shared native files, on a fresh canonical base, with exact-head CI and physical location/map P0. No Google Maps SDK/Rx, billing, key or paid basemap.

## Physical GPS P0 — BLOCKED_NOT_RUN

Desktop Commander `localhost` is Offline (last seen 439h); SM-A217F state is Unknown. No ADB session or device mutation was attempted.

Required:
- stationary walk/run/cycle drift and false-movement rejection;
- reference walk/run/cycle route distance and speed/pace sanity;
- first-fix latency, accepted horizontal accuracy and jump rejection;
- Fused/framework provider transitions and loss/recovery;
- precise/approximate permission changes and device-wide location off/on;
- screen-off/background tracking and persistent notification actions;
- Pause/Resume/Finish and process-death recovery;
- map tile cache, attribution and Location Settings bridge;
- crash/ANR/logcat review.

No physical GPS PASS is claimed.

## Separate route-sync gap

Finished route history remains in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After physical GPS acceptance, inspect existing account/backend contracts and design opt-in route backup with explicit location consent, visible retention/deletion semantics, and no precise-location upload by default. Do not conflate this with the 1-second local GPS-to-map refresh.
