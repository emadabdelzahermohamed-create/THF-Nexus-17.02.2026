# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-08)

Canonical application source head: 2df201bfce44ce08eb6c7d0c988006483c30e5e5  
Canonical application tree: f5f9b8304931052ba3b6c40c28645cee65c0367b  
Canonical branch: agent/codex/fitness-recovery/20261023  
GPS handoff: PR #284, Draft / HOLD.

## Canonical map stack

- Leaflet rendered in the local Android WebView.
- OpenStreetMap streets with visible attribution.
- OpenTopoMap terrain.
- EOX Sentinel-2 cloudless 2016 satellite/hybrid.
- Google Maps remains an external directions handoff only. No native Google Maps SDK, Rx adapter, Maps billing dependency or key is required for the selected in-app map stack.
- Respect tile-source attribution, caching, identification and rate limits. Public OSM tile servers are best-effort; do not bulk-prefetch or scrape tiles for offline packs.

## Canonical location acquisition and fallback

- Preferred source: Fused Location Provider, HIGH_ACCURACY, 1-second cadence, 1-second minimum interval, zero cached age and zero batching delay. Permission granularity follows the granted fine/coarse scope.
- If no accepted Fused fix arrives within 8 seconds, a permission-authorized Android framework fallback may register.
- An accepted fix older than 12 seconds is stale.
- A silent GPS framework provider receives a bounded 12-second opportunity before NETWORK fallback when coarse permission is available.
- Only one framework provider is active at a time. Fused remains a guarded recovery candidate and may retake ownership only with a fresh, at-least-as-accurate accepted fix.
- Session-generation and pause guards prevent late asynchronous callbacks from resurrecting a paused, stopped or replaced session.
- GpsFixGate rejects mock, invalid-coordinate, non-finite, stale and out-of-envelope readings. Current thresholds are 25 m for walk/run and 40 m for cycling; speed limits are mode-specific. Distance credit comes only from accepted route fixes.
- Route smoothing, if added later, is presentation-only and must never feed distance, pace, calories or rewards.

## Truthful GPS presentation

- PR #335 is merged: numeric accuracy appears only for a ready, unpaused, finite, positive accepted fix.
- PR #337 is merged: an accepted timestamp must also pass GpsFixGate.isFreshElapsedTime against the current monotonic clock. Future-dated timestamps and accepted fixes older than the latest observation are filtered, not displayed as Ready.
- Current UI has a paused activity label and Resume control through displayLocationState. The service emits paused=true and gpsFixState=paused. Physical pause/resume is still unverified.
- GPS quality and accuracy claims remain device/environment dependent. Unit tests do not establish real-world first-fix latency, satellite accuracy or stationary drift.

## Remaining UI and tile identity gaps

- index.html has no activity Location Settings button.
- MainActivity.kt has no openLocationSettings bridge. PR #93 still owns MainActivity.kt and AndroidManifest.xml.
- Current User-Agent is formed by appending TopHeroFit/version to the default WebView User-Agent. PR #284 proposes a dedicated TopHeroFit/version Android/contact User-Agent. No physical tile request or provider-side log has validated identification/caching behavior.
- PR #284 also contains a settings button and bridge candidate, but its 13-file diff overlaps app.js, index.html, ActivityTrackingService.kt, MainActivity.kt, GPS policies and source-contract tests. Do not merge or cherry-pick the whole PR.
- The current PR #284 head is 274155eafdfff381009ef5814a621f32b225f1a8, 19 ahead / 280 behind the current application source. No exact-head CI exists. Historical run 42694452852 validates only 3fcbe6acbb4dc660284c74c8392818996e1de7ee. The failed 42694199295 run exposed a truncated MainActivity source read; the current PR head was re-read and motionSnapshot is present in blob 9d92bc47dfe317e1739b1d952f22ac00b10c00f6.

## Physical P0 — BLOCKED_NOT_RUN

Desktop Commander localhost is Offline (last seen 511 hours ago); no ADB-visible Samsung SM-A217F. The last recorded device-wide location_mode=0 observation is from 2026-11-01 and is not current. No setting was changed.

Required on the exact candidate:
- read-only device/session discovery first;
- first-fix latency and accuracy distribution;
- stationary 60-second drift;
- measured walk/run/cycle route distance comparison;
- weak-fix and jump rejection;
- GPS-to-NETWORK and Fused recovery transitions;
- map tile load/cache/attribution and Location Settings handoff;
- pause/resume, notification controls, screen-off/background and process-death recovery;
- battery, crash and ANR/logcat review.

No physical GPS or session PASS is claimed.

## Separate route-sync gap

Completed GPS route history is persisted in WebView localStorage. No authenticated backend route-sync path is verified. After PR #284 is validated, inspect existing account/backend contracts and design opt-in authenticated backup with explicit location consent, visible retention/deletion semantics and no precise-location upload by default. This is not the 1-second local GPS-to-map refresh.
