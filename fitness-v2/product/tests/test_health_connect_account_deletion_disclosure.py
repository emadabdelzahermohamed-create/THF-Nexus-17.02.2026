from html import unescape
from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[3]
PRIVACY_PATH = ROOT / "fitness-v2" / "appdeploy" / "public" / "privacy.html"
DELETION_PATH = ROOT / "fitness-v2" / "appdeploy" / "public" / "account-deletion.html"


def visible_text(path):
    source = path.read_text(encoding="utf-8")
    return re.sub(r"\s+", " ", unescape(re.sub(r"<[^>]+>", " ", source))).casefold()


class HealthConnectAccountDeletionDisclosureTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.privacy = visible_text(PRIVACY_PATH)
        cls.deletion = visible_text(DELETION_PATH)

    def test_privacy_policy_describes_current_health_connect_read_and_write_scope(self):
        for phrase in (
            "steps, exercise sessions, distance and active calories",
            "write_exercise",
            "activity type, title, start and end times, and optional notes",
            "does not request heart-rate, sleep, weight or blood-pressure data",
        ):
            with self.subTest(phrase=phrase):
                self.assertIn(phrase, self.privacy)

    def test_privacy_policy_explains_on_device_processing_and_deletion_boundary(self):
        self.assertIn("are not sent to the thf fitness server", self.privacy)
        self.assertIn("does not currently delete exercisesessionrecord entries", self.privacy)
        self.assertIn("manage or delete them separately", self.privacy)
        self.assertIn("does not erase records already stored there", self.privacy)

    def test_account_deletion_page_discloses_health_connect_records_are_separate(self):
        self.assertIn("does not currently delete exercisesessionrecord entries", self.deletion)
        self.assertIn("stored separately by health connect on your device", self.deletion)
        self.assertIn("manage or delete them separately", self.deletion)
        self.assertIn("revoking the relevant thf fitness health connect permission", self.deletion)
        self.assertIn("corresponding future read or write", self.deletion)


if __name__ == "__main__":
    unittest.main()
