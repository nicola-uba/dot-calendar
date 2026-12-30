#!/bin/sh
# Builds build/dot-calendar.apk with the bare SDK tools. Usage: SDK=/path/to/sdk ./build.sh
set -eu
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/gen build/classes build/test
javac -d build/test src/local/dotcalendar/Month.java test/MonthTest.java
java -cp build/test local.dotcalendar.MonthTest
: "${SDK:?set SDK to the Android SDK folder}"
BT="$SDK/build-tools/35.0.0"; JAR="$SDK/platforms/android-35/android.jar"
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A assets --java build/gen -o build/base.apk build/res.zip
javac --release 17 -cp "$JAR" -d build/classes $(find src build/gen -name '*.java')
"$BT/d8" --release --min-api 33 --lib "$JAR" --output build $(find build/classes -name '*.class')
(cd build && zip -qj base.apk classes.dex)
"$BT/zipalign" -f 4 build/base.apk build/aligned.apk
# Local signing key: keep it, a different key forces an uninstall before updating.
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -alias key -keyalg RSA \
    -validity 10000 -dname CN=dot-calendar
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --out build/dot-calendar.apk build/aligned.apk
echo "build/dot-calendar.apk"
