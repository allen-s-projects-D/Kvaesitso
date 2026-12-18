---
sidebar_position: 2
---

# Repository linting

The repository-wide Android Gradle Plugin lint task runs in CI. New lint errors are build failures;
existing findings are tracked in module-local baselines while they are removed incrementally.

## Run lint

From the repository root:

```sh
./gradlew lint
```

To inspect one module, run its module task:

```sh
./gradlew :app:app:lint
./gradlew :core:i18n:lint
```

Lint HTML and XML reports are written beneath each module's `build/reports/` directory.

## Baselines

A module with accepted legacy findings may keep a checked-in `lint-baseline.xml`. Configure it
only in that module's `android.lint` block:

```kotlin
android {
    lint {
        baseline = file("lint-baseline.xml")
    }
}
```

The baseline records the exact findings present when it is created. Lint continues to report new
findings that are not in the baseline. Keep baselines module-local: do not use one root baseline
to hide unrelated findings across the project.

The initial `:core:i18n` baseline tracks its existing translated-resource backlog. The
one-time CI bootstrap generates and commits the snapshot only for the repository-owned
`chore/repository-wide-linting` pull-request branch; it does not push to arbitrary fork branches.
After the baseline exists, normal CI runs do not refresh it, so new translation issues remain
visible as lint failures. The baseline is a temporary debt ledger, not a permanent exemption
from translation quality checks.

## Updating a baseline

Do not regenerate baselines in ordinary CI. To intentionally refresh a module baseline, first
review its current lint report and decide which existing findings are accepted for tracking. Then
regenerate it locally with the module's baseline configured:

```sh
./gradlew :core:i18n:lintDebug -Dlint.baselines.continue=true
```

Review the resulting XML diff before committing it. Do not add newly introduced issues to a
baseline simply to make a build green. Prefer fixing the issue or using a narrowly scoped
`@SuppressLint` / `tools:ignore` with an explanation when the behavior is deliberate.

## Cleanup sequence

1. Keep new lint errors blocking CI across the Android modules.
2. Reduce the `:core:i18n` baseline by fixing translation and resource findings in small batches.
3. Add a baseline only for a different module when a real legacy backlog prevents that module
   from meeting the blocking lint gate.
4. Remove that module's baseline when its tracked findings reach zero.
5. Keep the repository-wide `lint` task enabled; do not permanently exclude completed modules.

The CI lint invocation uses Gradle's `--continue` option so reports are produced for remaining
modules even when one module has blocking findings. Every baseline change should be reviewed as
production code. Its size should decrease over time, and changes should not silently add new
categories of ignored findings.
