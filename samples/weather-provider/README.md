# Sample Weather Plugin

A minimal, offline weather plugin app demonstrating the miLauncher plugin SDK.

## Build and install

From the miLauncher repository root:

```sh
./gradlew :samples:weather-provider:assembleDebug
```

Install the resulting APK on an Android device or emulator, open miLauncher, find **Sample Weather
Plugin** under plugin settings, grant access, enable the provider, and select **Sample City** as the
weather location.

## What it demonstrates

- Extending `WeatherProvider` with a `WeatherPluginConfig`.
- Implementing location lookup and both weather data overloads.
- Returning typed `Forecast` values and SDK temperature units.
- Registering the provider through the exported plugin content-provider manifest entry.
- Publishing package and provider metadata.

All returned weather is clearly marked sample data; no network service is contacted.
