from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
SERVICE = ROOT / "android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt"
CHECKPOINT = ROOT / "android/app/src/main/java/com/topherofit/thf/pulse/ActivitySessionCheckpoint.kt"


class ActivityPauseCheckpointContractTest(unittest.TestCase):
    def test_pause_origin_is_written_with_the_checkpoint_and_pause_flag(self):
        service = SERVICE.read_text()
        pause_start = service.index("private fun pauseActivityInternal()")
        resume_start = service.index("private fun resumeActivityInternal()", pause_start)
        pause = service[pause_start:resume_start]
        self.assertLess(
            pause.index("activityPauseStartedElapsedMs = SystemClock.elapsedRealtime()"),
            pause.index("saveActivityCheckpoint(force = true)"),
        )

        save_start = service.index("private fun saveActivityCheckpoint(")
        save_end = service.index("private fun clearActivityCheckpoint()", save_start)
        save = service[save_start:save_end]
        self.assertIn(
            "pausedAtElapsedMs = activityPauseStartedElapsedMs.takeIf { activityPaused && it > 0L }",
            save,
        )
        self.assertIn('.putBoolean("activity_paused", activityPaused)', save)

    def test_restore_uses_the_versioned_pause_marker_as_a_fail_safe_source_of_truth(self):
        service = SERVICE.read_text()
        self.assertIn(
            'val paused = prefs.getBoolean("activity_paused", false) || checkpoint.pausedAtElapsedMs != null',
            service,
        )
        self.assertIn(
            'val restorePaused = getSharedPreferences(ACTIVITY_CHECKPOINT_PREFS, MODE_PRIVATE).getBoolean("activity_paused", false) || checkpoint.pausedAtElapsedMs != null',
            service,
        )

    def test_codec_excludes_paused_time_before_the_last_save_from_session_and_activation_clocks(self):
        checkpoint = CHECKPOINT.read_text()
        self.assertIn('private const val VERSION_V4 = "4"', checkpoint)
        self.assertIn("private fun pausedDurationAtSaveMs(checkpoint: ActivitySessionCheckpoint)", checkpoint)
        self.assertIn(
            "return checkpoint.startedAtElapsedMs + pausedDurationAtSaveMs(checkpoint) + interruptedMs",
            checkpoint,
        )
        self.assertIn(
            "return activated + pausedDurationAtSaveMs(checkpoint) + interruptedMs",
            checkpoint,
        )
        self.assertIn("checkpoint.pausedAtElapsedMs != null", checkpoint)


if ( __name__ == "__main__"):
    unittest.main()
