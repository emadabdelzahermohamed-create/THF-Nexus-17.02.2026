# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-03)

Canonical application head: `195cc7838d7b6fceabc74772b3f3ef1875e47edc`.
Canonical branch: `agent/codex/fitness-recovery/20261023`.

## Canonical map stack

- Leaflet map rendering.
- OpenStreetMap street layer.
- OpenTopoMap terrain layer.
- EOX Sentinel-2 imagery.
- Truthful Location ready / Tracking paused UI.
- GPS admission accepts only fixes meeting the canonical accuracy/freshness policy.
- Distance credit remains exclusively in `GpsDistanceAccumulator`.

No Google Maps SDK, archived Google Maps Rx, Maps billing dependency or Maps API key is required for the current open-source stack.

## New GPS admission hardening — PR #326

- Tested source: `e7a82fbc90e7a942f67eb8d935206bd735f32c05`.
- Exact-head CI: [47049744670](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/47049744670) — SUCCESS.
- Merge: `628316b30b13a3ec6bd6b3ff5135d2f7e2df3080`.
- Files: `GpsFixGate.kt`, `GpsFixGateTest.kt`.
- Regressions: malformed NaN previous coordinates, mock previous anchors, and mock previous anchors during provider transition.
- Policy now validates every fresh previous anchor for non-mock provenance, finite in-range coordinates, and positive finite horizontal accuracy before using it as a displacement/speed reference.

This is source-policy hardening only. It is not a measurement of real-world GPS accuracy, stationary drift, route distance or device behavior.

## PR #284 — framework provider fallback watchdog

<https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284>

- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Current PR head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Current PR base SHA: `f596bcf722d5fac810538907ad6180999774bfc3`.
- Compared with canonical application head `195cc7838d7b6fceabc74772b3f3ef1875e47edc`: 19 ahead / 230 behind; diverged; 13 changed files.
- Exact-head CI for current PR head: NONE.
- Historical run [42694452852](https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/actions/runs/42694452852) passed only on SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; artifact 13707718861 is no longer listed.
- Current PR is Draft and not mergeable.

The PR includes older `app.js` status/metric copy, `ActivityTrackingService.kt` provider lifecycle changes, MainActivity bridge changes, location fallback policy/tests, presentation policy, and historical docs. Those files overlap canonical GPS/activity work and PR #93 ownership. Do not merge or cherry-pick the PR wholesale.

The only plausible unique delta is an explicit Android Location Settings bridge/button when device-wide location is off. It is blocked by PR #93's MainActivity/Manifest lease. Once released, extract the smallest independent change, rebase it on canonical head, run exact-head CI and physical P0.

## Physical GPS P0 — NOT RUN

Samsung SM-A217F is not currently reachable through Desktop Commander. Current phone state is UNKNOWN; no device mutation was made.

Required acceptance:
- stationary walk/run/cycle drift and false movement rejection;
- reference walk/run/cycle route distances and speed/pace sanity;
- GPS/network provider transitions and loss/recovery;
- precise/approximate permission changes and device-wide location off/on;
- screen-off/background tracking and persistent notification;
- Pause/Resume/Finish and process-death recovery;
- map tiles/cache, settings bridge, crash/ANR/logcat.

Do not claim GPS P0 PASS until these checks are executed on the target device with recorded evidence.

## Separate route-sync gap

Finished GPS routes remain in WebView localStorage. No authenticated backend route-sync endpoint or table has been verified. The local 1-second map refresh is presentation only and is not cloud synchronization.

After physical GPS acceptance, inspect the existing account/backend contracts and design opt-in route backup with explicit location consent, user-visible retention and deletion semantics, and no precise-location upload by default. Do not implement or claim cloud sync before those contracts and tests exist.
