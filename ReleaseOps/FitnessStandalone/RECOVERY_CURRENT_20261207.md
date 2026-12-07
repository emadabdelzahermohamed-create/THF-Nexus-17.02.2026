# TopHeroFit — Canonical Recovery Checkpoint (2026-12-07)

Observed: 2026-12-07 17:44:41Z (19:44:41 Africa/Cairo)  
Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Canonical branch: `agent/codex/fitness-recovery/20261023`  
Canonical application source head: `ba25de9bb33ab97d6ca4382285038542786a4fdc`  
ReleaseOps / Play-probe trigger commit: `f97b3872fbba12deb74d2e7dcfc1dca459478ceb`

## Exact-head integrations completed today

### PR #335 — truthful current GPS accuracy display

- Tested head: `a7d5ef9be6360676891692354456146a0aef692e`
- Exact-head candidate CI: [47766727352](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47766727352) — SUCCESS.
- Merge SHA: `d9a0db127b39082d6f6a2fa3f95071f85a108813`.
- Tested and merged tree: `90b7d32534c94c37bf8a9aa4b29c33cd9c9f3def` — identical.
- Only `app.js` and `test_gps_fused_location_contract.py` changed.
- Numeric GPS accuracy and the adjacent ±Xm label now appear only for a ready, unpaused, finite, positive accepted fix; stale, filtered, acquiring, paused, permission-denied and location-off states show an em dash.
- This corrects stale UI presentation only; it does not improve measured GPS accuracy or establish physical GPS PASS.

### PR #336 — fail-closed Health Connect pagination

- Rebased exact tested head: `ea6e736a7ebb7cdca77d07dfd9d8cceb02e6a362`, parented on #335 merge `d9a0db127b39082d6f6a2fa3f95071f85a108813`.
- Exact-head candidate CI: [47881349262](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47881349262) — SUCCESS.
- Jobs: changed-app SUCCESS; deterministic-build SUCCESS; competition-backend SKIPPED.
- Product/source-contract/backend regression step: SUCCESS. Android API 36 setup: SUCCESS. Android unit report: 401 tests, 0 failures, 0 ignored. Lint, assembleDebug and bundleRelease: SUCCESS.
- Candidate artifact ID: `16087686589`; independently rehashed ZIP SHA-256: `7c8d49789a8a691316ccf1f2759d68460163cd0ba8c193ea1d7431f1f3284ec2`.
- Embedded QA APK SHA-256: `d25ceab7de91ab2fab873488c5cad36b70110c0e9d933805b00eabec930b345e`.
- Validation AAB SHA-256: `e9ac7651d598d76fc40c78a998c902d56cf38f30cc1aecbf9de220610f3baad2`; independent `jarsigner -verify` reports **jar is unsigned**.
- Candidate identity remains QA versionCode 51019 / versionName `5.0.0-v2-alpha19-debug`; this is not a release AAB and does not allocate 51020.
- Merge SHA: `ba25de9bb33ab97d6ca4382285038542786a4fdc`; merged tree `8cd259c175d8846613c65fa7a617c0a767fed23e` exactly matches the tested head tree.
- Repeated or empty opaque Health Connect continuation tokens now fail the complete read before the returned page is appended; partial totals are not returned as a successful snapshot.

### Canonical push after both integrations

- [Run 47882274031](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47882274031) on merge SHA `ba25de9bb33ab97d6ca4382285038542786a4fdc`: SUCCESS.
- changed-app SUCCESS; deterministic-build SKIPPED; competition-backend SKIPPED.
- The exact-head PR #336 deterministic build above validates the final application tree; the canonical push run alone is not treated as a combined Android build.

## Fresh Google Play readback — 2026-12-07

