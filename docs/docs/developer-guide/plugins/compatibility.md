# Plugin compatibility

The launcher and plugin communicate through a ContentProvider protocol shared by
`plugins/sdk` and `core/shared`. Treat discovery methods, plugin type identifiers, URI paths,
query parameters, Bundle keys, cursor column names, and serialized enum values as public API.

## SDK version

The source tree declares `pluginSdk = "2.4.0"`. The miLauncher SDK source tree declares version `2.4.0`, but the miLauncher-owned Maven artifact has not yet been published. The upstream `2.3.0` artifact is not the miLauncher SDK and must not be presented as an independently released miLauncher dependency. Publish and verify `io.github.allen_s_projects_d.milauncher:plugin-sdk:2.4.0` before directing external plugin developers to depend on it.

| SDK version | Documented change | Source |
|---|---|---|
| 2.4.0 (source; not yet published) | Runtime launcher API/capability negotiation | [2.4.0 changelog](./changelogs/v2.4.0.md) |
| 2.3.0 | Weather condition icon updates and `Forecast.uvIndex` | [2.3.0 changelog](/docs/developer-guide/plugins/changelogs/v2.3.0.html) |
| 2.2.0 | Contact-search provider API | [2.2.0 changelog](/docs/developer-guide/plugins/changelogs/v2.2.0.html) |
| 2.1.0 / 2.0.0 | Earlier SDK changes | [SDK changelogs](./changelogs/v2.1.0.md) |

The changelog records the upstream Kvaesitso release that originally introduced each SDK change.
This historical mapping does not guarantee that a new SDK works with every older miLauncher version. Test against the actual launcher versions you intend to support.

## Runtime API and capability negotiation

The launcher currently advertises plugin API version `1` and the following capabilities:

| Capability | Surface |
|---|---|
| `plugin.search.v1` | Query-based search providers |
| `plugin.search.get` | Stable-ID restore for saved references |
| `plugin.search.refresh` | Refresh of saved plugin results |
| `plugin.files.v1` | File search providers |
| `plugin.contacts.v1` | Contact search providers |
| `plugin.calendar.v1` | Calendar providers and event fields |
| `plugin.locations.v1` | Location search providers |
| `plugin.weather.uv-index` | Forecast UV-index field |

New SDK providers can declare requirements:

```kotlin
override val compatibility = PluginCompatibility(
    minimumLauncherApiVersion = 1,
    requiredLauncherCapabilities = setOf("plugin.contacts.v1"),
)
```

The launcher sends its API version and capability set in the existing `getType` discovery call.
The SDK records this handshake for the calling package and UID. It checks the requirements before
returning plugin state, configuration, or query results. The launcher displays an explicit
incompatible state and disables that provider's feature switch when requirements are not met.

Compatibility is deliberately opt-in. A plugin with minimum version `0` and no required
capabilities remains usable by legacy launchers that do not send handshake metadata. A plugin
that requires API version `1` or a capability is rejected by a legacy launcher rather than
silently executing against an unknown contract. Permission checks remain independent and run
before compatibility state is returned.

Increment the API version for incompatible API evolution. Advertise optional additions as
capabilities so plugins can request only the features they need. Capability names are permanent
wire identifiers and must not be renamed after release.

## Compatibility rules

- Do not rename `PluginType` enum values. The launcher stores the enum name and resolves it when
  loading plugin records.
- Do not rename discovery methods (`getType`, `getState`, `getConfig`) or
  `io.github.allen_s_projects_d.milauncher.action.PLUGIN`.
- Do not change search paths, query parameters, metadata keys, Bundle keys, or cursor column names
  without a coordinated launcher and SDK migration.
- Preserve both storage-strategy formats: `StoreCopy` / `StoreReference` in the provider config Bundle, and `copy` / `ref` in kotlinx.serialization.
- Keep result IDs stable across runs and refreshes. `StoreReference` requires `get(id, params)`
  to work without network access.
- Add new result fields as optional when possible; do not make an existing optional field
  unexpectedly mandatory.
- Keep provider authorities unique and immutable. The launcher uses the authority to persist
  provider identity.

## Repository compatibility checks

`plugins/sdk/src/test/.../PluginApiCompatibilityTest.kt` pins the critical protocol identifiers.
The sample weather and contact apps compile real providers against the SDK. CI runs the SDK unit
tests and assembles both sample APKs.

These checks verify source compatibility and wire identifiers, but do not replace an end-to-end
install test against each supported launcher release. See
[Plugin testing](/docs/developer-guide/plugins/testing.html).


## Historical binary compatibility matrix

There are no published miLauncher GitHub releases yet, so there are no released launcher APKs
that can form a truthful historical binary-compatibility matrix. Current checks cover the legacy
no-handshake contract and the current source SDK. Once launcher releases exist, retain their
signed APKs and run external sample plugins against each supported release before claiming it in
the matrix.
