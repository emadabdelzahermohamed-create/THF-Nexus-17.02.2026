# TopHeroFit — Canonical Recovery Checkpoint (2026-12-08)

Observed: 2026-12-08T17:23:11Z  
Repository: emadabdelzahermohamed-create/THF-Nexus-17.02.2026  
Canonical branch: agent/codex/fitness-recovery/20261023  
Canonical application source head: 2df201bfce44ce08eb6c7d0c988006483c30e5e5  
Canonical application tree: f5f9b8304931052ba3b6c40c28645cee65c0367b  
ReleaseOps parent before this checkpoint: d7fd5b2ea499d3c38fc6ccd52ceada9fd517c436

## Exact-head integrations completed

### PR #337 — require a current accepted GPS fix before reporting Ready

- Tested source head: ad495f98e886ee7892da5d5f4870712e62a9e973.
- Exact-head Android CI: run 48002412407 — SUCCESS; changed-app and deterministic-build succeeded; competition-backend was skipped.
- Merge SHA: 4b6d0cfd1cc790e39404555f473fc3db3a130823.
- Tested tree and merge tree: 8fe69d7e24829d953e98649a970d304ad3a78802 — identical.
- Scope: GpsFixPresentationPolicy.kt and its unit test only.
- The accepted monotonic timestamp must be current under GpsFixGate.isFreshElapsedTime; future-dated or older-than-observation accepted timestamps remain filtered. This is a presentation-state guard, not a sensor-accuracy improvement.

### PR #339 — separate Health Connect read and write consent launchers

- Rebased test-only source head: c8b1d34b3d878ec429a2f9ea186a4f77ae37bc76, parented on #337 merge 4b6d0cfd1cc790e39404555f473fc3db3a130823.
- Exact-head Android CI: run 48116650022 — SUCCESS; changed-app and deterministic-build succeeded; competition-backend was skipped.
- Regression suites in the run: Product 90/90, source-contract 45/45, backend 29/29. Android testDebugUnitTest, lintDebug, assembleDebug and bundleRelease succeeded.
- Candidate artifact: 16194231276.
- Candidate ZIP SHA-256: 357f4be269cbfe646d603dbe8acb065b776f02acaaedf9cf3ce2a61010d54189.
- QA APK SHA-256: 8c6cc8b299c2caad63a213d352398666641158529d5902efba8891554da0a8e0.
- Validation AAB SHA-256: d93a71f2c1116336aa9d3da82cd01d53e74ae40de00acf3c643619e70db9e0e6.
- Independent artifact download and rehash confirmed the ZIP, APK and AAB hashes. jarsigner reports “jar is unsigned”.
- QA package identity: com.topherofit.thf.pulse.qa, versionCode 51019, versionName 5.0.0-v2-alpha19-debug. This is validation output only, not a release AAB.
- Merge SHA: 2df201bfce44ce08eb6c7d0c988006483c30e5e5.
- Tested tree and merge tree: f5f9b8304931052ba3b6c40c28645cee65c0367b — identical.
- PR #338 was closed as superseded after this rebased PR merged. The test adds no runtime Health behavior or permission scope.

### Canonical push after both integrations

- Run 48117433632 on merge SHA 2df201bfce44ce08eb6c7d0c988006483c30e5e5 — SUCCESS.
- changed-app succeeded; deterministic-build and competition-backend were skipped by the canonical push guard. The exact-head PR #339 run above is the Android candidate build evidence for the final application tree.

## Fresh Google Play readback — 2026-12-08

- Existing read-only publication probe rerun: run 47882341710, attempt 2 — SUCCESS, completed 2026-12-08T17:23:11Z.
- Job: probe, job ID 147659015362.
- Artifact ID: 16194017420.
- Independently downloaded ZIP SHA-256: 7b3e6a6f46271a6a05b822019692bd266a3694d91358fa8c5ebfd73e27fe0e01.
- Independently downloaded embedded JSON SHA-256: 09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8d4f63.
- Package: com.topherofit.thf.pulse. Support email: TopHeroFit@gmail.com.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- Production: not listed in the returned tracks.
- uploadAttempted=false; commitAttempted=false. The probe created and deleted a temporary empty edit; no listing, track, version, upload or commit mutation occurred.
- Arabic and English listing titles/descriptions remain unchanged. The description states that derived calories/fitness values are estimates and GPS quality depends on device, location and surroundings.

## GPS and map current truth

- Map: Leaflet in the local WebView; attributed OpenStreetMap streets, OpenTopoMap terrain and EOX Sentinel-2 cloudless 2016 satellite/hybrid.
- Location: Fused HIGH_ACCURACY is preferred. The accepted-fix watchdog is 8 seconds; an accepted fix older than 12 seconds is stale. A silent GPS framework provider gets a bounded 12-second opportunity before NETWORK fallback when coarse permission is available. Only one framework provider is active; Fused remains a guarded recovery candidate.
- Distance is derived from accepted route fixes through GpsDistanceAccumulator. Display smoothing is never a metric, pace, calorie or reward source.
- PR #335's current-accepted-accuracy UI is merged. PR #337 adds the independent current/future timestamp guard.
- Pause/Resume and the paused activity label are present in the current WebView UI through displayLocationState. Physical pause/resume remains unverified.
- The activity Location Settings button and MainActivity openLocationSettings bridge are still absent from canonical source.
- Current WebView User-Agent appends TopHeroFit/version to the default WebView User-Agent. PR #284 proposes a dedicated TopHeroFit/version Android/contact string; provider-side request acceptance has not been tested.

