# Plugin compatibility

The launcher and plugin communicate through a ContentProvider protocol shared by
`plugins/sdk` and `core/shared`. Treat discovery methods, plugin type identifiers, URI paths,
query parameters, Bundle keys, cursor column names, and serialized enum values as public API.

## SDK version

The current repository declares `pluginSdk = "2.3.0"` in
`gradle/libs.versions.toml`. The Maven coordinate is
`de.mm20.launcher2:plugin-sdk:2.3.0`.

| SDK version | Documented change | Source |
|---|---|---|
| 2.3.0 | Weather condition icon updates and `Forecast.uvIndex` | [2.3.0 changelog](/docs/developer-guide/plugins/changelogs/v2.3.0.html) |
| 2.2.0 | Contact-search provider API | [2.2.0 changelog](/docs/developer-guide/plugins/changelogs/v2.2.0.html) |
| 2.1.0 / 2.0.0 | Earlier SDK changes | [SDK changelogs](./changelogs/v2.1.0.md) |

The changelog records the upstream Kvaesitso release that originally introduced each SDK change.
This historical mapping does not guarantee that a new SDK works with every older miLauncher version. Test against the actual launcher versions you intend to support.

## No runtime version negotiation

The current protocol does not expose an SDK version or capability handshake. The launcher
discovers a provider type through `getType` and resolves it using the `PluginType` enum. Do not
assume that the launcher can detect an incompatible plugin before calling its methods.

When adopting a newer API, document the minimum launcher version in your plugin release notes and
provide a graceful state or error when a capability is unavailable. Keep the package name,
provider class name, and authority stable after publishing.

## Compatibility rules

- Do not rename `PluginType` enum values. The launcher stores the enum name and resolves it when
  loading plugin records.
- Do not rename discovery methods (`getType`, `getState`, `getConfig`) or
  `de.mm20.launcher2.action.PLUGIN`.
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
