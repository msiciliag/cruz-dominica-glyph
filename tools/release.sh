#!/bin/sh
# Use a private PKCS#12 and password file outside the repository.
set -eu
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK path}"
: "${1:?Pass the path to the PKCS#12 file}"
: "${2:?Pass the path to the password file}"
tools="$ANDROID_HOME/build-tools/36.0.0"
out=app/build/outputs/apk/release
name=CruzDominica.apk

./gradlew testReleaseUnitTest lintRelease assembleRelease
"$tools/zipalign" -c 4 "$out/app-release-unsigned.apk"
"$tools/apksigner" sign --ks "$1" --ks-pass "file:$2" --v4-signing-enabled false \
    --out "$out/$name" "$out/app-release-unsigned.apk"
"$tools/apksigner" verify --verbose --print-certs "$out/$name"
(cd "$out" && shasum -a 256 "$name" > "$name.sha256")
