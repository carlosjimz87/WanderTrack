#!/usr/bin/env bash
set -euo pipefail

./gradlew :app:assembleCiDebug --no-daemon --build-cache --parallel
adb reverse tcp:9099 tcp:9099
adb reverse tcp:8080 tcp:8080
adb install -r app/build/outputs/apk/ci/debug/app-ci-debug.apk

firebase emulators:exec \
    --only auth,firestore \
    --project demo-wandertrack-ci \
    --config firebase.ci.json \
    'bash .github/scripts/run-maestro-flows.sh'