## Current PRs, ownership and leases

- #284 — Draft / HOLD; head 274155eafdfff381009ef5814a621f32b225f1a8; base f596bcf722d5fac810538907ad6180999774bfc3; 19 ahead / 280 behind the current application head; 13 changed files. No CI exists for the current head. Historical run 42694452852 validates only old SHA 3fcbe6acbb4dc660284c74c8392818996e1de7ee and has no artifacts. Run 42694199295 failed its source-contract test because MainActivity.kt was truncated at the API read limit and motionSnapshot was not present in the truncated content. The current #284 MainActivity blob 9d92bc47dfe317e1739b1d952f22ac00b10c00f6 was re-read at lines 995–1015 and contains motionSnapshot. Keep #284 Draft; do not merge or cherry-pick wholesale.
- #93 — Draft / HOLD; head 1cc08cef7dae7f432275fd23960f4390a49db14c; 2 ahead / 583 behind current application head. It owns MainActivity.kt, AndroidManifest.xml, Health Services/settings bridge, strings and source-contract tests. No current exact-head CI.
- #118 — Open physical P0 evidence tooling; head 1dee6b430ac63a344d1ca5bd2b8fd5901dd84d46; 2 ahead / 454 behind. No connected device.
- #216/#217 — Draft stacked unfinished-workout resume and stale-session preservation; do not merge separately.
- #224 — Draft/deferred offline demo autoplay; overlaps app.js/index.html and has no current exact-head CI or physical offline-media acceptance.
- #248 — Draft/deferred display-only route smoothing; never a metric source; no current exact-head CI.
- #160 — Draft exercise-catalog Arabic cleanup; outside the current GPS/release gate.
- #321 — Open physical process-death, acknowledgement retry, duplicate delivery, Stop-source and history-clear acceptance issue.
- #337 and #339 are merged with tested trees identical to merge trees. #338 is closed as superseded.

## Session persistence, Health, anti-cheat and competitions

- Finished activity durability remains the merged #324 two-phase native-pending/WebView-durable-write/acknowledgement flow. Issue #321 remains open until physical process-death and retry cases pass.
- Health Connect has five canonical permissions and four read families: STEPS, EXERCISE_SESSIONS, DISTANCE and ACTIVE_CALORIES. #334's swimming source-label allowlist and #336's fail-closed page-token guard are merged. #339 now protects separation of read and write consent launchers; it changes tests only.
- Heart-rate reader is not implemented. Hardware attestation is not verified. ActivityEvidenceAnomalyPolicy exists but is not wired into the activity engine. GPS rewards and payouts remain disabled.
- The 29-test backend regression suite passed in #339's changed-app job and includes competition contract tests. The separate competition-backend workflow job was skipped; this does not authorize production leaderboards, rewards or payouts.

## Separate GPS route-sync gap

Completed GPS route history is stored in WebView localStorage. No authenticated backend route-sync path is verified. This remains separate from the 1-second local GPS-to-map refresh. After #284 is validated, inspect the account/backend contracts and design opt-in authenticated backup with explicit location consent, retention/deletion semantics and no precise-location upload by default. No route upload is implemented or claimed.

## Physical device and release gates

- Desktop Commander localhost is Offline, last seen 511 hours ago. No ADB-visible Samsung SM-A217F; device state is UNKNOWN.
- Last recorded device-wide location_mode was 0 on 2026-11-01; it has not been re-read. No device setting was changed.
- Physical GPS/session/Health P0 is BLOCKED_NOT_RUN. No first-fix, stationary-drift, measured-route, background/screen-off, notification, pause/resume or process-death PASS is claimed.
- Owner Google Play API prerequisites for a release upload: NOT_VERIFIED. GCP signing-key access: NOT_VERIFIED.
- Next versionCode 51020: UNALLOCATED. Do not allocate until owner API/key prerequisites, exact final-head Android CI and physical P0 pass.
- Signed release AAB: NONE. Production policy/privacy/Data Safety: NOT_CLEARED. Authenticated opt-in route sync: NOT_IMPLEMENTED.

## Next execution order

1. Restore the authorized Desktop Commander/ADB connection; perform read-only device and session discovery first.
2. Run physical GPS P0 on the exact candidate, including first-fix, stationary drift, measured walk/run/cycle, provider fallback/recovery, tile loading, Location Settings handoff, pause/resume, notification, screen-off/background and process-death.
3. Rebase/reconcile #93 and release MainActivity/Manifest ownership before extracting only the minimal Location Settings bridge/button and dedicated User-Agent delta from #284.
4. After #284 validation, inspect account/backend contracts for opt-in route backup.
5. Wire and test activity anomaly evidence before enabling GPS rewards; run the dedicated competition-backend job before any leaderboard/reward authorization.
6. Allocate 51020 and sign/upload only after owner API/key, exact final-head CI and physical P0 gates pass. Production additionally requires policy/privacy and Data Safety clearance.
