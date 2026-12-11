#!/usr/bin/env bash
set -euo pipefail

capture_failure_diagnostics() {
    local exit_code=$?
    if [[ $exit_code -ne 0 && -n "${RUNNER_TEMP:-}" ]]; then
        mkdir -p "$RUNNER_TEMP"
        timeout 20s adb logcat -d > "$RUNNER_TEMP/android-logcat.txt" 2>&1 || true
        timeout 20s adb shell dumpsys package > "$RUNNER_TEMP/package-service.txt" 2>&1 || true
    fi
    return "$exit_code"
}
trap capture_failure_diagnostics EXIT

apk=app/build/outputs/apk/ci/debug/app-ci-debug.apk
test -f "$apk"
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080

package_manager_ready=false
for _ in {1..10}; do
    if adb shell cmd package list packages >/dev/null 2>&1; then
        package_manager_ready=true
        break
    fi
    sleep 5
done
if [[ "$package_manager_ready" != true ]]; then
    echo "Android Package Manager did not become ready after emulator boot."
    exit 1
fi

if ! adb install -r "$apk"; then
    echo "Initial APK installation failed; retrying once after Package Manager readiness check."
    sleep 10
    adb wait-for-device
    adb shell cmd package list packages >/dev/null
    adb install -r "$apk"
fi

firebase emulators:exec \
    --only auth,firestore \
    --project demo-wandertrack-ci \
    --config firebase.ci.json \
    'bash .github/scripts/run-maestro-flows.sh'
