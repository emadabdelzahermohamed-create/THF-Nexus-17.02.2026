# TopHeroFit — Integrator Leases and PR Ownership (2026-12-01)

Canonical branch: agent/codex/fitness-recovery/20261023.
Canonical application head before this ReleaseOps-only checkpoint: b0820f5a60fc1e409003a5c1a9df7da708ef6d46.
Repository scope: TopHeroFit only.

## Canonical writer authority

The canonical integrator is the only writer for:
- release/versionCode allocation;
- GitHub release workflows and release signing;
- GCP signing-key use;
- Google Play tracks, listing, promotion and publication readbacks;
- canonical ReleaseOps recovery, lease and release-pointer files.

No other handoff may allocate a version, change release workflows/secrets, sign or upload an AAB, or mutate Play state.

## Merged and verified handoffs

| PR | Exact tested source SHA | Exact-head run | Merge SHA | Scope |
|---|---|---|---|---|
| #316 | afe98fbeee504ff9c94f6f0f50aed63777c95d69 | 46169901306 | 152187d67de6a1e8f267f6e9b15145b34f1f2009 | GPS/activity engine and service-start recovery |
| #317 | 71c7b74afa0464c214914a9fc9f17240f9f53d70 | 46149251292 | 4cce302db81adbea75f8b9d454c59e0168f0fea2 | Health exercise-type provenance/fail-closed reconciliation |
| #318 | cea4cb15b02c535b271a03feb29f0d225dc16075 | 46233078157 | a7f249e26099dcc216c6f2f5b3737fb6093bbb25 | Atomic notification Finish persistence and rollback |
| #320 | 9a0ff65830dd9ccd28075ba69738bdcc384605a7 | 46292742713 | 841b0424f666d2a767af5676ad574ce9325cda52 | Health native-reader/permission-scope regression guard |
| #323 | 248c316d4358cf26c94cd38ffe1ce7d399b952a6 | 46661201929 | d7d82588c78948c0ae7d246efd0427e2677f1fd0 | Health source allowlist and swimming device metadata tests |
| #322 | 3a305ca7a25e1da2833dcb85fb856a125b4f40be | 46589911893 | b0820f5a60fc1e409003a5c1a9df7da708ef6d46 | Fail-closed in-app Stop when checkpoint clear is not durable |

### PR #322 artifact evidence

Artifact 15459062334 ZIP SHA-256 9e99c2a4fe36cfb765227d5445e355b2f8834ad37e2d86ff40c17912af80160e; downloaded and independently rehashed. QA APK SHA-256 e90f85a34332165949d59803cf7e4c81d96cfb25411e11cfc2a2f043c5369472. Unsigned validation AAB SHA-256 492976ebe9fe2bff78e7be5431e108d5177858e3066dc5a5c300a60ce7844ea4. Product 85, Source 42, Backend 29, Android Unit 365; zero failures/ignored. The AAB is unsigned and not a release artifact.

### PR #323 artifact evidence

Artifact 15494008997 ZIP SHA-256 17baba5213521fb3beef2ab99cd0869eb99695dd5973ab0ff5fbc66384845c49; downloaded and independently rehashed. QA APK SHA-256 3d6e7644d5bd68e9e99a13efef20d5ecae85eda7f75d8eb7e0651bf8fe4325e4. Unsigned validation AAB SHA-256 fdb1783714022f08cf35f2ec3eae91ed0e2a0dd56a0c35ca5a4b27731013cb37; byte-identical to the earlier #318/#320 validation AAB. Product 85, Source 42, Backend 29, Android Unit 369; zero failures/ignored. The AAB was not signed or uploaded.

Post-merge readback confirmed the two #322 file blobs and the #323 test-file blob match their exact tested PR heads. The combined merge tree b0820f5a60fc1e409003a5c1a9df7da708ef6d46 has not been built as a release candidate.

## Active file-level holds

| Surface | Owner / PR | Current state | Integration rule |
|---|---|---|---|
| ActivityTrackingService.kt GPS engine/provider lifecycle | Canonical #316; Finish durability #318; fail-closed Stop #322 | Merged and exact-head tested individually | New edits must rebase to current canonical and pass exact-head CI; physical P0 still required |
| MainActivity.kt, AndroidManifest.xml, native Health/location bridges | #93 | Draft; 19 requested Health scopes versus five canonical permissions | Do not merge broad scope. Reduce to least privilege and reconcile policy/privacy; do not edit bridge concurrently |
| GPS map/settings UI | #284 | Draft; head 274155eafdfff381009ef5814a621f32b225f1a8; 19 ahead / 211 behind; 13 files; no exact-head CI | Canonical map already exists. Only consider a minimal settings bridge after #93 releases MainActivity |
| app.js/index.html workout resume and stale-session preservation | #216/#217 | Draft stacked lane; no exact-head GitHub CI | Never merge #216 alone; isolate combined resume + stale-state preservation, rebase and exact-head test |
| app.js/index.html offline demos | #224 | Draft; shared WebView files | Reconcile with #216/#217 and validate offline media on device |
| GPS route display smoother | #248 | Draft; no verified production call site | Display-only; never a metric source |
| Legacy Health permission guard | #137 | Open/unverified | Reconcile with merged #320 and #323; no duplicate stale guard or permission expansion |
| Physical P0 snapshot tooling | #118 | Open; source/tooling evidence only | Device must be positively online/idle before use; no phone PASS |
| Activity finish acknowledgement | Issue #321 | Open; confirmed source-level data-loss window | Two-phase native peek / JS durable write / native ack; MainActivity remains leased to #93 |
| Competition/rewards | #269 merged | Provisional strength_volume_kg_reps only | GPS reward eligibility and payouts remain disabled |

PR #311 and #315 were superseded by #316; PR #319 was superseded by #320. Do not merge them separately.

## Current technical truth

- Canonical map: Leaflet + OpenStreetMap/OpenTopoMap/EOX; no full offline map pack.
- GPS distance: GpsFixGate admission followed by GpsDistanceAccumulator distance credit.
- ActivityEvidenceAnomalyPolicy.assessSegment() remains unwired.
- Health: five permissions, four read metric families; no heart-rate reader/permission.
- #323 validates source/package and device metadata policy, not hardware attestation or real watch/swimming behavior.
- Finished GPS route history remains WebView localStorage. Authenticated backend route sync is not implemented.
- GPS reward eligibility is false; payouts are not authorized.

## Release and device gates

- Latest Play observation: 2026-12-01T17:21:11Z, run 45872277536, probe job 142838066709, SUCCESS.
- Internal 51019 Completed; Alpha 51007 Draft; Production absent/not verified.
- Publication-state artifact 15516432034 ZIP SHA-256 c884d908ff8b80fbfda8e3362603f870c44ebe739b03ad32e08894461d0db07f; embedded JSON SHA-256 09e7a346e5e1c893d4323d20105d8f4d63. Both independently rehashed.
- uploadAttempted=false; commitAttempted=false. The probe creates/deletes a temporary empty edit; no listing, track, version, upload or commit mutation.
- Desktop Commander localhost is OFFLINE; last seen 343 hours ago. Samsung SM-A217F state UNKNOWN. Physical P0 BLOCKED_NOT_RUN; no ADB/device mutation.
- Owner Play/API write prerequisites NOT_VERIFIED; GCP signing-key access NOT_VERIFIED.
- Next versionCode 51020 remains UNALLOCATED. Allocate only after owner API/key prerequisites, exact final-head Android CI and physical P0 PASS.
- Production requires separate policy/privacy, Data Safety/listing and physical acceptance.
- No paid infrastructure.
