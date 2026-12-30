#!/usr/bin/env bash
# Starts an emulator with Google Play, runs the given command and stops the emulator.
# Usage: run-on-emulator.sh <command...>   (needs ANDROID_HOME and KVM)
set -euo pipefail

image="system-images;android-36;google_apis_playstore;x86_64"
tools="$ANDROID_HOME/cmdline-tools/latest/bin"
adb="$ANDROID_HOME/platform-tools/adb"
# avdmanager and the emulator do not agree on the default place.
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"

yes | "$tools/sdkmanager" --install "$image" emulator platform-tools > /dev/null || true
echo no | "$tools/avdmanager" create avd --force --name acceptance --package "$image" --device pixel_7
# Create the key before the emulator starts. When both create one at the same moment, the emulator
# trusts the wrong key and stays "unauthorized".
[ -f "$HOME/.android/adbkey" ] || "$adb" keygen "$HOME/.android/adbkey"
"$adb" start-server
"$ANDROID_HOME/emulator/emulator" -avd acceptance -memory 4096 -cores 4 -no-window -no-audio \
  -no-boot-anim -no-snapshot -gpu swiftshader_indirect > emulator.log 2>&1 &
trap '"$adb" emu kill > /dev/null 2>&1 || true' EXIT

for _ in $(seq 150); do
  if ! kill -0 $! 2> /dev/null; then break; fi
  booted=$("$adb" shell getprop sys.boot_completed 2> /dev/null || true)
  if [ "$booted" = 1 ]; then break; fi
  sleep 2
done
if [ "${booted:-}" != 1 ]; then
  echo "The emulator did not start:"
  tail -50 emulator.log
  exit 1
fi
# The system can restart shortly after the first start.
sleep 20
"$adb" wait-for-device shell 'while ! service check package | grep -q ": found"; do sleep 2; done'
"$adb" logcat -b crash -d | tail -40
for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
  "$adb" shell settings put global "$scale" 0
done
# On a slow machine a tap can take long enough to count as a long press.
"$adb" shell settings put secure long_press_timeout 5000
if ! "$@"; then
  echo "What crashed on the device:"
  timeout 30 "$adb" logcat -b crash -d | tail -60 || true
  exit 1
fi
