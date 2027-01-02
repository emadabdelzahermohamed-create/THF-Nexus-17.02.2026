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
REPOSITORY_PATH = (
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

ANDROID_NAME = "{http://schemas.android.com/apk/res/android}name"
HEALTH_PERMISSION_PREFIX = "android.permission.health."

EXPECTED_HEALTH_PERMISSIONS = {
    "android.permission.health.READ_STEPS",
    "android.permission.health.READ_EXERCISE",
    "android.permission.health.WRITE_EXERCISE",
    "android.permission.health.READ_DISTANCE",
    "android.permission.health.READ_ACTIVE_CALORIES_BURNED",
}


class HealthPermissionMinimumScopeContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.manifest = ET.parse(MANIFEST_PATH).getroot()
        cls.repository = REPOSITORY_PATH.read_text(encoding="utf-8")

    def test_manifest_declares_only_the_five_current_health_features(self):
        declared = {
            element.attrib[ANDROID_NAME]
            for element in self.manifest
            if element.tag.startswith("uses-permission")
            and element.attrib.get(ANDROID_NAME, "").startswith(HEALTH_PERMISSION_PREFIX)
        }
        self.assertEqual(
            declared,
            EXPECTED_HEALTH_PERMISSIONS,
            "Health Connect permissions must remain limited to steps, exercise "
            "sessions, distance, active calories, and writing completed exercise sessions.",
        )

    def test_read_permission_map_is_one_to_one_and_feature_specific(self):
        start = self.repository.index("val READ_PERMISSION_BY_METRIC")
        end = self.repository.index("val READ_PERMISSIONS", start)
        block = self.repository[start:end]
        mappings = re.findall(
            r"HealthReadMetric\.(\w+)\s+to\s+HealthPermission\.getReadPermission\((\w+)::class\)",
            block,
        )
        self.assertEqual(
            dict(mappings),
            {
                "STEPS": "StepsRecord",
                "EXERCISE_SESSIONS": "ExerciseSessionRecord",
                "DISTANCE": "DistanceRecord",
                "ACTIVE_CALORIES": "ActiveCaloriesBurnedRecord",
            },
        )
        self.assertEqual(len(mappings), len({permission for _, permission in mappings}))

    def test_write_scope_is_only_completed_exercise_sessions(self):
        start = self.repository.index("val WRITE_PERMISSIONS")
        end = self.repository.index("val REQUIRED_PERMISSIONS", start)
        block = self.repository[start:end]
        writes = re.findall(
            r"HealthPermission\.getWritePermission\((\w+)::class\)",
            block,
        )
        self.assertEqual(writes, ["ExerciseSessionRecord"])

        write_start = self.repository.index("suspend fun writeWorkout")
        write_end = self.repository.index(
            "private fun HealthRecordEntry.toMetricSourceCandidate",
            write_start,
        )
        write_path = self.repository[write_start:write_end]
        self.assertIn(
            "writePermission in client.permissionController.getGrantedPermissions()",
            write_path,
        )
        self.assertLess(
            write_path.index("writePermission in client.permissionController.getGrantedPermissions()"),
            write_path.index("client.insertRecords(listOf(record))"),
        )

    def test_each_health_read_is_guarded_by_its_own_grant(self):
        start = self.repository.index("suspend fun readRecent")
        end = self.repository.index("suspend fun writeWorkout", start)
        read_path = self.repository[start:end]
        expected_guards = {
            "STEPS": "StepsRecord",
            "DISTANCE": "DistanceRecord",
            "ACTIVE_CALORIES": "ActiveCaloriesBurnedRecord",
            "EXERCISE_SESSIONS": "ExerciseSessionRecord",
        }
        for metric, record in expected_guards.items():
            with self.subTest(metric=metric):
                pattern = (
                    rf"if\s*\(readPlan\.canRead\(HealthReadMetric\.{metric}\)\)"
                    rf"\s*\{{\s*readAll\(client,\s*{record}::class"
                )
                self.assertRegex(read_path, pattern)

    def test_heart_rate_and_unrelated_health_records_are_not_requested(self):
        forbidden = (
            "READ_HEART_RATE",
            "HeartRateRecord",
            "READ_SLEEP",
            "SleepSessionRecord",
            "READ_WEIGHT",
            "WeightRecord",
            "READ_BLOOD_PRESSURE",
            "BloodPressureRecord",
            "READ_BLOOD_GLUCOSE",
            "BloodGlucoseRecord",
        )
        for token in forbidden:
            with self.subTest(token=token):
                self.assertNotIn(token, self.repository)
                manifest_text = ET.tostring(self.manifest, encoding="unicode")
                self.assertNotIn(token, manifest_text)


if __name__ == "__main__":
    unittest.main()
