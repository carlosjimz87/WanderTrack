#!/usr/bin/env bash
set -euo pipefail

started_file="${RUNNER_TEMP:?RUNNER_TEMP must be set}/emulator-launch-started"
[[ -s "$started_file" ]] || { echo "Missing emulator launch timestamp: $started_file" >&2; exit 1; }
started="$(cat "$started_file")"
[[ "$started" =~ ^[0-9]+$ ]] || { echo "Invalid emulator launch timestamp: $started" >&2; exit 1; }
elapsed=$(( $(date +%s) - started ))
echo "Android emulator boot completed in ${elapsed}s"
echo "::notice title=Android emulator boot time::${elapsed}s"
