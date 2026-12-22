#!/usr/bin/env bash
# Installs the APK, starts it and fails if the game dies within 60 seconds
set -u
mkdir -p report
adb install android/out/project/app/build/outputs/apk/debug/*.apk
adb logcat -c
# The launcher unpacks the game data first
adb shell am start -W -n io.github.craftmaker.cdogs/.LauncherActivity
sleep 45
adb shell am start -W -n io.github.craftmaker.cdogs/.CDogsActivity
sleep 60
adb exec-out screencap -p > report/screen.png
adb logcat -d > report/logcat.txt
grep -E 'FATAL|AndroidRuntime|DEBUG +:|SDL|libc +:' report/logcat.txt | tail -80
adb shell pidof io.github.craftmaker.cdogs:game || exit 1
# The game must also start a second time, with saved files present
adb shell am force-stop io.github.craftmaker.cdogs
adb shell am start -W -n io.github.craftmaker.cdogs/.CDogsActivity
sleep 40
adb shell pidof io.github.craftmaker.cdogs:game
