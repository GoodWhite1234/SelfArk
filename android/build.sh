#!/bin/bash
set -eu
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:?Set ANDROID_HOME}
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir "$out/classes" "$out/gen"
"$bt/aapt2" compile --dir res -o "$out/res.zip"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml --java "$out/gen" -o "$out/base.apk" "$out/res.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -Xlint:-options -encoding UTF-8 -cp "$jar" -d "$out/classes" "$out/gen/app/selfark/layers/R.java" ../core/{Ark,Flow,Json,MemoryTools,Profiles,ProfileTags,Startup,Seal,Sample}.java src/*.java
(cd "$out/classes" && zip -qr "$out/classes.jar" .)
"$bt/d8" --min-api 33 --lib "$jar" --output "$out" "$out/classes.jar"
(cd "$out" && zip -q base.apk classes.dex)
"$bt/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
umask 077
head -c 32 /dev/urandom | base64 > "$out/pass"
keytool -genkeypair -keystore "$out/test.p12" -storepass:file "$out/pass" -keyalg RSA -keysize 2048 -alias local -validity 365 -dname CN=SelfArkTest
"$bt/apksigner" sign --ks "$out/test.p12" --ks-pass file:"$out/pass" --out "$out/test.apk" "$out/aligned.apk"
"$bt/apksigner" verify --verbose "$out/test.apk"
"$bt/aapt" dump badging "$out/test.apk" | head -10
cp "$out/test.apk" ../SelfArk-0.5.0-test.apk
