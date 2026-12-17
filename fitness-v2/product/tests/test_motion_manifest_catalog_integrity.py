import hashlib
import json
import re
import unittest
from pathlib import Path, PurePosixPath


ROOT = Path(__file__).resolve().parents[3]
PULSE = ROOT / "fitness-v2" / "android" / "app" / "src" / "main" / "assets" / "pulse"
CATALOG_PATH = PULSE / "data" / "exercises.json"
MOTION_PATH = PULSE / "data" / "motion-manifest.json"
VIDEO_LICENSES_PATH = PULSE / "data" / "video-licenses.json"


def load_json_without_duplicate_keys(path):
    def reject_duplicate_keys(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"duplicate JSON key {key!r} in {path}")
            result[key] = value
        return result

    return json.loads(
        path.read_text(encoding="utf-8"),
        object_pairs_hook=reject_duplicate_keys,
    )


class MotionManifestCatalogIntegrityTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = load_json_without_duplicate_keys(CATALOG_PATH)
        cls.motion = load_json_without_duplicate_keys(MOTION_PATH)
        cls.video_licenses = load_json_without_duplicate_keys(VIDEO_LICENSES_PATH)["videos"]
        cls.catalog_ids = {exercise["id"] for exercise in cls.catalog}

    def test_every_motion_entry_targets_an_existing_catalog_exercise(self):
        self.assertEqual(len(self.catalog), len(self.catalog_ids), "duplicate exercise IDs in catalog")
        missing = sorted(set(self.motion) - self.catalog_ids)
        self.assertEqual([], missing, "motion manifest contains orphan exercise IDs")

    def test_every_motion_asset_is_safe_present_and_matches_its_sha256(self):
        pulse_root = PULSE.resolve()
        for exercise_id, entry in self.motion.items():
            with self.subTest(exercise_id=exercise_id):
                asset_name = entry.get("asset")
                self.assertIsInstance(asset_name, str)
                self.assertTrue(asset_name)
                self.assertNotIn("\\\\", asset_name, "asset paths must use portable POSIX separators")

                relative = PurePosixPath(asset_name)
                self.assertFalse(relative.is_absolute())
                self.assertNotIn("..", relative.parts)

                asset = (PULSE / Path(*relative.parts)).resolve()
                try:
                    asset.relative_to(pulse_root)
                except ValueError:
                    self.fail(f"asset escapes the app asset directory: {asset_name}")

                self.assertTrue(asset.is_file(), f"missing motion asset: {asset_name}")
                expected = entry.get("sha256", "")
                self.assertRegex(expected, r"^[0-9a-f]{64}$")
                actual = hashlib.sha256(asset.read_bytes()).hexdigest()
                self.assertEqual(expected, actual, f"asset hash mismatch: {asset_name}")

                kind = entry.get("kind")
                if kind == "offline_video":
                    self.assertEqual(".mp4", asset.suffix.lower())
                elif kind == "verified_frame_sequence":
                    self.assertEqual(".webm", asset.suffix.lower())
                else:
                    self.fail(f"unsupported motion kind for {exercise_id}: {kind!r}")

    def test_verified_frame_sequences_have_consistent_timing_metadata(self):
        frame_entries = {
            exercise_id: entry
            for exercise_id, entry in self.motion.items()
            if entry.get("kind") == "verified_frame_sequence"
        }
        self.assertTrue(frame_entries, "expected at least one audited frame sequence")

        for exercise_id, entry in frame_entries.items():
            with self.subTest(exercise_id=exercise_id):
                frame_count = entry.get("sourceFrameCount")
                fps = entry.get("fps")
                duration = entry.get("durationSeconds")
                self.assertIsInstance(frame_count, int)
                self.assertGreaterEqual(frame_count, 2)
                self.assertIsInstance(fps, (int, float))
                self.assertGreater(fps, 0)
                self.assertIsInstance(duration, (int, float))
                self.assertGreater(duration, 0)
                self.assertAlmostEqual(frame_count / fps, duration, delta=0.001)
                self.assertNotIn("licenseId", entry)

    def test_video_license_registry_references_only_catalog_video_entries(self):
        license_ids = [entry["exerciseId"] for entry in self.video_licenses]
        self.assertEqual(len(license_ids), len(set(license_ids)), "duplicate exercise IDs in video license registry")

        manifest_video_ids = {
            exercise_id
            for exercise_id, entry in self.motion.items()
            if entry.get("kind") == "offline_video"
        }
        self.assertEqual(manifest_video_ids, set(license_ids))
        self.assertTrue(set(license_ids).issubset(self.catalog_ids))

        frame_ids = {
            exercise_id
            for exercise_id, entry in self.motion.items()
            if entry.get("kind") == "verified_frame_sequence"
        }
        self.assertTrue(frame_ids.isdisjoint(set(license_ids)))


if __name__ == "__main__":
    unittest.main()
