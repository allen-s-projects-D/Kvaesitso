# Android performance engineering

The launcher has an opt-in AndroidX Macrobenchmark and Baseline Profile module. It measures
production-like launcher startup and search interactions without making timing-sensitive
benchmarks part of the software-emulated PR test suite.

## Measure launcher performance

Use a physical Android device with USB debugging enabled. Android 14 (API 34) or later is
recommended for repeatable compilation-state handling. Keep the device model, OS version,
refresh rate, power mode, and thermal state consistent between comparisons.

Run the cold-start and search-input frame timing benchmarks:

```sh
./gradlew :benchmark:connectedBenchmarkAndroidTest
```

The cold-start case records `StartupTimingMetric` and `FrameTimingMetric`. The search case
records frame timing while opening the launcher search field, entering `app:settings`, and
waiting for the installed Settings result. Macrobenchmark writes measurement output and system
traces under the benchmark module's build outputs for inspection in Android Studio.

Do not use emulator results as representative device performance. Compare distributions from
repeated runs on the same device, not one-off measurements across different devices.

## Generate the Baseline Profile

Connect a physical Android 13 (API 33) or later device. Run:

```sh
./gradlew :app:app:generateBaselineProfile
```

The startup journey is included in the Startup Profile. The separate search journey contributes
to the Baseline Profile but not the Startup Profile. The Gradle plugin copies generated profiles
into the app source tree; review and commit the generated file when the profile has been
validated. The application module merges generated rules into the shared main profile so both
distribution flavors can consume it.

Regenerate profiles when startup, launcher navigation, search entry, or other critical journeys
change materially. Verify changes with Macrobenchmark on the same physical device before
attributing a performance improvement to the profile.

## Search hot-path optimizations

Installed-app labels and component identifiers are normalized once per normalizer identity.
When the active locale or transliteration preference changes, its normalizer ID changes and the
cached normalized values are recomputed automatically.

Search ranking now gathers keys from the visible result categories and fetches their saved usage
weights in bounded batches of at most 999 keys. The resulting weight map is reused for category
ordering and global best-match selection for that provider update. This removes repeated Room
queries for each category without introducing a time-based cache that could leave ranking stale
after an app launch.

## Startup lifecycle

The application-level coroutine scope now holds one process-lifetime `SupervisorJob`. Accessing
the scope no longer creates a fresh Job each time. App discovery and icon loading remain on
their existing background paths; further startup work should be guided by the generated
Macrobenchmark traces rather than moving initialization speculatively.
