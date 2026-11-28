# TopHeroFit — GPS / Map Quality Checkpoint

**Observed:** 2026-11-28T17:24:48Z  
**Canonical branch:** agent/codex/fitness-recovery/20261023  
**Canonical application head:** 152187d67de6a1e8f267f6e9b15145b34f1f2009

## Current canonical GPS/activity engine

PR #316 is merged at 152187d67de6a1e8f267f6e9b15145b34f1f2009. It was rebased onto the merged Health provenance guard #317 and passed exact-head CI on the combined source head afe98fbeee504ff9c94f6f0f50aed63777c95d69 before merge.

- Workflow 46169901306: SUCCESS on exact source SHA afe98fbeee504ff9c94f6f0f50aed63777c95d69.
- Product 84/84; Source Contract 42/42; Backend 29/29; Android Unit 365/365; failures 0; ignored 0.
- Android API 36 / Kotlin / Gradle / debug APK / unsigned AAB validation PASS; Gradle BUILD SUCCESSFUL in 2m 21s.
- Lint: 0 errors, 13 warnings, 1 hint.
- Artifact 15272889135 ZIP SHA-256 6ccbd7b0a180a17032c313858211980e7f8deda74968b490fa90c4efddecf3ec, independently downloaded and rehashed.
- Embedded SOURCE_SHA matches afe98fbeee504ff9c94f6f0f50aed63777c95d69.
- QA APK SHA-256 61c2e72d97df1c72c3d8eda9f6fa2fb4d3aef6b86d8aca38ccdee97226895fea.
- Unsigned AAB SHA-256 57d6252231c3a9ba13ad280d69bd44e76cfb248d4f2bb686f289d375e125cafc; jarsigner confirms unsigned.
- QA package com.topherofit.thf.pulse.qa, versionCode 51019; no production version allocation or Play upload.

### GPS source behaviour

- Fused/framework provider arbitration with monotonic cross-provider transition validation.
- Permission revoke/downgrade cleanup and same-session Fused re-registration after permission returns.
- Optional API 26+ speed-accuracy evidence and conservative provider-confirmed stationary re-anchoring.
- 30-second consecutive-fix continuity cap and 120-second stable movement-anchor lifetime.
- Distance credit remains owned only by GpsDistanceAccumulator; GpsFixGate is the admission gate.
- Android 14+ foreground-service type selection uses LOCATION only when app location permission and system-wide location are enabled; HEALTH is used when Activity Recognition is available; otherwise a new foreground start is refused.
- Recoverable OS promotion denials (SecurityException and API 31+ ForegroundServiceStartNotAllowedException) return a blocked-start result. Unexpected invalid-type/programming failures remain visible.
- A failed process-death restore preserves the durable checkpoint for a later eligible retry.

CI is not physical GPS accuracy, screen-off, background, notification, or process-death device evidence.

## PR #284 — open-source map/settings fallback

- Current head 274155eafdfff381009ef5814a621f32b225f1a8; 19 ahead / 189 behind canonical; diverged; 13 files.
- Historical run 42694452852 validates only historical SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee. No exact-head CI exists for current #284 head. Historical artifact 13707718861 is no longer returned.
- Current MainActivity is 1,146 lines; blob SHA-1 9d92bc47dfe317e1739b1d952f22ac00b10c00f6. motionSnapshot() and openLocationSettings() are present. This is source-integrity evidence only.
- app.js blob SHA-1 4dc443a4d24a84b88e2256338e17d8000a2c93a8; the location-settings button calls the native bridge.
- #284 overlaps merged #316 ActivityTrackingService / GPS policy, #93 MainActivity/Manifest, and #216/#224 app.js/index.html. Keep Draft; no wholesale merge or shared-hunk cherry-pick.
- Extract a map/settings-only delta only after the remaining shared owners release files, then exact-head CI and physical map/location P0.

## Map stack

- Leaflet in Android WebView.
- OpenStreetMap-derived raster base; OpenTopoMap and EOX Sentinel-2 optional.
- No Google Maps SDK/Rx, billing, key or Google basemap for this stack.
- HTTP tile cache headers are respected. This is not offline tile-pack storage, bulk prefetch or guaranteed offline map.
- Respect attribution, caching and rate limits for each provider.

## Metric / anti-cheat boundary

- GpsFixGate: signal admission.
- GpsDistanceAccumulator: sole distance-credit path.
- Display smoothing must not alter distance, pace, speed or rewards.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains tested but unwired; do not add a second per-fix gate without a unified false-positive policy.
- GPS reward eligibility remains false; no THF GPS payouts are authorized.

## Physical P0 — BLOCKED_NOT_RUN

Desktop Commander localhost is Offline; last seen about 271 hours before the 2026-11-28 check. SM-A217F app/session state is UNKNOWN. No ADB or phone mutation occurred.

Required:
1. Stationary 60-second drift test.
2. Measured walking, running and cycling routes against known distances.
3. Precise/approximate permission downgrade, revoke and regrant.
4. First-fix latency, accuracy, provider changes and map marker truthfulness.
5. In-app navigation and screen-off/background tracking.
6. Persistent notification Pause/Resume/Finish.
7. Process-death restore without crediting stopped time.
8. Crash, ANR and Logcat inspection.

## Separate route-sync gap

Finished GPS routes remain in WebView localStorage. No authenticated route-sync endpoint/table or precise-location upload is verified. After #284 is validated, inspect the existing account/backend contract and design explicit opt-in consent, retention/deletion and no precise-location upload by default. One-second local map refresh is not route sync.
