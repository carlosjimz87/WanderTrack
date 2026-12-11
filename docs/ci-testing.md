# Android CI and regression testing

The `Android regression` workflow runs on pull requests targeting `main`, pushes to `main`, and manual dispatches. Pull requests must pass both required GitHub checks before merge:

- `Unit tests (DevDebug)` — executes the existing `testDevDebugUnitTest` suite and builds the CI-only debug APK in one Gradle invocation.
- `Maestro E2E (Firebase Emulator, API 35)` — installs that exact APK on an API 35 Google APIs Android Test Device (ATD) emulator and runs the UI flows below against local Firebase Auth and Firestore emulators.

## Coverage

The unit suite covers the app's existing models, ViewModels, and data-layer behavior. The Maestro suite exercises:

- Email validation and the login screen, under both system light and dark themes.
- Successful email/password login to the map screen and its profile entry point, under both themes.

The Firebase Auth account is synthetic and seeded only into the local emulator. Firestore uses the repository's actual `firestore.rules`. No production Firebase or Maps credentials are needed in CI. The test APK is transferred from the build job rather than rebuilt, avoiding duplicate Gradle work and making the UI test use the artifact produced alongside the unit run. Gradle, Firebase Emulator, Maestro, and Android system image downloads are cached/pinned where supported; Gradle can write to a PR-scoped cache (isolated to reruns of that PR), and Maestro's archive is SHA-256 verified.

## Run locally

The same unit tests and Maestro/Firebase Emulator flows can run against an Android Studio AVD or a connected device. Use JDK 21 (verified locally), Android SDK 36/build-tools 36.0.0, Node.js 22, Maestro CLI 2.13.0, and Firebase CLI 15.39.0. Firebase CLI 16 will require Java 25. Android Studio's bundled emulator/SDK is used; if no device is already running, the script starts the first AVD, or the one named with `--avd`:

```bash
bash .github/scripts/run-maestro-local.sh
# Optional: choose a specific Android Studio AVD
bash .github/scripts/run-maestro-local.sh --avd Medium_Phone
```

Set `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) if Android Studio's SDK is not at the default path. Existing running emulators are reused. The script creates only synthetic CI Firebase/signing configuration, builds the same APK, starts the local Auth/Firestore emulators and runs the same four theme/flow combinations. It removes the temporary configuration afterward and refuses to overwrite an existing local `google-services.json` or signing file. It does not connect to production Firebase or require Maps credentials.

The GitHub workflow is already self-contained: it creates an Android emulator inside the Maestro job, installs the APK artifact from the unit/build job, starts Firebase emulators in that same job, and runs Maestro there. It does not use a Mac runner or a device-cloud provider. The efficiency measures are the compact Google APIs ATD image, cached system image/Firebase/Maestro/Gradle dependencies, and sharing the built APK rather than compiling it again.

The remaining blocker is the hosted runner's virtualization, not workflow layout: GitHub-hosted macOS did not expose Hypervisor.framework, Linux ARM64 lacked a compatible emulator/ADB toolchain, and standard Ubuntu x64 did not provide usable KVM. QEMU TCG is enabled as the self-contained fallback, but the latest attempt booted slowly and then lost ADB before any Maestro flow. So local execution is available with Android Studio now; remote E2E is still not verified/passing on GitHub-hosted runners. Do not lower API level, remove a theme/flow, or treat a timeout as a pass. If GitHub's runner substrate continues to fail, a free self-hosted runner or paid device service would be a separate infrastructure choice—not a change needed for local test execution.

## Not covered by these checks

These are regression checks, not full product acceptance. They do not validate live Google Maps tiles, Maps API-key restrictions/billing, Google Sign-In with a real provider, production Firebase, or all accessibility/device-size behaviors. Those still require separate integration checks or manual QA. A passing build/CI run is not a substitute for release signing or a real-backend validation.
