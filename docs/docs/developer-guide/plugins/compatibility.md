# Plugin compatibility

The launcher and plugin communicate through a ContentProvider protocol shared by
`plugins/sdk` and `core/shared`. Treat discovery methods, plugin type identifiers, URI paths,
query parameters, Bundle keys, cursor column names, and serialized enum values as public API.

## SDK version

The miLauncher Plugin SDK source tree declares version `3.0.0`. The miLauncher-owned Maven
artifact has not yet been published. The upstream SDK's `2.x` artifacts are not the miLauncher SDK
and do not use miLauncher's package or plugin identifier namespace. Publish and verify
`io.github.allen_s_projects_d.milauncher:plugin-sdk:3.0.0` before directing external plugin
developers to depend on it.

| SDK version | Documented change | Source |
|---|---|---|
| 3.0.0 (source; not yet published) | Breaking migration to miLauncher's own Android package, plugin action, and metadata namespace | [3.0.0 changelog](./changelogs/v3.0.0.md) |
| 2.4.0 (upstream-derived history) | Runtime launcher API/capability negotiation | [2.4.0 changelog](./changelogs/v2.4.0.md) |
| 2.3.0 | Weather condition icon updates and `Forecast.uvIndex` | [2.3.0 changelog](./changelogs/v2.3.0.md) |
| 2.2.0 | Contact-search provider API | [2.2.0 changelog](./changelogs/v2.2.0.md) |
| 2.1.0 / 2.0.0 | Earlier SDK changes | [SDK changelogs](./changelogs/v2.1.0.md) |

The 2.x changelogs preserve historical upstream feature lineage. They do not promise binary
compatibility with Kvaesitso or other launchers. miLauncher 3.0.0 defines a separate plugin
identifier namespace; existing upstream plugins must be ported and rebuilt against the miLauncher
SDK before they can integrate with miLauncher.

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

The initial miLauncher `1.42.1-beta.1` prerelease exists, but it predates the independent
application namespace and miLauncher Plugin SDK 3.0.0. There are not yet published launcher APKs
using the new package and plugin contract, so there is no historical binary-compatibility matrix
for SDK 3.x. Current checks cover the source SDK and sample providers. After a 3.x launcher release
is published, retain its signed APK and run external sample plugins against each supported release
before claiming compatibility in the matrix.
