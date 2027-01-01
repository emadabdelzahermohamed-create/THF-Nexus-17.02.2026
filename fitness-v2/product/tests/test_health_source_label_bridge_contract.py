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

    def test_repository_projects_a_deduplicated_source_set_before_snapshot(self):
        legacy_projection = (
            "val origins = reconciledEntries.map { it.evidence.dataOrigin }"
            ".filter { it.isNotBlank() }.toSet()"
        )
        stable_projection = (
            "val origins = HealthRecordProvenancePresentationPolicy."
            "sourceLabels(recordProvenance)"
        )
        self.assertTrue(
            legacy_projection in self.repository or stable_projection in self.repository,
            "Health snapshot must derive origins from the deduplicated legacy set or "
            "the stable provenance-label projection.",
        )
        self.assertRegex(self.repository, r"origins\s*=\s*origins\s*,")

        # Once the source-label projection lands, it must remain a sorted unique set.
        if stable_projection in self.repository:
            self.assertIn("toSortedSet()", self.presentation)
            self.assertIn('when (summary.sourceLabel)', self.presentation)

    def test_provenance_summary_omits_record_ids_and_device_identity_fields(self):
        summary = re.search(
            r"data class HealthRecordProvenanceSummary\s*\((.*?)\n\)",
            self.presentation,
            re.DOTALL,
        )
        self.assertIsNotNone(summary)
        fields = set(re.findall(r"val\s+(\w+)\s*:", summary.group(1)))
        for private_field in (
            "recordId",
            "clientRecordId",
            "deviceManufacturer",
            "deviceModel",
        ):
            with self.subTest(private_field=private_field):
                self.assertNotIn(private_field, fields)
        self.assertIn("recordKey", fields)

    def test_android_health_sync_bridge_sends_aggregate_origins_not_record_identity(self):
        sync_start = self.main_activity.index("private suspend fun syncHealthInternal()")
        sync_end = self.main_activity.index(
            "private fun enqueueSummaryForHealth", sync_start
        )
        sync_block = self.main_activity[sync_start:sync_end]
        payload_start = sync_block.index('dispatch(\n                        "thf:health-sync"')
        payload_end = sync_block.index(
            "\n                    )\n                }\n                .onFailure",
            payload_start,
        )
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
