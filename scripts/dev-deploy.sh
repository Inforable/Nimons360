#!/usr/bin/env bash
# Dev helper: install the freshly-built debug APK on the connected device,
# launch it, and confirm it didn't crash. Optionally stream filtered logcat.
#
# Usage:
#   scripts/dev-deploy.sh            # install + launch + crash check
#   scripts/dev-deploy.sh --log      # ...then stream filtered logcat (Ctrl-C to stop)
#   scripts/dev-deploy.sh --logcat   # alias for --log
set -euo pipefail

ADB="$HOME/Android/Sdk/platform-tools/adb"
PKG="com.labpro.mad"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APK="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"

[[ -x "$ADB" ]] || { echo "❌ adb not found at $ADB"; exit 1; }
[[ -f "$APK" ]] || { echo "❌ APK not found: $APK (build first)"; exit 1; }

# Pick the first connected device serial.
SERIAL="$("$ADB" devices | awk '$2=="device"{print $1; exit}')"
[[ -n "$SERIAL" ]] || { echo "❌ No device connected (check USB debugging)"; exit 1; }

echo "📱 Device: $SERIAL"
echo "📦 APK:    $(basename "$APK") ($(date -r "$APK" '+%H:%M:%S'))"

echo "⬇️  Installing..."
"$ADB" -s "$SERIAL" install -r "$APK"

echo "🚀 Launching $PKG..."
"$ADB" -s "$SERIAL" logcat -c
"$ADB" -s "$SERIAL" shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1

sleep 3
CRASH="$("$ADB" -s "$SERIAL" logcat -d -b crash | tail -20)"
PID="$("$ADB" -s "$SERIAL" shell pidof "$PKG" || true)"
if [[ -n "$CRASH" ]]; then
  echo "💥 CRASH detected:"; echo "$CRASH"
  exit 2
fi
if [[ -z "$PID" ]]; then
  echo "⚠️  App process not found — it may have exited. Check the screen."
  exit 2
fi
echo "✅ Running (PID $PID), no crash."

if [[ "${1:-}" == "--log" || "${1:-}" == "--logcat" ]]; then
  echo "📜 Streaming logcat (Ctrl-C to stop)..."
  "$ADB" -s "$SERIAL" shell setprop log.tag.OkHttpClient DEBUG
  "$ADB" -s "$SERIAL" logcat -v time \
    | grep --line-buffered -iE "me/photo|profileImage|upload|discover|families|--> |<-- [0-9]|AndroidRuntime|FATAL"
fi
