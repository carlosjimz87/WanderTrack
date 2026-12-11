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

From the repository root, use JDK 17 for Gradle, Android SDK 36/build-tools 36.0.0, Node.js 22, Maestro CLI 2.13.0, Firebase CLI 15.39.0, and a JDK 25 runtime for Firebase Emulator Suite. Have an API 35 emulator or device available:

```bash
bash .github/scripts/create-ci-android-config.sh
./gradlew :app:testDevDebugUnitTest :app:assembleCiDebug --no-daemon --build-cache --parallel
```

Then install/run the UI suite using the Firebase Emulator Suite and Maestro CLI versions pinned in `.github/workflows/android-regression.yml`:

```bash
bash .github/scripts/run-maestro-regression.sh
```

The Maestro job uses a standard Ubuntu ARM64 hosted runner with API 35 and the smaller Google APIs ATD image; the system image is cached between runs. This keeps the emulator and runner architecture aligned and lets the emulator use KVM where GitHub exposes it, falling back only to explicitly enabled QEMU TCG when necessary. Linux x64 TCG and GitHub macOS runners without nested virtualization did not boot Android within the runner limit. Do not lower API level, remove a theme/flow, or treat a timeout as a passing test to work around runner slowness.

## Not covered by these checks

These are regression checks, not full product acceptance. They do not validate live Google Maps tiles, Maps API-key restrictions/billing, Google Sign-In with a real provider, production Firebase, or all accessibility/device-size behaviors. Those still require separate integration checks or manual QA. A passing build/CI run is not a substitute for release signing or a real-backend validation.
