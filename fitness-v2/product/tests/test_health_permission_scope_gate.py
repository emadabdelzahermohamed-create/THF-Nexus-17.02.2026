from pathlib import Path
import re
import xml.etree.ElementTree as ET
import unittest


ROOT = Path(__file__).resolve().parents[3]
MANIFEST_PATH = (
    ROOT
    / "fitness-v2"
    / "android"
    / "app"
    / "src"
    / "main"
    / "AndroidManifest.xml"
)
HEALTH_REPOSITORY_PATH = (
    ROOT
    / "fitness-v2"
    / "android"
    / "app"
    / "src"
    / "main"
    / "java"
    / "com"
    / "topherofit"
    / "thf"
    / "pulse"
    / "HealthConnectRepository.kt"
)
MAIN_ACTIVITY_PATH = (
    ROOT
    / "fitness-v2"
    / "android"
    / "app"
    / "src"
    / "main"
    / "java"
    / "com"
    / "topherofit"
    / "thf"
    / "pulse"
    / "MainActivity.kt"
)

HEALTH_READ_POLICY_PATH = (
    ROOT
    / "fitness-v2"
    / "android"
    / "app"
    / "src"
    / "main"
    / "java"
    / "com"
    / "topherofit"
    / "thf"
    / "pulse"
    / "HealthReadPermissionPolicy.kt"
)
ANDROID_NAME = "{http://schemas.android.com/apk/res/android}name"

# This is the current reviewed canonical scope, not a blanket approval for future
# Health data types. Expand it only with matching declaration/privacy and device
# evidence for the exact candidate.
CANONICAL_HEALTH_PERMISSIONS = {
    "android.permission.health.READ_STEPS",
    "android.permission.health.READ_EXERCISE",
    "android.permission.health.WRITE_EXERCISE",
    "android.permission.health.READ_DISTANCE",
    "android.permission.health.READ_ACTIVE_CALORIES_BURNED",
}

DEFERRED_HEALTH_PERMISSIONS = {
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
}


class HealthPermissionScopeGateTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root = ET.parse(MANIFEST_PATH).getroot()
        cls.permissions = {
            node.get(ANDROID_NAME)
            for node in root.findall("uses-permission")
            if (node.get(ANDROID_NAME) or "").startswith(
                "android.permission.health."
            )
        }
        cls.health_repository = HEALTH_REPOSITORY_PATH.read_text(encoding="utf-8")
        cls.health_read_policy = HEALTH_READ_POLICY_PATH.read_text(encoding="utf-8")
        cls.main_activity = MAIN_ACTIVITY_PATH.read_text(encoding="utf-8")

    def test_canonical_health_surface_matches_the_reviewed_allowlist(self):
        self.assertEqual(CANONICAL_HEALTH_PERMISSIONS, self.permissions)

    def test_existing_exercise_permission_covers_session_import_scope(self):
        self.assertIn("android.permission.health.READ_EXERCISE", self.permissions)
        self.assertFalse(any("SWIMMING" in item for item in self.permissions))

    def test_heart_rate_permission_stays_deferred_until_its_own_gate_passes(self):
        self.assertNotIn(
            "android.permission.health.READ_HEART_RATE", self.permissions
        )

    def test_broad_wellness_and_clinical_expansion_stays_out_of_canonical(self):
        self.assertTrue(DEFERRED_HEALTH_PERMISSIONS.isdisjoint(self.permissions))

    def test_no_heart_rate_reader_path_exists_without_a_real_optional_feature(self):
        # A manifest-only check is insufficient: a future reader could accidentally
        # request HR records without the matching permission or consent UX. Keep the
        # canonical read plan limited to the four currently implemented record families.
        metric_enum = re.search(
            r"enum class HealthReadMetric\s*\{([^}]*)\}",
            self.health_read_policy,
            re.DOTALL,
        )
        self.assertIsNotNone(metric_enum)
        declared_metrics = set(
            re.findall(r"^\s*([A-Z][A-Z_]+)\s*,?\s*$", metric_enum.group(1), re.MULTILINE)
        )
        self.assertEqual(
            {"STEPS", "EXERCISE_SESSIONS", "DISTANCE", "ACTIVE_CALORIES"},
            declared_metrics,
        )

        mapping_block = self.health_repository.split(
            "val READ_PERMISSION_BY_METRIC:", 1
        )[1].split("val READ_PERMISSIONS:", 1)[0]
        mapped_record_families = set(
            re.findall(
                r"HealthReadMetric\.([A-Z_]+)\s+to\s+HealthPermission\.getReadPermission\((\w+)::class\)",
                mapping_block,
            )
        )
        self.assertEqual(
            {
                ("STEPS", "StepsRecord"),
                ("EXERCISE_SESSIONS", "ExerciseSessionRecord"),
                ("DISTANCE", "DistanceRecord"),
                ("ACTIVE_CALORIES", "ActiveCaloriesBurnedRecord"),
            },
            mapped_record_families,
        )
        self.assertNotIn("HeartRateRecord", self.health_repository)
        self.assertNotIn("READ_HEART_RATE", self.permissions)
        self.assertNotIn("READ_RESTING_HEART_RATE", self.permissions)

    def test_read_and_write_permission_launchers_remain_separate(self):
        write_block = re.search(
            r"val WRITE_PERMISSIONS: Set<String> = setOf\((.*?)\n        \)",
            self.health_repository,
            re.DOTALL,
        )
        self.assertIsNotNone(write_block)
        self.assertEqual(
            ["ExerciseSessionRecord::class"],
            re.findall(
                r"HealthPermission\.getWritePermission\(([^)]+)\)",
                write_block.group(1),
            ),
        )

        read_request = re.search(
            r"private fun requestHealthPermissions\(\)\s*\{(.*?)\n    \}",
            self.main_activity,
            re.DOTALL,
        )
        write_request = re.search(
            r"private fun requestHealthWritePermission\(\)\s*\{(.*?)\n    \}",
            self.main_activity,
            re.DOTALL,
        )
        self.assertIsNotNone(read_request)
        self.assertIsNotNone(write_request)

        read_body = read_request.group(1)
        write_body = write_request.group(1)
        self.assertIn(
            "healthReadPermissionLauncher.launch(HealthConnectRepository.READ_PERMISSIONS)",
            read_body,
        )
        self.assertNotIn("healthWritePermissionLauncher", read_body)
        self.assertNotIn("WRITE_PERMISSIONS", read_body)
        self.assertIn(
            "healthWritePermissionLauncher.launch(HealthConnectRepository.WRITE_PERMISSIONS)",
            write_body,
        )
        self.assertNotIn("healthReadPermissionLauncher", write_body)
        self.assertNotIn("READ_PERMISSIONS", write_body)


if __name__ == "__main__":
    unittest.main()
