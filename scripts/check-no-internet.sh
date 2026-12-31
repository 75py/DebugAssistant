#!/usr/bin/env bash
# Fails when the given APK can use the network. Libraries can add this permission without anyone
# noticing. Only the test app in acceptance/ may have it.
# Usage: check-no-internet.sh <apk>   (needs ANDROID_HOME)
set -euo pipefail

aapt2=$(find "$ANDROID_HOME/build-tools" -name aapt2 | sort -V | tail -1)
permissions=$("$aapt2" dump permissions "$1")
echo "$permissions"
# Without this line, the output is not the list of an app.
grep -q '^package: ' <<< "$permissions"
if grep -q "'android.permission.INTERNET'" <<< "$permissions"; then
  echo "The app must not have the INTERNET permission: $1" >&2
  exit 1
fi
