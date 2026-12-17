---
sidebar_position: 0
---

# Get Started

miLauncher supports Android 8.0 (API 26) and newer. A recent Android release is recommended for the
best compatibility with current system features.

## Installation

When a stable release is published, its APK will be available from the
[official miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases).
If no release is listed yet, follow the [developer setup guide](/docs/developer-guide/setup) to build
miLauncher from source.

Only install APKs obtained from a source you trust. Official releases include a SHA-256 checksum
and signing-certificate details. To check a downloaded APK, verify the checksum against
`SHA256SUMS` and inspect its signer with Android SDK Build Tools:

```sh
sha256sum --check SHA256SUMS
apksigner verify --verbose --print-certs miLauncher.apk
```

Compare the signer against a previously trusted miLauncher release before installing an update.
Android only accepts an in-place update when the package name and signing certificate match.
