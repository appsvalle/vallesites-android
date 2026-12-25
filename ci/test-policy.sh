#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/policy ci-results
JDK="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
"$JDK/bin/javac" --release 8 -d build/policy src/com/vallesites/studio/Studio.java tests/StudioTest.java
"$JDK/bin/java" -cp build/policy StudioTest | tee ci-results/policy.txt
python3 - <<'PY' | tee -a ci-results/policy.txt
import json,pathlib,xml.etree.ElementTree as E
a=json.loads(pathlib.Path('res/raw/catalogue.json').read_text());assert len(a)==24;assert len({d['id'] for d in a})==24;assert len({d['family'] for d in a})==6
articles=json.loads(pathlib.Path('res/raw/articles.json').read_text())['articles'];assert articles;assert all(x['url'].startswith('https://vallesites.com/') for x in articles)
m=E.parse('AndroidManifest.xml').getroot();assert not m.findall('uses-permission')
ns='{http://schemas.android.com/apk/res/android}';provider=m.find('application/provider');assert provider.get(ns+'exported')=='false';assert provider.get(ns+'grantUriPermissions')=='true'
assert m.find('application').get(ns+'allowBackup')=='false';assert m.find('application').get(ns+'usesCleartextTraffic')=='false'
print('Catalogue uniqueness, six industries, zero permissions and private-provider policies passed')
PY
