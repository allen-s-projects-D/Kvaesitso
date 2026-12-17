# Sample Contact Search Plugin

A minimal, offline contact-search plugin app demonstrating the miLauncher plugin SDK.

## Build and install

From the miLauncher repository root:

```sh
./gradlew :samples:contact-search-provider:assembleDebug
```

Install the resulting APK, open miLauncher, find **Sample Contact Search Plugin** under plugin
settings, grant access, enable the provider, and search for `Ada`, `Alex`, or `Sam`.

## What it demonstrates

- Extending `ContactProvider` with `QueryPluginConfig`.
- Implementing `search(query, params)` with stable item IDs.
- Returning SDK `Contact` models with openable URIs.
- Keeping example data local and returning no network-backed results.
- Registering a plugin content provider with an application-specific authority and metadata.

The names and destinations are synthetic example data, not real contacts.
