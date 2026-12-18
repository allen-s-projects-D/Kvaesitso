# Plugin testing

Test a plugin at three levels: compile-time SDK compatibility, provider behavior, and installation
against the launcher.

## 1. Compile against the SDK

Run the repository checks from its root:

```sh
./gradlew :plugins:sdk:test
./gradlew :samples:weather-provider:assembleDebug
./gradlew :samples:contact-search-provider:assembleDebug
```

For an external plugin repository, use the published SDK dependency and run its Android unit tests
and app build. Keep the SDK version pinned in version control.

The compatibility tests pin plugin type names, discovery methods, paths, query parameters,
important result column names, and serialized storage-strategy values.

## 2. Test provider behavior

For each provider, cover:

- Empty, exact, partial, no-match, and malformed queries.
- Stable, unique result IDs across repeated searches and process restarts.
- Missing/deleted items: return `null` only when the item is gone.
- Temporary offline, authentication, rate-limit, and server errors: report a failure rather than
  pretending an item was deleted.
- `allowNetwork = false`: assert that no network client is called.
- Locale handling through `SearchParams.lang`.
- Cancellation: stop work when the request is canceled and propagate
  `CancellationException`.
- Permission denial and setup-required states.
- Saved-item restoration for the selected `StorageStrategy`.

Use deterministic fake repositories and HTTP responses. Do not make tests depend on a live API,
real accounts, or private user data.

## 3. Install against miLauncher

Build a debug APK and install it on the same Android user/profile as a compatible miLauncher build:

1. Install the plugin app.
2. Open miLauncher plugin settings and confirm that the provider is discovered.
3. Grant access and enable the provider.
4. Exercise a representative query and open several results.
5. Restart both apps and confirm saved results still restore.
6. Revoke access, disable the plugin, and verify protected calls fail safely.
7. Test setup and settings activities, when present.

The repository sample apps are offline and use synthetic data.

## 4. Automated provider instrumentation tests

The offline contact sample includes Android instrumentation tests for the exported provider. They
install the sample APK on an emulator and exercise discovery without permission, permission denial,
grant and revocation, stable result IDs, empty and unmatched queries, unsupported paths, and
caller-cancelled requests.

Run the provider tests on a connected device or emulator:

```sh
./gradlew :samples:contact-search-provider:connectedDebugAndroidTest
```

The main emulator workflow runs these checks alongside the launcher UI tests. Keep provider tests
offline and synthetic so they are repeatable and do not require a real account or private data.

## 5. Before publishing

- Pin the SDK version and note the minimum launcher version for newly introduced APIs.
- Verify the provider authority is unique and will not change.
- Check the APK contains the expected exported provider and metadata.
- Review permissions and every exported Android component.
- Check licensing and attribution for all external APIs, datasets, and icons.
- Test release/minified builds, not only debug builds.
