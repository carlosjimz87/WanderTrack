#!/usr/bin/env bash
set -euo pipefail

readonly PROJECT_ID="demo-wandertrack-ci"
readonly LOGIN_EMAIL="ci-map@example.test"
readonly TEST_PASSWORD="WanderTrack-ci-only-123!"
readonly MAESTRO="${MAESTRO_BIN:-$HOME/.maestro/bin/maestro}"

export FIREBASE_AUTH_EMULATOR_HOST="127.0.0.1:9099"
export NODE_PATH="$(npm root --global)"
node .github/scripts/seed-ci-auth-account.cjs

for night_mode in no yes; do
    if [[ "${night_mode}" == "no" ]]; then
        echo "Running Maestro regression in system light theme."
        adb shell cmd uimode night no
        "${MAESTRO}" test .maestro/ci/auth-validation.yaml
    else
        echo "Running Maestro regression in system dark theme."
        adb shell cmd uimode night yes
        "${MAESTRO}" test .maestro/ci/auth-validation.yaml
    fi

    "${MAESTRO}" test \
        --env="LOGIN_EMAIL=${LOGIN_EMAIL}" \
        --env="TEST_PASSWORD=${TEST_PASSWORD}" \
        .maestro/ci/map-login.yaml
done
