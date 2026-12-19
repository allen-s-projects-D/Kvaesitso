# Plugins

Plugins extend miLauncher by providing data to launcher features. Install a plugin as an Android app, then review and enable it in **Settings → Plugins**. The launcher requests the access needed by each provider; grant access only to plugins you trust.

## Supported provider types

The current plugin protocol defines providers for:

- **Weather** data.
- **File search** results.
- **Places and location search** results.
- **Calendar** data.
- **Contact search** results.

A plugin may support only one provider type. After enabling it, select it in the relevant feature or search settings. Some providers also require account sign-in or additional configuration.

## Privacy and permissions

Plugins are independently developed Android apps. Depending on their provider type, a plugin may receive search queries, location requests, or other information needed to return results. Review the publisher, requested permissions, and the plugin's own privacy policy before enabling it.

Online providers can transmit data to external services. See [Privacy & data](/docs/user-guide/privacy) for the launcher-level controls and considerations.

## Third-party plugin projects

The projects below were originally developed for the upstream Kvaesitso plugin ecosystem. miLauncher 3.0 introduces a separate plugin action, metadata namespace, and SDK. These upstream plugins are not compatible with miLauncher 3.0 unless their maintainers explicitly port and rebuild them against the miLauncher Plugin SDK. The links are historical project references, not a list of currently compatible plugins.

- **OneDrive plugin**: OneDrive file search — [Source](https://github.com/Kvaesitso/Plugin-OneDrive)
- **OpenWeatherMap plugin**: weather provider — [Source](https://github.com/Kvaesitso/Plugin-OpenWeatherMap)
- **Breezy Weather plugin**: weather data from Breezy Weather — [Source](https://github.com/Kvaesitso/Plugin-BreezyWeather)
- **HERE plugin**: weather, places, and departure times — [Source](https://github.com/Kvaesitso/Plugin-HERE)
- **Foursquare plugin**: places and departure times — [Source](https://github.com/Kvaesitso/Plugin-Foursquare)
- **Tasks.org plugin**: tasks from the Tasks.org app — [Source](https://github.com/Kvaesitso/Plugin-TasksOrg)
- **Public transport plugin**: public transport data from several sources, based on [schildbach/public-transport-enabler](https://github.com/schildbach/public-transport-enabler) — [Source](https://github.com/shtrophic/KvaesitsoPlugin-PublicTransport)
- **Meteo.lt**: weather data for Lithuania — [Source](https://github.com/leekleak/KvaesitsoMeteoLT)

These external projects are not miLauncher releases. Do not install them expecting automatic discovery by miLauncher 3.0 until their maintainers confirm support for the miLauncher plugin contract. Do not use upstream MM2-0 F-Droid repository URLs as miLauncher download sources.

## Plugin development

Developers interested in building a plugin should start with the [plugin development guide](/docs/developer-guide/plugins/get-started).
