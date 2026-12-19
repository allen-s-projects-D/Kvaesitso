# miLauncher Privacy Policy

*Last updated: December 18, 2026*

miLauncher is an independently maintained Android launcher with its own application ID, package namespace, branding, plugin contract, and release process. Its initial implementation was derived from the open-source Kvaesitso codebase. This policy describes the data handled by miLauncher and the choices available to you.

## Data processed on your device

Depending on the features you enable and the Android permissions you grant, miLauncher may read or create:

- Installed-app names, package identifiers, shortcuts, and app-launch frequency.
- Contact names, phone numbers, email addresses, and contact photos when contact search is enabled.
- Calendar event titles, times, locations, attendees, and descriptions when calendar search is enabled.
- Local file names, paths, sizes, types, metadata, and thumbnails when file search is enabled.
- Location information when you enable automatic weather location or a location-aware feature.
- Media playback metadata when a supported media integration is active.
- Widget contents, launcher preferences, tags, and other customization data.
- Local crash and exception reports.

The data above is processed locally for launcher features. Disabling a feature or revoking its Android permission prevents the corresponding access, subject to Android's permission and service behavior. You can review permissions from **Settings → Privacy & data → Android permissions**.

## Network requests and external providers

The launcher itself does not upload crash reports automatically. Network requests occur when you enable or use features that depend on external providers. Examples include online website or Wikipedia searches, weather and location providers, currency services, cloud-storage integrations, and plugins.

A provider may receive the query, location, account or file request required to return its result. The provider's own privacy policy and retention practices apply. Third-party plugins are independently developed and may process data according to their own policies. Review enabled providers in **Settings → Privacy & data → Search and online results**, **Connected services**, and **Plugins and data access**.

miLauncher disables cleartext HTTP traffic for the app. Network services must use encrypted HTTPS connections; user-configured services available only over plain HTTP may not connect.

## Crash and diagnostic reports

Crash and exception reports are stored locally in the app's private storage. They are not transmitted automatically. You can inspect and share a report from the Debug settings. Sharing opens Android's system chooser or a report destination; information is sent only after you choose a destination and confirm the share or submit action. Review report contents before sharing because stack traces and device details can include identifying or sensitive information.

## Backups and data retention

Android Auto Backup retains launcher configuration and selected preferences, but miLauncher excludes its local search database from automatic cloud backup and device transfer. The Nextcloud and ownCloud credential preference files are also excluded.

The built-in backup/restore feature is user-initiated. A backup file may contain more launcher data than Android Auto Backup, including local widget, search, and customization data. Store exported backups somewhere private and share them only with trusted recipients.

Clearing app storage or uninstalling miLauncher removes its local application data. Android account data and external provider accounts may be managed separately by Android or the provider.

## Plugins

Plugins extend the launcher through explicit provider types. Depending on the provider, a plugin can receive search queries, location requests, or data needed to provide contacts, calendar, files, places, or weather results. Enable only plugins you trust, inspect their metadata and publisher, and consult third-party privacy information where available.

## Your controls

You can:

- Revoke permissions in Android's app settings.
- Disable local search categories and online providers in Search settings.
- Disconnect external integrations and disable or remove plugins.
- Review crash reports and choose whether to share them.
- Create a manual backup and decide where it is stored.
- Clear miLauncher storage or uninstall the app to remove its local data.

For source code and questions about this policy, see the [miLauncher repository](https://github.com/allen-s-projects-D/miLauncher).
