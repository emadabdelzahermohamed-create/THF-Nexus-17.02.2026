# TopHeroFit GPS / Activity Engine / Maps Quality — 2026-12-31

## Scope and source of truth

Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
Canonical HEAD at start of this run: `4a81b0747d58d45e63ed3b1373e67b9061457bb3`.

The requested historical path `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261101.md` is not present (GitHub contents API returned 404). The latest available canonical GPS report read at the start of this run is `GPS_MAP_QUALITY_20261228.md` (blob `a3d626309b8a42bb147bde60aafe66bf51091314`); the matching recovery checkpoint is `RECOVERY_CURRENT_20261228.md` (blob `a73756325d97a35e73d8bd28dbd15238679e2ab9`).

## Material Activity Engine / GPS delta

PR #350 remains Draft / HOLD. Its candidate branch is `agent/codex/activity-notification-restore-20261216-r1`.

Candidate HEAD at this checkpoint: `203213ce5f277a9fd1baff789936316b15f9f44f`.  
Canonical base at the time of compare: `4a81b0747d58d45e63ed3b1373e67b9061457bb3`.  
Compare at that time: 6 ahead / 0 behind. Exactly three Activity Engine files are changed:

- `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityRestoreDispatch.kt`
- `fitness-v2/android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt`
- `fitness-v2/android/app/src/test/java/com/topherofit/thf/pulse/ActivityRestoreDispatchTest.kt`

New commits on the candidate after the previously tested head:

- `ffea8a17c7e80609f4ea19d32e7584cb90dbfa55` — add Activity Engine segment-admission policy wrapper.
- `a97282d7f5ced28aee475fbbf3e3090267687b94` — invoke raw segment admission in `ActivityTrackingService.handleLocationChanged` before the existing `GpsFixGate` and distance accumulator.
- `8708f361fdb065e335b0471d02cab1fd5c3490fb` — add initial segment-admission tests.
- `203213ce5f277a9fd1baff789936316b15f9f44f` — add invalid-accuracy and invalid-coordinate admission tests.

The Activity Engine now consumes the existing canonical `ActivityEvidenceAnomalyPolicy.assessSegment` at the raw Location boundary. It passes actual provider labels, OS mock state, horizontal accuracy and monotonic elapsed-realtime. The policy file itself was not edited.

Admission mapping:

- `CREDITABLE` and `NO_MEASURABLE_MOVEMENT`: pass the raw fix to the existing `GpsDistanceAccumulator`. The accumulator remains the sole distance calculator; its stable anchor, multi-fix confirmation and stationary-drift logic remain authoritative. `NO_MEASURABLE_MOVEMENT` is provisional and is not immediately credited.
- `EXCLUDE_SOURCE_CHANGE`, or a missing previous provider label: re-anchor and reset the live accumulator without bridging distance across providers.
- Mock fixes, missing current provider, invalid coordinates, non-monotonic time, long gaps, poor accuracy and implausible segments: reject before route/distance aggregation.

The ActivityRestoreDispatch test file now contains 29 `@Test` methods. Seven new admission cases cover creditable segments, small uncertain movement/slow-walk handoff, mock rejection, provider re-anchor, missing provider labels, non-monotonic/implausible segments, and invalid accuracy/coordinates.

No second distance or reward calculator was added. No Health, anti-cheat-owned, exercise catalog, release, workflow, signing or Play file was edited.

## Exact-head CI status

- Previous exact-head run #52693886971 on `dd7a7dc04756bf6997ce7204ec21863d75f1d736`: SUCCESS. This validates the prior Activity Engine candidate, not the new GPS admission integration.
- Workflow #52919372732 on intermediate head `8708f361fdb065e335b0471d02cab1fd5c3490fb`: still IN_PROGRESS at the last poll; Product/source/backend and Android setup had passed, while the deterministic Android build step was still running.
- Workflow #52919447386 on final candidate HEAD `203213ce5f277a9fd1baff789936316b15f9f44f`: PENDING at the last poll, queued behind the earlier deterministic-build job.

No PASS is claimed for the new final head. No final-head artifact or digest is available yet. Recheck #52919447386 before any merge or physical QA decision.

## GPS / Fused Location baseline

Canonical GPS PR #356 remains merged at `6d352475b3dce0617fc4e3653b5fa281937f250d`; its tested head was `8ebaa3bbd7165c5fe9c1f864729b6cc5bd88afd9`.

