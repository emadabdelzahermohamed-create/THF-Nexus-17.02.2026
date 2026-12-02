# TopHeroFit — GPS / Maps Quality Checkpoint (2026-12-02)

Canonical application head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
Canonical branch: `agent/codex/fitness-recovery/20261023`.

## Canonical map already present

- Leaflet map rendering.
- OpenStreetMap street layer.
- OpenTopoMap terrain layer.
- EOX Sentinel-2 satellite imagery.
- Truthful Location ready / Tracking paused status.
- Accepted-accuracy guard before a GPS fix contributes to distance.
- Current local map refresh is a presentation loop; it is not cloud route synchronization.

No Google Maps SDK, archived Google Maps Rx, billing dependency or API key is required for the current open-source stack.

## PR #284 status

- PR: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/284
- Branch: `agent/codex/gps-open-source-stack-20261109`.
- Current head: `274155eafdfff381009ef5814a621f32b225f1a8`.
- Canonical head: `218c9c78cdc17e9b4c622fe9f0204be6c93a7b05`.
- Compare: 19 ahead / 219 behind; diverged; 13 changed files.
- Exact-head CI on current PR head: NONE.
- Historical run 42694452852 passed only on SHA `3fcbe6acbb4dc660284c74c8392818996e1de7ee`; artifact 13707718861 is no longer listed.
- PR remains Draft and must not be merged.

## Overlap / lease decision

- app.js old status/metric copy conflicts with canonical truthfulness and must not be restored.
- ActivityTrackingService/provider lifecycle overlaps the merged GPS/activity engine #316 and Finish durability #318/#322/#324.
- MainActivity.kt and AndroidManifest.xml are still owned by Draft PR #93 (Health services/settings bridge).
- WebView activity-history code now includes the merged two-phase finish acknowledgement in #324; do not overwrite it with the older #284 version.
- The only candidate unique delta is an explicit Android Location Settings bridge/button when device-wide location is off. Extract it as a minimal new handoff only after #93 releases MainActivity/Manifest.

## Physical GPS status

Samsung SM-A217F is not currently reachable. Desktop Commander reports localhost Offline, last seen 368 hours ago. The last historical device note reported app fine/coarse permission grants and device-wide `location_mode=0`; that observation is not current and no device setting has been changed in this run.

Do not claim GPS P0 PASS. Still required: stationary drift, reference walk/run/cycle distances, approximate/precise permission changes, screen-off tracking, pause/resume, process-death recovery, notification state, map tiles/settings behavior and crash/ANR/logcat.

## Separate route-sync gap

Completed GPS route history is still stored in WebView localStorage. No authenticated backend route-sync path has been verified. After GPS behavior is validated, inspect existing account/backend contracts and design opt-in backup with explicit location consent, retention/deletion semantics and no precise-location upload by default. Do not conflate it with 1-second local map refresh.
