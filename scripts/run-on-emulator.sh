#!/usr/bin/env bash
# Starts an emulator with Google Play, runs the given command and stops the emulator.
# Usage: run-on-emulator.sh <command...>   (needs ANDROID_HOME and KVM)
set -euo pipefail

image="system-images;android-36;google_apis_playstore;x86_64"
tools="$ANDROID_HOME/cmdline-tools/latest/bin"
adb="$ANDROID_HOME/platform-tools/adb"

yes | "$tools/sdkmanager" --install "$image" emulator platform-tools > /dev/null || true
echo no | "$tools/avdmanager" create avd --force --name acceptance --package "$image" --device pixel_7
"$ANDROID_HOME/emulator/emulator" -avd acceptance -memory 4096 -cores 4 -no-window -no-audio \
  -no-boot-anim -no-snapshot -gpu swiftshader_indirect > emulator.log 2>&1 &
trap '"$adb" emu kill > /dev/null 2>&1 || true' EXIT

if ! timeout 600 "$adb" wait-for-device shell \
  'while [ "$(getprop sys.boot_completed)" != 1 ]; do sleep 2; done'; then
  echo "The emulator did not start:"
  tail -50 emulator.log
  exit 1
fi
for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
  "$adb" shell settings put global "$scale" 0
done
"$@"
