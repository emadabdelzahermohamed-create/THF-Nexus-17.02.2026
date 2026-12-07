from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
BUILD = ROOT / "android/app/build.gradle"
SERVICE = ROOT / "android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt"
APP = ROOT / "android/app/src/main/assets/pulse/app.js"


class GpsFusedLocationContractTest(unittest.TestCase):
    def test_fused_request_is_high_accuracy_fresh_and_permission_aware(self):
        build = BUILD.read_text()
        service = SERVICE.read_text()
        self.assertIn("com.google.android.gms:play-services-location:21.3.0", build)
        self.assertIn("LocationServices.getFusedLocationProviderClient", service)

        request_start = service.index(
            "val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1_000L)"
        )
        permission_start = service.rfind("val finePermissionGranted", 0, request_start)
        self.assertGreaterEqual(permission_start, 0)
        permission_assignment = service[permission_start:request_start]
        self.assertIn(
            "checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)",
            permission_assignment,
        )
        self.assertIn("PackageManager.PERMISSION_GRANTED", permission_assignment)

        request_end = service.index(".build()", request_start)
        request = service[request_start:request_end]
        for required in (
            ".setMinUpdateIntervalMillis(1_000L)",
            ".setMaxUpdateAgeMillis(0L)",
            ".setMinUpdateDistanceMeters(1f)",
            ".setMaxUpdateDelayMillis(0L)",
            ".setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)",
            ".setWaitForAccurateLocation(finePermissionGranted)",
        ):
            self.assertIn(required, request)
        self.assertNotIn(".setWaitForAccurateLocation(true)", request)

    def test_weak_fixes_are_observed_but_cannot_enter_route_or_distance(self):
        service = SERVICE.read_text()
        handler_start = service.index("private fun handleLocationChanged")
        converter_start = service.index('@Suppress("DEPRECATION")', handler_start)
        handler = service[handler_start:converter_start]

        observed = handler.index("lastObservedLocation = Location(location)")
        rejection = handler.index("if (!GpsFixGate.accepts", observed)
        gate = handler.index("GpsFixGate.accepts", rejection)
        distance = handler.index("val distanceCredit", rejection)
        accepted = handler.index("lastLocation = Location(location)", distance)
        self.assertLess(observed, rejection)
        self.assertLess(rejection, gate)
        self.assertLess(gate, distance)
        self.assertLess(distance, accepted)

        rejected_path = handler[rejection:distance]
        self.assertIn("publishActivitySnapshot()", rejected_path)
        self.assertIn("return", rejected_path)

        app = APP.read_text()
        self.assertIn("gpsFixState==='filtered'", app)
        self.assertIn("gpsFiltered", app)

    def test_accuracy_metric_only_shows_a_current_accepted_fix(self):
        app = APP.read_text()
        render_start = app.index("function renderActivity(")
        render_end = app.index("function startActivityPolling", render_start)
        render = app[render_start:render_end]

        self.assertIn("const displayLocationState=snapshot?.paused?'paused':gpsFixState;", render)
        self.assertIn(
            "const hasCurrentAcceptedFix=displayLocationState==='ready'&&Number.isFinite(acceptedAccuracy)&&acceptedAccuracy>0;",
            render,
        )
        self.assertIn(
            "$('activityAccuracy').textContent=hasCurrentAcceptedFix?Math.round(acceptedAccuracy):'—';",
            render,
        )
        self.assertIn(
            "const acceptedAccuracyLabel=hasCurrentAcceptedFix?` · ±${Math.round(acceptedAccuracy)}m`:'';",
            render,
        )

    def test_location_conversion_preserves_mock_and_accuracy_provenance(self):
        service = SERVICE.read_text()
        converter_start = service.index("private fun Location.toGpsFix()")
        converter_end = service.index("override fun onSensorChanged", converter_start)
        converter = service[converter_start:converter_end]
        self.assertIn(
            "if (hasAccuracy()) accuracy.toDouble() else Double.NaN",
            converter,
        )
        self.assertIn(
            "if (Build.VERSION.SDK_INT >= 31) isMock else isFromMockProvider",
            converter,
        )
        self.assertIn(
            "Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasSpeedAccuracy()",
            converter,
        )


if __name__ == "__main__":
    unittest.main()
