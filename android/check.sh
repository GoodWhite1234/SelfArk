#!/bin/bash
set -eu
cd "$(dirname "$0")"
bt="${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/35.0.0"
apk=../SelfArk-0.3.2-compat-test.apk
"$bt/apksigner" verify --verbose "$apk"
"$bt/zipalign" -c 4 "$apk"
permissions=$("$bt/aapt" dump permissions "$apk")
grep -Fx "package: app.selfark.compat" <<< "$permissions"
if grep -q uses-permission <<< "$permissions"; then exit 1; fi
manifest=$("$bt/aapt" dump xmltree "$apk" AndroidManifest.xml)
for attr in allowBackup fullBackupContent usesCleartextTraffic; do
    grep -E "android:$attr.*0x0$" <<< "$manifest"
done
grep 'android:dataExtractionRules' <<< "$manifest"
grep 'selfark.Main' <<< "$manifest"
unzip -p "$apk" classes.dex | strings | grep -Fx 'Lselfark/Main;'
echo "PASS APK signature, alignment, no permission requests, backup flags, launcher"
