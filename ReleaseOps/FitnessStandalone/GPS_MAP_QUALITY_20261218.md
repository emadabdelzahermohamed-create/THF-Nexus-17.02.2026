# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-18)

Observed: 2026-12-18 08:15 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: `agent/codex/fitness-recovery/20261023`

## Source recovery

- Requested `GPS_MAP_QUALITY_20261101.md` is absent from the canonical ReleaseOps directory.
- Latest canonical GPS report verified: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint verified: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.
- Canonical branch head at rebase: `c123fd9e0907af08dd7d67fa64c45216c7024a03`, tree `2469e2c7c18ea4a790b66fd628fa86e405782512`. It includes the subsequent offline motion-manifest integrity test merge; no exercise catalog file is changed by this Activity Engine handoff.
- Code rebase commit for this handoff: `92a8674801e96d4e1818e9d0a6a8d6afc3ce37e4`. The final PR head is recorded in PR #350 metadata.

## GPS acquisition and acceptance contract — source-level only

- Fused Location Provider remains preferred with HIGH_ACCURACY and a 1-second request cadence.
- Fused first-fix watchdog: 8 seconds before a permission-authorized framework fallback may register.
- Accepted-fix age gate: 30 seconds (`GpsFixGate.MAX_FIX_AGE_MS`); presentation observation-age gate: 30 seconds (`GpsFixPresentationPolicy.MAX_OBSERVED_AGE_MS`).
- The 12-second `ACCEPTED_FIX_STALE_TIMEOUT_MS` is a no-new-accepted-fix fallback trigger, not the maximum accepted-fix age. A silent GPS framework provider has a separate bounded 12-second opportunity before NETWORK fallback when coarse permission is available.
- Mock, invalid-coordinate, non-finite, stale, out-of-order and out-of-envelope fixes are rejected. Current horizontal-accuracy envelopes are 25 m for walk/run and 40 m for cycling; speed limits remain mode-specific.
- Distance credit comes only from accepted route fixes. Any route smoothing remains presentation-only and cannot feed distance, pace, calories or rewards.
- Merged PR #348 adds a speed-only stationary fallback when speed accuracy is missing/invalid: at least three fixes spanning six seconds at or below 0.15 m/s. Its regression preserves 10 m of 0.25 m/s walking and rejects 0.05 m/s drift.
- These are source/test contracts, not field measurements. First-fix latency, stationary drift, measured-route error and provider transitions remain unverified on the target phone.

## Current map stack

- Leaflet in the local Android WebView.
- Attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid.
- No native Google Maps SDK, Google basemap types, Traffic/Transit overlays or restricted Google key are integrated.
- Continue respecting tile attribution, identification, caching and rate limits; no bulk tile prefetching or scraping.

## Activity notification process-death recovery — PR #350

- Previous exact PR head: `1c990666ee5ba14299e1df2065083dbcd9f6bd31`.
- Exact-head Workflow #49991476022 completed SUCCESS on that exact SHA. Its deterministic-build job ran Product/Source/Backend regression, Android API 36 setup, `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` and `:app:bundleRelease`; Gradle reported `BUILD SUCCESSFUL in 2m 33s`.
- Previous validation artifact: ID `17087741369`, 63,130,843 bytes, ZIP digest `sha256:6061bff10021bafbe1036735d0ab6ccb1f2b8a575c5dfc9897470670ee7ec228`. This is QA APK identity 51019 plus unsigned AAB validation only; it is not a signed release candidate.
- Canonical advanced from the PR's prior base `ac3da168a73bdef5d4778a690771e1470197a580` to `c123fd9e0907af08dd7d67fa64c45216c7024a03` (one additional canonical commit). The PR is rebased onto the new head; its new exact-head Android CI must pass before merge.
- This handoff makes the checkpoint-restore decision itself callback-testable: a notification Pause/Resume/Stop may dispatch only when no live activity exists, a durable checkpoint is present, and the restore callback succeeds. Restore failure blocks dispatch. Already-live, missing-checkpoint and unrelated actions bypass the restore callback.
- Source commit: `92a8674801e96d4e1818e9d0a6a8d6afc3ce37e4`. Three Activity Engine files only; no Health, anti-cheat, exercise-catalog or release-owned files.

## Physical-device acceptance — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory at 2026-12-18 08:15 Africa/Cairo:
- `localhost`: Offline.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 740 hours ago; app version 0.3.3.
- No ADB command, installation, app stop or device-setting mutation was attempted.

First-fix latency, 60-second stationary drift, measured walk/run/cycle routes, weak-fix/jump rejection, provider fallback/recovery, map tile/attribution behavior, Location Settings handoff, notification Pause/Resume/Stop, screen-off/background and process-death acceptance remain unrun. No phone/GPS PASS is claimed.

## Google Maps owner gate

Google Cloud project/API enablement, billing state, API-key inventory/create permission and the actual Play App Signing SHA-1 remain unverified. No authorized owner Cloud session was available in this run. No billing was enabled and no key was created. Do not add an unrestricted or placeholder key. Native Maps/Traffic/Transit work remains gated on owner-authorized enablement and a package/SHA-1/API-restricted key.

## Protected scope

No Health/anti-cheat or exercise-catalog files were edited. No release version, workflow, signing, Play track, upload or promotion was changed. No paid infrastructure was enabled.
