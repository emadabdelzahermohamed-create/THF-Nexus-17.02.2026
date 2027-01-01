from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[3]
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
PROVENANCE_PRESENTATION_PATH = (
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
    / "HealthRecordProvenancePresentationPolicy.kt"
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


class HealthSourceLabelBridgeContractTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.repository = HEALTH_REPOSITORY_PATH.read_text(encoding="utf-8")
        cls.presentation = PROVENANCE_PRESENTATION_PATH.read_text(encoding="utf-8")
        cls.main_activity = MAIN_ACTIVITY_PATH.read_text(encoding="utf-8")

    def test_repository_reduces_record_evidence_to_stable_labels_before_snapshot(self):
        self.assertIn(
            "val origins = HealthRecordProvenancePresentationPolicy.sourceLabels(recordProvenance)",
            self.repository,
        )
        self.assertRegex(self.repository, r"origins\s*=\s*origins\s*,")

    def test_presentation_policy_uses_fixed_bilingual_labels_and_hides_raw_source(self):
        labels = (
            "Your phone / هاتفك",
            "Google Fit",
            "Samsung Health",
            "Other health app / تطبيق صحي آخر",
            "Connected wearable / جهاز قابل للارتداء متصل",
        )
        for label in labels:
            with self.subTest(label=label):
                self.assertIn(label, self.presentation)

        self.assertIn("val sourcePackage: String?", self.presentation)
        self.assertIn("sourcePackage = null", self.presentation)
        self.assertIn('when (summary.sourceLabel)', self.presentation)

    def test_android_health_sync_bridge_sends_aggregate_labels_not_raw_record_identity(self):
        sync_start = self.main_activity.index("private suspend fun syncHealthInternal()")
        sync_end = self.main_activity.index(
            "private fun enqueueSummaryForHealth", sync_start
        )
        sync_block = self.main_activity[sync_start:sync_end]
        payload_start = sync_block.index('dispatch(\n                        "thf:health-sync"')
        payload_end = sync_block.index("\n                    )\n                }\n                .onFailure", payload_start)
        payload = sync_block[payload_start:payload_end]

        self.assertIn('.put("origins", JSONArray(snapshot.origins.sorted()))', payload)
        for forbidden_field in (
            "recordProvenance",
            "dataOrigin",
            "sourcePackage",
            "recordId",
            "clientRecordId",
            "deviceManufacturer",
            "deviceModel",
            "syntheticPackageName",
        ):
            with self.subTest(forbidden_field=forbidden_field):
                self.assertNotRegex(
                    payload,
                    rf'\.put\(\s*"{re.escape(forbidden_field)}"',
                )


if __name__ == "__main__":
    unittest.main()
