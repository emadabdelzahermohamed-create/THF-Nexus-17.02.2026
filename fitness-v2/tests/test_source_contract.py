import json
import importlib.util
from pathlib import Path
import re
import subprocess
import tempfile
import unittest
import zipfile
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parents[2]
ANDROID = ROOT / "fitness-v2" / "android"
APPDEPLOY_PUBLIC = ROOT / "fitness-v2" / "appdeploy" / "public"
ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


class FitnessV2SourceContractTest(unittest.TestCase):
    def test_android_gate_runs_for_release_pull_requests(self):
        workflow = (ROOT / ".github" / "workflows" / "fitness-v2-android-health.yml").read_text()
        trigger_block = workflow.split("permissions:", 1)[0]
        self.assertIn("pull_request:", trigger_block)
        self.assertGreaterEqual(
            trigger_block.count("branches: [release/fitness-v2-rebuild-20261002]"),
            2,
        )
        self.assertGreaterEqual(trigger_block.count("- 'fitness-v2/**'"), 2)

    def test_android_package_gate_derives_offline_payload_from_catalog(self):
        workflow = (ROOT / ".github" / "workflows" / "fitness-v2-android-health.yml").read_text()
        verifier_path = ROOT / "fitness-v2" / "scripts" / "verify_offline_payload.py"
        verifier_source = verifier_path.read_text()
        self.assertIn("verify_offline_payload.py", workflow)
        self.assertNotIn("-eq 160", workflow)
        for marker in (
            "catalog_matches_source",
            "missing_assets",
            "unexpected_assets",
            "stage16a",
        ):
            self.assertIn(marker, verifier_source)

        spec = importlib.util.spec_from_file_location("verify_offline_payload", verifier_path)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        catalog_path = ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "data" / "exercises.js"
        catalog_bytes = catalog_path.read_bytes()
        expected = module.referenced_demo_assets(module.load_catalog(catalog_bytes))
        with tempfile.TemporaryDirectory() as temporary:
            apk_path = Path(temporary) / "candidate.apk"
            with zipfile.ZipFile(apk_path, "w") as apk:
                apk.writestr(module.CATALOG_ENTRY, catalog_bytes)
                for asset in expected:
                    apk.writestr(module.APK_MEDIA_PREFIX + asset, b"fixture")
            report = module.verify(apk_path, catalog_path)
        self.assertEqual(len(expected), report["packaged_demo_assets"])
        self.assertEqual(len(module.load_catalog(catalog_bytes)), report["exercise_count"])

    def test_android_identity_api_level_and_noncolliding_version(self):
        gradle = (ANDROID / "app" / "build.gradle").read_text()
        self.assertIn("applicationId 'com.topherofit.thf.pulse'", gradle)
        self.assertIn("applicationIdSuffix '.qa'", gradle)
        self.assertIn("compileSdk 36", gradle)
        self.assertIn("targetSdk 36", gradle)
        version = int(re.search(r"versionCode\s+(\d+)", gradle).group(1))
        self.assertGreaterEqual(version, 51005)

    def test_current_candidate_matches_build_while_signed_publish_gate_remains_fail_closed(self):
        candidate = (ROOT / ".github" / "workflows" / "fitness-sensor-candidate.yml").read_text()
        android_gate = (ROOT / ".github" / "workflows" / "fitness-v2-android-health.yml").read_text()
        play_gate = (ROOT / ".github" / "workflows" / "thf-fitness-play-probe.yml").read_text()
        gradle = (ANDROID / "app" / "build.gradle").read_text()

        version = re.search(r"versionCode\s+(\d+)", gradle).group(1)
        self.assertIn(f"candidate {version}", candidate.lower())
        self.assertIn(f"versionCode='{version}'", candidate)
        self.assertIn(f"fitness-activity-candidate-{version}", candidate)

        # The signed publish workflow stays on its previous proven package until
        # 51009 clears candidate CI. It must not silently publish the new code.
        self.assertIn("51007", android_gate)
        self.assertIn("51007", play_gate)
        self.assertNotIn("51009", play_gate)

        qa = (ROOT / "fitness-v2" / "scripts" / "fitness_phone_qa.sh").read_text()
        self.assertIn("--require-motion-sensors", qa)
        self.assertIn("sensor_capabilities.txt", qa)
        self.assertIn("sensor_registration_before.txt", qa)
        self.assertIn("sensor_registration_active.txt", qa)

    def test_phone_qa_can_validate_play_installed_candidate_without_reinstall(self):
        qa = (ROOT / "fitness-v2" / "scripts" / "fitness_phone_qa.sh").read_text()
        self.assertIn("--skip-install", qa)
        self.assertIn("--expected-version-code", qa)
        self.assertIn("SKIP_INSTALL=false", qa)
        self.assertIn("EXPECTED_VERSION_CODE=", qa)
        self.assertIn("if ! $SKIP_INSTALL; then", qa)
        self.assertIn("INSTALLED_VERSION_CODE=", qa)
        self.assertIn("installed versionCode", qa)

    def test_phone_qa_can_auto_start_today_workout_for_motion_gate(self):
        qa = (ROOT / "fitness-v2" / "scripts" / "fitness_phone_qa.sh").read_text()
        self.assertIn("--auto-start-today", qa)
        self.assertIn("AUTO_START_TODAY=false", qa)
        self.assertIn("resource-id=\"startTodayBtn\"", qa)
        self.assertIn("am start -n", qa)
        self.assertIn("input tap", qa)
        self.assertIn("FAIL: startTodayBtn not found", qa)

    def test_phone_qa_accepts_nonzero_native_motion_sample_evidence(self):
        qa = (ROOT / "fitness-v2" / "scripts" / "fitness_phone_qa.sh").read_text()
        self.assertIn("motionSensorDetail", qa)
        self.assertIn("ACTIVE_ACCEL_SAMPLES", qa)
        self.assertIn("ACTIVE_GYRO_SAMPLES", qa)
        self.assertIn("PASS_ACTIVE_MOTION_UI", qa)
        self.assertIn("accelerometer/gyroscope registration or native sample evidence not proven", qa)

    def test_51009_activity_tracking_is_separate_and_background_capable(self):
        gradle = (ANDROID / "app" / "build.gradle").read_text()
        manifest = (ANDROID / "app" / "src" / "main" / "AndroidManifest.xml").read_text()
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        js = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        service = ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt"

        for permission in (
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.FOREGROUND_SERVICE_LOCATION",
            "android.permission.POST_NOTIFICATIONS",
        ):
            self.assertIn(permission, manifest)
        self.assertIn("ActivityTrackingService", manifest)
        self.assertIn('android:foregroundServiceType="location|health"', manifest)
        self.assertTrue(service.exists())
        for token in ("activityScreen", "activityWalkBtn", "activityRunBtn", "activityCycleBtn", "activityMap", "activityCalories"):
            self.assertIn(token, html)
        for token in ("beginActivitySession", "activitySnapshot", "endActivitySession"):
            self.assertIn(token, js)

    def test_workout_motion_metrics_are_profile_aware_not_step_centric(self):
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        js = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        self.assertNotIn('id="motionLiveSteps"', html)
        self.assertNotIn('id="motionDetectorEvents"', html)
        for token in ("motionPrimaryMetricLabel", "motionPrimaryMetricValue", "motionSecondaryMetricLabel", "motionSecondaryMetricValue"):
            self.assertIn(token, html)
        self.assertIn("sensorProfileForExercise", js)
        self.assertIn("beginMotionSession(sessionId, profile)", js)

    def test_health_permissions_are_exactly_the_data_used(self):
        manifest = ET.parse(ANDROID / "app" / "src" / "main" / "AndroidManifest.xml")
        health = {
            node.attrib[ANDROID_NS + "name"]
            for node in manifest.getroot().findall("uses-permission")
            if node.attrib[ANDROID_NS + "name"].startswith("android.permission.health.")
        }
        self.assertEqual(
            {
                "android.permission.health.READ_STEPS",
                "android.permission.health.READ_EXERCISE",
                "android.permission.health.WRITE_EXERCISE",
                "android.permission.health.READ_DISTANCE",
                "android.permission.health.READ_ACTIVE_CALORIES_BURNED",
                "android.permission.health.READ_TOTAL_CALORIES_BURNED",
                "android.permission.health.READ_SLEEP",
                "android.permission.health.READ_HEART_RATE",
                "android.permission.health.READ_RESTING_HEART_RATE",
                "android.permission.health.READ_WEIGHT",
                "android.permission.health.READ_HEIGHT",
                "android.permission.health.READ_BODY_FAT",
                "android.permission.health.READ_BASAL_METABOLIC_RATE",
                "android.permission.health.READ_OXYGEN_SATURATION",
                "android.permission.health.READ_VO2_MAX",
                "android.permission.health.READ_SPEED",
                "android.permission.health.READ_NUTRITION",
                "android.permission.health.READ_BLOOD_PRESSURE",
                "android.permission.health.READ_BLOOD_GLUCOSE",
            },
            health,
        )

    def test_health_connect_defaults_to_read_only_and_write_is_optional(self):
        source = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        repository = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthConnectRepository.kt").read_text()
        self.assertIn("healthReadPermissionLauncher", source)
        self.assertIn("healthWritePermissionLauncher", source)
        self.assertIn("healthReadPermissionLauncher.launch(HealthConnectRepository.READ_PERMISSIONS)", source)
        self.assertIn("healthWritePermissionLauncher.launch(HealthConnectRepository.WRITE_PERMISSIONS)", source)
        self.assertIn("fun requestHealthWritePermission()", source)
        self.assertIn("if (!cachedHealthState.writePermissionsGranted)", source)
        self.assertIn('put("requiredReadCount", HealthConnectRepository.READ_PERMISSIONS.size)', source)
        self.assertIn('put("optionalWriteCount", HealthConnectRepository.WRITE_PERMISSIONS.size)', source)
        self.assertIn("missingReadPermissions", repository)
        self.assertIn("missingWritePermissions", repository)

    def test_health_state_fallbacks_track_read_and_write_permissions_explicitly(self):
        source = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        self.assertGreaterEqual(source.count("readPermissionsGranted = false"), 2)
        self.assertGreaterEqual(source.count("writePermissionsGranted = false"), 2)

    def test_health_ux_state_distinguishes_no_data_unverified_and_errors(self):
        state_path = ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthUxState.kt"
        main = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        self.assertTrue(state_path.exists())
        state = state_path.read_text()
        for marker in ("SYNCED_VERIFIED", "SYNCED_NO_RECORDS", "SYNCED_UNVERIFIED_ONLY", "PERMISSION_REQUIRED", "RATE_LIMITED", "PROVIDER_UPDATE_REQUIRED"):
            self.assertIn(marker, state)
            self.assertIn(marker, app)
        for marker in ('put("uxState"', 'put("recordsRead"', 'put("verifiedRecords"', 'put("excludedManualOrUnknownRecords"', 'put("duplicateRecordsExcluded"'):
            self.assertIn(marker, main)

    def test_health_flow_is_user_visible_and_fail_closed(self):
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        for marker in (
            'id="healthScreen"', 'id="healthConnectBtn"', 'id="healthSyncBtn"',
            'id="healthLastSync"', 'id="healthError"', "Samsung Health",
            "معرّف ثابت", "لا نطلب نبض القلب",
        ):
            self.assertIn(marker, html)
        self.assertNotIn("Stage16A", html)

    def test_health_record_policy_is_a_single_production_authority(self):
        identity = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "WorkoutIdentity.kt").read_text()
        policy_path = ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthRecordEvidencePolicy.kt"
        repository = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthConnectRepository.kt").read_text()
        self.assertIn("stableHealthRecordKey", identity)
        self.assertTrue(policy_path.exists())
        policy = policy_path.read_text()
        for marker in ("object HealthRecordEvidencePolicy", "SELF_AUTHORED", "MANUAL_OR_UNKNOWN_METHOD", "APPROVED_PROVIDER_WITH_DEVICE_METADATA"):
            self.assertIn(marker, policy)
        self.assertIn("HealthRecordEvidencePolicy.assess", repository)
        self.assertIn("HealthSourceTrustPolicy.isApprovedHealthConnectProvider", policy)
        self.assertIn("HealthSourceTrustPolicy.isCompatibleActivityDeviceType", policy)
        self.assertIn("deviceType = device?.type", repository)
        self.assertIn("canonicalKey", repository)

    def test_native_health_uses_stable_ids_provenance_and_revoke_checks(self):
        source = "\n".join(
            p.read_text()
            for p in (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse").glob("*.kt")
        )
        for marker in (
            "clientRecordId", "clientRecordVersion", "dataOrigin.packageName",
            "getGrantedPermissions", "onResume", "ActiveCaloriesBurnedRecord",
            "EXERCISE_TYPE_SOCCER", "EXERCISE_TYPE_SWIMMING_OPEN_WATER",
        ):
            self.assertIn(marker, source)
        # Optional services must not expand the default activity/reward read path.
        repository = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthConnectRepository.kt").read_text()
        self.assertNotIn("HeartRateRecord", repository)

    def test_backend_contract_is_authenticated_and_idempotent(self):
        contract = json.loads((ROOT / "fitness-v2" / "backend" / "openapi.json").read_text())
        self.assertEqual([{"BearerAuth": []}], contract["security"])
        sync = contract["paths"]["/api/v2/workouts/sync"]["post"]
        self.assertTrue(any(item["name"] == "Idempotency-Key" and item["required"] for item in sync["parameters"]))
        required = set(contract["components"]["schemas"]["WorkoutSession"]["required"])
        self.assertTrue({"clientRecordId", "clientRecordVersion", "source", "sets"} <= required)
        backend_source = (ROOT / "fitness-v2" / "backend" / "api.py").read_text()
        auth_source = (ROOT / "fitness-v2" / "backend" / "auth.py").read_text()
        for marker in (
            "require_https", "HTTP_IDEMPOTENCY_KEY", "revoked_sessions",
            "HmacAccessTokenVerifier", "THF_AUTH_KEYS_JSON",
        ):
            self.assertIn(marker, backend_source + auth_source)
        self.assertNotIn('keys={"development"', backend_source + auth_source)

    def test_android_local_state_recovers_from_corrupt_preferences(self):
        source = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        self.assertIn("private fun jsonArrayPreference", source)
        self.assertIn("prefs.edit { remove(key) }", source)
        self.assertNotIn('JSONArray(prefs.getString(PENDING_HEALTH', source)
        self.assertNotIn('JSONArray(prefs.getString(SUMMARIES', source)

    def test_android_backend_sync_is_https_queued_and_session_scoped(self):
        gradle = (ANDROID / "app" / "build.gradle").read_text()
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        source = "\n".join(
            p.read_text()
            for p in (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse").glob("*.kt")
        )
        for marker in (
            "HttpsURLConnection", "Idempotency-Key", '"THF_ANDROID"',
            '"com.topherofit.thf.pulse"', "pending_backend_workouts",
            "requestBackendSignIn", "backendAccessToken = null",
            "AccountAuthRepository", "AccountAuthContract",
        ):
            self.assertIn(marker, source)
        self.assertIn("blockNetworkLoads = false", source)
        self.assertIn("cacheMode = WebSettings.LOAD_DEFAULT", source)
        self.assertIn("TopHeroFit/${BuildConfig.VERSION_NAME}", source)
        self.assertIn("WebViewNetworkPolicy.shouldBlockExternalResource", source)
        network_policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "WebViewNetworkPolicy.kt").read_text()
        self.assertIn('"tile.openstreetmap.org"', network_policy)
        self.assertIn('"a.tile.opentopomap.org"', network_policy)
        self.assertIn('"tiles.maps.eox.at"', network_policy)
        self.assertIn('uri.scheme.equals("https"', network_policy)
        self.assertIn("L.control.layers", app)
        self.assertIn("s2cloudless_3857", app)
        self.assertIn("streets_3857", app)
        self.assertIn("opentopomap.org", app)
        self.assertIn("EOxCloudless", app)
        self.assertIn("Contains modified Copernicus Sentinel data 2016", app)
        self.assertIn("CC BY 4.0", app)
        self.assertIn("https://maps.eox.at/", app)
        self.assertIn("Rendering ©", app)
        self.assertNotIn("putString(\"backend_access_token\"", source)
        self.assertNotIn("setBackendAccessToken", source)
        self.assertIn(
            "https://api-v2.appdeploy.ai/app/thf-fitness-pulse-ul26f1/",
            gradle,
        )
        self.assertNotRegex(
            gradle,
            r"def baseUrl\s*=.*https://thf-fitness-pulse-ul26f1\.v2\.appdeploy\.ai",
        )

    def test_android_account_handoff_uses_external_browser_pkce_and_exact_callback(self):
        manifest = ET.parse(ANDROID / "app" / "src" / "main" / "AndroidManifest.xml")
        application = manifest.getroot().find("application")
        main_activity = next(
            node for node in application.findall("activity")
            if node.attrib[ANDROID_NS + "name"] == ".MainActivity"
        )
        self.assertEqual("singleTask", main_activity.attrib[ANDROID_NS + "launchMode"])
        manifest_text = (ANDROID / "app" / "src" / "main" / "AndroidManifest.xml").read_text()
        for marker in (
            'android:scheme="topherofit"', 'android:host="auth"', 'android:pathPrefix="/v2/complete"',
            'android:autoVerify="true"', 'android:host="thf-fitness-pulse-ul26f1.v2.appdeploy.ai"',
            'android:pathPrefix="/android/auth/v2/complete"',
        ):
            self.assertIn(marker, manifest_text)

        source = "\n".join(
            p.read_text()
            for p in (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse").glob("*.kt")
        )
        for marker in (
            "Intent.ACTION_VIEW", "CATEGORY_BROWSABLE", "code_challenge_method=S256",
            "MessageDigest.getInstance(\"SHA-256\")", "FLOW_TTL_MILLIS",
            "/api/v2/auth/android/sessions", "remove(AUTH_PKCE_VERIFIER)",
        ):
            self.assertIn(marker, source)
        self.assertNotIn("addJavascriptInterface", (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "AccountAuthRepository.kt").read_text())

    def test_android_stale_account_handoff_does_not_lock_sign_in(self):
        contract = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "AccountAuthContract.kt").read_text()
        main = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        self.assertIn("fun flowIsFresh", contract)
        self.assertIn("private fun hasFreshPendingAccountAuth", main)
        self.assertIn("AccountAuthContract.flowIsFresh", main)
        self.assertNotIn('accountExchangeRunning.get() || prefs.contains(AUTH_PKCE_VERIFIER)', main)

    def test_appdeploy_account_bridge_is_pkce_bound_user_scoped_and_hash_only(self):
        routes = (ROOT / "fitness-v2" / "appdeploy" / "android_v2_routes.ts").read_text()
        bridge = (ROOT / "fitness-v2" / "appdeploy" / "native_auth_bridge.tsx").read_text()
        for marker in (
            "requireAuth()", "context.user!.userId", "codeChallenge",
            "timingSafeEqual", "tokenHash", "ticketHash", "SESSION_TTL_MS",
            "fitnessV2AndroidRoutes", "androidUser(context.event)",
        ):
            self.assertIn(marker, routes)
        for marker in (
            "auth.signIn", "api.post('/api/v2/auth/android/tickets'",
            "topherofit://auth/v2/complete", "code_challenge_method",
            "Continue to sign in", "Return to the Top Hero Fit app",
            "AndroidAuthBridgeScreen",
        ):
            self.assertIn(marker, bridge)
        self.assertNotIn("accessToken:", routes)
        self.assertNotIn("refreshToken", routes + bridge)

    def test_appdeploy_v2_account_deletion_covers_dynamic_and_legacy_data(self):
        routes = (ROOT / "fitness-v2" / "appdeploy" / "android_v2_routes.ts").read_text()
        readme = (ROOT / "fitness-v2" / "appdeploy" / "README.md").read_text()
        workflow = (ROOT / ".github" / "workflows" / "fitness-v2-android-health.yml").read_text()
        typecheck = (ROOT / "fitness-v2" / "appdeploy" / "tsconfig.routes.json").read_text()
        for marker in (
            "export async function deleteFitnessV2UserData",
            "resourceTable(userId)",
            "deleteWorkoutHistory(userId)",
            "deleteTrackedResources(userId)",
            "deleteLegacySharedData(userId)",
            "LEGACY_TICKET_TABLE",
            "LEGACY_SESSION_TABLE",
            "LEGACY_COMPETITION_TABLE",
            "fitness_v2_deletion_",
            "nextToken",
        ):
            self.assertIn(marker, routes)
        self.assertIn("DELETE /api/account", readme)
        self.assertIn("deleteFitnessV2UserData", readme)
        self.assertIn("Typecheck AppDeploy V2 route overlay", workflow)
        self.assertIn("typescript@5.9.3", workflow)
        self.assertIn("android_v2_routes.ts", typecheck)
        self.assertNotIn("const competitionTable = 'fitness_v2_competition_submissions'", routes)

    def test_android_backup_rotation_and_health_rationale_are_release_safe(self):
        manifest_path = ANDROID / "app" / "src" / "main" / "AndroidManifest.xml"
        manifest = ET.parse(manifest_path)
        application = manifest.getroot().find("application")
        self.assertEqual("false", application.attrib[ANDROID_NS + "allowBackup"])
        self.assertEqual("@xml/backup_rules", application.attrib[ANDROID_NS + "fullBackupContent"])
        self.assertEqual("@xml/data_extraction_rules", application.attrib[ANDROID_NS + "dataExtractionRules"])
        main_activity = next(
            node
            for node in application.findall("activity")
            if node.attrib[ANDROID_NS + "name"] == ".MainActivity"
        )
        self.assertNotIn(ANDROID_NS + "screenOrientation", main_activity.attrib)

        for path in (
            ANDROID / "app" / "src" / "main" / "res" / "xml" / "backup_rules.xml",
            ANDROID / "app" / "src" / "main" / "res" / "xml" / "data_extraction_rules.xml",
            ANDROID / "app" / "src" / "main" / "res" / "values" / "strings.xml",
            ANDROID / "app" / "src" / "main" / "res" / "values-ar" / "strings.xml",
        ):
            ET.parse(path)

        rationale = (
            ANDROID
            / "app"
            / "src"
            / "main"
            / "java"
            / "com"
            / "topherofit"
            / "thf"
            / "pulse"
            / "HealthPermissionsRationaleActivity.kt"
        ).read_text()
        self.assertIn("R.string.health_permissions_rationale", rationale)

    def test_android_exposes_privacy_and_account_deletion_paths(self):
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        script = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        activity = (
            ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt"
        ).read_text()
        for marker in ('id="privacyPolicyBtn"', 'id="accountDeletionBtn"'):
            self.assertIn(marker, html)
        for marker in ("openPrivacyPolicy", "openAccountDeletion", "privacy.html", "account-deletion.html"):
            self.assertIn(marker, script + activity)
        self.assertIn("Intent.CATEGORY_BROWSABLE", activity)
        self.assertIn("AccountAuthContract.persistentHttpsBase", activity)

        privacy = (APPDEPLOY_PUBLIC / "privacy.html").read_text()
        deletion = (APPDEPLOY_PUBLIC / "account-deletion.html").read_text()
        for marker in (
            "Health Connect summary values",
            "does not sell personal data",
            "does not include an advertising SDK",
            "external identity-provider account",
        ):
            self.assertIn(marker, privacy)
        for marker in (
            "Delete THF Fitness account data",
            "V2 workout history",
            "synchronization/idempotency records",
            "does not delete your Google, Apple, X, email-provider, or shared AppDeploy identity",
        ):
            self.assertIn(marker, deletion)

    def test_android_founding_hero_offer_is_play_billing_only_and_fail_closed(self):
        gradle = (ANDROID / "app" / "build.gradle").read_text()
        workflow = (ROOT / ".github" / "workflows" / "fitness-v2-android-health.yml").read_text()
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        script = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        billing = (
            ANDROID
            / "app"
            / "src"
            / "main"
            / "java"
            / "com"
            / "topherofit"
            / "thf"
            / "pulse"
            / "FoundingHeroBilling.kt"
        ).read_text()

        self.assertIn("com.android.billingclient:billing:9.1.0", gradle)
        self.assertNotIn("billing-ktx", gradle)
        self.assertIn("androidx.fragment:fragment:1.8.6", gradle)
        self.assertNotIn("InvalidFragmentVersionForActivityResult", gradle)
        self.assertIn("THF_PLAY_LICENSE_KEY: ${{ vars.THF_PLAY_LICENSE_KEY }}", workflow)
        self.assertIn('"-PTHF_PLAY_LICENSE_KEY=$PLAY_LICENSE_KEY"', workflow)
        self.assertIn("FAIL_CLOSED_PUBLIC_LICENSE_KEY_ABSENT", workflow)
        self.assertNotIn('echo "$PLAY_LICENSE_KEY"', workflow)
        for marker in (
            'id="foundingHeroCard"',
            'id="foundingHeroPurchaseBtn"',
            'id="foundingHeroRestoreBtn"',
            "شارة تجميلية فقط",
            "Cosmetic badge only",
        ):
            self.assertIn(marker, html + script)
        for marker in (
            "thf_founding_hero_lifetime",
            "enableAutoServiceReconnection",
            "enableOneTimeProducts",
            "queryProductDetailsAsync",
            "queryPurchasesAsync",
            "acknowledgePurchase",
            "PurchaseState.PENDING",
            "signatureVerified",
        ):
            self.assertIn(marker, billing)
        self.assertNotRegex(
            html + script + billing,
            r"(?i)(token reward|investment return|guaranteed profit|pay.?to.?win)",
        )


    def test_health_sync_rate_limit_is_single_flight_and_recovers_ui(self):
        activity = (
            ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt"
        ).read_text()
        gate_path = (
            ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "HealthSyncGate.kt"
        )
        gate = gate_path.read_text() if gate_path.exists() else ""
        script = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        for marker in (
            "HealthSyncGate",
            "healthSyncGate.tryStart",
            "healthSyncGate.finish",
            "RATE_LIMITED",
        ):
            self.assertIn(marker, activity + gate)
        for marker in (
            "function setHealthSyncBusy",
            "function renderHealthError",
            "setHealthSyncBusy(false",
            "retryAfterMs",
        ):
            self.assertIn(marker, script)


    def test_android_main_activity_delegates_motion_to_engine(self):
        activity = (
            ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt"
        ).read_text()
        self.assertNotIn("SensorEventListener", activity)
        for marker in (
            "absoluteSteps",
            "sessionBaseline",
            "private var stepSensor",
            "sensorManager?.registerListener",
        ):
            self.assertNotIn(marker, activity)
        for marker in (
            "MotionSessionEngine",
            "AndroidMotionSensorGateway",
            "beginMotionSession",
            "motionSnapshot",
            "endMotionSession",
            'remove("motionEvidence")',
            'remove("verification")',
            '"measurementSource"',
        ):
            self.assertIn(marker, activity)


    def test_exercise_demo_ui_uses_verified_video_and_animated_reference_fallback(self):
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        css = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "styles.css").read_text()
        manifest = json.loads((ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "data" / "motion-manifest.json").read_text())
        exercise_source = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "data" / "exercises.js").read_text()
        exercises = json.loads(exercise_source.split("=", 1)[1].rsplit(";", 1)[0].strip())

        self.assertIn("entry.kind === 'offline_video' || entry.kind === 'verified_frame_sequence'", app)
        self.assertIn("function referenceMotionPlayer(item", app)
        self.assertIn("function motionCoverageLabel(item", app)
        self.assertIn("motionPlayer(item, 'card')", app)
        self.assertIn("motionPlayer(item, 'detail')", app)
        self.assertIn('data-clip-limit="6"', app)
        self.assertIn("video.addEventListener('error'", app)
        self.assertIn("CC BY-SA 4.0 license", app)
        self.assertIn("Auto-animated reference frames", app)
        self.assertIn("thf-reference-start", css)
        self.assertIn("prefers-reduced-motion:reduce", css)
        self.assertIn("motion-reduced", app + css)

        self.assertEqual(len(exercises), 112)
        self.assertTrue(all(len(item["demo"]["assets"]) == 2 for item in exercises))
        self.assertEqual(sum(item.get("kind") == "offline_video" for item in manifest.values()), 5)
        self.assertEqual(sum(item.get("kind") == "verified_frame_sequence" for item in manifest.values()), 2)
        self.assertEqual(len(manifest), 7)
        for item in manifest.values():
            self.assertRegex(item["asset"], r"^media/motion/[a-z0-9-]+\.(mp4|webm)$")
            self.assertTrue((ANDROID / "app" / "src" / "main" / "assets" / "pulse" / item["asset"]).is_file())

    def test_exercise_video_failure_falls_back_without_losing_the_demo(self):
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        for marker in (
            "video.addEventListener('error'",
            "referenceMotionPlayer(item, context)",
            "motionCoverageLabel(item, true)",
            "motion-reduced",
            "video.pause()",
        ):
            self.assertIn(marker, app)
        self.assertNotIn("item.demo.assets.map((asset,index)", app)

    def test_workout_ui_uses_native_motion_session_and_surfaces_evidence(self):
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        html = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "index.html").read_text()
        for marker in (
            "beginMotionSession",
            "motionSnapshot",
            "endMotionSession",
            "measurementSource",
            "motionEvidence",
            "motionPrimaryMetricLabel",
            "motionPrimaryMetricValue",
            "motionSecondaryMetricLabel",
            "motionSecondaryMetricValue",
            "motionConfidence",
        ):
            self.assertIn(marker, app + html)
        self.assertNotIn("N?.beginStepSession?.()", app)
        self.assertIn('id="motionEvidencePanel"', html)
        self.assertIn('id="motionSourceBadge"', html)



    def test_activity_map_smoothing_is_bounded_and_display_only(self):
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        self.assertIn("function smoothActivityRouteForDisplay(points, mode)", app)
        self.assertIn("const displayPoints=smoothActivityRouteForDisplay(points", app)
        self.assertIn("activityMapUi.routeLine.setLatLngs(displayLatLngs)", app)
        self.assertIn("const first=points[0]", app)
        self.assertIn("const last=points[points.length-1]", app)
        self.assertIn("activityMapUi.currentMarker.setLatLng(lastLatLng)", app)
        self.assertIn("const accuracy=Number(last.accuracyMetres)", app)
        self.assertIn("Number(snapshot?.distanceMetres||0)", app)

        helper_start = app.index("function smoothActivityRouteForDisplay(")
        helper_end = app.index("\n  function ensureActivityMap(", helper_start)
        helper = app[helper_start:helper_end]
        node_tests = r"""
const assert = require('node:assert/strict');
const point = (seconds, north, east = 0, accuracy = 2, extra = {}) => ({
  lat: 30 + north / 111000,
  lng: 31 + east / (111000 * Math.cos(Math.PI / 6)),
  accuracyMetres: accuracy,
  elapsedMs: seconds * 1000,
  altitudeMetres: 10 + seconds,
  ...extra,
});
const distance = (a, b) => {
  const north = (Number(b.lat) - Number(a.lat)) * 111000;
  const east = (Number(b.lng) - Number(a.lng)) * 111000 * Math.cos(Number(a.lat) * Math.PI / 180);
  return Math.hypot(north, east);
};
const jitter = [point(0, 0), point(5, 10, 4, 4), point(10, 20)];
const rawBefore = JSON.stringify(jitter);
const smoothed = smoothActivityRouteForDisplay(jitter, 'walk');
assert.equal(smoothed.length, jitter.length);
assert.deepEqual(smoothed[0], jitter[0]);
assert.deepEqual(smoothed[2], jitter[2]);
assert.equal(smoothed[1].elapsedMs, jitter[1].elapsedMs);
assert.equal(smoothed[1].accuracyMetres, jitter[1].accuracyMetres);
assert.equal(smoothed[1].altitudeMetres, jitter[1].altitudeMetres);
const shift = distance(jitter[1], smoothed[1]);
assert(shift > 0.1 && shift <= 2.01);
assert.equal(JSON.stringify(jitter), rawBefore);

const corner = [point(0, 0, 0), point(5, 10, 0), point(10, 10, 10)];
assert.deepEqual(smoothActivityRouteForDisplay(corner, 'walk'), corner);
const staleGap = [point(0, 0), point(5, 10, 4, 4), point(20, 20)];
assert.deepEqual(smoothActivityRouteForDisplay(staleGap, 'walk'), staleGap);
const poorWalkFix = [point(0, 0), point(5, 10, 4, 26), point(10, 20)];
assert.deepEqual(smoothActivityRouteForDisplay(poorWalkFix, 'walk'), poorWalkFix);
const cycleFix = [point(0, 0), point(5, 10, 4, 30), point(10, 20)];
const cycleSmoothed = smoothActivityRouteForDisplay(cycleFix, 'cycle');
assert(distance(cycleFix[1], cycleSmoothed[1]) > 0.1);
assert(distance(cycleFix[1], cycleSmoothed[1]) <= 3.01);
assert.deepEqual(smoothActivityRouteForDisplay(jitter.slice(0, 2), 'walk'), jitter.slice(0, 2));

const uneven = [point(0, 0), point(2, 4, 2, 4), point(10, 20)];
const unevenSmoothed = smoothActivityRouteForDisplay(uneven, 'walk');
assert(unevenSmoothed[1].lng < uneven[1].lng);
assert(Math.abs(unevenSmoothed[1].lat - uneven[1].lat) < 1e-10);

const dateLine = [
  {lat: 0, lng: 179.9999, accuracyMetres: 2, elapsedMs: 0},
  {lat: 0.00005, lng: -179.99995, accuracyMetres: 4, elapsedMs: 5000},
  {lat: 0.0001, lng: -179.9999, accuracyMetres: 2, elapsedMs: 10000},
];
const dateLineSmoothed = smoothActivityRouteForDisplay(dateLine, 'walk');
assert(Number.isFinite(dateLineSmoothed[1].lng));
assert(dateLineSmoothed[1].lng >= -180 && dateLineSmoothed[1].lng <= 180);
assert.deepEqual(smoothActivityRouteForDisplay([point(0, 0), point(5, 10, 4, 4), point(5, 20)], 'walk'),
  [point(0, 0), point(5, 10, 4, 4), point(5, 20)]);
"""
        result = subprocess.run(
            ["node", "-e", helper + "\n" + node_tests],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(result.returncode, 0, result.stderr)


class GpsDistanceAccumulatorSourceContractTest(unittest.TestCase):
    def test_activity_service_uses_raw_fix_deadband_and_lifecycle_resets(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        helper = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "GpsDistanceAccumulator.kt").read_text()
        gate = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "GpsFixGate.kt").read_text()
        metrics = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityMetrics.kt").read_text()

        location_path = service[
            service.index("private fun handleLocationChanged"):
            service.index("private fun Location.toGpsFix")
        ]
        self.assertIn("gpsDistanceAccumulator.offer(observedFix)", location_path)
        self.assertIn("!GpsFixGate.isFreshElapsedTime(previousElapsedMs, nowElapsed)", location_path)
        self.assertIn("lastLocation = null", location_path)
        self.assertIn("lastAccuracyMetres = null", location_path)
        self.assertIn("gpsDistanceAccumulator.reset()", location_path)
        self.assertIn("currentSpeedKph = 0.0", location_path)
        self.assertIn("if (activityPaused) return", location_path)
        self.assertIn("activityMode?.usesSteps != true || activityPaused", service)
        self.assertIn("gpsDistanceAccumulator.seed(observedFix)", location_path)
        self.assertIn("activityDistanceMetres += distanceCredit.distanceMetres", location_path)
        self.assertNotIn("activityDistanceMetres += deltaMetres", location_path)
        self.assertIn("sourceLabel = provider", service)
        self.assertIn("val gpsDistanceAccumulator = GpsDistanceAccumulator()", service)
        self.assertIn("gpsDistanceAccumulator.reset()", service)

        activation = service[
            service.index("private fun maybeActivateActivity"):
            service.index("private fun buildActivitySnapshot")
        ]
        self.assertIn("gpsDistanceAccumulator.seed(lastLocation?.toGpsFix())", activation)
        self.assertIn("gpsDistanceAccumulator.reset()", activation)
        unregister = service[
            service.index("private fun unregisterActivitySources"):
            service.index("private fun handleLocationChanged")
        ]
        self.assertIn("gpsDistanceAccumulator.reset()", unregister)

        self.assertIn("sourceLabel: String? = null", gate)
        self.assertIn("MAX_FIX_GAP_MS = GpsFixGate.MAX_FIX_AGE_MS", helper)
        self.assertIn("sincePreviousMs > MAX_FIX_GAP_MS", helper)
        self.assertIn("MAX_ANCHOR_GAP_MS = 120_000L", helper)
        self.assertIn("observedGapSinceAnchorMs > MAX_ANCHOR_GAP_MS", helper)
        self.assertIn("movementAnchor.accuracyMetres + pendingWorstAccuracyMetres", helper)
        self.assertIn("pendingPathDistanceMetres += stepDistance", helper)
        self.assertIn("MAX_PATH_TO_NET_RATIO = 1.4", helper)
        self.assertIn("minOf(pendingPathDistanceMetres, netDisplacement * MAX_PATH_TO_NET_RATIO)", helper)
        self.assertIn("normalizeLongitudeDelta(lon2 - lon1)", metrics)


