# Android performance engineering

The launcher has an opt-in AndroidX Macrobenchmark, Microbenchmark, and Baseline Profile suite.
Performance measurements are collected separately from correctness tests because timing varies by
device, thermal state, power mode, and host load. They are **report-only** in CI and never block a
merge.

## Automated coverage

The Macrobenchmark module measures:

| Scenario | Measurement |
| --- | --- |
| Cold startup without a Baseline Profile | Time to initial display, frame timing, peak memory |
| Cold startup with a Baseline Profile | Same metrics with profile compilation required |
| Search input | Frame timing and peak memory while entering a real launcher query |
| Search-result scrolling | Frame timing and peak memory while repeatedly flinging results |
| Search open/close | Frame timing during launcher search-bar transitions |
| Search ranking at 100, 1,000, and 10,000 entries | ResultScore latency over deterministic synthetic catalogs |
| Power and battery | Battery-charge plus CPU, display, GPU, and network power metrics on supported physical Pixel devices |

The separate Microbenchmark module uses AndroidX BenchmarkRule to measure the actual ResultScore implementation. Fixture construction happens
outside the measured block, and each iteration scores the complete catalog and selects its strongest
match. This isolates scoring and selection cost from package-manager discovery and device-specific
app inventories.

MemoryUsageMetric records the target app's peak anonymous/file-backed resident memory, ART heap,
and GPU memory. PowerMetric is optional: Android exposes its power-rail measurements only on
physical Pixel 6 and newer devices, so the power test is skipped on unsupported hardware.

## Run locally

Connect a physical Android device with USB debugging enabled. Android 14 (API 34) or later is
recommended for repeatable compilation-state handling.

Generate a profile first, then run the benchmarks:

~~~sh
./gradlew :app:app:generateBaselineProfile
./gradlew :benchmark:connectedBenchmarkAndroidTest
./gradlew :microbenchmark:connectedCheck
~~~

The benchmark run compares cold startup with Baseline Profile compilation enabled and disabled.
The Require mode intentionally fails when a profile has not been generated, preventing a benchmark
from silently claiming to measure profile-enabled startup without one.

Macrobenchmark JSON reports and Perfetto traces are copied under:

~~~text
benchmark/build/outputs/connected_android_test_additional_output/
~~~

Microbenchmark JSON is written under the microbenchmark module output directory. Open the Perfetto traces in
Android Studio to inspect startup, Compose rendering, and frame scheduling. The search catalog tests
report latency separately at 100, 1,000, and 10,000 candidate entries.

## CI and historical reports

The **Performance benchmarks (report-only)** workflow runs on pull requests, pushes to main,
twice-weekly scheduled runs, and manual dispatch. It:

1. Boots a hosted Android emulator, generates the Baseline Profile, and runs macro/microbenchmarks.
2. Captures device/build information, benchmark JSON, test results, and traces.
3. Compares each result with the most recent historical run from the same device/build context.
4. Highlights changes greater than 10% as *potential regressions* in the workflow summary.
5. Uploads the detailed report and traces as a 90-day artifact.

Successful runs on main append compact results to the benchmark-history branch. Pull-request runs
compare against that history but do not write to it. The workflow is configured with
continue-on-error; failures and possible regressions are visible for investigation but do not block
merges.

The hosted emulator lane is a pipeline smoke test, not a device-performance gate. Its results depend
on runner hardware and load, and should only be compared with runs using the same device/build
context. Confirm suspected regressions on the same physical device, with a stable refresh rate, power
mode, and thermal state, before changing performance-sensitive code.

## Physical-device power profiling

Connect a supported Pixel 6 or newer device and run the benchmark suite:

~~~sh
./gradlew :benchmark:connectedBenchmarkAndroidTest
~~~

The power test records battery-charge and CPU, display, GPU, and network power metrics while searching and scrolling.
Other devices still collect frame and memory measurements; the power-only test is skipped rather
than producing unsupported estimates.

For repeatable comparisons, keep the device model, OS version, refresh rate, power mode, battery
state, and thermal state consistent. Compare medians and distributions from repeated runs rather
than single measurements.

## Search hot-path optimizations

Installed-app labels and component identifiers are normalized once per normalizer identity. When
the active locale or transliteration preference changes, its normalizer ID changes and the cached
normalized values are recomputed automatically.

Search ranking gathers keys from visible result categories and fetches saved usage weights in
bounded batches of at most 999 keys. The weight map is reused for category ordering and global
best-match selection for that provider update. This removes repeated Room queries for each category
without introducing a time-based cache that could leave ranking stale after an app launch.

## Startup lifecycle

The application-level coroutine scope holds one process-lifetime SupervisorJob. Accessing the scope
no longer creates a fresh Job each time. App discovery and icon loading remain on their existing
background paths; further startup work should be guided by Macrobenchmark traces rather than moving
initialization speculatively.
