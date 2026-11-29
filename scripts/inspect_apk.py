#!/usr/bin/env python3
"""Inspect the packaged, merged manifest; fail CI on removed permission/component."""
import subprocess
import sys
import xml.etree.ElementTree as ET

FORBIDDEN = {
    'android.permission.ACCESS_BACKGROUND_LOCATION',
    'android.permission.RECEIVE_BOOT_COMPLETED',
    'android.permission.MANAGE_EXTERNAL_STORAGE',
    'android.permission.READ_EXTERNAL_STORAGE',
    'android.permission.READ_MEDIA_IMAGES',
    'android.permission.ACCESS_MEDIA_LOCATION',
    'android.permission.BIND_NOTIFICATION_LISTENER_SERVICE',
    'android.intent.action.BOOT_COMPLETED',
    'android.intent.action.LOCKED_BOOT_COMPLETED',
}

def inspect(xml):
    root = ET.fromstring(xml)
    ns = '{http://schemas.android.com/apk/res/android}'
    for element in root.iter():
        for value in element.attrib.values():
            assert value not in FORBIDDEN, f'Forbidden manifest value: {value}'
            assert not any(x in value for x in ('PhoneUseNotificationListener', 'RoutineBootReceiver', 'GeofenceReceiver')), f'Forbidden component: {value}'
    return sorted(e.get(ns + 'name') for e in root.findall('uses-permission'))

if __name__ == '__main__':
    xml = subprocess.check_output([sys.argv[1], 'manifest', 'print', sys.argv[2]], text=True)
    print(xml)
    print('Permission inspection PASS:', inspect(xml))