class GpsFixPresentationPolicySourceContractTest(unittest.TestCase):
    def test_fresh_rejected_fix_is_not_mislabeled_as_weak_accuracy(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "GpsFixPresentationPolicy.kt").read_text()
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()

        self.assertIn("GpsFixPresentationPolicy.state(", service)
        self.assertIn('return "filtered"', policy)
        self.assertIn("GpsFixPresentationPolicy.statusText(", service)
        self.assertIn('"filtered" -> "تم رصد الموقع', policy)
        self.assertIn("gpsFixState==='filtered'?", app)
        self.assertIn("gpsFixState==='permission'?t('activityPermissionNeeded')", app)
        self.assertIn("gpsFiltered:'", app)
        self.assertNotIn("gpsFixState==='weak'", app)


    def test_fused_request_respects_granted_location_precision(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()

        self.assertIn("val finePermissionGranted =", service)
        self.assertIn(".setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)", service)
        self.assertIn(".setWaitForAccurateLocation(finePermissionGranted)", service)
        self.assertNotIn(".setGranularity(Granularity.GRANULARITY_FINE)", service)


class GpsLocationSourceArbitrationSourceContractTest(unittest.TestCase):
    def test_fused_recovery_is_gated_and_releases_the_framework_source_before_acceptance(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityLocationFallbackPolicy.kt").read_text()

        callback = service[
            service.index("val callback = object : LocationCallback()"):
            service.index("fusedLocationCallback = callback")
        ]
        self.assertIn("legacyLocationProvidersRegistered", callback)
        self.assertIn('fix.sourceLabel?.equals("fused", ignoreCase = true) != true', callback)
        self.assertIn("GpsFixGate.acceptsSourceTransition(", callback)
        self.assertIn("var transitionPrevious = lastLocation?.takeIf { currentAcceptedFixFresh }?.toGpsFix()", callback)
        self.assertIn("result.locations", callback)
        self.assertIn(".sortedBy { it.elapsedRealtimeNanos }", callback)
        self.assertIn("transitionPrevious = fix", callback)
        gate = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "GpsFixGate.kt").read_text()
        self.assertIn("fun acceptsSourceTransition(", gate)
        self.assertIn("ActivityMetrics.averageSpeedKph(conservativeDisplacement, elapsedMs)", gate)
        self.assertIn("shouldPromoteFusedLocation(", callback)
        self.assertIn("promoteFusedLocationSource()", callback)

        promotion = service[
            service.index("private fun promoteFusedLocationSource()"):
            service.index("private fun registerLegacyLocationProviders")
        ]
        self.assertIn("removeLegacyLocationUpdates()", promotion)
        self.assertIn("legacyLocationProvider = null", promotion)
        self.assertIn("lastLocation = null", promotion)
        self.assertIn("gpsDistanceAccumulator.reset()", promotion)
        self.assertIn("currentSpeedKph = 0.0", promotion)

        self.assertIn("fusedFixElapsedMs = newestAcceptedFusedFix?.elapsedMs", callback)
        self.assertIn("currentAcceptedElapsedMs = currentAcceptedElapsedMs", callback)
        self.assertIn("if (fusedElapsed <= currentElapsed) return false", policy)
        self.assertIn("fusedAccuracy <= currentAccuracy", policy)
        self.assertIn("acceptedFusedLocations", callback)
        self.assertIn("it.second.elapsedMs > currentAcceptedElapsedMs", callback)

    def test_revoked_or_downgraded_permission_releases_an_unauthorized_framework_provider(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityLocationFallbackPolicy.kt").read_text()

        registration = service[
            service.index("private fun registerLegacyLocationProviders(mode: ActivityMode)"):
            service.index("private fun removeLegacyLocationUpdates()")
        ]
        permission_revocation = registration[:registration.index("val gpsProviderEnabled")]
        self.assertIn("if (!finePermissionGranted && !coarsePermissionGranted)", permission_revocation)
        self.assertIn("removeLegacyLocationUpdates()", permission_revocation)
        self.assertIn("lastLocation = null", permission_revocation)
        self.assertIn("lastAccuracyMetres = null", permission_revocation)

        self.assertIn("providerNoLongerAuthorized", registration)
        self.assertIn("isLegacyProviderAuthorized(", registration)
        self.assertIn("|| providerNoLongerAuthorized", registration)
        self.assertIn("fun isLegacyProviderAuthorized(", policy)

        watchdog = service[
            service.index("private val locationFallbackWatchdog"):
            service.index("// Each async FLP request")
        ]
        self.assertIn("legacyProviderPermissionInvalid", watchdog)
        self.assertIn("isLegacyProviderAuthorized(", watchdog)
        self.assertIn("shouldSuspendLocationSources", watchdog)
        self.assertIn("fusedCallbackRegistered = fusedLocationCallback != null", watchdog)
        self.assertIn("locationPermissionBlocked = true", watchdog)
        self.assertIn("shouldResumeLocationSources", watchdog)
        self.assertIn("registerActivitySources(mode)", watchdog)

        no_provider = registration[
            registration.index("if (selectedProvider == null)"):
            registration.index("if (selectedProvider != legacyLocationProvider)")
        ]
        self.assertIn("removeLegacyLocationUpdates()", no_provider)
        self.assertIn("lastLocation = null", no_provider)
        self.assertIn("lastObservedLocation = null", no_provider)
        self.assertIn("lastAccuracyMetres = null", no_provider)
        self.assertIn("lastObservedAccuracyMetres = null", no_provider)
        self.assertIn("gpsDistanceAccumulator.reset()", no_provider)
        self.assertIn("currentSpeedKph = 0.0", no_provider)

    def test_last_permission_revocation_removes_fused_and_regrant_restarts_location(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        watchdog = service[
            service.index("private val locationFallbackWatchdog"):
            service.index("// Each async FLP request")
        ]
        self.assertIn("fusedCallbackRegistered = fusedLocationCallback != null", watchdog)
        self.assertIn("registerLegacyLocationProviders(mode)", watchdog)
        self.assertIn("shouldResumeLocationSources", watchdog)
        self.assertIn("registerActivitySources(mode)", watchdog)

        registration = service[
            service.index("private fun registerLegacyLocationProviders(mode: ActivityMode)"):
            service.index("private fun removeLegacyLocationUpdates()")
        ]
        permission_cleanup = registration[:registration.index("val gpsProviderEnabled")]
        self.assertIn("locationPermissionBlocked = true", permission_cleanup)
        self.assertIn("removeFusedLocationUpdates()", permission_cleanup)

        callback = service[
            service.index("val callback = object : LocationCallback()"):
            service.index("fusedLocationCallback = callback")
        ]
        self.assertIn("if (!hasLocationPermission())", callback)
        self.assertIn("registerLegacyLocationProviders(mode)", callback)

    def test_framework_fallback_keeps_fused_recovery_callback_registered(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()

        registration = service[
            service.index("private fun registerLegacyLocationProviders(mode: ActivityMode)"):
            service.index("private fun removeLegacyLocationUpdates()")
        ]
        registered_start = registration.index("if (registered) {")
        registered_end = registration.index("} else {", registered_start)
        registered_block = registration[registered_start:registered_end]
        self.assertIn("legacyLocationProvidersRegistered = registered", registration)
        self.assertNotIn("locationRequestGeneration += 1L", registered_block)
        self.assertNotIn("fusedLocationCallback = null", registered_block)
        self.assertNotIn("fusedLocationClient.removeLocationUpdates", registered_block)

        teardown = service[
            service.index("private fun unregisterActivitySources()"):
            service.index("private fun handleLocationChanged(")
        ]
        self.assertIn("removeFusedLocationUpdates()", teardown)
        fused_teardown = service[
            service.index("private fun removeFusedLocationUpdates()"):
            service.index("private fun refreshLegacyProviderSelection()")
        ]
        self.assertIn("locationRequestGeneration += 1L", fused_teardown)
        self.assertIn("fusedLocationClient.removeLocationUpdates(callback)", fused_teardown)

class GpsStationarySpeedAccuracySourceContractTest(unittest.TestCase):
    def test_android_speed_accuracy_is_optional_and_drives_stationary_reanchoring(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        accumulator = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "GpsDistanceAccumulator.kt").read_text()

        self.assertIn("Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasSpeedAccuracy()", service)
        self.assertIn("speedAccuracyMetersPerSecond.toDouble()", service)
        self.assertIn("speedAccuracyMps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasSpeedAccuracy())", service)
        self.assertIn("else null", service)
        self.assertIn("fun isConfidentlyStationary(fix: GpsFix)", accumulator)
        self.assertIn("speed + speedAccuracy <= STATIONARY_SPEED_UPPER_BOUND_MPS", accumulator)
        self.assertIn("MIN_STATIONARY_CONFIRMATION_DURATION_MS = 3_000L", accumulator)
        self.assertIn("anchor = previousFix", accumulator)
        self.assertIn("clearPendingDisplacementCandidate()", accumulator)


    def test_activity_foreground_service_avoids_location_type_when_system_location_is_disabled(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityLocationFallbackPolicy.kt").read_text()

        self.assertIn("ActivityForegroundServiceTypePolicy.forActivity(", service)
        self.assertIn("locationServicesEnabled = runCatching { locationManager.isLocationEnabled }", service)
        self.assertIn("ActivityForegroundServiceKind.HEALTH -> ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH", service)
        self.assertIn("ActivityForegroundServiceKind.LOCATION -> ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION", service)
        self.assertIn("fun forActivity(", policy)
        self.assertIn("if (!startForegroundForCurrentSession(buildNotification()))", service)
        self.assertIn("foregroundStarted", service)
        self.assertIn("val locationEligible = hasLocationPermission()", service)
        self.assertIn("activityMode != null && locationEligible", service)


    def test_foreground_start_os_denials_return_blocked_and_preserve_restore_checkpoint(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        policy = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityLocationFallbackPolicy.kt").read_text()

        start = service[
            service.index("private fun startForegroundForCurrentSession("):
            service.index("private fun createNotificationChannel()")
        ]
        restore = service[
            service.index("private fun restorePersistedActivity()"):
            service.index("private fun buildNotification()")
        ]
        self.assertIn("catch (failure: RuntimeException)", start)
        self.assertIn("ActivityForegroundServiceStartFailurePolicy.isRecoverable(", start)
        self.assertIn("return false", start)
        self.assertIn("ForegroundServiceStartNotAllowedException", policy)
        restore_failure = restore[restore.index("if (!startForegroundForCurrentSession(buildNotification()))"):]
        self.assertIn("return false", restore_failure)
        self.assertNotIn("clearActivityCheckpoint()", restore_failure)



class ActivityFinishHandoffSourceContractTest(unittest.TestCase):
    def test_notification_and_in_app_stop_share_atomic_native_handoff(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        finish_start = service.index("private fun finishActivityInternal()")
        finish_end = service.index("private fun finishWorkoutInternal()", finish_start)
        finish = service[finish_start:finish_end]
        notification_start = service.index("private fun finishFromNotification()")
        notification_end = service.index("private fun stopCurrentSession(", notification_start)
        notification = service[notification_start:notification_end]
        persist_start = service.index("private fun persistFinishedActivitySnapshot(")
        persist_end = service.index("private fun finishActivityInternal()", persist_start)
        persist = service[persist_start:persist_end]

        self.assertIn("persistFinishedActivitySnapshot(final)", finish)
        self.assertIn("persistFinishedActivitySnapshot(final)", notification)
        self.assertIn("finishedActivityPayload(snapshot)", persist)
        self.assertIn("putString(PENDING_FINISHED_ACTIVITY_KEY", persist)
        self.assertIn("remove(ACTIVITY_CHECKPOINT_KEY)", persist)
        self.assertIn("forceSynchronously = true", persist)
        self.assertIn("commit = editor::commit", persist)
        self.assertIn("if (!persisted)", persist)
        self.assertIn("saveActivityCheckpoint(force = true)", finish)
        self.assertIn("saveActivityCheckpoint(force = true)", notification)

    def test_native_pending_snapshot_requires_matching_webview_ack_and_durable_promotion(self):
        service = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "ActivityTrackingService.kt").read_text()
        main = (ANDROID / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse" / "MainActivity.kt").read_text()
        take_start = service.index("fun takePendingFinishedActivitySnapshot(context: Context)")
        take_end = service.index("fun finishActivity(): ActivitySnapshot", take_start)
        take = service[take_start:take_end]

        self.assertIn('private const val WEB_PREFS_NAME = "thf_fitness_v2_local"', service)
        self.assertIn('private const val WEB_FINISHED_ACTIVITY_ACK_KEY = "web_activityFinishAck"', service)
        self.assertIn('private const val PREFS = "thf_fitness_v2_local"', main)
        self.assertIn('putString("web_$key", value.orEmpty())', main)
        self.assertIn("PENDING_FINISHED_ACTIVITY_ACK_KEY", take)
        self.assertIn("ActivityFinishHandoffPolicy.hasMatchingAcknowledgement", take)
        self.assertIn("val prepared = prefs.edit().putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, pendingId).commit()", take)
        self.assertIn("val removed = prefs.edit()", take)
        self.assertIn("putString(PENDING_FINISHED_ACTIVITY_ACK_KEY, pendingId)", take)
        self.assertIn(".apply()", take)
        self.assertNotIn("prefs.edit().remove(PENDING_FINISHED_ACTIVITY_KEY).apply()", take)

    def test_webview_ack_follows_verified_persistent_history_write_for_both_stop_paths(self):
        app = (ANDROID / "app" / "src" / "main" / "assets" / "pulse" / "app.js").read_text()
        self.assertIn("let storeDurable = false", app)
        persist_start = app.index("function persistFinishedActivity(snapshot,notify=false)")
        persist_end = app.index("function acknowledgeFinishedActivity(snapshot)", persist_start)
        persist = app[persist_start:persist_end]
        ack_start = persist_end
        ack_end = app.index("function recoverPendingActivitySession()", ack_start)
        acknowledge = app[ack_start:ack_end]
        recover_start = ack_end
        recover_end = app.index("function stopAndSaveActivity()", recover_start)
        recover = app[recover_start:recover_end]
        stop_start = recover_end
        stop_end = app.index("function renderActivityHistory()", stop_start)
        stop = app[stop_start:stop_end]

        self.assertIn("if(!storeDurable", persist)
        self.assertLess(persist.index("store.setItem"), persist.index("store.getItem"))
        self.assertLess(persist.index("store.getItem"), persist.index("return true"))
        self.assertLess(acknowledge.index("N.setPref('activityFinishAck',id)"), acknowledge.index("N.takePendingFinishedActivitySnapshot()"))
        self.assertIn("if(!remainingRaw)return true", acknowledge)
        self.assertIn("if(!remaining)return false", acknowledge)
        self.assertLess(recover.index("persistFinishedActivity(snapshot,false)"), recover.index("acknowledgeFinishedActivity(snapshot)"))
        self.assertLess(stop.index("persistFinishedActivity(snapshot,true)"), stop.index("acknowledgeFinishedActivity(snapshot)"))
        self.assertIn("catch", stop)
        self.assertIn("activityFinishRetry", app)


if __name__ == "__main__":
    unittest.main()
