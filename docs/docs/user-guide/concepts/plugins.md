# Plugins

Plugins are a way to extend the launcher's functionality. Plugins act as data providers for several
launcher components.

As of now, only weather provider plugins and file search plugins are supported, but in the long
term,
support for all search categories is planned.

## Usage

### Installation

Plugins are installed the same way as any other app. You can either download them from an app store,
or install them manually as APK files.

### Activation

After the plugin has been installed, it needs to be activated in the launcher settings. To do this,
go to settings > plugins, tap on the plugin you want to activate, and enable it. The plugin will
show a permission dialog. Tap on "Allow" to give the launcher the necessary permission to access
the plugin's data.

Next, you may or may not need to perform steps to configure the plugin. For example, a plugin might
require you to sign in with an account in order to use it. A banner is shown when additional
configuration steps are needed:

<img src="/miLauncher/img/plugin-configuration.png" width="300"/>

Last but not least, you need to enable the plugin functionalities that you want to use.

For weather plugins, you need to change the weather integration settings to use the plugin as
weather provider.

For search plugins, you need to enable the search provider in search settings. Shortcuts to these
settings are available on the plugin's settings page.

## Third-party plugin projects

The projects below were originally developed for the upstream Kvaesitso plugin ecosystem. miLauncher
retains the existing plugin provider identifiers and protocol, but these projects are maintained
independently. Check each project's current release notes and compatibility before installing it.

- **OneDrive plugin**: OneDrive file search — [Source](https://github.com/Kvaesitso/Plugin-OneDrive)
- **OpenWeatherMap plugin**: weather provider — [Source](https://github.com/Kvaesitso/Plugin-OpenWeatherMap)
- **Breezy Weather plugin**: weather data from Breezy Weather — [Source](https://github.com/Kvaesitso/Plugin-BreezyWeather)
- **HERE plugin**: weather, places, and departure times — [Source](https://github.com/Kvaesitso/Plugin-HERE)
- **Foursquare plugin**: places and departure times — [Source](https://github.com/Kvaesitso/Plugin-Foursquare)
- **Tasks.org plugin**: tasks from the Tasks.org app — [Source](https://github.com/Kvaesitso/Plugin-TasksOrg)
- **Public transport plugin**: public transport data from several sources, based on
  [schildbach/public-transport-enabler](https://github.com/schildbach/public-transport-enabler) —
  [Source](https://github.com/shtrophic/KvaesitsoPlugin-PublicTransport)
- **Meteo.lt**: weather data for Lithuania — [Source](https://github.com/leekleak/KvaesitsoMeteoLT)

These source links are not miLauncher release channels. Do not use the former MM20 F-Droid
repository URLs as miLauncher download sources.

## Plugin development

If you are a developer and you are interested in developing your own plugin for the launcher,
you can find more information in the [developer guide](/docs/developer-guide/plugins/get-started).
