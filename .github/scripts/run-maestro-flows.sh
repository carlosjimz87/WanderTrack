#!/usr/bin/env bash
set -euo pipefail

readonly PROJECT_ID="demo-wandertrack-ci"
readonly LOGIN_EMAIL="ci-map@example.test"
readonly TEST_PASSWORD="WanderTrack-ci-only-123!"
readonly MAESTRO="${MAESTRO_BIN:-$HOME/.maestro/bin/maestro}"
readonly REPORT_ROOT="${RUNNER_TEMP:-${TMPDIR:-/tmp}}/maestro-reports"

run_flow() {
    local name="$1"
    local flow="$2"
    local result=0
    shift 2
    mkdir -p "$REPORT_ROOT"
    mkdir -p "$REPORT_ROOT/${name}-artifacts"
    "${MAESTRO}" test \
        --format junit \
        --output "$REPORT_ROOT/${name}.xml" \
        --test-output-dir "$REPORT_ROOT/${name}-artifacts" \
        "$@" \
        "$flow" || result=$?
    adb exec-out screencap -p > "$REPORT_ROOT/${name}-artifacts/final-screen.png" || true
    return "$result"
}

export FIREBASE_AUTH_EMULATOR_HOST="127.0.0.1:9099"
export NODE_PATH="$(npm root --global)"
node .github/scripts/seed-ci-auth-account.cjs

for night_mode in no yes; do
    if [[ "${night_mode}" == "no" ]]; then
        echo "Running Maestro regression in system light theme."
        adb shell cmd uimode night no
        run_flow auth-validation-light .maestro/ci/auth-validation.yaml
    else
        echo "Running Maestro regression in system dark theme."
        adb shell cmd uimode night yes
        run_flow auth-validation-dark .maestro/ci/auth-validation.yaml
    fi

    if [[ "${night_mode}" == "no" ]]; then
        run_flow map-login-light .maestro/ci/map-login.yaml \
            --env="LOGIN_EMAIL=${LOGIN_EMAIL}" \
            --env="TEST_PASSWORD=${TEST_PASSWORD}"
    else
        run_flow map-login-dark .maestro/ci/map-login.yaml \
            --env="LOGIN_EMAIL=${LOGIN_EMAIL}" \
            --env="TEST_PASSWORD=${TEST_PASSWORD}"
    fi
done
