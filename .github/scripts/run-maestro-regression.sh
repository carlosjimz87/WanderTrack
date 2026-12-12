#!/usr/bin/env bash
set -euo pipefail

capture_failure_diagnostics() {
    local exit_code=$?
    if [[ $exit_code -ne 0 && -n "${RUNNER_TEMP:-}" ]]; then
        python3 .github/scripts/capture-android-diagnostics.py "$RUNNER_TEMP" || true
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

# Reused AVDs can retain an app signed with Android Studio's local key, while
# the CI APK uses the synthetic CI signing config. Remove it first so package
# signature mismatch does not make `adb install -r` fail. E2E starts from a
# clean app install and stores its backend state in Firebase Emulator.
adb uninstall com.carlosjimz87.wandertrack >/dev/null 2>&1 || true

if ! adb install -r "$apk"; then
    echo "Initial APK installation failed; retrying once after Package Manager readiness check."
    sleep 10
    adb wait-for-device
    adb shell cmd package list packages >/dev/null
    adb install -r "$apk"
fi

"${FIREBASE_BIN:-firebase}" emulators:exec \
    --only auth,firestore \
    --project demo-wandertrack-ci \
    --config firebase.ci.json \
    'bash .github/scripts/run-maestro-flows.sh'
