import unittest
from inspect_apk import inspect, FORBIDDEN

class InspectionTest(unittest.TestCase):
    def test_removed_permissions_fail(self):
        for permission in FORBIDDEN:
            with self.assertRaises(AssertionError):
                inspect(f'<manifest xmlns:android="http://schemas.android.com/apk/res/android"><uses-permission android:name="{permission}"/></manifest>')
    def test_removed_component_fails(self):
        with self.assertRaises(AssertionError):
            inspect('<manifest><application><service name=".phone.PhoneUseNotificationListener"/></application></manifest>')
    def test_benign_manifest(self):
        self.assertEqual([], inspect('<manifest><application/></manifest>'))

if __name__ == '__main__':
    unittest.main()
