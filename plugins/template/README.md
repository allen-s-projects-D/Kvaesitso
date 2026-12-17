# Kvaesitso Plugin Template

A standalone Android application template for a Kvaesitso contact-search plugin.

## Requirements

- JDK 17 or newer
- Android SDK 37
- Gradle 9.6.0 (generate the wrapper with the command below)
- An Android device or emulator with a compatible Kvaesitso build for installation testing

## Create the Gradle wrapper

From this directory, run:

```sh
gradle wrapper --gradle-version 9.6.0
```

## Build

```sh
./gradlew :app:assembleDebug
```

The app uses the published Maven Central artifact
`de.mm20.launcher2:plugin-sdk:2.3.0`.

## Customize before publishing

1. Change `com.example.kvaesitsoplugin` in the Gradle namespace/application ID and Kotlin package.
2. Replace the sample provider, results, strings, and descriptions.
3. Change the provider authority to a globally unique value based on your application ID.
4. Keep that authority and provider identity stable after releasing the plugin.
5. Review the SDK [access-control guide](https://kvaesitso.mm20.de/docs/developer-guide/plugins/access-control.html)
   and test both permission denial and the granted path.
6. Add tests for search behavior, stable IDs, cancellation, and offline operation.

The template intentionally uses synthetic local data and does not contact external services.
For weather, file, places, or calendar integrations, use the matching SDK provider class and the
[plugin type guides](https://kvaesitso.mm20.de/docs/developer-guide/plugins/).
