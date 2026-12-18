---
sidebar_position: 1
---

# Download and install

miLauncher supports Android 8.0 (API 26) and newer. A recent Android version is recommended for the best compatibility with current platform features.

## Stable releases

Stable APKs, when published, are listed on the [official miLauncher GitHub Releases page](https://github.com/allen-s-projects-D/miLauncher/releases). Release downloads include the APK, a SHA-256 checksum, signing-certificate details, and build metadata.

**As of December 18, 2026, this fork has not published its first stable release.** Check the Releases page for availability rather than installing an APK from an unrelated mirror.

## Development builds

Development builds are distributed as GitHub Actions artifacts when a maintainer runs the [miLauncher nightly build workflow](https://github.com/allen-s-projects-D/miLauncher/actions/workflows/build-nightly.yml).

1. Open the workflow and select a completed successful run on the `main` branch.
2. Download the `miLauncher-nightly` artifact from the run's Artifacts section.
3. Extract the APK and verification files.
4. Verify the checksum and inspect the APK signing certificate before installing.

The nightly workflow skips scheduled signing runs on forks because scheduled fork workflows do not receive repository secrets. A maintainer must manually dispatch the workflow after configuring the release-signing secrets. Artifacts are retained for 30 days and are development builds, not stable releases.

To verify a downloaded nightly APK from the directory containing the files:

```sh
sha256sum --check SHA256SUMS
apksigner verify --verbose --print-certs miLauncher-nightly.apk
```

The stable release APK is named `miLauncher.apk`; use that filename when verifying a stable release. Compare the reported certificate fingerprint with a previously trusted miLauncher certificate before installing an update. A checksum detects file changes but does not, by itself, establish who published the APK.

## Installing updates or switching launchers

Android only permits an in-place update when the application ID and signing certificate are compatible. The miLauncher application ID is retained from the upstream Kvaesitso codebase, but APKs from different publishers or build channels may use different signing certificates.

Before switching from Kvaesitso, another fork, or a locally built APK:

1. Create a launcher backup from **Settings → Backup & restore**.
2. Copy the backup somewhere outside the app's storage.
3. Check the signing certificate of the APK you intend to install.
4. If Android rejects the update because the certificates differ, verify the backup before uninstalling the existing app and installing the new build.
5. Restore your backup after installation.

See [Launcher Cannot Be Updated](/docs/user-guide/troubleshooting/update-not-installed) for more detail. Backup compatibility between unrelated builds is not guaranteed.

## Other distribution channels

This project does not currently provide a miLauncher Google Play listing or a miLauncher-owned F-Droid repository. Use the official repository's Releases page for stable APKs when available, and do not treat upstream Kvaesitso distribution links as miLauncher releases.

## Build from source

Developers can build the application from this repository. Follow the [developer setup guide](/docs/developer-guide/setup) and review the [release and signing documentation](/docs/developer-guide/release) before creating or distributing signed builds.
