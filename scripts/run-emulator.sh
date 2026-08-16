#!/usr/bin/env bash
set -euo pipefail

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
AVD="${AVD_NAME:-ParkingBG}"
LOG="${PARKING_EMULATOR_LOG:-/tmp/parking-emulator.log}"
WAIT_SECS="${EMULATOR_WAIT_SECS:-180}"

have_ready_emulator() {
  adb devices 2>/dev/null | awk '$1 ~ /^emulator-/ && $2 == "device" { found=1 } END { exit !found }'
}

emulator_pids() {
  pgrep -f "qemu-system|emulator .*${AVD}" 2>/dev/null || true
}

kill_stale_emulators() {
  local pids
  pids="$(emulator_pids)"
  if [ -n "$pids" ]; then
    echo "Stopping existing emulator process(es): $pids"
    # shellcheck disable=SC2086
    kill $pids 2>/dev/null || true
    sleep 2
    pids="$(emulator_pids)"
    if [ -n "$pids" ]; then
      # shellcheck disable=SC2086
      kill -9 $pids 2>/dev/null || true
      sleep 1
    fi
  fi
  adb kill-server >/dev/null 2>&1 || true
  adb start-server >/dev/null 2>&1 || true
}

wait_for_ready_device() {
  local elapsed=0
  echo "Waiting for emulator (up to ${WAIT_SECS}s)..."
  while [ "$elapsed" -lt "$WAIT_SECS" ]; do
    if have_ready_emulator; then
      local boot
      boot="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
      if [ "$boot" = "1" ]; then
        # Package manager must be up before install.
        if adb shell pm path android >/dev/null 2>&1; then
          return 0
        fi
      fi
    fi

    # Show offline / unauthorized / no devices clearly.
    if (( elapsed % 10 == 0 )); then
      adb devices | sed 's/^/  /'
      if [ -f "$LOG" ]; then
        local last
        last="$(tail -n 1 "$LOG" 2>/dev/null || true)"
        [ -n "$last" ] && echo "  log: $last"
      fi
    fi

    sleep 2
    elapsed=$((elapsed + 2))
  done

  echo "Timed out after ${WAIT_SECS}s waiting for emulator."
  echo "adb devices:"
  adb devices -l || true
  echo "Last emulator log lines:"
  tail -n 30 "$LOG" 2>/dev/null || echo "(no log at $LOG)"
  return 1
}

ensure_emulator() {
  if have_ready_emulator; then
    echo "Emulator already running."
    return 0
  fi

  # Device listed but not ready (offline / booting) — wait, don't spawn another.
  if adb devices 2>/dev/null | grep -q '^emulator-'; then
    echo "Emulator listed but not ready yet; waiting..."
    return 0
  fi

  # Process alive but not in adb — wait for it to show up.
  if [ -n "$(emulator_pids)" ]; then
    echo "Emulator process found; waiting for adb..."
    return 0
  fi

  echo "Starting ${AVD} emulator..."
  : >"$LOG"
  # Same flags that stayed up in the earlier ParkingBG session:
  # swiftshader + -no-snapshot + 2G RAM (AVD default is 1536M).
  emulator -avd "$AVD" \
    -gpu swiftshader_indirect \
    -no-snapshot \
    -no-boot-anim \
    -memory 2048 \
    -cores 4 \
    >>"$LOG" 2>&1 &
  disown || true
  sleep 2

  if [ -z "$(emulator_pids)" ]; then
    echo "Emulator failed to start. Log:"
    cat "$LOG" || true
    exit 1
  fi
}

# --- main ---
if [ "${1:-}" = "--restart" ]; then
  kill_stale_emulators
fi

ensure_emulator
wait_for_ready_device

if [ ! -f "$APK" ]; then
  echo "APK missing, building..."
  (cd "$ROOT" && ./gradlew :app:assembleDebug)
fi

echo "Installing APK..."
adb install -r "$APK"

echo "Launching app..."
adb shell am start -n rs.bg.parking/.MainActivity
adb shell pm grant rs.bg.parking android.permission.ACCESS_FINE_LOCATION 2>/dev/null || true
adb shell pm grant rs.bg.parking android.permission.ACCESS_COARSE_LOCATION 2>/dev/null || true
adb shell pm grant rs.bg.parking android.permission.SEND_SMS 2>/dev/null || true

echo "Done."
