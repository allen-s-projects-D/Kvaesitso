# Launcher Cannot Be Updated

Android only permits an installed app to be updated by an APK with the same application ID and
a compatible signing certificate. If the application ID differs, Android installs a separate app;
if the ID matches but the signing certificate is incompatible, Android rejects the update.

## The original miLauncher beta uses a different application ID

The published `1.42.1-beta.1` APK predates miLauncher's independent package namespace. It uses
`de.mm20.launcher2.github.release`. New miLauncher releases use
`io.github.allen_s_projects_d.milauncher.release`.

These are separate Android applications. You can install the new miLauncher without uninstalling
the earlier beta, but Android will keep their private data separate. Back up the old installation
and attempt an in-app restore in the new one if you need to carry settings across. Backup
compatibility is not guaranteed; keep the old installation until you have verified the result.

## Updates within the new miLauncher release channel

Future updates using `io.github.allen_s_projects_d.milauncher.release` can be installed in place
when they are signed with the compatible miLauncher release certificate. If Android reports a
signature mismatch for the same application ID:

1. Open **Settings → Backup & restore** and create a backup.
2. Copy the backup somewhere safe outside the app's storage.
3. Download the intended build from the official miLauncher release source.
4. Verify the APK checksum and compare its signing certificate with the previously trusted
   miLauncher release certificate.
5. If the certificates differ, Android cannot install the APK over the existing app. Only after
   confirming that the backup is usable should you uninstall the existing package and install the
   new APK, then restore your data.

## Official miLauncher releases

miLauncher release assets are published on the
[miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases).
Release assets include checksum and signing-certificate information. Do not use legacy upstream
F-Droid repository links as miLauncher download sources.

::: warning
Backup compatibility across different launcher versions is not guaranteed. Keep a copy of your
backup and verify the destination build before deleting any other copy of your launcher data.
:::
