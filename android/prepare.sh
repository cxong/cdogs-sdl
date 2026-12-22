#!/usr/bin/env bash
# Assembles the Gradle project in android/out from SDL's Android template
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/android/out"
rm -rf "$OUT"
mkdir -p "$OUT/deps"
git clone --depth 1 -b release-2.30.9 https://github.com/libsdl-org/SDL "$OUT/deps/SDL"
git clone --depth 1 -b release-2.8.0 https://github.com/libsdl-org/SDL_mixer "$OUT/deps/SDL_mixer"
cp -r "$OUT/deps/SDL/android-project" "$OUT/project"
APP="$OUT/project/app"
sed -i "s/com.android.tools.build:gradle:[0-9.]*/com.android.tools.build:gradle:8.5.2/" "$OUT/project/build.gradle"
cp "$ROOT/android/app.gradle" "$APP/build.gradle"
cp "$ROOT/android/AndroidManifest.xml" "$APP/src/main/AndroidManifest.xml"
mkdir -p "$APP/src/main/java/io/github/craftmaker/cdogs" "$APP/src/main/assets"
cp "$ROOT/android/java/CDogsActivity.java" "$APP/src/main/java/io/github/craftmaker/cdogs/"
mkdir -p "$APP/src/main/res/drawable-nodpi"
cp "$ROOT/build/linux/cdogs-icon.256.png" "$APP/src/main/res/drawable-nodpi/cdogs_icon.png"
# The game needs a much bigger stack than an Android thread gets by default
ACT="$APP/src/main/java/org/libsdl/app/SDLActivity.java"
sed -i 's/new Thread(new SDLMain(), "SDLThread")/new Thread(null, new SDLMain(), "SDLThread", 16L * 1024 * 1024)/' "$ACT"
grep -q '16L \* 1024' "$ACT"
rm -rf "$APP/jni"
mkdir -p "$APP/jni"
cp "$ROOT/android/jni-CMakeLists.txt" "$APP/jni/CMakeLists.txt"
cd "$ROOT"
zip -qr "$APP/src/main/assets/data.zip" data graphics missions dogfights music sounds doc -x '*.blend'
