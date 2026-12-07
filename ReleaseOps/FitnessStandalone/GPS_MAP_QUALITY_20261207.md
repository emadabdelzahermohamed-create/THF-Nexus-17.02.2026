# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-07)

Canonical application source head: `ba25de9bb33ab97d6ca4382285038542786a4fdc`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
GPS handoff: [PR #284](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284), Draft / HOLD.

## Canonical map stack

- Leaflet rendered in the local Android WebView.
- OpenStreetMap streets with attribution.
- OpenTopoMap terrain.
- EOX Sentinel-2 cloudless 2016 satellite/hybrid layer.
- Google Maps remains an external directions handoff only; no native Google Maps SDK, Rx adapter, billing dependency or key is required for the current map choice.
- Respect each tile provider's attribution, caching, identification and rate limits. Public OSM tile service is best-effort; no bulk prefetch/offline tile scraping.

## Canonical location acquisition and fallback

- Preferred source: Fused Location Provider, HIGH_ACCURACY, 1-second cadence, 1-second minimum interval, zero cached age, zero batching delay, permission-level granularity, and waitForAccurateLocation only when fine permission is granted.
- If no accepted Fused fix arrives within 8 seconds, a permission-authorized framework fallback may register.
- An accepted fix older than 12 seconds is stale.
- A silent GPS framework provider receives a bounded 12-second opportunity before NETWORK fallback when coarse permission is granted.
- Only one framework provider is active at a time.
- Fused remains a guarded recovery candidate while the framework provider owns metrics; it may retake ownership only with a fresh, at-least-as-accurate accepted fix.
- Bounded retries and session-generation/pause guards prevent late callbacks from resurrecting a paused or replaced session.
- GpsDistanceAccumulator remains the distance-credit source. Route smoothing is presentation-only and must never feed distance, pace, calories or rewards.

These are source-level guarantees and CI evidence, not proof of real-world GPS accuracy, first-fix latency or background reliability.

## Truthful accuracy UI — PR #335 merged

- Tested head `a7d5ef9be6360676891692354456146a0aef692e`; exact-head CI [47766727352](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47766727352) SUCCESS.
- Merge SHA `d9a0db127b39082d6f6a2fa3f95071f85a108813`; merged tree matched tested tree.
- Numeric accuracy and ±Xm are shown only for a current ready, unpaused, finite positive accepted fix. Other GPS states show an em dash.
- This removes stale-accuracy presentation; it does not improve the underlying sensor fix.

## Pause-state UI — source recheck correction

The 2026-12-06 checkpoint said the paused label was missing. Re-reading the current canonical source shows that statement was incorrect:

- `ActivityTrackingService.buildActivitySnapshot()` returns `paused=true`, `gpsFixState="paused"`, and null accuracy while paused.
- `MainActivity.activitySnapshotJson()` serializes the `paused` boolean.
- `app.js` derives `displayLocationState` from `snapshot.paused`, displays `locationPaused`, and changes the pause control to Resume.

Therefore the paused label/control are present at source level. Physical pause/resume behavior remains unverified.

## Remaining GPS/map UI gaps

- `index.html` still has no activity Location Settings button.
- `MainActivity.kt` still has no `openLocationSettings` bridge.
- A distinct stable TopHeroFit User-Agent is not yet verified; do not assume a default WebView UA plus app suffix satisfies the tile-provider identification requirement.
- PR #93 still owns `MainActivity.kt` and `AndroidManifest.xml`; it is Draft, 573 commits behind canonical and has no exact-head CI.
- PR #284 contains candidate settings/UA deltas but is stale and overlaps `app.js`, `ActivityTrackingService.kt`, `MainActivity.kt` and source-contract tests. Its old provider/service hunks must not be imported: they remove Fused after fallback registration, unlike the newer guarded-recovery design. Extract only minimal unique UI/bridge/UA work after #93 releases native ownership, on a fresh canonical base.

## Physical P0 — BLOCKED_NOT_RUN

Desktop Commander `localhost` is Offline (last seen 487 hours ago); no ADB-visible SM-A217F. The last recorded device-wide `location_mode=0` observation is from 2026-11-01 and is not current. No setting was changed.

Required on the exact candidate:
- read-only device/session discovery first;
- first-fix latency and accuracy distribution;
- stationary 60-second drift;
- measured walk/run/cycle routes and route-distance comparison;
- weak-fix rejection, jump rejection and GPS-to-network/Fused recovery transitions;
- map tile load/cache/attribution and Location Settings handoff;
- pause/resume, notification controls, screen-off/background and process-death recovery;
- battery, crash and ANR/logcat review.

No physical GPS or session PASS is claimed.

## Separate route-sync gap

Completed GPS route history is persisted in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After GPS P0 and account/backend contract review, design opt-in authenticated backup with explicit location consent, visible retention/deletion semantics and no precise-location upload by default. This is separate from the 1-second local GPS-to-map UI refresh.
