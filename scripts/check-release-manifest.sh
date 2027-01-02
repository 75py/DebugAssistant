#!/usr/bin/env bash
# Compares the manifest inside a built release APK with app/release-manifest.xml. Permissions, and the
# screens and services that other apps can open, cannot change without a change of that file.
#
#   scripts/check-release-manifest.sh           fails if they differ
#   scripts/check-release-manifest.sh --update  writes the file
set -euo pipefail
cd "$(dirname "$0")/.."

apk=app/build/outputs/apk/release/app-release-unsigned.apk
recorded=app/release-manifest.xml
current=app/build/release-manifest.xml

# Leaves out the version numbers of the app and the SDK it was built with, and the numbers of
# resources, which change with every new text or icon.
"$ANDROID_HOME/cmdline-tools/latest/bin/apkanalyzer" manifest print "$apk" |
    sed -E -e '/android:version(Code|Name)=|android:compileSdkVersion(Codename)?=/d' \
        -e 's/ ?platformBuildVersion(Code|Name)="[^"]*"//' -e 's/@ref\/0x7f[0-9a-f]+/@ref/' \
        -e '/^[[:space:]]*$/d' > "$current"

# An empty or broken answer must not pass, nor become the record.
grep -q '<application' "$current"

if [[ "${1:-}" == --update ]]; then
    cp "$current" "$recorded"
elif ! diff -u "$recorded" "$current"; then
    echo "::error::The manifest of the release build is not the recorded one. If the change is intended, run scripts/check-release-manifest.sh --update"
    exit 1
fi
