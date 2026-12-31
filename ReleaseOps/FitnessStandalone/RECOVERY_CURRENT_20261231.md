# TopHeroFit canonical recovery checkpoint — 2026-12-31

## Canonical source

Repository: `emadabdelzahermohamed-create/THF-Nexus-17.02.2026`  
Branch: `agent/codex/fitness-recovery/20261023`  
Canonical HEAD at start of this checkpoint: `4a81b0747d58d45e63ed3b1373e67b9061457bb3`.

The requested `GPS_MAP_QUALITY_20261101.md` path is absent. Use the newest available GPS report:

- `ReleaseOps/FitnessStandalone/GPS_MAP_QUALITY_20261231.md`
- Previous report: `GPS_MAP_QUALITY_20261228.md` (blob `a3d626309b8a42bb147bde60aafe66bf51091314`)
- Previous recovery checkpoint: `RECOVERY_CURRENT_20261228.md` (blob `a73756325d97a35e73d8bd28dbd15238679e2ab9`)

## Current Activity Engine candidate

PR #350: https://github.com/emadabdelzahermohamed-create/THF-Nexus-17.02.2026/pull/350  
Branch: `agent/codex/activity-notification-restore-20261216-r1`  
Candidate HEAD: `203213ce5f277a9fd1baff789936316b15f9f44f`  
Base at last compare: `4a81b0747d58d45e63ed3b1373e67b9061457bb3`  
Compare at last check: 6 ahead / 0 behind. Exactly three Activity Engine files changed.

The new Activity Engine GPS admission integration calls the existing `ActivityEvidenceAnomalyPolicy.assessSegment` before `GpsFixGate` and the single `GpsDistanceAccumulator`. Source changes re-anchor without bridging. Mock/missing-current-source/invalid-coordinate/non-monotonic/long-gap/poor-accuracy/implausible segments reject. `NO_MEASURABLE_MOVEMENT` remains provisional and is handed to the existing stable-anchor accumulator; no second distance/reward calculator is introduced.

Candidate commits added after the previous tested head:

- `ffea8a17c7e80609f4ea19d32e7584cb90dbfa55`
- `a97282d7f5ced28aee475fbbf3e3090267687b94`
- `8708f361fdb065e335b0471d02cab1fd5c3490fb`
- `203213ce5f277a9fd1baff789936316b15f9f44f`

ActivityRestoreDispatchTest now contains 29 test methods. The exact-head workflow #52919447386 was pending at the last poll. Do not promote this candidate to CI PASS until the workflow completes successfully and the artifact/digest are verified.

## Acceptance gates

- Activity Engine source integration: committed to PR candidate; exact-head CI pending.
- GPS physical quality: source baseline and deterministic tests exist; field accuracy not proven.
- Native Google Maps: not integrated. Maps SDK dependency/key absent.
- Cloud owner gate: last recorded API key list request was `PERMISSION_DENIED`; no current owner Cloud access. Production package is `com.topherofit.thf.pulse`; Play App Signing SHA-1 is not available in `PLAY_SUBMISSION_METADATA.md`.
- Physical device: Desktop Commander localhost OFFLINE; last seen 1,053 hours in this run. No ADB or device mutation. Existing blocker remains in Issue #321; do not duplicate it.
- Google Play: no release, signing, version, workflow or Play operation performed; no Play PASS claim.

## Guardrails

- TopHeroFit only.
- Do not edit Health/anti-cheat-owned files or exercise catalog.
- Do not edit release version, workflows, signing or Play.
- No paid infrastructure or new billing account.
- Keep PR #350 OPEN / DRAFT / HOLD until exact-head CI and physical same-activity acceptance are demonstrated.
- Continue source review and checkpoint work while phone/Cloud owner gates remain blocked.
