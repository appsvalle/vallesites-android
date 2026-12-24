#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}";JDK="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export JAVA_HOME="$JDK"
TOOLS="$SDK/build-tools/${ANDROID_BUILD_TOOLS:-37.0.0}";JAR="$SDK/platforms/${ANDROID_PLATFORM:-android-37.0}/android.jar"
APP_VARIANT=demo bash build.sh
mkdir -p build/tests/classes build/tests/dex
"$TOOLS/aapt2" link -I "$JAR" --manifest tests/AndroidManifest.xml -o build/tests/resources.apk
"$JDK/bin/javac" --release 8 -classpath "$JAR:build/app.jar" -d build/tests/classes tests/StudioInstrumentation.java
"$JDK/bin/jar" cf build/tests/tests.jar -C build/tests/classes .
"$TOOLS/d8" --min-api 26 --lib "$JAR" --output build/tests/dex build/tests/tests.jar
cp build/tests/resources.apk build/tests/unsigned.apk
(cd build/tests/dex && zip -q ../unsigned.apk classes.dex)
"$TOOLS/zipalign" -f 4 build/tests/unsigned.apk dist/ValleSites-tests-unsigned.apk
