# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-06)

Canonical branch: agent/codex/fitness-recovery/20261023
Application source head after PR #334: d343840e4b9a6bcb3e27dcf0dd302b2ce754c2b0
ReleaseOps tip at probe trigger: f70c768073a1010aeb514a188f9d16601a3d92a0
Scope: TopHeroFit only.

## Canonical map and metric authority

- Android WebView map: Leaflet.
- Street layer: OpenStreetMap with attribution.
- Terrain layer: OpenTopoMap.
- Satellite layer: EOX Sentinel-2.
- Native ActivityTrackingService emits gpsFixState=paused, but current app.js does not render a paused label; it falls through to the acquiring-location label. index.html has no activityLocationSettingsBtn, and MainActivity has no openLocationSettings bridge. This remains a real UI/recovery gap.
- Route display smoothing is presentation-only.
- GpsFixGate controls admission; GpsDistanceAccumulator is the sole distance-credit source. Never derive distance or rewards from smoothed display geometry.

No Google Maps SDK, archived Google Maps Rx, Maps billing dependency, API key or paid basemap is required for this open-source in-app map.

## Canonical GPS source protections

### Restored checkpoint anchors — PR #329
- Exact-head CI [47279154633](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47279154633) — SUCCESS.
- Walk/run restored anchor must be <=25m; cycling <=40m.
- Source-policy protection only; no physical GPS acceptance implied.

### Stationary drift regression coverage — PR #331
- Exact-head CI [47492167191](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47492167191) — SUCCESS.
- Test-only changes cover repeated confident stationary fixes, resumed movement after one stationary observation, low speed without speed-accuracy evidence, and non-finite speed accuracy.
- No production algorithm change and no physical drift acceptance.

### Fused Location contract CI — PR #333
- Tested head 8b42693db83468781a5ac16dd3e3417e71b88e24.
- Exact-head CI [47620166558](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47620166558) — SUCCESS; changed-app and deterministic-build succeeded.
- Candidate artifact 15974829416; digest sha256:8f5f55bbd97712aae315cc3bdca129b840e6dff4c12ff4a07cf2a509e5ae2390.
- Merge SHA 14d0922d649447c50f74a935afb68e4539c3aec2.
- Two test-file blobs re-read from canonical branch exactly match PR-head blobs.
- Coverage now verifies HIGH_ACCURACY, 1-second cadence, zero cached age/batching, permission-level granularity, fine-permission-gated waitForAccurateLocation, weak-fix rejection before route/distance advancement, and preservation of mock/missing-accuracy/speed-accuracy provenance.
- Test coverage only; no production GPS behavior change and no phone PASS.



## Current native fallback behavior (canonical source, not PR #284)

The canonical ActivityTrackingService is already more advanced than the stale #284 fallback implementation:
- Fused requests use HIGH_ACCURACY at 1-second cadence, zero cached age/batching, permission-level granularity, and waitForAccurateLocation only when fine permission is granted.
- If no accepted Fused fix arrives within 8 seconds, the service may register one authorized framework provider. A stale accepted fix uses a 12-second timeout; a silent GPS framework provider has a bounded 12-second chance before NETWORK fallback when coarse permission is available.
- Approximate-only permission never attempts GPS_PROVIDER. Provider registration is bounded with exponential retry, generation checks, and exact callback/provider identity checks.
- Fused remains subscribed as a recovery candidate while the framework provider owns metrics; it can retake ownership only with a fresh, at-least-as-accurate accepted fix. This is safer than #284's older behavior of removing Fused immediately after framework registration.
- Provider switches reset only the live anchor/accumulator, not historical route display. One framework provider is active at a time.

The source policy is not a physical guarantee. First-fix latency, real provider availability, battery behavior, and route accuracy remain unverified without SM-A217F P0.

## PR #284 — HOLD / Draft

- Branch: agent/codex/gps-open-source-stack-20261109.
- Live head: 274155eafdfff381009ef5814a621f32b225f1a8.
- PR base SHA: f596bcf722d5fac810538907ad6180999774bfc3.
- Compared with the pre-checkpoint canonical tip f70c768073a1010aeb514a188f9d16601a3d92a0: 19 ahead / 252 behind, diverged; 13 changed files. The subsequent #334 merge and ReleaseOps checkpoint commits move the base further forward.
- No workflow run exists for the live head.
- Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852): changed-app SUCCESS, deterministic-build SUCCESS, competition-backend SKIPPED, but artifact listing is empty. It validates only old SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee.
- Historical run 42694199295: deterministic-build FAILURE after a truncated MainActivity.kt upload at the 1,000-line read limit; artifact listing is empty. Earlier restoration of the 1,146-line file and motionSnapshot verification is not current-head evidence.
- Changed paths include app.js, ActivityTrackingService.kt, MainActivity.kt, AndroidManifest-adjacent source contracts, fallback policies, presentation policies and docs. These overlap current canonical code and PR #93 ownership.
- Old app.js presentation and ActivityTrackingService/provider hunks are stale against canonical ready/paused states, GPS admission and durable finish work.
- PR #93 still owns MainActivity.kt and AndroidManifest.xml.

Do not merge or cherry-pick #284 wholesale. The only plausible unique delta is a minimal Location Settings bridge/button after #93 releases shared native files. Rebuild it on the fresh canonical base, require exact-head CI, then physical location/map P0. No Maps SDK/Rx, billing, key or paid basemap.

## Physical GPS P0 — BLOCKED_NOT_RUN

No current Desktop Commander/ADB session is available. The latest explicit device checkpoint reported SM-A217F app fine/coarse permissions granted but device-wide location_mode=0; this was not rechecked in this run and no device setting was changed.

Required acceptance:
- stationary walk/run/cycle with no false accumulation;
- measured walk/run/cycle routes and distance error bounds;
- first-fix latency, accuracy and jump rejection;
- Fused-to-framework provider transitions and fallback behavior;
- approximate/precise permission changes and device-wide location off/on;
- screen-off/background continuity and persistent notification;
- map tile cache, attribution and Location Settings bridge;
- crash/ANR/logcat review.

No physical GPS PASS is claimed.

## Separate route-sync gap

Finished route history remains in WebView localStorage. No authenticated backend route-sync path is verified or implemented. After physical GPS acceptance, inspect existing account/backend contracts and design opt-in backup with explicit location consent, visible retention/deletion semantics, and no precise-location upload by default. This is separate from the 1-second local GPS-to-map refresh.
