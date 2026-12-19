# Get started

## Before you start

miLauncher plugins are Android applications that expose one or more typed ContentProviders. The
plugin SDK wraps the low-level cursor and Bundle protocol and supplies a per-caller permission
flow. You need an Android development environment and a package ID that you control.

Complete examples are included in `samples/weather-provider` and
`samples/contact-search-provider`. For a new independent project, copy the standalone
[plugin template](https://github.com/allen-s-projects-D/miLauncher/tree/main/plugins/template).

## Add the SDK dependency

Add Maven Central to your repositories and the current SDK artifact to your app module:

```kotlin
dependencies {
    implementation("io.github.allen_s_projects_d.milauncher:plugin-sdk:3.0.0")
}
```

The source tree's SDK version is tracked in `gradle/libs.versions.toml`. The miLauncher-owned 3.0.0 coordinate is not yet published; publish and verify that artifact before directing external plugin developers to depend on it. Review the
[SDK changelog](/docs/developer-guide/plugins/changelogs/v3.0.0.html) before upgrading.

## Create a provider

Choose the base class that matches your feature. For example, a contact-search provider extends
`ContactProvider` and implements a suspend search method:

```kotlin
class MyContactPlugin : ContactProvider(QueryPluginConfig()) {
    override suspend fun search(
        query: String,
        params: SearchParams,
    ): List<Contact> {
        // Search local data first. Respect params.allowNetwork before any remote request.
        return emptyList()
    }
}
```

The constructor takes a `QueryPluginConfig`. Use `StorageStrategy.StoreCopy` for most remote
providers. Choose `StorageStrategy.StoreReference` only when every saved item can be restored by
ID without network access; in that case override `get(id, params)`.

## Register the provider

Add the provider under `<application>` in your `AndroidManifest.xml`. The authority must be
globally unique and must remain unchanged after users install the plugin.

```xml
<provider
    android:name=".MyContactPlugin"
    android:authorities="${applicationId}.contact-search"
    android:exported="true"
    android:label="@string/plugin_label">
    <meta-data
        android:name="io.github.allen_s_projects_d.milauncher.plugin.description"
        android:value="@string/plugin_description" />
    <intent-filter>
        <action android:name="io.github.allen_s_projects_d.milauncher.action.PLUGIN" />
        <category android:name="android.intent.category.DEFAULT" />
    </intent-filter>
</provider>
```

Set package-level label, description, and author metadata on `<application>`; see
[Metadata](/docs/developer-guide/plugins/metadata.html). Use a different authority for every
provider in the same app.

The SDK base providers enforce the launcher's package permission allowlist. Users must grant access
before protected calls succeed. Do not bypass the base classes or expose other exported APIs
without equivalent caller checks. See
[Access Control](/docs/developer-guide/plugins/access-control.html).

## Build, install, and enable

Build and install your Android app as usual. Open miLauncher's plugin settings, grant the access
request, enable the provider, and select it in the relevant feature settings. Then exercise a
representative query.

## Choose a provider type

- [Weather Provider](/docs/developer-guide/plugins/plugin-types/weather.html)
- [File Search Provider](/docs/developer-guide/plugins/plugin-types/file-search.html)
- [Places Search Provider](/docs/developer-guide/plugins/plugin-types/places-search.html)
- [Contact Search Provider](/docs/developer-guide/plugins/plugin-types/contact-search.html)
- [Calendar Provider](/docs/developer-guide/plugins/plugin-types/calendar.html)

Then review [compatibility](/docs/developer-guide/plugins/compatibility.html),
[testing](/docs/developer-guide/plugins/testing.html), [sample plugins](/docs/developer-guide/plugins/samples.html),
[plugin settings](/docs/developer-guide/plugins/settings.html), and the SDK changelog.
