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
rm -rf "$APP/jni"
mkdir -p "$APP/jni"
cp "$ROOT/android/jni-CMakeLists.txt" "$APP/jni/CMakeLists.txt"
cd "$ROOT"
zip -qr "$APP/src/main/assets/data.zip" data graphics missions dogfights music sounds doc -x '*.blend'
