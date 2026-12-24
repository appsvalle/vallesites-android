#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
JDK="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export JAVA_HOME="$JDK"
TOOLS="$SDK/build-tools/${ANDROID_BUILD_TOOLS:-37.0.0}"
JAR="$SDK/platforms/${ANDROID_PLATFORM:-android-37.0}/android.jar"
VARIANT="${APP_VARIANT:-release}"
case "$VARIANT" in
  release) PACKAGE=com.vallesites.studio; LABEL=ValleSites;;
  demo) PACKAGE=com.vallesites.studio.demo; LABEL='ValleSites Demo';;
  *) echo 'Use APP_VARIANT=release or demo';exit 1;;
esac
rm -rf build/classes build/dex build/generated
mkdir -p build/classes build/dex build/generated dist
python3 - "$PACKAGE" "$LABEL" <<'PY'
import sys,pathlib
s=pathlib.Path('AndroidManifest.xml').read_text().replace('package="com.vallesites.studio"','package="'+sys.argv[1]+'"').replace('${APP_PACKAGE}',sys.argv[1]).replace('android:label="ValleSites"','android:label="'+sys.argv[2]+'"')
pathlib.Path('build/AndroidManifest.xml').write_text(s)
PY
"$TOOLS/aapt2" compile --dir res -o build/resources.zip
"$TOOLS/aapt2" link -I "$JAR" --manifest build/AndroidManifest.xml --custom-package com.vallesites.studio --java build/generated -o build/resources.apk build/resources.zip
sources=(); while IFS= read -r -d '' f;do sources+=("$f");done < <(find src build/generated -name '*.java' -print0)
"$JDK/bin/javac" --release 8 -encoding UTF-8 -classpath "$JAR" -d build/classes "${sources[@]}"
"$JDK/bin/jar" cf build/app.jar -C build/classes .
"$TOOLS/d8" --min-api 26 --lib "$JAR" --output build/dex build/app.jar
cp build/resources.apk build/unsigned.apk
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$TOOLS/zipalign" -f 4 build/unsigned.apk "dist/ValleSites-1.0.0-$VARIANT-unsigned.apk"
echo "Built unsigned $VARIANT. No signing key read."
