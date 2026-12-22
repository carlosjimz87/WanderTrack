# Map performance baseline (phase 0)

Goal of the overall plan: **map ready in < 3 s on a cold start**. This phase only adds
instrumentation and a reproducible way to measure; it does not change app behaviour.

## Status

| Measurement | Result |
|---|---|
| Cold start → map ready (median / p90) | **Not measured yet** — no device or emulator was available when this baseline was prepared. |
| Geometry read + parse on device (median / p90) | **Not measured yet** — same reason. |
| Frames during pan/zoom (P50/P90/P99 frame duration, jank) | **Not measured yet** — same reason. |
| Country selection (frames, hit-test) | **Not measured yet** — same reason. |
| Geometry parse, host JVM (`simplified_borders.geojson`, 174 countries) | Median ≈ 8 ms over 5 samples after 2 warm-ups (Apple M4, JBR 21, `CountriesGeoJsonParserTest`). Host-only regression guard; **not** representative of a device. |

No device numbers are reported on purpose. Fill the table by running the command below on a
physical device and replacing the "Not measured yet" rows with the values from the generated
JSON, together with the device model, Android version and date.

## What is instrumented

`androidx.tracing` sections (names in `MapTraceSections`, `app/.../utils/MapUtils.kt`; the
`:benchmark` module repeats the same literals in `MapTrace`):

| Section | Where | Kind |
|---|---|---|
| `MapData.fetchCountriesGeoJson` | whole geometry load | sync |
| `MapData.readGeoJson` | raw resource read to `String` | sync |
| `MapData.parseGeoJson` | JSON → `CountryGeometry` map | sync |
| `MapRepository.countryBounds` | lazy per-country bounds computation | sync |
| `MapRepository.hitTest` | tap → country code | sync |
| `MapViewModel.loadData` | whole `loadData` coroutine | async (cookie per load) |
| `MapViewModel.loadData.countries` | user countries use case | async |
| `MapViewModel.loadData.geometries` | geometries use case | async |
| `MapViewModel.visitedUnionBounds` | visited-union bounds/centre | sync |
| `MapScreen.onMapLoaded` | first `onMapLoaded` callback | sync |

"Map ready" is reported with `ReportDrawnWhen { !coverMap }` in `MapScreenContent`, i.e. the same
condition that removes the opening cover and exposes the `map-ready` test tag. Macrobenchmark
reports it as `timeToFullDisplayMs`.

Tracing calls are no-ops unless a trace is being recorded, so release behaviour is unchanged.

## Benchmarks (`:benchmark` module)

`com.android.test` module targeting `:app`, Macrobenchmark 1.4.1, `CompilationMode.None()`,
`StartupMode.COLD`, 10 iterations each.

| Test | Metrics |
|---|---|
| `MapStartupBenchmark.coldStartToMapReady` | `StartupTimingMetric` (`timeToInitialDisplayMs`, `timeToFullDisplayMs` = map ready) + `TraceSectionMetric` for the load/parse sections |
| `MapInteractionBenchmark.panAndZoom` | `FrameTimingMetric` while pinching in, panning and pinching out |
| `MapInteractionBenchmark.selectCountry` | `FrameTimingMetric` + `MapRepository.hitTest` while tapping Italy until its sheet appears (same point as the Maestro flow) |

### Variant: `devScreenshots`

The benchmark targets the existing `devScreenshots` variant (the only one enabled in
`:benchmark`). It needs no Firebase project, no login and no network: it shows the map for a fixed
offline user with 25 visited countries, which makes runs repeatable. No new app build type was
added, so the app variants are untouched.

Known limitations of this choice — read results with them in mind:

- `devScreenshots` is **debuggable** (`initWith(debug)`). Debuggable builds are slower than
  release; the `DEBUGGABLE` Macrobenchmark error is suppressed explicitly. Absolute numbers
  overstate production cost; use them as a relative baseline for later phases.
- It parses `offline_borders.geojson` (≈ 2.1 MB, `app/src/screenshots/res/raw`) rather than the
  production `simplified_borders.geojson` (≈ 236 KB), so parse time is heavier than production.
- It draws `OfflineMapCanvas`, not Google Maps. Google Maps SDK initialisation and tile rendering
  are **not** measured; a production-like measurement needs a non-debuggable variant with real
  Maps/Firebase configuration (a later phase decision).

## How to reproduce

Requirements: one physical device connected over `adb` (preferred), screen unlocked, the same
Android config files used by CI (`.github/scripts/create-ci-android-config.sh` creates synthetic
ones) and `local.properties` with `sdk.dir`.

```bash
./gradlew :benchmark:connectedDevScreenshotsAndroidTest
```

On an emulator (numbers are only indicative) also suppress the emulator check:

```bash
./gradlew :benchmark:connectedDevScreenshotsAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=DEBUGGABLE,EMULATOR
```

Single test:

```bash
./gradlew :benchmark:connectedDevScreenshotsAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.carlosjimz87.wandertrack.benchmark.MapStartupBenchmark
```

Results (JSON with median/min/max and percentiles, plus Perfetto traces per iteration) land in
`benchmark/build/outputs/connected_android_test_additional_output/`. Report `timeToFullDisplayMs`
median and P90 as "map ready", `MapData.parseGeoJsonFirstMs` as parse time and
`frameDurationCpuMs` / `frameOverrunMs` P50/P90/P99 for frames. Open a trace in
<https://ui.perfetto.dev> to see the section breakdown, including `MapScreen.onMapLoaded`.

The host JVM parse figure comes from:

```bash
./gradlew :app:testDevDebugUnitTest --tests '*CountriesGeoJsonParserTest*'
```

(see the test's standard output in the JUnit XML report).

## Not yet verified on a device

- That `TraceSectionMetric` picks up the async `MapViewModel.loadData*` sections; if it reports
  nothing for them, read them from the Perfetto trace instead. A missing section yields no metric
  rather than a failing benchmark.
- The tap coordinates for Italy (45 %, 52 %) were taken from the Maestro flow on its reference
  screen size; on very different aspect ratios the selection test may need adjusting.
