# Android CI and regression testing

The `Android regression` workflow runs on every pull request targeting `main`, pushes to `main`, and manual dispatches. Both jobs run on GitHub-hosted `ubuntu-latest` x86_64 runners. It reports two checks:

- `Unit tests (DevDebug)` — executes the existing `testDevDebugUnitTest` suite and builds the CI-only debug APK in one Gradle invocation.
- `Maestro E2E (Firebase Emulator, Android Emulator)` — installs that exact APK on a Google APIs x86_64 emulator (API 35) and runs the UI flows below against local Firebase Auth and Firestore emulators. The job enables and verifies KVM before launch; it fails if `/dev/kvm` or `emulator -accel-check` does not confirm usable hardware acceleration. It never falls back to TCG/software emulation.

## Coverage

The unit suite covers the app's existing models, ViewModels, and data-layer behavior. The Maestro suite exercises:

- Email validation and the login screen, under both system light and dark themes.
- Successful email/password login to the map screen and its profile entry point, under both themes.

The Firebase Auth account is synthetic and seeded only into the local emulator. Firestore uses the repository's actual `firestore.rules`. No production Firebase or Maps credentials are needed in CI. The test APK is transferred from the build job rather than rebuilt, avoiding duplicate Gradle work and making the UI test use the artifact produced alongside the unit run. Gradle, Firebase Emulator, Maestro, and Android system image downloads are cached/pinned where supported; Gradle can write to a PR-scoped cache (isolated to reruns of that PR), and Maestro's archive is SHA-256 verified.

## Run locally

The same unit tests and Maestro/Firebase Emulator flows can run against an Android Studio AVD or a connected device. Use JDK 21, Node.js 24, Maestro CLI 2.13.0, Firebase CLI 15.39.0, and the Android SDK installed by Android Studio. The single local entry point runs the unit suite, builds the CI APK, starts/reuses the AVD, runs Firebase emulators and the same four Maestro flows, and preserves local output only for the duration of the command:

```bash
bash .github/scripts/run-maestro-local.sh --avd Medium_Phone_API_37.0
bash .github/scripts/run-maestro-local.sh --avd Medium_Phone_API_37.0 --build-screenshots
```

Set `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) if Android Studio's SDK is not at the default path. Existing running emulators are reused. The script creates only synthetic CI Firebase/signing configuration, runs `:app:testDevDebugUnitTest` and `:app:assembleCiDebug` with `--rerun-tasks` so unit tests execute on every invocation, starts the local Auth/Firestore emulators and runs the same four theme/flow combinations. Optional `--build-screenshots` also assembles the `devScreenshots` APK and runs the five `.maestro/screenshots` flows in both system themes against local fixtures and a GeoJSON atlas; that variant does not initialize Firebase or call Google Maps. Gradle dependency/download caching remains enabled. It removes temporary configuration afterward and refuses to overwrite an existing local `google-services.json` or signing file. It does not connect to production Firebase or require Maps credentials.

## Offline map data for visual review

The `devScreenshots` build type uses fixed Natural Earth political geometry bundled only in `app/src/screenshots`. The 1:50m Admin 0 Map Units layer provides the country/territory outlines; Natural Earth 1:110m Land provides the background. Natural Earth describes its datasets as public domain. The exact upstream commit, data URLs, transformation, and one 1:50m scale omission (Gibraltar) are recorded in `app/src/screenshots/res/raw/offline_map_attribution.txt`. Rebuild both GeoJSON files with `python3 tools/generate_offline_map.py`. The portrait renderer opens on Europe/North Africa so country borders occupy the screen rather than shrinking the whole 2:1 world into a narrow band. This atlas is for checking UI layout, colors, country taps, and visited fills; it is not a street basemap and contains no roads, POIs, or place labels. Production continues to use its existing Google Maps renderer and boundary resource.

When `--build-screenshots` is used, Maestro image artifacts are retained under `build/wandertrack-screenshots-<timestamp>/{light,dark}`. Set `WANDERTRACK_SCREENSHOTS_DIR` to choose another output directory.

GitHub Actions uses the same local script and the same Maestro flows. Its `unit-build` job runs unit tests and assembles/uploads both the CI APK and `devScreenshots` APK; the `maestro-regression` job downloads them, creates/reuses an API 35 `google_apis` x86_64 emulator and its clean boot snapshot, then invokes the local script with `--skip-build --build-screenshots`. That runs the existing four Auth/map regression flows plus the five offline screenshot flows in both themes. The AVD snapshot is cached per PR (or branch) and configuration. Cold snapshot creation and the subsequent cached emulator boot both report their measured boot time in the job log. A 180-second boot limit fails fast rather than masking slow software emulation. The AVD's ABI/API differs from the local Android Studio API 37 arm64 AVD, but the APKs, script, and Maestro flows are shared.

The workflow has no self-hosted runner and no paid/external device service. It uses no `pull_request_target`, secrets, or production Firebase. The CI E2E uses the GitHub-hosted x86_64 KVM device; local runs reuse the Android Studio AVD. If KVM is unavailable, the job fails explicitly. Do not remove flows, lower coverage, or treat a timeout/skip as a pass.

## Not covered by these checks

These are regression checks, not full product acceptance. They do not validate live Google Maps tiles, Maps API-key restrictions/billing, Google Sign-In with a real provider, production Firebase, or all accessibility/device-size behaviors. Those still require separate integration checks or manual QA. A passing build/CI run is not a substitute for release signing or a real-backend validation.
