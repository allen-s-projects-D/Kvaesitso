# Plugin testing

Test a plugin at four levels: compile-time SDK compatibility, provider behavior, launcher/plugin
integration, and publication readiness.

## 1. Compile against the SDK

Run the repository checks from its root:

    ./gradlew :plugins:sdk:test
    ./gradlew :samples:weather-provider:assembleDebug
    ./gradlew :samples:contact-search-provider:assembleDebug

For an external plugin repository, use the published SDK dependency and run its Android unit tests
and app build. Keep the SDK version pinned in version control.

The compatibility tests pin plugin type names, discovery methods, paths, query parameters,
important result column names, and serialized storage-strategy values.

## 2. Test provider behavior

For each provider, cover:

- Empty, exact, partial, no-match, and malformed queries.
- Stable, unique result IDs across repeated searches and process restarts.
- Missing/deleted items: return null only when the item is gone.
- Temporary offline, authentication, rate-limit, and server errors: report a failure rather than
  pretending an item was deleted.
- allowNetwork = false: assert that no network client is called.
- Locale handling through SearchParams.lang.
- Cancellation: stop work when the request is canceled and propagate CancellationException.
- Permission denial and setup-required states.
- Saved-item restoration for the selected StorageStrategy.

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

The offline contact sample includes Android instrumentation tests for its exported provider. They
exercise discovery, permission denial and grant/revocation, stable result IDs, empty and unmatched
queries, unsupported paths, and caller-cancelled requests.

Run the provider tests on a connected device or emulator:

    ./gradlew :samples:contact-search-provider:connectedDebugAndroidTest

The dedicated sample-provider workflow runs this suite on pull requests and pushes to main. The
launcher/plugin integration workflow also runs the complete provider suite after its
permission-sensitive launcher checks.

## 5. Automated launcher/plugin integration tests

The Android instrumented-test workflow installs the contact-search sample APK beside the launcher
debug APK on an Android emulator. It then exercises the real cross-package ContentProvider boundary
from the launcher package:

- Package installation and discovery through PluginScanner, including both sample providers.
- Permission grant, protected provider calls, and permission revocation through the SDK
  PluginPermissionManager.
- Launcher PluginApi parsing of both StoreCopy and StoreReference configuration Bundles.
- Search result cursor serialization, including result IDs, names, and content URIs.
- Offline search with network=false. The sample app intentionally does not request INTERNET
  permission, and the workflow disables emulator Wi-Fi and cellular data for this suite.
- The actual PluginContactSerializer/PluginContactDeserializer saved-result path for both
  StoreCopy and StoreReference strategies.
- StoreReference rehydration through the provider root/{id} path after the plugin process is killed
  and restarted.

The workflow uses a sample-app instrumentation fixture to grant or revoke the launcher debug app,
its instrumentation-test APK, and the data:contacts instrumentation test app in the plugin SDK's
DataStore. Android instrumentation can make provider calls under either package identity depending
on the Context used by the test.
The fixture is test-only and is a no-op unless CI passes an explicit action and package list. The
launcher instrumentation suite then checks access from the real caller identity.

Run the integration checks on a connected Android emulator or device:

    ./gradlew :plugins:sdk:test
    ./gradlew :samples:contact-search-provider:connectedDebugAndroidTest
    ./gradlew :data:contacts:connectedAndroidTest
    ./gradlew :app:app:connectedDefaultDebugAndroidTest

The GitHub Actions workflow performs the permission setup, launcher tests, revocation, and
post-revocation checks automatically. Its instrumentation reports and emulator log are uploaded
as workflow artifacts.

The source catalog now declares SDK 2.4.0 (not yet published); the latest published artifact is
2.3.0. PluginApiCompatibilityTest pins the public wire identifiers, while PluginCompatibilityTest
covers legacy clients, minimum API versions, and required capabilities. The plugin template
demonstrates how to declare a minimum launcher API version and capability.

This is not yet a historical binary-compatibility matrix: miLauncher has no published launcher
releases to test. Once release APKs exist, keep them as fixtures and add each supported launcher
release to the external-plugin install matrix.

## 6. Before publishing

- Pin the SDK version and note the minimum launcher version for newly introduced APIs.
- Verify the provider authority is unique and will not change.
- Check the APK contains the expected exported provider and metadata.
- Review permissions and every exported Android component.
- Check licensing and attribution for all external APIs, datasets, and icons.
- Test release/minified builds, not only debug builds.
