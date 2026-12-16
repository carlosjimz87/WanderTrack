#!/usr/bin/env bash
set -euo pipefail

usage() {
    cat <<'EOF'
Run the unit/build and Maestro/Firebase Emulator regression locally.

Usage: bash .github/scripts/run-maestro-local.sh [--avd AVD_NAME] [--skip-build] [--build-screenshots] [--apk PATH]

An already running Android Studio emulator/device is reused. If none is connected,
the script starts the named AVD, or the first installed AVD when --avd is omitted.
With --skip-build, run Maestro using an existing CI APK (default path can be overridden
with --apk); this is how GitHub Actions reuses the artifact from the unit-test job.
Override SDK/tool paths with ANDROID_SDK_ROOT, MAESTRO_BIN and FIREBASE_BIN.
EOF
}

avd_name=""
skip_build=false
apk_path="app/build/outputs/apk/ci/debug/app-ci-debug.apk"
build_screenshots=false
while (($#)); do
    case "$1" in
        --avd)
            [[ $# -ge 2 ]] || { usage >&2; exit 2; }
            avd_name="$2"
            shift 2
            ;;
        --skip-build)
            skip_build=true
            shift
            ;;
        --build-screenshots)
            build_screenshots=true
            shift
            ;;
        --apk)
            [[ $# -ge 2 ]] || { usage >&2; exit 2; }
            apk_path="$2"
            shift 2
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            usage >&2
            exit 2
            ;;
    esac
done

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$repo_root"

sdk_root="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
export ANDROID_HOME="$sdk_root"
export ANDROID_SDK_ROOT="$sdk_root"
export PATH="$sdk_root/platform-tools:$sdk_root/emulator:$PATH"

for tool in java node npm adb emulator; do
    command -v "$tool" >/dev/null || { echo "Missing required tool: $tool" >&2; exit 1; }
done

firebase_bin="${FIREBASE_BIN:-$(command -v firebase || true)}"
maestro_bin="${MAESTRO_BIN:-$HOME/.maestro/bin/maestro}"
[[ -x "$firebase_bin" ]] || { echo "Firebase CLI not found; install firebase-tools 15.39.0 or set FIREBASE_BIN." >&2; exit 1; }
[[ -x "$maestro_bin" ]] || { echo "Maestro CLI not found; install Maestro 2.13.0 or set MAESTRO_BIN." >&2; exit 1; }

firebase_version="$("$firebase_bin" --version | head -n 1)"
# Maestro prints an update notice on stderr when a newer release exists;
# keep only the version number from stdout.
maestro_version="$("$maestro_bin" --version 2>/dev/null | grep -Eo '[0-9]+\.[0-9]+\.[0-9]+' | tail -n 1 || true)"
[[ "$firebase_version" == "15.39.0" ]] || { echo "Expected Firebase CLI 15.39.0, found $firebase_version" >&2; exit 1; }
[[ "$maestro_version" == *"2.13.0"* ]] || { echo "Expected Maestro CLI 2.13.0, found $maestro_version" >&2; exit 1; }

if [[ -e secrets.keystore || -e ci-unused-release-key.jks || -e app/google-services.json ]]; then
    echo "Refusing to overwrite local signing or Google Services configuration. Move it aside, then retry." >&2
    exit 1
fi

emulator_pid=""
temp_dir="$(mktemp -d "${TMPDIR:-/tmp}/wandertrack-maestro.XXXXXX")"
gha_runner_temp="${RUNNER_TEMP:-}"
cleanup() {
    local result=$?
    adb shell cmd uimode night no >/dev/null 2>&1 || true
    if [[ -n "$gha_runner_temp" ]]; then
        python3 .github/scripts/capture-android-diagnostics.py "$temp_dir" || true
        mkdir -p "$gha_runner_temp/maestro-local-diagnostics"
        cp -R "$temp_dir/." "$gha_runner_temp/maestro-local-diagnostics/" || true
    fi
    rm -f secrets.keystore ci-unused-release-key.jks app/google-services.json
    if [[ -n "$emulator_pid" ]] && kill -0 "$emulator_pid" 2>/dev/null; then
        kill "$emulator_pid" 2>/dev/null || true
        wait "$emulator_pid" 2>/dev/null || true
    fi
    rm -rf "$temp_dir"
    exit "$result"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

device="$(adb devices | awk 'NR > 1 && $2 == "device" {print $1; exit}')"
if [[ -z "$device" ]]; then
    if [[ -z "$avd_name" ]]; then
        avd_name="$(emulator -list-avds | head -n 1)"
    fi
    [[ -n "$avd_name" ]] || { echo "No Android Studio AVD found; create one in Device Manager or connect a device." >&2; exit 1; }
    echo "Starting Android Studio AVD: $avd_name"
    emulator -avd "$avd_name" -no-snapshot-load -no-boot-anim >"$temp_dir/emulator.log" 2>&1 &
    emulator_pid=$!
    adb wait-for-device
    booted=false
    for _ in {1..120}; do
        if [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; then
            booted=true
            break
        fi
        sleep 5
    done
    if [[ "$booted" != true ]]; then
        cat "$temp_dir/emulator.log" >&2
        echo "Android emulator did not finish booting within 10 minutes." >&2
        exit 1
    fi
fi

if [[ -n "$gha_runner_temp" && -s "$gha_runner_temp/emulator-launch-started" ]]; then
    bash .github/scripts/report-emulator-boot-time.sh
fi

echo "Using Android device: ${device:-$(adb devices | awk 'NR > 1 && $2 == "device" {print $1; exit}')}"
bash .github/scripts/create-ci-android-config.sh
if [[ "$skip_build" != true ]]; then
    gradle_tasks=(:app:testDevDebugUnitTest :app:assembleCiDebug)
    if [[ "$build_screenshots" == true ]]; then
        gradle_tasks+=(:app:assembleDevScreenshots)
    fi
    ./gradlew "${gradle_tasks[@]}" --no-daemon --rerun-tasks --parallel
fi

[[ -f "$apk_path" ]] || { echo "CI APK not found: $apk_path" >&2; exit 1; }
if [[ "$apk_path" != "app/build/outputs/apk/ci/debug/app-ci-debug.apk" ]]; then
    mkdir -p app/build/outputs/apk/ci/debug
    cp "$apk_path" app/build/outputs/apk/ci/debug/app-ci-debug.apk
fi

export MAESTRO_BIN="$maestro_bin"
export RUNNER_TEMP="$temp_dir"
bash .github/scripts/run-maestro-regression.sh

if [[ "$build_screenshots" == true ]]; then
    screenshot_apk="app/build/outputs/apk/dev/screenshots/app-dev-screenshots.apk"
    [[ -f "$screenshot_apk" ]] || { echo "Screenshots APK not found: $screenshot_apk" >&2; exit 1; }
    screenshot_root="${RUNNER_TEMP:-$repo_root/build}"
    screenshot_output="${WANDERTRACK_SCREENSHOTS_DIR:-$screenshot_root/wandertrack-screenshots-$(date +%Y%m%d-%H%M%S)}"
    mkdir -p "$screenshot_output"
    device="$(adb devices | awk 'NR > 1 && $2 == "device" {print $1; exit}')"
    [[ -n "$device" ]] || { echo "No Android device available for screenshot flows." >&2; exit 1; }
    adb uninstall com.carlosjimz87.wandertrack >/dev/null 2>&1 || true
    adb install -r "$screenshot_apk"
    adb shell cmd uimode night no
    "$maestro_bin" test --device "$device" --test-output-dir "$screenshot_output/light" .maestro/screenshots
    adb shell cmd uimode night yes
    "$maestro_bin" test --device "$device" --test-output-dir "$screenshot_output/dark" .maestro/screenshots
    adb shell cmd uimode night no
    echo "Offline screenshots saved at: $screenshot_output"
fi
