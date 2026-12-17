# Launcher Cannot Be Updated

Android only permits an installed app to be updated by an APK with the same application ID and
a compatible signing certificate. If either differs, Android rejects the installation rather than
replacing the existing app.

This can happen when switching between the original upstream Kvaesitso build, miLauncher, or APKs
from different distribution channels. The app ID is intentionally retained for compatibility, but
the signing certificate can differ between publishers or build channels.

## Before switching builds

1. Open **Settings → Backup & restore** and create a backup.
2. Copy the backup somewhere safe outside the app's storage.
3. Download the intended build from the source that publishes it.
4. Compare its signing certificate with the certificate of the installed build.

If the certificates differ, Android cannot install the new APK over the existing app. After
confirming that your backup is usable, uninstall the existing package and then install the new APK.
Restore your launcher backup afterwards.

## Official miLauncher releases

Stable miLauncher APKs are published on the
[miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases).
Release assets include checksum and signing-certificate information. Do not use legacy upstream
F-Droid repository links as miLauncher download sources.

::: warning
Backup compatibility across different launcher versions is not guaranteed. When moving between
unrelated builds, keep a copy of the backup and verify the destination build before deleting any
other copy of your launcher data.
:::
