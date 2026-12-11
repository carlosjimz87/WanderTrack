# Android CI and regression testing

The `Android regression` workflow runs on pull requests targeting `main`, pushes to `main`, and manual dispatches. It reports two checks:

- `Unit tests (DevDebug)` — executes the existing `testDevDebugUnitTest` suite and builds the CI-only debug APK in one Gradle invocation.
- `Maestro E2E (Firebase Emulator, Android Studio AVD)` — installs that exact APK on the API 37 arm64 Android Studio AVD and runs the UI flows below against local Firebase Auth and Firestore emulators.

## Coverage

The unit suite covers the app's existing models, ViewModels, and data-layer behavior. The Maestro suite exercises:

- Email validation and the login screen, under both system light and dark themes.
- Successful email/password login to the map screen and its profile entry point, under both themes.

The Firebase Auth account is synthetic and seeded only into the local emulator. Firestore uses the repository's actual `firestore.rules`. No production Firebase or Maps credentials are needed in CI. The test APK is transferred from the build job rather than rebuilt, avoiding duplicate Gradle work and making the UI test use the artifact produced alongside the unit run. Gradle, Firebase Emulator, Maestro, and Android system image downloads are cached/pinned where supported; Gradle can write to a PR-scoped cache (isolated to reruns of that PR), and Maestro's archive is SHA-256 verified.

## Run locally

The same unit tests and Maestro/Firebase Emulator flows can run against an Android Studio AVD or a connected device. Use JDK 21, Node.js 24, Maestro CLI 2.13.0, Firebase CLI 15.39.0, and the Android SDK installed by Android Studio. If no device is already running, the script starts the first AVD, or the one named with `--avd`:

```bash
bash .github/scripts/run-maestro-local.sh
# Optional: choose a specific Android Studio AVD
bash .github/scripts/run-maestro-local.sh --avd Medium_Phone
```

Set `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) if Android Studio's SDK is not at the default path. Existing running emulators are reused. The script creates only synthetic CI Firebase/signing configuration, builds the same APK, starts the local Auth/Firestore emulators and runs the same four theme/flow combinations. It removes the temporary configuration afterward and refuses to overwrite an existing local `google-services.json` or signing file. It does not connect to production Firebase or require Maps credentials.

GitHub Actions uses the same local script and same AVD definition (`Medium_Phone_API_37.0`, Android 37 arm64), starts that emulator on the Mac M4 runner with Hypervisor.Framework acceleration, installs the APK artifact from the unit/build job, then starts Firebase emulators and Maestro. The APK is built once by the Linux unit/build job and reused; the self-hosted job does not rebuild it. The script starts the AVD if it is not already running and preserves diagnostic artifacts on failure.

The self-hosted runner is attached only to this repository. Because the repository is public, E2E is gated to PRs whose head branch is in the same repository; fork PRs still run unit/build but the E2E job is skipped so untrusted fork code never runs on the Mac. The workflow does not use `pull_request_target`, secrets, a device-cloud provider, or production Firebase. The runner must be online for the Maestro job. The earlier GitHub-hosted TCG attempt remains recorded as a failed experiment; do not lower API level, remove a theme/flow, or treat a timeout as a pass.

## Not covered by these checks

These are regression checks, not full product acceptance. They do not validate live Google Maps tiles, Maps API-key restrictions/billing, Google Sign-In with a real provider, production Firebase, or all accessibility/device-size behaviors. Those still require separate integration checks or manual QA. A passing build/CI run is not a substitute for release signing or a real-backend validation.
