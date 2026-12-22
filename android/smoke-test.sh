#!/usr/bin/env bash
# Installs the APK, starts the game and fails unless its screen stays open
set -u
PKG=io.github.craftmaker.cdogs
mkdir -p report
adb install android/out/project/app/build/outputs/apk/debug/*.apk
adb shell am start -W -n $PKG/.LauncherActivity
sleep 45
adb logcat -c
adb shell am start -W -n $PKG/.CDogsActivity
sleep 40
adb exec-out screencap -p > report/screen.png
adb logcat -d > report/logcat.txt
echo "=== events"; adb shell run-as $PKG cat files/events.txt
echo "=== game log"; adb shell run-as $PKG ls -la files
adb shell run-as $PKG tail -c 3000 files/log.txt
echo "=== logcat"; grep -E ' SDL|libSDL|AndroidRuntime|DEBUG +:|linker|craftmaker|cdogs' report/logcat.txt | tail -60
adb shell dumpsys activity activities | grep -q "Resumed.*CDogsActivity"
