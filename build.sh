#!/usr/bin/env bash
# Manual build without Gradle. Requires JDK 17+, Android SDK build-tools 35,
# and a keystore. Set ANDROID_HOME, JAVA_HOME, KEYSTORE, KEY_ALIAS,
# KEYSTORE_PASS as needed.
set -euo pipefail
cd "$(dirname "$0")"
BT="${ANDROID_HOME:?set ANDROID_HOME}/build-tools/35.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
OUT="$PWD/muse-echo-navi-v1.0.0.apk"
python3 tools/make_icon.py
rm -rf build && mkdir -p build/compiled build/classes build/dex
"$BT/aapt2" compile --dir src/res -o build/compiled/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" \
  --manifest src/AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 28 \
  --version-code 100 --version-name 1.0.0 \
  --java build/gen \
  build/compiled/res.zip
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes build/gen/app/garnet/muse/echobtn/R.java \
  src/app/garnet/muse/echobtn/*.java
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/dex \
  $(find build/classes -name '*.class')
python3 - <<'PY'
import zipfile
zin=zipfile.ZipFile('build/unsigned.apk')
zout=zipfile.ZipFile('build/with-dex.apk','w',zipfile.ZIP_DEFLATED)
for item in zin.infolist():
    zout.writestr(item.filename, zin.read(item.filename))
zout.write('build/dex/classes.dex','classes.dex')
zout.close(); zin.close()
PY
"$BT/zipalign" -f -p 4 build/with-dex.apk build/aligned.apk
"$BT/apksigner" sign --ks "${KEYSTORE:?set KEYSTORE}" --ks-key-alias "${KEY_ALIAS:-muse}" \
  --ks-pass "pass:${KEYSTORE_PASS:-android}" --key-pass "pass:${KEYSTORE_PASS:-android}" \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out "$OUT" build/aligned.apk
"$BT/apksigner" verify --min-sdk-version 26 "$OUT"
ls -lh "$OUT"
