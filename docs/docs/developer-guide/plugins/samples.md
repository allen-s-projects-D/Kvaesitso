# Sample plugins and template

The repository includes installable plugin apps and a standalone starter project. The sample apps
use the in-tree SDK so CI compiles real providers whenever the SDK changes.

## Sample weather provider

Path: `samples/weather-provider`

```sh
./gradlew :samples:weather-provider:assembleDebug
```

Demonstrates `WeatherProvider`, `WeatherPluginConfig`, location lookup, `WeatherLocation`,
temperature units, and forecast objects. Its static data is labelled sample data; no network calls
are made.

## Sample contact-search provider

Path: `samples/contact-search-provider`

```sh
./gradlew :samples:contact-search-provider:assembleDebug
```

Demonstrates `ContactProvider`, `QueryPluginConfig`, stable IDs, contact URIs, and local search.
Entries are synthetic and are not read from the device address book.

## Standalone template

Copy `plugins/template` into a separate repository or use it as the starting point for an
independent Android project. It includes a Gradle setup, example contact provider, and plugin
manifest.

Replace all `com.example` identifiers, labels, sample results, and provider authority before
publishing. Once users have installed a plugin, keep its authority and provider identity stable.

## Enable a sample

Install the APK on the same Android user/profile as miLauncher. Open plugin settings, grant the
access request, enable the plugin, and select it in the relevant feature settings.
