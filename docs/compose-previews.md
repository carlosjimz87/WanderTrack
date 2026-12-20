# Compose previews

Every production `@Composable` in `app/src/main` and `core/designsystem/src/main`
has an Android Studio Preview, either beside it or through an associated host. Open
the file with the `app` **devDebug** variant and use **Split** or **Design**. No
login, Firebase project, Maps key, network connection or emulator is needed.

## Coverage check

```sh
python3 scripts/check-compose-previews.py          # fails if a composable has no Preview
python3 scripts/check-compose-previews.py --table  # composable → Preview host table
```

The script is a source trace (direct call chains plus the route-to-host map in
`ROUTE_HOSTS`), not a compiler or a render test. Add a Preview whenever you add a
composable, or the check fails.

## Preview boundaries

- Routes that own a ViewModel or side effects (`LoginScreen`, `SignUpScreen`,
  `ProfileScreen`, `MapScreen`, `SplashScreen`, `AppNavigation`,
  `ScreenshotNavigation`) are previewed through a host in the same file that renders
  the same content composable with local data from `ui/preview/PreviewData.kt` and
  inert callbacks. Koin, authentication, Firestore and navigation effects are not
  initialized.
- `MapCanvas` falls back to the existing offline canvas when `LocalInspectionMode`
  is true, because layoutlib cannot run Google Maps. Preview geometry is deliberately
  coarse. `MapScreenPreview` (360×800 dp) covers the atlas overview, selected country, loading, error and
  empty states in light and dark.
- `SetBottomBarColor` returns early in inspection mode (layoutlib has no Activity
  window). `DetectUserMapMovement` has no UI; its host shows the callback result.
- `WanderTrackTheme` (`core/designsystem`) is previewed from
  `app/.../ui/preview/ThemePreviews.kt`, so the design-system module needs no new
  tooling dependency.

All inspection-mode branches are no-ops at runtime: `LocalInspectionMode` is false in
the app, so production behaviour is unchanged.

## Headless rendering

With the Android SDK command-line tools (`cmdline-tools/latest/bin/android`):

```sh
android --no-metrics preview list '?app@devDebug'
android --no-metrics preview render '?app@devDebug' \
  --fqn com.carlosjimz87.wandertrack.ui.screens.map.MapScreenKt.MapScreenPreview \
  --output /tmp/compose-previews
```
