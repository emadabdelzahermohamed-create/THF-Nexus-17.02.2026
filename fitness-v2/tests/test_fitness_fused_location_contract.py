from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / 'android/app/build.gradle'
SERVICE = ROOT / 'android/app/src/main/java/com/topherofit/thf/pulse/ActivityTrackingService.kt'
APP = ROOT / 'android/app/src/main/assets/pulse/app.js'


class FitnessFusedLocationContractTest(unittest.TestCase):
    def test_uses_permission_aware_high_accuracy_fused_request_with_legacy_fallback(self):
        build = BUILD.read_text()
        service = SERVICE.read_text()
        self.assertIn("com.google.android.gms:play-services-location:21.3.0", build)
        self.assertIn('LocationServices.getFusedLocationProviderClient', service)

        request_match = re.search(
            r"val finePermissionGranted\\s*=\\s*checkSelfPermission\\(Manifest\\.permission\\.ACCESS_FINE_LOCATION\\)"
            r"\\s*==\\s*PackageManager\\.PERMISSION_GRANTED\\s+"
            r"val request = LocationRequest\\.Builder\\(Priority\\.PRIORITY_HIGH_ACCURACY,\\s*1_000L\\)"
            r"(?P<request>.*?)\\.build\\(\\)",
            service,
            re.DOTALL,
        )
        self.assertIsNotNone(request_match, "Fused request must derive its accuracy wait policy from fine-location permission")
        request = request_match.group("request")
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

        self.assertIn('registerLegacyLocationProviders', service)
        self.assertIn('removeLocationUpdates(fusedLocationCallback)', service)
        legacy = service[
            service.index('private fun registerLegacyLocationProviders'):
            service.index('private fun registerStepSource')
        ]
        self.assertIn('checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)', legacy)
        self.assertIn('checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)', legacy)

    def test_weak_observed_fix_is_visible_but_not_accepted_into_route(self):
        service = SERVICE.read_text()
        observed = service.index('lastObservedLocation = Location(location)')
        gate = service.index('GpsFixGate.accepts', observed)
        accepted = service.index('lastLocation = Location(location)', gate)
        self.assertLess(observed, gate)
        self.assertLess(gate, accepted)
        self.assertIn('gpsFixState', service)
        app = APP.read_text()
        self.assertIn("gpsFixState==='weak'", app)
        self.assertIn("gpsWeak", app)


if __name__ == '__main__':
    unittest.main()
