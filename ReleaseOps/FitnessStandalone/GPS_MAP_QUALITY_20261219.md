# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-19)

Observed: 2026-12-19 08:45 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: `agent/codex/fitness-recovery/20261023`

## Canonical recovery

- Requested `GPS_MAP_QUALITY_20261101.md` is absent from the canonical ReleaseOps directory (verified 2026-12-19).
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.
- PR #350's canonical base remains `c123fd9e0907af08dd7d67fa64c45216c7024a03`, tree `2469e2c7c18ea4a790b66fd628fa86e405782512`. The PR compare confirms its prior head was 2 ahead / 0 behind.
- The Issue #321 body still references `8d855b6d3c16ea09a9ab1574fdc55aa0cdf432d2`; GitHub compare confirms that commit is an ancestor of `c123fd9e` (48 commits behind), so it is not newer than the PR's canonical base.

## GPS acquisition and acceptance contract — source/test only

- Fused Location Provider remains preferred with HIGH_ACCURACY and a 1-second request/minimum interval, zero cached age and zero batching delay.
- Fused first-fix watchdog: 8 seconds before permission-authorized framework fallback may register.
- Accepted-fix age gate: 30 seconds (`GpsFixGate.MAX_FIX_AGE_MS`); presentation observation-age gate: 30 seconds (`GpsFixPresentationPolicy.MAX_OBSERVED_AGE_MS`).
- The 12-second `ACCEPTED_FIX_STALE_TIMEOUT_MS` is a no-new-accepted-fix fallback trigger, not the maximum accepted-fix age. A silent GPS framework provider has a separate bounded 12-second opportunity before NETWORK fallback when coarse permission is available.
- Mock, invalid-coordinate, non-finite, stale, out-of-order and out-of-envelope fixes are rejected. Current horizontal-accuracy envelopes are 25 m for walk/run and 40 m for cycling; speed limits remain mode-specific.
- Distance credit comes only from accepted route fixes. Route smoothing remains presentation-only.
- Merged PR #348 speed-only stationary fallback: at least three fixes spanning six seconds at or below 0.15 m/s when speed accuracy is missing/invalid. Its regression preserves 10 m at 0.25 m/s walking and rejects 0.05 m/s drift.
- These are source/test contracts, not field measurements. First-fix latency, stationary drift, measured-route error and provider transitions remain unverified on the target phone.

## Activity Engine process-death recovery

- PR #350 prior exact head `61ddf06cad36366244bcff95195d86c4cbe6362f` completed exact-head Workflow #50238785068 — SUCCESS.
- Exact checkout SHA is visible in the log. Jobs: `changed-app` SUCCESS; `deterministic-build` SUCCESS; `competition-backend` SKIPPED.
- Regression counts: Product 100/100, source-contract 45/45, backend 29/29.
- Android tasks: `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:bundleRelease` all completed; Gradle reported `BUILD SUCCESSFUL in 2m 2s`.
- QA-only package identity: `com.topherofit.thf.pulse.qa`, versionCode 51019, versionName `5.0.0-v2-alpha19-debug`.
- APK SHA-256: `5943a7c6ecc75c82d1db029cb6c2b0b0b8db2dc7a8c59f1daac75d530cd0c28d`.
- Unsigned validation AAB SHA-256: `45b205c100a982c1aec5bff37fd914c4a70f24a56770e468dcefb8ee51095cbd`.
- Artifact ID `17200751889`, 63,131,565 bytes, ZIP SHA-256 `a49c0c3fdc46114a2079daf7fba30d4eb316302bb6ae40c7f82e8a5a89d21b0a`. This is a QA artifact, not a signed release or Play upload.
- New Activity Engine guard in this checkpoint protects an existing durable activity from a second Start intent after process death. If a checkpoint exists and no activity is live, restore is attempted first. Successful restore resumes the existing session and suppresses the new start. If restore fails but the checkpoint remains (for example, foreground promotion denied), the new start is blocked and the checkpoint retained. A malformed/expired checkpoint cleared by restore does not block a new session.
- The notification Pause/Resume/Stop restore-before-dispatch gate remains in place. The new Start guard adds a separate regression-tested path; exact-head Android CI for this checkpoint commit is required before merge.

## Current map stack

- Leaflet in the local Android WebView.
- Attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid.
- No native Google Maps SDK, Google basemap types, Traffic/Transit overlays or restricted Google key are integrated.
- Continue respecting tile attribution, identification, caching and rate limits; no bulk tile prefetching or scraping.

## Physical-device acceptance — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory at 2026-12-19 08:45 Africa/Cairo:
- `localhost`: Offline.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 765 hours ago; app version 0.3.3.
- No ADB command, installation, app stop or device-setting mutation was attempted.

First-fix latency, 60-second stationary drift, measured walk/run/cycle routes, weak-fix/jump rejection, provider fallback/recovery, map tile/attribution behavior, Location Settings handoff, notification Pause/Resume/Stop, screen-off/background and process-death acceptance remain unrun. No phone/GPS PASS is claimed.

## Google Maps owner gate

Google Cloud project/API enablement, billing state, API-key inventory/create permission and the actual Play App Signing SHA-1 remain unverified. No authorized owner Cloud session was available in this run. No billing was enabled and no key was created. Do not add an unrestricted or placeholder key. Native Maps/Traffic/Transit work remains gated on owner-authorized enablement and a package/SHA-1/API-restricted key.

## Protected scope

No Health/anti-cheat or exercise-catalog files were edited. No release version, workflow, signing, Play track, upload or promotion was changed. No paid infrastructure was enabled.
