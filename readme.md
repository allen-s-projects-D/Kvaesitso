# miLauncher

<img src="https://raw.githubusercontent.com/allen-s-projects-D/miLauncher/main/docs/public/miLauncher-mark.svg" width="128" alt="miLauncher">

miLauncher is a free and open-source Android launcher developed as an independent application. Its initial implementation was derived from Kvaesitso, but miLauncher has its own application identity, package namespace, plugin contract, branding, and release process.

## Installation

miLauncher supports Android 8.0 (API 26) and newer.

The planned first public build is **miLauncher 1.42.1-beta.1**. Once published, its beta APK will be available as a prerelease on the [GitHub Releases](https://github.com/allen-s-projects-D/miLauncher/releases) page. Beta builds may contain bugs and are intended for testing; they are not stable releases. Development builds can be produced from this repository by following the build instructions in the developer guide.

Release APKs are signed with the project's release key. Verify the published checksum and signing certificate before installing an APK from an unfamiliar source.

The GitHub release uses Android package ID `io.github.allen_s_projects_d.milauncherrelease`. It can be installed alongside an F-Droid-signed build using `io.github.allen_s_projects_d.milauncher.release`; Android keeps their app data separate, and one cannot update the other. GitHub release updates must be signed with the GitHub release key.

## Privacy

miLauncher keeps indexed personal data on-device and requests Android permissions for features that need them. Online search providers and plugins can transmit queries or other explicitly required data to external services. Crash reports are stored locally and are only shared when you initiate sharing.

See the [Privacy Policy](docs/privacy-policy.md) and the in-app **Settings → Privacy & data** page for controls.

## Report issues and contribute

Report bugs and feature requests in the [repository issue tracker](https://github.com/allen-s-projects-D/miLauncher/issues). Before reporting, search for an existing issue and include reproduction steps, relevant logs, Android version, and device information. Remove private information from logs before sharing them.

Contributions are welcome. See [contributing.md](contributing.md) and the [developer guide](docs/docs/developer-guide/).

## Project lineage and license

miLauncher is based on the open-source Kvaesitso project. Upstream copyright notices and license terms are retained. The launcher is distributed under GPL-3.0-or-later; the plugin SDK modules (`plugins/sdk` and `core/shared`) are licensed under Apache-2.0.

Copyright notices identify the original authors and contributors. The miLauncher name and artwork identify this fork and do not transfer ownership of upstream contributions.
