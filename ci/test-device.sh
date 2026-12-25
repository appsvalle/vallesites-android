#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_SERIAL:?Set to a disposable emulator}"
[[ "$ANDROID_SERIAL" == emulator-* ]] || exit 1
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}";JDK="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
export JAVA_HOME="$JDK"
TOOLS="$SDK/build-tools/${ANDROID_BUILD_TOOLS:-37.0.0}";ADB="$SDK/platform-tools/adb"
bash tests/build-instrumentation.sh
mkdir -p ci-results
work="$(mktemp -d)";chmod 700 "$work";trap 'rm -rf "$work"' EXIT
export CI_TEST_PASSWORD="$(python3 -c 'import secrets;print(secrets.token_urlsafe(32))')"
if [[ "${GITHUB_ACTIONS:-}" == true ]];then echo "::add-mask::$CI_TEST_PASSWORD";fi
"$JDK/bin/keytool" -genkeypair -keystore "$work/test.jks" -storepass:env CI_TEST_PASSWORD -keypass:env CI_TEST_PASSWORD -alias ci -keyalg RSA -keysize 2048 -validity 2 -dname 'CN=Ephemeral ValleSites CI, O=AppsValle' >/dev/null 2>&1
for item in demo tests;do
 input=dist/ValleSites-1.1.0-demo-unsigned.apk
 if [[ "$item" == tests ]];then input=dist/ValleSites-tests-unsigned.apk;fi
 "$TOOLS/apksigner" sign --ks "$work/test.jks" --ks-key-alias ci --ks-pass env:CI_TEST_PASSWORD --key-pass env:CI_TEST_PASSWORD --out "$work/$item.apk" "$input"
 "$TOOLS/apksigner" verify "$work/$item.apk"
done
"$ADB" -s "$ANDROID_SERIAL" uninstall com.vallesites.studio.tests >/dev/null 2>&1 || true
"$ADB" -s "$ANDROID_SERIAL" uninstall com.vallesites.studio.demo >/dev/null 2>&1 || true
"$ADB" -s "$ANDROID_SERIAL" install "$work/demo.apk"
"$ADB" -s "$ANDROID_SERIAL" install "$work/tests.apk"
"$ADB" -s "$ANDROID_SERIAL" shell am instrument -w com.vallesites.studio.tests/com.vallesites.studio.tests.StudioInstrumentation | tee ci-results/device.txt
grep -q '22 native UI, storage and provider checks passed' ci-results/device.txt
! grep -q 'FAIL:' ci-results/device.txt
