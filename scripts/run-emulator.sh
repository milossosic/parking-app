#!/usr/bin/env bash
set -euo pipefail

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"

if ! adb devices | grep -q 'emulator-.*device'; then
  echo "Starting ParkingBG emulator..."
  emulator -avd ParkingBG -gpu swiftshader_indirect -no-snapshot >/tmp/parking-emulator.log 2>&1 &
fi

echo "Waiting for device..."
adb wait-for-device

echo "Waiting for Android boot (package manager)..."
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  sleep 2
done

if [ ! -f "$APK" ]; then
  echo "APK missing, building..."
  (cd "$ROOT" && ./gradlew :app:assembleDebug)
fi

adb install -r "$APK"
adb shell am start -n rs.bg.parking/.MainActivity
echo "Done."