Current Activity Engine source still configures Fused Location Provider at HIGH_ACCURACY with 1,000 ms requested/minimum intervals, zero maximum initial age, zero batching delay and a 1 m minimum update distance. Existing `GpsFixGate` and `GpsDistanceAccumulator` remain in the single route/distance path. No physical accuracy claim is made.

## Google Maps SDK — current public documentation and repository evidence

Repository evidence at the canonical branch:

- `fitness-v2/android/app/build.gradle` blob `f36d7aa7c165a6120727b9c1b76ff880f21189f8` declares `play-services-location:21.3.0`; no `play-services-maps` dependency is present.
- `fitness-v2/android/app/src/main/AndroidManifest.xml` blob `0969cdb2f18775f23e0870bf754612a04376895f` contains no `com.google.android.geo.API_KEY` metadata.
- Production package is `com.topherofit.thf.pulse`; QA suffix is `.qa`.
- `PLAY_SUBMISSION_METADATA.md` blob `f367df0a5a7984c764212c824bd383449415d2bc` contains no Play App Signing SHA-1. No owner-provided production SHA-1 is available in this run.
- Current map rendering remains the existing Leaflet/WebView implementation; Native Google Maps has not been integrated.

Fresh official Google documentation checked on 2026-12-31:

- Maps SDK for Android 20.1.0 is the latest release listed on the release-notes page (release date 2026-10-12; page last updated 2026-12-16): https://developers.google.com/maps/documentation/android-sdk/release-notes
- Native map types: NORMAL, SATELLITE, HYBRID and TERRAIN. Traffic and transit layers are exposed through `setTrafficEnabled()` and `setTransitEnabled()`, with actual data availability dependent on the area: https://developers.google.com/maps/documentation/android-sdk/configure-map
- The 20.1.0 color-scheme default is FOLLOW_SYSTEM for normal/terrain maps. Lite mode should be initialized with LIGHT color scheme for compatibility with earlier Google Play services modules.
- Google requires a Cloud project with billing enabled and Maps SDK for Android enabled before use. API-key production restrictions should include the Android package name, SHA-1 signing certificate fingerprint and only the required Maps SDK for Android API: https://developers.google.com/maps/documentation/android-sdk/get-api-key
- The current pricing list marks the Maps SDK SKU with an Unlimited free-usage cap. The Usage and Billing page still describes a pay-as-you-go model and requires billing enabled; separate Dynamic Maps and Dynamic Street View SKUs have their own caps/pricing. No new billing account, paid service or billing change was created: https://developers.google.com/maps/billing-and-pricing/pricing and https://developers.google.com/maps/documentation/android-sdk/usage-and-billing

Cloud owner gate remains unresolved. The last recorded Cloud API-key read attempt returned `apikeys.keys.list — PERMISSION_DENIED`; no current Google Cloud connector/owner permission is available in this run to revalidate or manage keys. No key was created, read, copied into Git, or placed in the app.

## Physical-device QA

Latest read-only Desktop Commander inventory during this run:

- `localhost`: OFFLINE.
- Registered device ID: `1405add5-2d27-4ea5-9362-6cdd2034edf3`.
- Last seen: 1,053 hours.
- Registered app version: 0.3.3.
- ADB was not run. No APK was installed, no app was stopped and no device setting was changed.

The existing blocker is already recorded in Issue #321 comment https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/issues/321#issuecomment-7981770737. No duplicate blocker comment or retry loop was created. Physical GPS, screen-off, process-death, navigation continuity and notification-control acceptance remain `BLOCKED_NOT_RUN`.

## Required next steps

1. Recheck Workflow #52919447386 on exact HEAD `203213ce5f277a9fd1baff789936316b15f9f44f`; inspect all Android tests, lint, APK/AAB validation and artifact digest.
2. Keep PR #350 Draft / HOLD until exact-head CI and safe physical-device acceptance are complete.
3. When the device host returns online, perform only the approved read-only/QA install and same-session lifecycle checks; do not mutate user data or Play state.
4. When owner Cloud access and the real Play App Signing SHA-1 are available, verify Maps SDK enablement and provision a package/SHA-1-restricted key through a secret channel. Do not create billing or paid services.
5. Then integrate Native Maps SDK 20.1.0 and test real map types/layers. Until then, do not claim Google Maps integration.
