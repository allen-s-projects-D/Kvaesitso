# Plugin SDK

## License

This module is licensed under the Apache License 2.0.

```
   Copyright 2023 MM2-0 and the Kvaesitso contributors

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
```


## What the SDK provides

The SDK wraps the launcher/plugin ContentProvider protocol with typed provider base classes,
request models, result models, and a built-in permission flow. A plugin is an Android app that
exports one or more providers registered with the
`de.mm20.launcher2.action.PLUGIN` intent action.

Supported provider types:

| Provider class | Plugin type | Use |
|---|---|---|
| `WeatherProvider` | `Weather` | Conditions, forecasts, and weather locations |
| `FileProvider` | `FileSearch` | Search files and return openable content URIs |
| `LocationProvider` | `LocationSearch` | Search places using location and radius |
| `CalendarProvider` | `Calendar` | Search events and expose calendar lists |
| `ContactProvider` | `ContactSearch` | Search contacts and communication actions |

Start with the [developer guide](../../docs/docs/developer-guide/plugins/get-started.md). Complete
[SDK samples](../../samples/) and a standalone [plugin template](../template/) are included.

## Add the published SDK

The SDK artifact is published to Maven Central. This source tree declares version `2.3.0`:

```kotlin
dependencies {
    implementation("de.mm20.launcher2:plugin-sdk:2.3.0")
}
```

The SDK minimum Android API level is 26 (Android 8.0). Use a supported Android Gradle Plugin and
JDK combination; the in-repository template is aligned with this repository's Gradle/AGP toolchain.

## Provider lifecycle

1. Create a public concrete class extending the base class for your feature.
2. Pass a `QueryPluginConfig` or `WeatherPluginConfig` that reflects storage and refresh behavior.
3. Override the required suspend functions. Keep IDs stable and return an empty list for a
   successful search with no matches.
4. Register the class as an exported provider with a globally unique authority and the plugin
   intent action in your manifest.
5. Install the app, enable the plugin from miLauncher settings, and grant access.

The SDK base providers check the launcher's package permission before returning plugin state,
configuration, or search data. Do not replace them with a raw `ContentProvider` unless you also
implement equivalent caller verification and permission checks for every exported entry point.

## Cancellation, threading, and privacy

Provider operations are suspend functions. Keep blocking I/O off the main thread (for example,
use `withContext(Dispatchers.IO)`). Propagate `CancellationException`; do not turn cancellation
into an empty successful result. Android's `CancellationSignal` is bridged to coroutine
cancellation, so canceling a request should stop unnecessary work.

Search providers receive `SearchParams.allowNetwork`. Treat `false` as a strict no-network
instruction: return local/cached results only. Only perform remote searches when it is `true`.
Use `SearchParams.lang` to localize visible result strings. Avoid collecting more location data
than the feature requires.

## Item identity and storage

`StorageStrategy.StoreCopy` is the default and safest option for remote data. The launcher stores
result fields and may later call `refresh`; return `null` only when the item is permanently gone.
Throw for temporary failures so the launcher can distinguish an outage from deletion.

Use `StorageStrategy.StoreReference` only when every saved item can be resolved by stable ID
quickly and without network access. In that mode, implement `get(id, params)`. Never derive IDs
from list positions or query order.

## Plugin state and settings

Override `getPluginState()` when setup or authentication is required. Return
`PluginState.SetupRequired` with a setup activity until setup completes, then return
`PluginState.Ready`. State is a UI hint, not an authorization boundary: validate requirements
inside every operation that depends on them.

A settings activity can be registered with
`de.mm20.launcher2.action.PLUGIN_SETTINGS`; see the
[plugin settings guide](../../docs/docs/developer-guide/plugins/settings.md).

## Compatibility and quality

The IPC contract includes enum identifiers, ContentProvider method names, paths, query parameters,
Bundle keys, cursor column names, provider-config enum names, and serialized enum values. These
strings are public protocol:
changing them can break installed plugins and saved items.

There is no runtime SDK-version negotiation or capability handshake. Pin the SDK version, review
the [SDK changelog](../../docs/docs/developer-guide/plugins/changelogs/v2.3.0.md), and test against
the launcher versions you intend to support. Compatibility tests pin critical identifiers, while
sample apps compile real providers against the in-tree SDK.

Run:

```sh
./gradlew :plugins:sdk:test
./gradlew :samples:weather-provider:assembleDebug
./gradlew :samples:contact-search-provider:assembleDebug
```

See [compatibility](../../docs/docs/developer-guide/plugins/compatibility.md) and
[testing](../../docs/docs/developer-guide/plugins/testing.md).

## Publishing

Publish the plugin as a regular Android application. Keep the package name, provider class name,
and authority stable after release. Document a minimum supported launcher version when adopting a
newly introduced SDK feature.