- Read-only probe: [47882341710](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47882341710) — SUCCESS, completed 17:44:41Z.
- Probe trigger head: `f97b3872fbba12deb74d2e7dcfc1dca459478ceb`.
- Artifact ID: `16087253011`.
- Independently rehashed ZIP SHA-256: `43165e6063c99616582e61cc661f42f835d7ef37639d2dfbdf338b1319cf7111`.
- Independently rehashed embedded JSON SHA-256: `09e7a346e5e1c893d4328a0894d03c0071e7319bf33516f0423d20105d8f4d63`.
- Package: `com.topherofit.thf.pulse`; support email: `TopHeroFit@gmail.com`.
- Internal: versionCode 51019, Completed.
- Alpha: versionCode 51007, Draft.
- No Production release was returned in the track list.
- `uploadAttempted=false`; `commitAttempted=false`. A temporary empty edit was created and deleted to perform the read; no listing, track, version, upload or commit mutation occurred.
- Arabic and English listing titles/descriptions remain unchanged. Derived calories/fitness metrics are described as estimates, and GPS quality as device/location/environment dependent.

## Current PRs, ownership and holds

- **#284 — Draft / HOLD:** head `274155eafdfff381009ef5814a621f32b225f1a8`; base `f596bcf722d5fac810538907ad6180999774bfc3`; 19 ahead / 270 behind and diverged from canonical application source; 13 changed files. Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) validates only old SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; artifacts unavailable. No exact-head CI exists for the live PR head. Do not merge or cherry-pick wholesale.
- **#93 — Draft / HOLD:** head `1cc08cef7dae7f432275fd23960f4390a49db14c`; base `a2000151de09adaf4344e8d2626b14cc0140aa0e`; 2 ahead / 573 behind and diverged. Owns `MainActivity.kt`, `AndroidManifest.xml`, optional Health Services/settings bridge, strings and source-contract tests. No exact-head CI. Rebase/reconcile before any native bridge extraction.
- **#118 — Open:** physical P0 evidence tooling; 2 ahead / 444 behind canonical and diverged. Device unavailable, so no physical evidence produced.
- **#216/#217 — Draft stacked workout-resume pair:** do not merge #216 alone; both need current-base reconciliation and exact-head CI.
- **#321 — Open:** physical process-death, acknowledgement retry, duplicate delivery, Stop-source and history-clear acceptance after merged #324. Keep open until device evidence exists.
- #335 and #336 are merged; their tested trees match their merge trees.

## Device and physical acceptance

- Desktop Commander device `localhost`: Offline; last seen 487 hours ago.
- No ADB-visible SM-A217F. Device state is UNKNOWN.
- Physical GPS/session/Health P0: **BLOCKED_NOT_RUN**. No install, app launch, Stop, session action, setting mutation or activity-data read was attempted.
- Last recorded device observation was device-wide `location_mode=0` on 2026-11-01; it was not re-read on this checkpoint.
- No GPS first-fix, stationary-drift, measured walk/run/cycle, provider-transition, screen-off/background, notification, pause/resume or process-death PASS is claimed.

## Release gates

- Owner Google Play/API write prerequisites: NOT_VERIFIED.
- GCP signing-key access: NOT_VERIFIED.
- Exact final application tree Android CI: PASS via #336 exact-head run and identical merged tree.
- Physical GPS/session/Health P0: BLOCKED_NOT_RUN.
- Next versionCode 51020: **UNALLOCATED**.
- Signed release AAB for current source: NONE.
- Production policy/privacy/Data Safety: NOT_CLEARED.
- Authenticated opt-in route sync: NOT_IMPLEMENTED.
- Completed GPS route history remains in WebView localStorage; no authenticated backend route-sync path is verified. Do not upload precise location by default.

## Next execution order

1. Restore the authorized Desktop Commander connection; perform read-only device and session discovery before any device action.
2. Run physical GPS and session P0 on the exact candidate, preserving any existing live session.
3. Rebase/reconcile #93; preserve least-privilege Health scopes and run exact-head CI before merging.
4. After #93 releases native ownership, extract only the minimal Location Settings bridge/button and distinct TopHeroFit User-Agent from #284 onto a fresh canonical base; run exact-head CI and physical P0.
5. After GPS validation, inspect account/backend contracts for opt-in authenticated route backup with explicit location consent, retention and deletion semantics.
6. Run competition-backend tests and connect anomaly evidence policy before authorizing leaderboards or rewards.
7. Allocate 51020 and sign/upload only after owner API/key prerequisites, exact final-head Android CI and physical P0 all pass. Production additionally requires policy/privacy and Data Safety clearance.
