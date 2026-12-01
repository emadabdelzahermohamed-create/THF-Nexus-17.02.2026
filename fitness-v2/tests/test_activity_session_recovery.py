from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
PKG = ROOT / "fitness-v2" / "android" / "app" / "src" / "main" / "java" / "com" / "topherofit" / "thf" / "pulse"
SERVICE = PKG / "ActivityTrackingService.kt"
MAIN = PKG / "MainActivity.kt"
CHECKPOINT = PKG / "ActivitySessionCheckpoint.kt"


class ActivitySessionRecoveryContractTest(unittest.TestCase):
    def test_live_activity_has_durable_checkpoint_and_null_intent_restore(self):
        service = SERVICE.read_text()
        checkpoint = CHECKPOINT.read_text()

        self.assertTrue(CHECKPOINT.exists(), "active session checkpoint codec/store contract is missing")
        for marker in (
            "data class ActivitySessionCheckpoint",
            "object ActivitySessionCheckpointCodec",
            "fun encode(",
            "fun decode(",
            "fun canRestore(",
        ):
            self.assertIn(marker, checkpoint)

        for marker in (
            "restorePersistedActivity",
            "saveActivityCheckpoint",
            "clearActivityCheckpoint",
            "if (intent == null)",
            "onTaskRemoved",
        ):
            self.assertIn(marker, service)

        self.assertIn("ActivitySessionCheckpointCodec.canRestore", service)

    def test_main_activity_reopen_requests_restore_before_host_motion_resumes(self):
        source = MAIN.read_text()
        start = source.index("override fun onResume()")
        end = source.index("override fun onPause()", start)
        on_resume = source[start:end]

        self.assertIn("ActivityTrackingService.restorePersistedActivityIfAvailable(this)", on_resume)
        self.assertIn("val activityRestorePending", on_resume)
        self.assertIn("!activityRestorePending", on_resume)
        self.assertLess(
            on_resume.index("restorePersistedActivityIfAvailable"),
            on_resume.index("motionEngine.onHostResume()"),
        )

    def test_service_has_explicit_reopen_restore_action_and_boot_identity(self):
        source = SERVICE.read_text()

        self.assertIn("ACTION_RESTORE_ACTIVITY", source)
        self.assertIn("Settings.Global.BOOT_COUNT", source)
        self.assertIn("bootCount = readBootCount(this)", source)
        self.assertIn("readBootCount(context)", source)
        self.assertIn("canRestore(checkpoint, nowElapsed, bootCount)", source)


    def test_restore_dispatch_failure_is_truthful_and_checkpoint_is_not_cleared(self):
        service = (ANDROID / "app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt").read_text()
        dispatch = (ANDROID / "app/src/main/java/com/topherofit/thf/pulse/ActivityRestoreDispatch.kt").read_text()
        self.assertIn("ActivityRestoreDispatch.attempt", service)
        self.assertNotIn("runCatching { startForegroundCompat(context, intent) }", service)
        self.assertIn("onRejected = { lastActivitySnapshot = lastActivitySnapshot.copy(active = false", service)
        restore = service[service.index("fun restorePersistedActivityIfAvailable"):service.index("private fun readBootCount")]
        failed_dispatch = restore[restore.index("ActivityRestoreDispatch.attempt"):]
        self.assertNotIn("remove(ACTIVITY_CHECKPOINT_KEY)", failed_dispatch)
        self.assertIn("catch (_: RuntimeException)", dispatch)
        self.assertIn("if (accepted) onAccepted() else onRejected()", dispatch)
        self.assertIn("return accepted", dispatch)


    def test_step_activation_requires_sustained_evidence_and_discards_unconfirmed_warmup(self):
        gate = (PKG / "ActivityActivationGate.kt").read_text()
        service = SERVICE.read_text()
        self.assertIn("ActivityStepActivationPolicy.confirmedSteps", gate)
        self.assertIn("activityStepEvidenceBaseline", service)
        self.assertIn("activityStepEvidenceStartedElapsedMs", service)
        self.assertIn("val trustedStepDelta = ActivityStepActivationPolicy.confirmedSteps", service)
        self.assertIn("activityStepBaseline = currentRawCounter - creditedSteps.toFloat()", service)
        self.assertIn("activityStepDelta = creditedSteps", service)

    def test_notification_finish_atomically_commits_pending_snapshot_and_removes_checkpoint(self):
        service = SERVICE.read_text()
        start = service.index("private fun finishFromNotification()")
        end = service.index("private fun stopCurrentSession(", start)
        finish = service[start:end]

        self.assertIn("val previousPendingFinished", finish)
        self.assertIn("putString(PENDING_FINISHED_ACTIVITY_KEY, payload.toString())", finish)
        self.assertIn(".remove(ACTIVITY_CHECKPOINT_KEY)", finish)
        self.assertIn('.remove("activity_paused")', finish)
        self.assertIn("forceSynchronously = true", finish)
        self.assertIn("commit = editor::commit", finish)
        self.assertIn("if (!persisted)", finish)
        self.assertIn("saveActivityCheckpoint(force = true)", finish)
        self.assertIn("rollback.apply()", finish)
        self.assertLess(finish.index("if (!persisted)"), finish.index("stopCurrentSession()"))

    def test_in_app_finish_stays_live_when_checkpoint_clear_is_not_durable(self):
        service = SERVICE.read_text()
        finish_start = service.index("private fun finishActivityInternal()")
        finish_end = service.index("private fun finishWorkoutInternal()", finish_start)
        finish = service[finish_start:finish_end]

        clear_start = service.index("private fun clearActivityCheckpoint(): Boolean")
        clear_end = service.index("private fun restorePersistedActivity()", clear_start)
        clear = service[clear_start:clear_end]

        self.assertIn("if (!clearActivityCheckpoint())", finish)
        self.assertLess(finish.index("if (!clearActivityCheckpoint())"), finish.index("unregisterActivitySources()"))
        self.assertIn("saveActivityCheckpoint(force = true)", finish)
        self.assertIn("throw IllegalStateException", finish)
        self.assertIn("return false", clear)
        self.assertIn("return true", clear)
        self.assertLess(clear.index("if (!persisted)"), clear.index("lastActivityCheckpointWriteElapsedMs = 0L"))


if __name__ == "__main__":
    unittest.main()
