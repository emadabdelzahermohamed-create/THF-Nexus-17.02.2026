# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-22)

Observed: 2026-12-22 08:50 Africa/Cairo  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch/base: `agent/codex/fitness-recovery/20261023` / `c123fd9e0907af08dd7d67fa64c45216c7024a03`

## Canonical recovery and requested input

- The requested `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md` returns GitHub 404 on the canonical branch; it is not present at that path.
- Latest canonical GPS report: `GPS_MAP_QUALITY_20261208.md`, blob `b7637e6940794bd16d96b148a39b8086cea64452`.
- Latest canonical recovery checkpoint: `RECOVERY_CURRENT_20261208.md`, blob `0d4cce118a83a3812ab8fa736ffd9bb8d6a72fba`.
- Canonical source base: `c123fd9e0907af08dd7d67fa64c45216c7024a03`.

## GPS freshness semantics — source correction

The 2026-12-08 report says an accepted fix older than 12 seconds is stale, while executable source separates three policies:

- `GpsFixGate.MAX_FIX_AGE_MS = 30_000L`: maximum age for route/distance ingestion.
- `ActivityLocationFallbackPolicy.ACCEPTED_FIX_STALE_TIMEOUT_MS = 12_000L`: triggers framework fallback when no new accepted fix arrives.
- Before this change, `GpsFixPresentationPolicy.MAX_OBSERVED_AGE_MS = 30_000L`: the UI could continue reporting Ready after the documented 12-second no-fix threshold.

This branch aligns the user-facing stale/Ready threshold to the 12-second fallback timeout while deliberately retaining the independent 30-second route-ingestion gate. A 12,000 ms observation remains eligible for Ready; 12,001 ms is Stale. A fix may therefore remain eligible for route ingestion under the 30-second gate without being represented to the user as a current Ready location.

New regression tests cover the 12-second boundary and assert the separation between UI staleness and route-fix acceptance. Exact-head Android CI for this new commit is pending; no PASS is claimed for this change yet.

## GPS distance regression already validated on the parent

PR #356 parent source `c5eee305267472fc83fb3d5542a3dbed8724a01c` separates the reported-speed cap (0.15 m/s) from the combined speed-plus-accuracy bound (0.35 m/s). Its regression requires 10 m of continuous 0.25 m/s walking with 0.10 m/s speed accuracy to be preserved.

- Exact-head Workflow #50746500344: SUCCESS on checkout SHA `c5eee305267472fc83fb3d5542a3dbed8724a01c`; log states `HEAD is now at c5eee30`.
- Product regression 100/100, Source Contract 45/45, Backend regression 29/29.
- Android `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug` and unsigned `:app:bundleRelease` validation: PASS.
- Artifact ID `17413654850`; uploaded ZIP SHA-256 `4fbb68171740a050d93132bbd4a2e4ece9ba15f9f77404d5480cb412a7d400e5`.
- This is QA output with package identity `com.topherofit.thf.pulse.qa`, versionCode 51019; the AAB validation is unsigned and is not a release or Play upload.

## Activity Engine recovery evidence

PR #350 remains separate and Draft.

- Exact PR head `9ec13a099c3330cabfe88a0a0e7234eda632adf5`.
- Workflow #50746354134: SUCCESS; log checks out `9ec13a0` and records `BUILD SUCCESSFUL in 2m 24s`.
- Notification Pause/Resume/Stop restoration, durable-checkpoint Start protection and workout-start restore-before-dispatch are covered by Kotlin unit tests.
- Artifact ID `17414866161`; uploaded ZIP SHA-256 `4c1b1dc4597bdebf71219518a1200bbcd6b966c5d7902a817a201d1959f13d3d`.
- This is QA output with QA package identity 51019 and unsigned AAB validation only. It does not establish physical process-death, screen-off or background acceptance.

## Physical-device QA — BLOCKED_NOT_RUN

One read-only Desktop Commander inventory on 2026-12-22 returned:

- `localhost`: Offline.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 837 hours ago; app version 0.3.3.
- No ADB command, install, app stop or device-setting mutation was attempted.

First-fix latency, 60-second stationary drift, measured walk/run/cycle routes, weak-fix/jump rejection, provider fallback/recovery, tile loading/attribution, notification controls, screen-off/background and process-death remain unrun. No phone or field-GPS PASS is claimed.

## Google Maps owner gate

- Native Maps SDK enablement and Cloud project state are not verified.
- Billing and API-key inventory/create permission are not verified.
- Actual Play App Signing SHA-1 is not available for key restriction.
- No key was created and no billing was enabled.
- Current in-app map remains Leaflet in the local WebView with attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid. Google Native basemaps, Traffic and Transit are not integrated.

## Protected scope

Only GPS policy/test and ReleaseOps evidence are changed in this PR. No Health/anti-cheat, exercise-catalog, release-version, workflow, signing or Play files are changed. No paid infrastructure is enabled.
